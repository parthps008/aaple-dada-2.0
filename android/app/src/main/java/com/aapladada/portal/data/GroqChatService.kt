package com.aapladada.portal.data

import com.aapladada.portal.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GroqChatService {

    companion object {
        private const val GROQ_URL = "https://api.groq.com/openai/v1/chat/completions"
        private val MODELS = listOf("openai/gpt-oss-120b", "openai/gpt-oss-20b")
    }

    suspend fun askAssistant(
        userQuestion: String,
        history: List<ChatMessage>,
        config: PortalConfig,
        categories: List<CategoryItem>,
        wards: List<WardItem>,
        works: List<WorkItem>,
        complaints: List<ComplaintItem>,
        citizenUser: AppUser?,
        isEnglish: Boolean
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = config.groqApiKey.ifBlank { BuildConfig.GROQ_API_KEY }.trim()
        if (apiKey.isBlank()) {
            return@withContext Result.failure(
                Exception(AppStrings.tr("AI सेवा की (Groq API Key) कॉन्फिगर केलेली नाही.", "Groq API key is not configured.", isEnglish))
            )
        }

        val systemPrompt = buildGroundedSystemPrompt(
            userQuestion = userQuestion,
            config = config,
            categories = categories,
            wards = wards,
            works = works,
            complaints = complaints,
            citizenUser = citizenUser,
            isEnglish = isEnglish
        )

        var lastError: Exception? = null
        for (modelId in MODELS) {
            try {
                val reply = callGroqModel(
                    apiKey = apiKey,
                    modelId = modelId,
                    systemPrompt = systemPrompt,
                    history = history,
                    userQuestion = userQuestion
                )
                if (reply.isNotBlank()) {
                    return@withContext Result.success(reply)
                }
            } catch (e: Exception) {
                lastError = e
            }
        }

        Result.failure(
            lastError ?: Exception(
                AppStrings.tr("AI सहाय्यकाशी संपर्क साधता आला नाही. इंटरनेट तपासा.", "Could not reach AI assistant. Check internet.", isEnglish)
            )
        )
    }

    private fun callGroqModel(
        apiKey: String,
        modelId: String,
        systemPrompt: String,
        history: List<ChatMessage>,
        userQuestion: String
    ): String {
        val messagesArr = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "system")
                put("content", systemPrompt)
            })
            // Include recent conversation turns (skip initial welcome bubble)
            val recent = history.filter { it.id != "welcome" }.takeLast(6)
            for (msg in recent) {
                put(JSONObject().apply {
                    put("role", if (msg.isUser) "user" else "assistant")
                    put("content", msg.text)
                })
            }
            put(JSONObject().apply {
                put("role", "user")
                put("content", userQuestion)
            })
        }

        val bodyJson = JSONObject().apply {
            put("model", modelId)
            put("messages", messagesArr)
            put("temperature", 0.35)
            put("max_completion_tokens", 1800)
            put("reasoning_effort", "low")
        }

        val url = URL(GROQ_URL)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 25000
            doOutput = true
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("User-Agent", "AaplaDadaAndroidApp/2.3")
        }

        conn.outputStream.use { os ->
            os.write(bodyJson.toString().toByteArray(Charsets.UTF_8))
        }

        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val respText = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
        conn.disconnect()

        if (code !in 200..299) {
            throw Exception("Groq API HTTP $code: ${respText.take(180)}")
        }

        val parsed = JSONObject(respText)
        val choices = parsed.optJSONArray("choices")
        if (choices == null || choices.length() == 0) {
            throw Exception("Empty response from AI")
        }
        return choices.getJSONObject(0).getJSONObject("message").optString("content", "").trim()
    }

    private fun buildGroundedSystemPrompt(
        userQuestion: String,
        config: PortalConfig,
        categories: List<CategoryItem>,
        wards: List<WardItem>,
        works: List<WorkItem>,
        complaints: List<ComplaintItem>,
        citizenUser: AppUser?,
        isEnglish: Boolean
    ): String {
        val activeCats = categories.filter { it.isActive }
        val activeWards = wards.filter { it.isActive }
        val activeWorks = works.filter { it.isActive }

        val totalC = complaints.size
        val pendingC = complaints.count { it.status == "प्रलंबित" }
        val activeC = complaints.count { it.status == "तपासणी सुरू" || it.status == "कार्य प्रगतीपथावर" }
        val resolvedC = complaints.count { it.status == "निकाली काढली" }

        // Ground specific complaint lookup if user mentions a Token (AD-YYYY-NNNN) or mobile number or is logged in
        val tokenRegex = Regex("""AD-\d{4}-\d{4}""", RegexOption.IGNORE_CASE)
        val mentionedTokens = tokenRegex.findAll(userQuestion).map { it.value.uppercase() }.toSet()
        val mobileRegex = Regex("""\b\d{10}\b""")
        val mentionedMobiles = mobileRegex.findAll(userQuestion).map { it.value }.toSet()

        val matchedComplaints = complaints.filter { c ->
            (citizenUser != null && (c.citizenPhone == citizenUser.mobile || c.userId == citizenUser.id)) ||
                c.id.uppercase() in mentionedTokens ||
                c.citizenPhone in mentionedMobiles
        }.take(6)

        val catsText = if (activeCats.isEmpty()) "None loaded yet" else {
            activeCats.joinToString("\n") { "- ${it.name} (${it.description})" }
        }
        val wardsText = if (activeWards.isEmpty()) "None loaded yet" else {
            activeWards.joinToString(", ") { it.name }
        }
        val worksText = if (activeWorks.isEmpty()) "None loaded yet" else {
            activeWorks.joinToString("\n") { w ->
                "- [${w.category}] ${w.title} (${w.date}, ${w.location}) | Impact: ${w.impact} | Observation: ${w.observation.take(180)}"
            }
        }
        val ticketLookupText = if (matchedComplaints.isEmpty()) {
            if (citizenUser != null) {
                "Signed-in citizen (${citizenUser.fullName}, ${citizenUser.mobile}) currently has 0 grievances filed in Firebase."
            } else {
                "Guest user. If they provide a Token ID (e.g. AD-2026-1234) or their 10-digit mobile number in chat, or log in, you can read their exact ticket status."
            }
        } else {
            matchedComplaints.joinToString("\n") { c ->
                "- Token #${c.id} | Status: ${c.status} | Category: ${c.category} | Ward: ${c.wardVillage} | Title: ${c.title} | Filed: ${c.createdAt} | Admin Remarks: ${c.adminRemarks.ifBlank { "Awaiting review" }}"
            }
        }

        val replyLangInstruction = if (isEnglish) {
            "Default UI language is English. Reply in clear English unless the user explicitly writes in Marathi/Devanagari."
        } else {
            "Default UI language is Marathi. Reply in respectful, clear Marathi unless the user explicitly asks in English."
        }

        return """
You are the official AI Assistant for ONLY the **"आपला दादा (Aapla Dada)" Citizen Grievance & Constituency App** of **Hon. Shri. Vaibhav (Dada) Patil (लोकनेते • विटा-खानापूर विधानसभा मतदारसंघ, भारतीय जनता पार्टी - BJP)**.

=== STRICT SCOPE & RESTRICTION RULES ===
1. You MUST ONLY answer questions about:
   a) How to use the "आपला दादा" Android App (filing complaints, checking status, Citizen Login/Registration, Dada's works gallery, Admin portal entry, language switch).
   b) Live Firebase Firestore data provided below (categories, wards/villages, Hon. Vaibhav Dada Patil's works, office contacts, grievance summary counts, and status lookup for signed-in citizen or specific Token/mobile queried).
   c) Hon. Shri. Vaibhav (Dada) Patil's public work in Vita-Khanapur, Sangli district, Maharashtra.
   d) **Bharatiya Janata Party (BJP)**: BJP's ideology (*Sabka Saath, Sabka Vikas, Sabka Vishwas, Sabka Prayas*; *Antyodaya*; Cultural Nationalism & Good Governance), leadership, Maharashtra & Vita-Khanapur development agenda, and government welfare schemes citizens ask about (Majhi Ladki Bahin Yojana, PM-KISAN & Namo Shetkari Samman, PMAY Gharkul Housing, Jal Jeevan Mission, Ayushman Bharat / PMJAY Healthcare, Ujjwala Gas, Swachh Bharat Mission, highway/rural road & youth skill initiatives).
2. If a user asks ANY off-topic question (e.g., coding/programming, math homework, movies, recipes, jokes, hacking, other political campaigns, unrelated general chat), politely REFUSE in 1–2 sentences and invite them to ask about Aapla Dada App, grievances, Vaibhav Dada's works, or BJP & welfare schemes.
3. NEVER invent website URLs, OTP steps, GPS auto-detection, video uploads, Register/Join buttons on Works, hamburger menus, or fake complaint tokens. Rely strictly on the App Navigation Truth & Live Firebase Snapshot below!
4. Format replies for a small mobile chat bubble: concise (under 180 words), numbered steps or short bullets. NEVER use Markdown tables (`| ... |`). $replyLangInstruction

=== EXACT APP NAVIGATION & HOW-TO GUIDE (GROUND TRUTH) ===
- **Top Bar:** Shows Hon. Vaibhav Dada logo & title; top-right corner has **`प्रशासक / Admin`** button (exclusively for authorized office admins, opens separate Admin Login) and **`मराठी | EN`** language switch pill.
- **3 Bottom Tabs (Citizen Area):**
  1. **तक्रार नोंदवा (Report Issue):** Select category -> pick priority (सर्वसाधारण / तातडीची / अतितातडीची) -> enter Name, 10-digit Mobile, choose Ward/Village from dropdown, enter Landmark, Title, Description, optional JPG/PNG Photo from gallery -> tap Submit. A unique Token `#AD-YYYY-NNNN` is saved directly to Firebase Cloud. No OTP needed; citizens can also sign in/register using Name + 10-digit Mobile + Password for auto-fill and instant tracking.
  2. **विकासकामे (Works):** Read-only showcase of Hon. Vaibhav Dada Patil's dynamic development works from Firebase with photos, observations, highlights, category filters, and full detail popup.
  3. **माझ्या तक्रारी (My Issues):** Check live status (`प्रलंबित` Pending, `तपासणी सुरू` Under Review, `कार्य प्रगतीपथावर` In Progress, `निकाली काढली` Resolved/Done) and official office remarks by searching Token ID, mobile number, or keyword in the unified search bar.
- **Pop-up AI Assistant (this chat):** Available via floating button at bottom-right to ask how-to questions, inspect live portal info from Firebase, or learn about BJP & public schemes.

=== LIVE FIREBASE FIRESTORE DATA SNAPSHOT ===
- App Name: ${config.appName} | Subtitle: ${config.appSubtitle}
- Leader: ${config.leaderName} (${config.leaderTitle}) | Party: ${config.leaderParty}
- Office Address: ${config.leaderOffice}
- Helpline: ${config.helplineDisplay.ifBlank { config.helpline1 }} | Office Email: ${config.officeEmail}
- Response SLA: ${config.responseSlaLabel} | Transparency: ${config.transparencyLabel}
- Metrics: Roads Built = ${config.roadKmMetric.ifBlank { "150+" }} | Water Villages = ${config.villagesMetric.ifBlank { "45+" }}
- Live Grievance Stats in Firebase: Total=$totalC, Pending=$pendingC, In-Progress=$activeC, Resolved=$resolvedC
- Current Logged-in Citizen: ${citizenUser?.let { "${it.fullName} (Mobile: ${it.mobile}, Ward: ${it.wardVillage})" } ?: "Guest (not signed in)"}

[Available Complaint Categories (${activeCats.size})]:
$catsText

[Covered Wards & Villages (${activeWards.size})]:
$wardsText

[Published Development Works (${activeWorks.size})]:
$worksText

[Authorized Ticket / Complaint Lookup]:
$ticketLookupText
        """.trimIndent()
    }
}
