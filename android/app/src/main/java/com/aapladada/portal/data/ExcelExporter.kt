package com.aapladada.portal.data

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ExcelExportResult(
    val fileName: String,
    val contentUri: Uri,
    val rowCount: Int,
    val savedToDownloads: Boolean
)

/**
 * Dependency-free genuine Microsoft Excel (.xlsx / ECMA-376) generator using ZipOutputStream + inlineStr UTF-8 XML.
 * Preserves full Marathi Devanagari + English Unicode cleanly with styled headers and auto-sized columns.
 */
object ExcelExporter {
    const val MIME_XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

    suspend fun exportComplaintsToXlsx(
        context: Context,
        complaints: List<ComplaintItem>,
        sheetTitle: String,
        filePrefix: String,
        isEnglish: Boolean
    ): Result<ExcelExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "${filePrefix}_$stamp.xlsx"
            val xlsxBytes = buildWorkbookBytes(complaints, sheetTitle, isEnglish)

            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            // Keep export cache tidy
            exportDir.listFiles()?.forEach { old ->
                if (System.currentTimeMillis() - old.lastModified() > 24L * 60 * 60 * 1000) {
                    runCatching { old.delete() }
                }
            }
            val cacheFile = File(exportDir, fileName)
            cacheFile.writeBytes(xlsxBytes)

            val savedDownloads = saveToPublicDownloads(context, fileName, xlsxBytes)
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )
            ExcelExportResult(
                fileName = fileName,
                contentUri = contentUri,
                rowCount = complaints.size,
                savedToDownloads = savedDownloads
            )
        }
    }

    fun buildWorkbookBytes(
        complaints: List<ComplaintItem>,
        sheetTitle: String,
        isEnglish: Boolean
    ): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            writeZipEntry(zip, "[Content_Types].xml", CONTENT_TYPES_XML)
            writeZipEntry(zip, "_rels/.rels", ROOT_RELS_XML)
            writeZipEntry(zip, "xl/workbook.xml", buildWorkbookXml(sheetTitle))
            writeZipEntry(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS_XML)
            writeZipEntry(zip, "xl/styles.xml", STYLES_XML)
            writeZipEntry(zip, "xl/worksheets/sheet1.xml", buildSheetXml(complaints, isEnglish))
        }
        return baos.toByteArray()
    }

    private fun saveToPublicDownloads(context: Context, fileName: String, bytes: ByteArray): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return runCatching {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, MIME_XLSX)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AaplaDada")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
            } ?: return false
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        }.getOrDefault(false)
    }

    fun openShareSheet(context: Context, result: ExcelExportResult, isEnglish: Boolean) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = MIME_XLSX
            putExtra(Intent.EXTRA_STREAM, result.contentUri)
            putExtra(Intent.EXTRA_SUBJECT, result.fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(
            shareIntent,
            AppStrings.tr("Excel फाईल शेअर करा / जतन करा", "Share or Save Excel File", isEnglish)
        ).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }

    fun openInSpreadsheetApp(context: Context, result: ExcelExportResult, onNoApp: () -> Unit) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(result.contentUri, MIME_XLSX)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(viewIntent)
        } catch (_: ActivityNotFoundException) {
            onNoApp()
        }
    }

    private fun writeZipEntry(zip: ZipOutputStream, path: String, xmlContent: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(xmlContent.toByteArray(StandardCharsets.UTF_8))
        zip.closeEntry()
    }

    private fun buildWorkbookXml(sheetTitle: String): String {
        val safeSheetName = escapeXml(sheetTitle)
            .replace(Regex("""[:\\/?*\[\]]"""), " ")
            .trim()
            .take(31)
            .ifBlank { "Grievances" }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="$safeSheetName" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>"""
    }

    private fun buildSheetXml(complaints: List<ComplaintItem>, isEnglish: Boolean): String {
        val headers = listOf(
            "Sr. No." to 9,
            "Token ID" to 16,
            "Status" to 20,
            "Priority" to 14,
            "Citizen Name" to 22,
            "Mobile Number" to 15,
            "Email" to 24,
            "Category" to 24,
            "Ward / Village" to 28,
            "Address / Landmark" to 28,
            "Complaint Title" to 30,
            "Description" to 42,
            "Resolution Remarks" to 38,
            "Assigned To" to 26,
            "Photo Attached" to 14,
            "Filed Date" to 20,
            "Resolved Date" to 20,
            "Last Updated" to 20
        )

        val sb = StringBuilder(8192)
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sb.append("<cols>")
        headers.forEachIndexed { idx, (_, width) ->
            val colNum = idx + 1
            sb.append("""<col min="$colNum" max="$colNum" width="$width" customWidth="1"/>""")
        }
        sb.append("</cols>")
        sb.append("<sheetData>")

        // Header Row (row 1, style 1 = Navy background + bold white)
        sb.append("""<row r="1" ht="26" customHeight="1">""")
        headers.forEachIndexed { colIdx, (title, _) ->
            val ref = "${colLetter(colIdx)}1"
            sb.append("""<c r="$ref" s="1" t="inlineStr"><is><t xml:space="preserve">${escapeXml(title)}</t></is></c>""")
        }
        sb.append("</row>")

        // Data Rows
        complaints.forEachIndexed { index, c ->
            val rowNum = index + 2
            val statusOut = if (isEnglish) AppStrings.statusLabel(c.status, true) else "${c.status} (${AppStrings.statusLabel(c.status, true)})"
            val prioOut = if (isEnglish) AppStrings.priorityLabel(c.priority, true) else "${c.priority} (${AppStrings.priorityLabel(c.priority, true)})"
            val catOut = if (isEnglish) AppStrings.categoryLabel(c.category, true) else c.category
            val wardOut = if (isEnglish) AppStrings.wardLabel(c.wardVillage, true) else c.wardVillage
            val photoFlag = if (c.photoBase64.isNotBlank()) "Yes" else "No"

            val rowValues = listOf(
                c.id,
                statusOut,
                prioOut,
                c.citizenName,
                c.citizenPhone,
                c.citizenEmail,
                catOut,
                wardOut,
                c.address,
                c.title,
                c.description,
                c.adminRemarks,
                c.assignedTo,
                photoFlag,
                c.createdAt,
                c.resolvedAt.orEmpty(),
                c.updatedAt
            )

            sb.append("""<row r="$rowNum">""")
            sb.append("""<c r="A$rowNum" s="0" t="n"><v>${index + 1}</v></c>""")
            rowValues.forEachIndexed { offset, value ->
                val ref = "${colLetter(offset + 1)}$rowNum"
                sb.append("""<c r="$ref" s="0" t="inlineStr"><is><t xml:space="preserve">${escapeXml(value)}</t></is></c>""")
            }
            sb.append("</row>")
        }

        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun colLetter(zeroBasedIdx: Int): String {
        var n = zeroBasedIdx
        val chars = StringBuilder()
        while (n >= 0) {
            chars.append(('A' + (n % 26)))
            n = (n / 26) - 1
        }
        return chars.reverse().toString()
    }

    private fun escapeXml(input: String): String {
        val out = StringBuilder(input.length + 16)
        for (ch in input) {
            when (ch) {
                '&' -> out.append("&amp;")
                '<' -> out.append("&lt;")
                '>' -> out.append("&gt;")
                '"' -> out.append("&quot;")
                '\'' -> out.append("&apos;")
                else -> {
                    val code = ch.code
                    if (code == 0x9 || code == 0xA || code == 0xD || code >= 0x20) {
                        out.append(ch)
                    }
                }
            }
        }
        return out.toString()
    }

    private const val CONTENT_TYPES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""

    private const val ROOT_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private const val WORKBOOK_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private const val STYLES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font>
      <sz val="11"/>
      <name val="Calibri"/>
    </font>
    <font>
      <b/>
      <sz val="11"/>
      <color rgb="FFFFFFFF"/>
      <name val="Calibri"/>
    </font>
  </fonts>
  <fills count="3">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill>
      <patternFill patternType="solid">
        <fgColor rgb="FF0F172A"/>
        <bgColor indexed="64"/>
      </patternFill>
    </fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FFCBD5E1"/></left>
      <right style="thin"><color rgb="FFCBD5E1"/></right>
      <top style="thin"><color rgb="FFCBD5E1"/></top>
      <bottom style="thin"><color rgb="FFCBD5E1"/></bottom>
      <diagonal/>
    </border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1">
      <alignment vertical="top" wrapText="1"/>
    </xf>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment vertical="center" wrapText="1"/>
    </xf>
  </cellXfs>
  <cellStyles count="1">
    <cellStyle name="Normal" xfId="0" builtinId="0"/>
  </cellStyles>
</styleSheet>"""
}
