package com.aapladada.portal.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.ui.theme.AmberSoft
import com.aapladada.portal.ui.theme.AmberWarning
import com.aapladada.portal.ui.theme.BlueInfo
import com.aapladada.portal.ui.theme.BlueSoft
import com.aapladada.portal.ui.theme.EmeraldBorder
import com.aapladada.portal.ui.theme.EmeraldSoft
import com.aapladada.portal.ui.theme.EmeraldSuccess
import com.aapladada.portal.ui.theme.GoldAccent
import com.aapladada.portal.ui.theme.InkMuted
import com.aapladada.portal.ui.theme.InkSecondary
import com.aapladada.portal.ui.theme.RedSoft
import com.aapladada.portal.ui.theme.RedUrgent
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.ui.theme.SoftBorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

fun decodeBase64ToImageBitmap(base64Str: String): ImageBitmap? {
    if (base64Str.isBlank()) return null
    return try {
        val clean = base64Str.substringAfter("base64,", base64Str)
        val bytes = Base64.decode(clean, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

suspend fun compressUriToBase64(context: Context, uri: Uri, maxDim: Int = 900, quality: Int = 74): String {
    return withContext(Dispatchers.IO) {
        try {
            val input = context.contentResolver.openInputStream(uri) ?: return@withContext ""
            val original = BitmapFactory.decodeStream(input)
            input.close()
            if (original == null) return@withContext ""

            val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
            val targetW = (original.width * ratio).toInt().coerceAtLeast(1)
            val targetH = (original.height * ratio).toInt().coerceAtLeast(1)
            val scaled = if (ratio < 1f) {
                Bitmap.createScaledBitmap(original, targetW, targetH, true)
            } else {
                original
            }

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (scaled !== original) scaled.recycle()
            original.recycle()
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            ""
        }
    }
}

fun dialPhoneNumber(context: Context, rawNumber: String) {
    val clean = rawNumber.replace(Regex("[^0-9+]"), "")
    if (clean.isNotEmpty()) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

fun categoryIconFor(iconKey: String): ImageVector {
    return when (iconKey.lowercase()) {
        "roads" -> Icons.Rounded.Route
        "water" -> Icons.Rounded.WaterDrop
        "municipality" -> Icons.Rounded.AccountBalance
        "electricity" -> Icons.Rounded.Bolt
        "schemes" -> Icons.AutoMirrored.Rounded.FactCheck
        "sanitation" -> Icons.Rounded.DeleteSweep
        else -> Icons.AutoMirrored.Rounded.HelpOutline
    }
}

fun parseHexColor(hex: String, fallback: Color = SaffronPrimary): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val value = cleaned.toLong(16)
        if (cleaned.length == 6) Color(0xFF000000L or value) else Color(value)
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun DynamicBase64Image(
    base64Data: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    @DrawableRes fallbackRes: Int? = null,
    isEnglish: Boolean = false
) {
    val imgBitmap = remember(base64Data) { decodeBase64ToImageBitmap(base64Data) }
    if (imgBitmap != null) {
        Image(
            bitmap = imgBitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else if (fallbackRes != null) {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(
            modifier = modifier.background(Color(0xFFE2E8F0)),
            contentAlignment = Alignment.Center
        ) {
            Text(AppStrings.tr("फोटो लोड होत आहे", "Loading image", isEnglish), color = InkMuted, fontSize = 12.sp)
        }
    }
}

@Composable
fun StatusBadge(status: String, isEnglish: Boolean = false) {
    val (bg, border, textCol, icon, label) = when (status) {
        "निकाली काढली" -> Quintuple(
            EmeraldSoft, EmeraldBorder, EmeraldSuccess, Icons.Rounded.DoneAll,
            AppStrings.tr("निकाली काढली (Done)", "Resolved (Done)", isEnglish)
        )
        "कार्य प्रगतीपथावर" -> Quintuple(
            AmberSoft, Color(0xFFFCD34D), AmberWarning, Icons.Rounded.Sync,
            AppStrings.tr("कार्य प्रगतीपथावर", "In Progress", isEnglish)
        )
        "तपासणी सुरू" -> Quintuple(
            BlueSoft, Color(0xFF93C5FD), BlueInfo, Icons.Rounded.Search,
            AppStrings.tr("तपासणी सुरू", "Under Review", isEnglish)
        )
        else -> Quintuple(
            Color(0xFFF1F5F9), SoftBorder, InkSecondary, Icons.Rounded.Schedule,
            AppStrings.tr("प्रलंबित", "Pending", isEnglish)
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = textCol, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = textCol,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PriorityBadge(priority: String, isEnglish: Boolean = false) {
    val (bg, txt) = when (priority) {
        "अतितातडीची" -> RedSoft to RedUrgent
        "तातडीची" -> AmberSoft to AmberWarning
        else -> BlueSoft to BlueInfo
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = AppStrings.priorityLabel(priority, isEnglish),
            color = txt,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FullscreenPhotoDialog(
    base64Image: String,
    title: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f)),
            color = Color.Black
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                DynamicBase64Image(
                    base64Data = base64Image,
                    contentDescription = title,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentScale = ContentScale.Fit
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "बंद करा", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, SoftBorder, RoundedCornerShape(20.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFFCBD5E1), modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(10.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

data class CompactNavTab<T>(
    val key: T,
    val label: String,
    val icon: ImageVector
)

@Composable
fun LanguageToggleCornerPill(
    isEnglish: Boolean,
    onToggle: () -> Unit,
    darkMode: Boolean = false
) {
    val outerBg = if (darkMode) Color(0xFF1E293B) else Color(0xFFF1F5F9)
    val borderColor = if (darkMode) Color(0xFF334155) else SoftBorder
    val activeBg = if (darkMode) GoldAccent else SaffronPrimary
    val activeText = if (darkMode) Color(0xFF0F172A) else Color.White
    val inactiveText = if (darkMode) Color(0xFFCBD5E1) else InkSecondary

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(outerBg)
            .border(1.dp, borderColor, RoundedCornerShape(9.dp))
            .clickable { onToggle() }
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(7.dp))
                .background(if (!isEnglish) activeBg else Color.Transparent)
                .padding(horizontal = 5.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "मराठी",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                color = if (!isEnglish) activeText else inactiveText
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(7.dp))
                .background(if (isEnglish) activeBg else Color.Transparent)
                .padding(horizontal = 5.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "EN",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                color = if (isEnglish) activeText else inactiveText
            )
        }
    }
}

@Composable
fun <T> CompactBottomBar(
    items: List<CompactNavTab<T>>,
    selectedKey: T,
    onSelect: (T) -> Unit,
    containerColor: Color,
    dividerColor: Color,
    selectedBg: Color,
    selectedIconColor: Color,
    selectedTextColor: Color,
    unselectedColor: Color
) {
    Surface(
        color = containerColor,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { tab ->
                    val isSelected = tab.key == selectedKey
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) selectedBg else Color.Transparent)
                            .clickable { onSelect(tab.key) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) selectedIconColor else unselectedColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) selectedTextColor else unselectedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
