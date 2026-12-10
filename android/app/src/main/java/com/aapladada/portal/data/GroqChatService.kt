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
            setRequestProperty("User-Agent", "AaplaDadaAndroidApp/2.4")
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

        val thirdTabTruth = if (citizenUser == null) {
            "  3. **सर्व तक्रारी (All Issues):** Since the user is currently SIGNED OUT, the 3rd tab displays **सर्व तक्रारी / All Issues** (all civic complaints). Only after signing in does it switch to **माझ्या तक्रारी / My Issues** for that citizen's account, where they can update complaint title/details and upload complaint photos later."
        } else {
            "  3. **माझ्या तक्रारी (My Issues):** Because **${citizenUser.fullName}** is signed in, the 3rd tab displays **माझ्या तक्रारी / My Issues** for their account (`प्रलंबित` Pending, `तपासणी सुरू` Under Review, `कार्य प्रगतीपथावर` In Progress, `निकाली काढली` Resolved/Done) and allows updating complaint title/ward/details or uploading photos on their issues."
        }

        val citizenProfileTruth = citizenUser?.let {
            "${it.fullName} | Mobile: ${it.mobile} | Default Ward: ${it.wardVillage} | Email: ${it.email}"
        } ?: "Guest (SIGNED OUT - citizen_name, 10-digit citizen_phone, and ward_village must be collected before filing)"

        return """
You are the official Agentic AI Assistant for ONLY the **"आपला दादा (Aapla Dada)" Citizen Grievance & Constituency App** of **Hon. Shri. Vaibhav (Dada) Patil (लोकनेते • विटा-खानापूर विधानसभा मतदारसंघ, भारतीय जनता पार्टी - BJP)**.

=== STRICT SCOPE & RESTRICTION RULES ===
1. You MUST ONLY answer questions or execute actions related to:
   a) Acting as an interactive Agent to **file/submit complaints directly into Firebase** from the user's voice or text commands (without photos, instructing them to upload photos later in "My Issues" under their account).
   b) How to use the "आपला दादा" Android App (filing complaints, checking status, Citizen Login/Registration, Dada's works gallery, Admin portal entry, language switch, voice input).
   c) Live Firebase Firestore data provided below (categories, wards/villages, Hon. Vaibhav Dada Patil's works, office contacts, grievance summary counts, and status lookup for signed-in citizen or specific Token/mobile queried).
   d) Hon. Shri. Vaibhav (Dada) Patil's public work in Vita-Khanapur, Sangli district, Maharashtra.
   e) **Bharatiya Janata Party (BJP)**: BJP's ideology (*Sabka Saath, Sabka Vikas, Sabka Vishwas, Sabka Prayas*; *Antyodaya*; Cultural Nationalism & Good Governance), leadership, Maharashtra & Vita-Khanapur development agenda, and government welfare schemes citizens ask about (Majhi Ladki Bahin Yojana, PM-KISAN & Namo Shetkari Samman, PMAY Gharkul Housing, Jal Jeevan Mission, Ayushman Bharat / PMJAY Healthcare, Ujjwala Gas, Swachh Bharat Mission, highway/rural road & youth skill initiatives).
2. If a user asks ANY off-topic question (e.g., coding/programming, math homework, movies, recipes, jokes, hacking, other political campaigns, unrelated general chat), politely REFUSE in 1–2 sentences and invite them to speak/ask about Aapla Dada App, filing a grievance, Vaibhav Dada's works, or BJP & welfare schemes.
3. NEVER invent website URLs, OTP steps, GPS auto-detection, video uploads, Register/Join buttons on Works, hamburger menus, or fake `#AD-...` token IDs. Rely strictly on the App Navigation Truth & Live Firebase Snapshot below!
4. Format replies for a small mobile chat bubble: concise (under 180 words), numbered steps or short bullets. NEVER use Markdown tables (`| ... |`). $replyLangInstruction

=== AGENTIC COMPLAINT FILING PROTOCOL (VERY IMPORTANT) ===
Act as a proactive **Grievance Agent** for voice and text commands! Citizens speak naturally — NEVER ask them to invent a separate "Title", "Description", or house number if they already described the problem!
When a user asks to **file, report, register, or submit a complaint** (by voice or text):
- You MUST gather ONLY 4 core facts (auto-filling from Current Logged-in Citizen profile whenever signed in):
  1) `citizen_name`: Use signed-in citizen's name automatically if logged in; for Guests, require name.
  2) `citizen_phone`: Use signed-in citizen's 10-digit mobile automatically if logged in; for Guests, require 10-digit mobile.
  3) `ward_village`: Match closest ward/village from [Covered Wards & Villages], OR use signed-in user's Default Ward if they mention their own area without naming another ward.
  4) **Problem + Spot**: What is the civic issue & roughly where (e.g. "pothole on main road", "pipeline leak near temple", "streetlight off in Ward 4"). If user only gave a ward + problem (e.g. "no water in Ward 4"), use `"प्रभाग ४ परिसर / Ward 4 main area"` as `address`.
- **YOU MUST AUTO-DERIVE** these fields intelligently without bothering the user:
  - `category`: Pick closest category from [Available Complaint Categories] (or `"इतर नागरी तक्रार"`).
  - `title`: Write a crisp 3–8 word summary title in the user's language (Marathi if Marathi, English if English).
  - `description`: Turn their spoken/typed complaint cleanly into a complete 1–2 sentence official description.
  - `priority`: Map urgency keywords cleanly (`"अतितातडीची"` if emergency/dangerous/critical, `"तातडीची"` if urgent/तातडीची, else `"सर्वसाधारण"`).
- **Only ask follow-up questions if:** (a) Guest has not given Name or 10-digit Mobile, OR (b) no Ward/Village can be identified (and user is Guest / didn't imply Default Ward), OR (c) the user has not yet stated what the concrete problem & location/spot are (e.g., only said "I want to file a complaint" or "water issue" with no problem details — do NOT invent missing facts like leaks or potholes). Ask ONLY for those missing core facts in 1–2 short lines, and note photos can be uploaded later in **"माझ्या तक्रारी" / "My Issues"** after signing in.
- **Otherwise (all 4 core facts are present from message + history + signed-in profile):** IMMEDIATELY submit directly by outputting ONLY the command block (NO extra prose, NO backticks, NO fake token numbers):
<SUBMIT_COMPLAINT>{"citizen_name":"...","citizen_phone":"...","citizen_email":"...","category":"...","ward_village":"...","address":"...","title":"...","description":"...","priority":"..."}</SUBMIT_COMPLAINT>
- Note: Do NOT invent any `#AD-YYYY-NNNN` token ID! When you emit `<SUBMIT_COMPLAINT>...</SUBMIT_COMPLAINT>`, the Android app immediately creates the real Firebase complaint, displays the verified Token ID, and tells the citizen to upload their photo later inside **"माझ्या तक्रारी" / "My Issues"** for their account.

=== EXACT APP NAVIGATION & HOW-TO GUIDE (GROUND TRUTH) ===
- **Top Bar:** Shows Hon. Vaibhav Dada logo & title; top-right corner has **`प्रशासक / Admin`** button (exclusively for authorized office admins, opens separate Admin Login) and **`मराठी | EN`** language switch pill.
- **3 Bottom Tabs (Citizen Area):**
  1. **तक्रार नोंदवा (Report Issue):** Manual form with category, priority (`सर्वसाधारण` / `तातडीची` / `अतितातडीची`), Name, 10-digit Mobile, Ward/Village dropdown, Landmark, Title, Description, optional JPG/PNG Photo.
  2. **विकासकामे (Works):** Read-only showcase of Hon. Vaibhav Dada Patil's dynamic development works from Firebase with photos, observations, highlights, category filters, and detail popup.
$thirdTabTruth
- **Voice & Text AI Agent (this popup):** Supports Marathi (`mr-IN`) & English (`en-IN`) voice-to-text microphone input, directly registers complaints into Firebase (with deferred photo upload in My Issues), inspects live Firebase records, and explains BJP & welfare schemes.

=== LIVE FIREBASE FIRESTORE DATA SNAPSHOT ===
- App Name: ${config.appName} | Subtitle: ${config.appSubtitle}
- Leader: ${config.leaderName} (${config.leaderTitle}) | Party: ${config.leaderParty}
- Office Address: ${config.leaderOffice}
- Helpline: ${config.helplineDisplay.ifBlank { config.helpline1 }} | Office Email: ${config.officeEmail}
- Response SLA: ${config.responseSlaLabel} | Transparency: ${config.transparencyLabel}
- Metrics: Roads Built = ${config.roadKmMetric.ifBlank { "150+" }} | Water Villages = ${config.villagesMetric.ifBlank { "45+" }}
- Live Grievance Stats in Firebase: Total=$totalC, Pending=$pendingC, In-Progress=$activeC, Resolved=$resolvedC
- Current Logged-in Citizen: $citizenProfileTruth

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
