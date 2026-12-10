package com.aapladada.portal.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aapladada.portal.data.AdminTab
import com.aapladada.portal.data.AdminTaskItem
import com.aapladada.portal.data.AppDestination
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.data.AppUser
import com.aapladada.portal.data.CategoryItem
import com.aapladada.portal.data.ChatMessage
import com.aapladada.portal.data.CitizenTab
import com.aapladada.portal.data.ComplaintItem
import com.aapladada.portal.data.FirebaseRepository
import com.aapladada.portal.data.GroqChatService
import com.aapladada.portal.data.PortalConfig
import com.aapladada.portal.data.RemarkTemplate
import com.aapladada.portal.data.SmtpLogItem
import com.aapladada.portal.data.WardItem
import com.aapladada.portal.data.WorkItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

class PortalViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = FirebaseRepository()
    private val groqChat = GroqChatService()
    private val citizenPrefs = application.getSharedPreferences("aapla_dada_citizen", Context.MODE_PRIVATE)
    private val adminPrefs = application.getSharedPreferences("aapla_dada_admin", Context.MODE_PRIVATE)
    private val metaPrefs = application.getSharedPreferences("aapla_dada_app_meta", Context.MODE_PRIVATE)

    // Bilingual App Language State (false = Marathi default, true = English)
    private val _isEnglish = MutableStateFlow(metaPrefs.getBoolean("app_lang_en", false))
    val isEnglish: StateFlow<Boolean> = _isEnglish.asStateFlow()

    fun toggleLanguage() {
        setLanguage(!_isEnglish.value)
    }

    fun setLanguage(english: Boolean) {
        _isEnglish.value = english
        metaPrefs.edit().putBoolean("app_lang_en", english).apply()
        if (_chatMessages.value.size == 1 && _chatMessages.value.firstOrNull()?.id == "welcome") {
            _chatMessages.value = listOf(buildWelcomeMessage(english))
        }
        _toastMessage.value = if (english) {
            "Language switched to English"
        } else {
            "अ‍ॅप मराठी भाषेत बदलले आहे"
        }
    }

    // Strict Navigation Separation: Citizen Portal vs Admin Login vs Admin Portal
    private val _destination = MutableStateFlow(AppDestination.CITIZEN_PORTAL)
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _citizenTab = MutableStateFlow(CitizenTab.COMPLAINT_FORM)
    val citizenTab: StateFlow<CitizenTab> = _citizenTab.asStateFlow()

    private val _adminTab = MutableStateFlow(AdminTab.DASHBOARD_TASKS)
    val adminTab: StateFlow<AdminTab> = _adminTab.asStateFlow()

    // Separated Session States
    private val _citizenUser = MutableStateFlow(loadUser(citizenPrefs))
    val citizenUser: StateFlow<AppUser?> = _citizenUser.asStateFlow()

    private val _adminUser = MutableStateFlow(loadUser(adminPrefs))
    val adminUser: StateFlow<AppUser?> = _adminUser.asStateFlow()

    // Live Firebase Real-Time Data Streams (Zero Static Data!)
    val portalConfig: StateFlow<PortalConfig> = repo.observePortalConfig()
        .stateIn(viewModelScope, SharingStarted.Eagerly, PortalConfig())

    val categories: StateFlow<List<CategoryItem>> = repo.observeCategories()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val wards: StateFlow<List<WardItem>> = repo.observeWards()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val works: StateFlow<List<WorkItem>> = repo.observeWorks()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val remarkTemplates: StateFlow<List<RemarkTemplate>> = repo.observeRemarkTemplates()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val complaints: StateFlow<List<ComplaintItem>> = repo.observeComplaints()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val adminTasks: StateFlow<List<AdminTaskItem>> = repo.observeAdminTasks()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val smtpLogs: StateFlow<List<SmtpLogItem>> = repo.observeSmtpLogs()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val users: StateFlow<List<AppUser>> = repo.observeUsers()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            users.collect { serverUsers ->
                val cached = _citizenUser.value
                if (cached != null && serverUsers.isNotEmpty()) {
                    val stillExists = serverUsers.any {
                        it.id == cached.id || it.mobile == cached.mobile
                    }
                    if (!stillExists) {
                        _citizenUser.value = null
                        citizenPrefs.edit().clear().apply()
                    }
                }
            }
        }
    }

    // Transient UI states
    private val _highlightedComplaintId = MutableStateFlow("")
    val highlightedComplaintId: StateFlow<String> = _highlightedComplaintId.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Chatbot states
    private val _chatMessages = MutableStateFlow(listOf(buildWelcomeMessage(_isEnglish.value)))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private fun buildWelcomeMessage(en: Boolean): ChatMessage = ChatMessage(
        id = "welcome",
        isUser = false,
        text = AppStrings.tr(
            "नमस्कार! मी **आपला दादा AI एजंट** आहे.\nतुम्ही माईकवर बोलून किंवा टाइप करून **थेट तक्रार नोंदवू शकता**, पोर्टल मार्गदर्शन, तक्रारीची थेट स्थिती, मा. वैभव दादांची विकासकामे व **भाजपा (BJP)** योजनांविषयी माहिती घेऊ शकता.\n*(टीप: एजंटद्वारे नोंदवलेल्या तक्रारीचा फोटो नंतर खात्यातील 'माझ्या तक्रारी' मधून अपलोड करता येतो.)*",
            "Namaste! I am the **Aapla Dada AI Agent**.\nYou can **file a grievance directly by voice or text**, check live status from Firebase, explore Hon. Vaibhav Dada's works, or learn about **BJP** & welfare schemes.\n*(Note: Photos for AI-filed issues can be uploaded later inside 'My Issues' in your account.)*",
            en
        ),
        timestamp = AppStrings.tr("सक्रिय", "Online", en)
    )

    fun resetChat(en: Boolean = _isEnglish.value) {
        _chatMessages.value = listOf(buildWelcomeMessage(en))
    }

    fun sendChatMessage(rawInput: String) {
        val clean = rawInput.trim()
        if (clean.isEmpty() || _chatLoading.value) return
        val en = _isEnglish.value
        val nowTime = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = clean,
            timestamp = nowTime
        )
        val currentHistory = _chatMessages.value
        _chatMessages.value = currentHistory + userMsg
        _chatLoading.value = true

        viewModelScope.launch {
            val res = groqChat.askAssistant(
                userQuestion = clean,
                history = currentHistory,
                config = portalConfig.value,
                categories = categories.value,
                wards = wards.value,
                works = works.value,
                complaints = complaints.value,
                citizenUser = _citizenUser.value,
                isEnglish = en
            )
            val replyTime = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
            val assistantBubble = if (res.isSuccess) {
                processAgentReply(res.getOrThrow(), replyTime, en)
            } else {
                val err = res.exceptionOrNull()
                ChatMessage(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    text = AppStrings.tr(
                        "सध्या सर्व्हरशी संपर्क साधताना अडचण आली: ${err?.localizedMessage ?: "पुन्हा प्रयत्न करा."}",
                        "Could not reach AI service: ${err?.localizedMessage ?: "Please try again."}",
                        en
                    ),
                    timestamp = replyTime
                )
            }
            _chatLoading.value = false
            _chatMessages.value = _chatMessages.value + assistantBubble
        }
    }

    private suspend fun processAgentReply(rawReply: String, timestamp: String, en: Boolean): ChatMessage {
        val tagRegex = Regex("""<SUBMIT_COMPLAINT>\s*([\s\S]*?)\s*</SUBMIT_COMPLAINT>""", RegexOption.IGNORE_CASE)
        val match = tagRegex.find(rawReply)
            ?: return ChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = rawReply,
                timestamp = timestamp
            )

        val visiblePrefix = rawReply.replace(tagRegex, "").trim()
        val rawInner = match.groupValues[1]
            .replace(Regex("""```(?:json)?|```""", RegexOption.IGNORE_CASE), "")
            .trim()
        val jsonStart = rawInner.indexOf('{')
        val jsonEnd = rawInner.lastIndexOf('}')
        if (jsonStart == -1 || jsonEnd <= jsonStart) {
            return ChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = visiblePrefix.ifBlank {
                    AppStrings.tr(
                        "तक्रार नोंदवण्यासाठी कृपया तुमचे पूर्ण नाव, १० अंकी मोबाईल नंबर, प्रभाग/गाव आणि ठिकाण सांगा.",
                        "To submit your grievance, please provide your Full Name, 10-digit Mobile Number, Ward/Village, and Landmark.",
                        en
                    )
                },
                timestamp = timestamp
            )
        }

        val parsed = runCatching { JSONObject(rawInner.substring(jsonStart, jsonEnd + 1)) }.getOrNull()
            ?: return ChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = visiblePrefix.ifBlank {
                    AppStrings.tr("तक्रारीचा तपशील स्पष्टपणे पुन्हा सांगा.", "Please repeat your grievance details clearly.", en)
                },
                timestamp = timestamp
            )

        val signedIn = _citizenUser.value
        val name = parsed.optString("citizen_name", "").trim().ifBlank { signedIn?.fullName.orEmpty() }
        val rawPhone = parsed.optString("citizen_phone", "").trim().ifBlank { signedIn?.mobile.orEmpty() }
        val cleanPhone = AppStrings.toEnglishDigits(rawPhone).filter { it.isDigit() }.let {
            if (it.length > 10) it.takeLast(10) else it
        }
        val email = parsed.optString("citizen_email", "").trim().ifBlank { signedIn?.email.orEmpty() }
        val rawWard = parsed.optString("ward_village", "").trim().ifBlank { signedIn?.wardVillage.orEmpty() }
        val resolvedWard = resolveBestWard(rawWard)
        val resolvedCategory = resolveBestCategory(parsed.optString("category", "").trim())
        val priority = normalizePriority(parsed.optString("priority", "").trim())
        val landmark = parsed.optString("address", "").trim()
            .ifBlank { parsed.optString("landmark", "").trim() }
            .ifBlank { resolvedWard }
        val title = parsed.optString("title", "").trim()
        val desc = parsed.optString("description", "").trim().ifBlank { title }

        val missingFields = mutableListOf<String>()
        if (name.length < 2) missingFields += AppStrings.tr("पूर्ण नाव", "Full Name", en)
        if (cleanPhone.length != 10) missingFields += AppStrings.tr("१० अंकी मोबाईल नंबर", "10-digit Mobile Number", en)
        if (resolvedWard.isBlank()) missingFields += AppStrings.tr("गाव / प्रभाग", "Ward / Village", en)
        if (title.length < 3 || desc.length < 4) missingFields += AppStrings.tr("तक्रारीचा विषय व तपशील", "Issue Title & Description", en)

        if (missingFields.isNotEmpty()) {
            val askMsg = AppStrings.tr(
                "थेट तक्रार नोंदवण्यासाठी कृपया खालील माहिती द्या:\n• ${missingFields.joinToString("\n• ")}\n*(फोटो तुम्ही नंतर 'माझ्या तक्रारी' मधून जोडू शकता.)*",
                "To submit this grievance directly, please share:\n• ${missingFields.joinToString("\n• ")}\n*(You can upload the photo later in 'My Issues'.)*",
                en
            )
            return ChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = if (visiblePrefix.isNotBlank()) "$visiblePrefix\n\n$askMsg" else askMsg,
                timestamp = timestamp
            )
        }

        val submitRes = repo.submitComplaint(
            citizenName = name,
            citizenPhone = cleanPhone,
            citizenEmail = email,
            category = resolvedCategory,
            wardVillage = resolvedWard,
            address = landmark,
            title = title,
            description = desc,
            priority = priority,
            userId = signedIn?.id,
            photoBase64 = "",
            config = portalConfig.value,
            isEnglish = en
        )

        return submitRes.fold(
            onSuccess = { created ->
                _toastMessage.value = AppStrings.tr(
                    "AI एजंटद्वारे तक्रार #${created.id} नोंदवली!",
                    "AI Agent submitted grievance #${created.id}!",
                    en
                )
                val photoHint = if (signedIn != null) {
                    AppStrings.tr(
                        "📸 **फोटो अपलोड सूचना:** ही तक्रार व्हॉइस/AI एजंटद्वारे फोटोशिवाय नोंदवली आहे. या तक्रारीचा **फोटो तुम्ही नंतर 'माझ्या तक्रारी' विभागातून उघडून अपलोड करू शकता.**",
                        "📸 **Upload Photo Later:** Submitted without a photo via AI Agent. You can upload/attach the **photo later under 'My Issues'** in your signed-in account.",
                        en
                    )
                } else {
                    AppStrings.tr(
                        "📸 **फोटो अपलोड सूचना:** ही तक्रार फोटोशिवाय नोंदवली आहे. संबंधित खात्यात ($cleanPhone) लॉगिन केल्यावर **'माझ्या तक्रारी' मधून तुम्ही नंतर फोटो अपलोड करू शकता.**",
                        "📸 **Upload Photo Later:** Submitted without a photo. Sign in with this account ($cleanPhone) to **upload/attach the photo later under 'My Issues'**.",
                        en
                    )
                }
                val confirmText = AppStrings.tr(
                    "✅ **तक्रार यशस्वीरित्या थेट Firebase वर नोंदवली!**\n" +
                        "• **टोकन क्र.:** #${created.id}\n" +
                        "• **प्रवर्ग:** ${created.category}\n" +
                        "• **गाव / प्रभाग:** ${created.wardVillage}\n" +
                        "• **ठिकाण:** ${created.address}\n" +
                        "• **प्राधान्य:** ${created.priority}\n" +
                        "• **स्थिती:** प्रलंबित\n\n$photoHint",
                    "✅ **Grievance Submitted Directly to Firebase!**\n" +
                        "• **Token ID:** #${created.id}\n" +
                        "• **Category:** ${AppStrings.categoryLabel(created.category, true)}\n" +
                        "• **Ward / Village:** ${AppStrings.wardLabel(created.wardVillage, true)}\n" +
                        "• **Location:** ${created.address}\n" +
                        "• **Priority:** ${AppStrings.priorityLabel(created.priority, true)}\n" +
                        "• **Status:** Pending\n\n$photoHint",
                    en
                )
                ChatMessage(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    text = confirmText,
                    timestamp = timestamp,
                    actionComplaintId = created.id
                )
            },
            onFailure = { err ->
                ChatMessage(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    text = AppStrings.tr(
                        "तक्रार सेव्ह करताना त्रुटी आली: ${err.localizedMessage ?: "पुन्हा प्रयत्न करा."}",
                        "Could not submit complaint: ${err.localizedMessage ?: "Please try again."}",
                        en
                    ),
                    timestamp = timestamp
                )
            }
        )
    }

    private fun resolveBestCategory(raw: String): String {
        val active = categories.value.filter { it.isActive }
        if (active.isEmpty()) return raw.ifBlank { "इतर नागरी तक्रार" }
        val q = raw.trim().lowercase()
        if (q.isNotBlank()) {
            active.firstOrNull {
                it.name.lowercase() == q || AppStrings.categoryLabel(it.name, true).lowercase() == q
            }?.let { return it.name }

            active.firstOrNull {
                it.name.lowercase().contains(q) ||
                    q.contains(it.name.lowercase()) ||
                    AppStrings.categoryLabel(it.name, true).lowercase().contains(q) ||
                    q.contains(AppStrings.categoryLabel(it.name, true).lowercase())
            }?.let { return it.name }

            val keywordGroups = listOf(
                listOf("रस्ते", "रस्ता", "खड्डे", "खड्डा", "डांबरी", "road", "pothole", "highway", "street") to listOf("रस्ते", "road"),
                listOf("पाणी", "जल", "गळती", "नळ", "टाकी", "water", "pipeline", "leak", "tap") to listOf("पाणी", "water"),
                listOf("वीज", "पथदिवे", "दिवा", "खांब", "लईट", "लाईट", "ट्रान्सफॉर्मर", "electric", "light", "pole", "power") to listOf("वीज", "electric"),
                listOf("स्वच्छ", "कचरा", "गटार", "सांडपाणी", "नाला", "clean", "drain", "sanit", "garbage", "gutter") to listOf("स्वच्छ", "clean"),
                listOf("आरोग्य", "दवाखाना", "रुग्णालय", "शाळा", "शिक्षण", "health", "hospital", "school", "edu") to listOf("आरोग्य", "health"),
                listOf("योजना", "लाडकी", "किसान", "घरकुल", "अनुदान", "scheme", "yojana", "pension") to listOf("योजना", "scheme")
            )
            for ((triggers, targetHints) in keywordGroups) {
                if (triggers.any { q.contains(it) }) {
                    active.firstOrNull { cat ->
                        val cLow = cat.name.lowercase() + " " + AppStrings.categoryLabel(cat.name, true).lowercase()
                        targetHints.any { cLow.contains(it) }
                    }?.let { return it.name }
                }
            }
        }
        return active.lastOrNull()?.name ?: "इतर नागरी तक्रार"
    }

    private fun resolveBestWard(raw: String): String {
        val active = wards.value.filter { it.isActive }
        if (active.isEmpty()) return raw.trim()
        val q = AppStrings.toEnglishDigits(raw).trim().lowercase()
        if (q.isNotBlank()) {
            active.firstOrNull {
                AppStrings.toEnglishDigits(it.name).lowercase() == q ||
                    AppStrings.wardLabel(it.name, true).lowercase() == q
            }?.let { return it.name }

            // Match explicit ward number e.g. "Ward 4" or "प्रभाग ४"
            val wardNum = Regex("""(?:ward|प्रभाग)[^\d]*(\d+)""").find(q)?.groupValues?.get(1)
            if (!wardNum.isNullOrBlank()) {
                active.firstOrNull { w ->
                    val wEn = AppStrings.toEnglishDigits(w.name).lowercase()
                    Regex("""ward\s*$wardNum\b|क्र\.\s*$wardNum\b""").containsMatchIn(wEn)
                }?.let { return it.name }
            }

            active.firstOrNull { w ->
                val mr = AppStrings.toEnglishDigits(w.name).lowercase()
                val enName = AppStrings.wardLabel(w.name, true).lowercase()
                mr.contains(q) || q.contains(mr) || enName.contains(q) || q.contains(enName)
            }?.let { return it.name }

            val tokens = q.split(Regex("""[\s,\-()]+""")).filter { it.length >= 3 && it !in listOf("vita", "city", "ward", "village", "विटा", "शहर", "गाव", "प्रभाग") }
            if (tokens.isNotEmpty()) {
                active.firstOrNull { w ->
                    val combo = AppStrings.toEnglishDigits(w.name).lowercase() + " " + AppStrings.wardLabel(w.name, true).lowercase()
                    tokens.any { combo.contains(it) }
                }?.let { return it.name }
            }
        }
        return raw.trim()
    }

    private fun normalizePriority(raw: String): String {
        val q = raw.trim().lowercase()
        return when {
            q.contains("अति") || q.contains("critical") || q.contains("emergency") || q.contains("extreme") -> "अतितातडीची"
            q.contains("तातडी") || q.contains("urgent") || q.contains("high") || q.contains("immediate") -> "तातडीची"
            else -> "सर्वसाधारण"
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // ----------------- Navigation Control -----------------

    fun selectCitizenTab(tab: CitizenTab) {
        _citizenTab.value = tab
    }

    fun selectAdminTab(tab: AdminTab) {
        _adminTab.value = tab
    }

    /**
     * Clicking Admin NEVER mixes citizen tabs/forms.
     * Opens either the separated Admin Login or straight into the separated Admin Portal if already authenticated.
     */
    fun openAdminPortalFlow() {
        if (_adminUser.value?.role == "admin") {
            _adminTab.value = AdminTab.DASHBOARD_TASKS
            _destination.value = AppDestination.ADMIN_PORTAL
        } else {
            _destination.value = AppDestination.ADMIN_LOGIN
        }
    }

    fun returnToCitizenPortal() {
        _destination.value = AppDestination.CITIZEN_PORTAL
    }

    fun navigateToTrackComplaint(complaintId: String) {
        _highlightedComplaintId.value = complaintId
        _citizenTab.value = CitizenTab.MY_COMPLAINTS
    }

    fun clearHighlightSearch() {
        _highlightedComplaintId.value = ""
    }

    // ----------------- Auth Actions -----------------

    suspend fun loginCitizen(identifier: String, password: String): Result<AppUser> {
        val en = _isEnglish.value
        val res = repo.loginCitizen(identifier, password, en)
        res.onSuccess { user ->
            _citizenUser.value = user
            saveUser(citizenPrefs, user)
            _toastMessage.value = AppStrings.tr("स्वागत आहे, ${user.fullName}!", "Welcome back, ${user.fullName}!", en)
        }
        return res
    }

    suspend fun registerCitizen(
        fullName: String,
        mobile: String,
        wardVillage: String,
        password: String,
        email: String
    ): Result<AppUser> {
        val en = _isEnglish.value
        val res = repo.registerCitizen(fullName, mobile, wardVillage, password, email, en)
        res.onSuccess { user ->
            _citizenUser.value = user
            saveUser(citizenPrefs, user)
            _toastMessage.value = AppStrings.tr("नोंदणी यशस्वी झाली! आपले स्वागत आहे.", "Registration successful! Welcome.", en)
        }
        return res
    }

    fun logoutCitizen() {
        _citizenUser.value = null
        citizenPrefs.edit().clear().apply()
        _toastMessage.value = AppStrings.tr("आपण नागरिक खात्यातून बाहेर पडला आहात.", "Signed out from citizen account.", _isEnglish.value)
    }

    suspend fun loginAdmin(username: String, password: String): Result<AppUser> {
        val en = _isEnglish.value
        val res = repo.loginAdmin(username, password, en)
        res.onSuccess { admin ->
            _adminUser.value = admin
            saveUser(adminPrefs, admin)
            _adminTab.value = AdminTab.DASHBOARD_TASKS
            _destination.value = AppDestination.ADMIN_PORTAL
            _toastMessage.value = AppStrings.tr("प्रशासकीय नियंत्रण कक्षात स्वागत आहे.", "Welcome to the Admin Control Portal.", en)
        }
        return res
    }

    fun logoutAdmin() {
        _adminUser.value = null
        adminPrefs.edit().clear().apply()
        _destination.value = AppDestination.CITIZEN_PORTAL
        _toastMessage.value = AppStrings.tr("प्रशासकीय कक्षातून सुरक्षित बाहेर पडला आहात.", "Signed out from Admin Control Portal.", _isEnglish.value)
    }

    fun clearLocalAppData(context: Context, onRestart: () -> Unit = {}) {
        _citizenUser.value = null
        _adminUser.value = null
        _highlightedComplaintId.value = ""
        _destination.value = AppDestination.CITIZEN_PORTAL
        _citizenTab.value = CitizenTab.COMPLAINT_FORM
        citizenPrefs.edit().clear().commit()
        adminPrefs.edit().clear().commit()
        runCatching { context.cacheDir.deleteRecursively() }
        com.aapladada.portal.AaplaDadaApplication.markForCacheClear(context)
        _toastMessage.value = AppStrings.tr("अ‍ॅप कॅश आणि लॉगिन सत्रे पूर्णपणे साफ केली आहेत!", "App cache and local sessions cleared!", _isEnglish.value)
        onRestart()
    }

    // ----------------- Complaint & Admin Mutations -----------------

    suspend fun submitComplaint(
        citizenName: String,
        citizenPhone: String,
        citizenEmail: String,
        category: String,
        wardVillage: String,
        address: String,
        title: String,
        description: String,
        priority: String,
        photoBase64: String
    ): Result<ComplaintItem> {
        val en = _isEnglish.value
        val res = repo.submitComplaint(
            citizenName = citizenName,
            citizenPhone = citizenPhone,
            citizenEmail = citizenEmail,
            category = category,
            wardVillage = wardVillage,
            address = address,
            title = title,
            description = description,
            priority = priority,
            userId = _citizenUser.value?.id,
            photoBase64 = photoBase64,
            config = portalConfig.value,
            isEnglish = en
        )
        res.onSuccess {
            _toastMessage.value = AppStrings.tr(
                "तक्रार #${it.id} यशस्वीरित्या Firebase वर नोंदवली!",
                "Grievance #${it.id} submitted to Firebase successfully!",
                en
            )
        }
        return res
    }

    fun uploadComplaintPhoto(
        complaintId: String,
        photoBase64: String,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val en = _isEnglish.value
            val res = repo.updateComplaintPhoto(complaintId, photoBase64, en)
            res.fold(
                onSuccess = {
                    val okMsg = AppStrings.tr(
                        "तक्रार #$complaintId साठी फोटो यशस्वीरित्या अपलोड झाला!",
                        "Photo uploaded for issue #$complaintId!",
                        en
                    )
                    _toastMessage.value = okMsg
                    onComplete(true, okMsg)
                },
                onFailure = { err ->
                    val errMsg = err.localizedMessage ?: AppStrings.tr("फोटो अपलोड अयशस्वी.", "Photo upload failed.", en)
                    _toastMessage.value = errMsg
                    onComplete(false, errMsg)
                }
            )
        }
    }

    fun updateCitizenComplaint(
        complaintId: String,
        currentStatus: String,
        title: String,
        category: String,
        priority: String,
        wardVillage: String,
        address: String,
        description: String,
        photoBase64: String? = null,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val en = _isEnglish.value
            val res = repo.updateCitizenComplaint(
                complaintId = complaintId,
                currentStatus = currentStatus,
                title = title,
                category = category,
                priority = priority,
                wardVillage = wardVillage,
                address = address,
                description = description,
                photoBase64 = photoBase64,
                isEnglish = en
            )
            res.fold(
                onSuccess = {
                    val okMsg = AppStrings.tr(
                        "तक्रार #$complaintId यशस्वीरित्या अद्ययावत केली!",
                        "Complaint #$complaintId updated successfully!",
                        en
                    )
                    _toastMessage.value = okMsg
                    onComplete(true, okMsg)
                },
                onFailure = { err ->
                    val errMsg = err.localizedMessage ?: AppStrings.tr("तक्रार अद्ययावत अयशस्वी.", "Update failed.", en)
                    _toastMessage.value = errMsg
                    onComplete(false, errMsg)
                }
            )
        }
    }

    fun deleteComplaint(
        complaintId: String,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val en = _isEnglish.value
            val res = repo.deleteComplaint(complaintId, en)
            res.fold(
                onSuccess = {
                    val okMsg = AppStrings.tr(
                        "तक्रार #$complaintId Firebase मधून कायमची हटवली!",
                        "Complaint #$complaintId permanently deleted!",
                        en
                    )
                    _toastMessage.value = okMsg
                    onComplete(true, okMsg)
                },
                onFailure = { err ->
                    val errMsg = err.localizedMessage ?: AppStrings.tr("तक्रार हटवण्यात त्रुटी.", "Delete failed.", en)
                    _toastMessage.value = errMsg
                    onComplete(false, errMsg)
                }
            )
        }
    }

    fun updateComplaintStatus(
        complaintId: String,
        status: String,
        adminRemarks: String,
        assignedTo: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val en = _isEnglish.value
            val res = repo.updateComplaintStatus(complaintId, status, adminRemarks, assignedTo, en)
            res.onSuccess {
                _toastMessage.value = AppStrings.tr(
                    "तक्रार #$complaintId '$status' अशी अद्ययावत झाली!",
                    "Grievance #$complaintId updated to '${AppStrings.statusLabel(status, true)}'!",
                    en
                )
                onComplete(true, AppStrings.tr("यशस्वी", "Success", en))
            }.onFailure { err ->
                onComplete(false, err.localizedMessage ?: AppStrings.tr("त्रुटी आली", "Error occurred", en))
            }
        }
    }

    fun saveAdminTask(task: AdminTaskItem, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val en = _isEnglish.value
            val res = repo.saveAdminTask(task)
            res.onSuccess {
                _toastMessage.value = AppStrings.tr("प्रशासकीय कार्य जतन केले गेले!", "Admin task saved!", en)
                onDone(true)
            }.onFailure {
                _toastMessage.value = AppStrings.tr("कार्य जतन करताना त्रुटी आली.", "Failed to save admin task.", en)
                onDone(false)
            }
        }
    }

    fun updateTaskStatus(taskId: String, status: String) {
        viewModelScope.launch {
            val en = _isEnglish.value
            repo.updateTaskStatus(taskId, status).onSuccess {
                _toastMessage.value = AppStrings.tr(
                    "कार्याची स्थिती '$status' केली.",
                    "Task status changed to '${AppStrings.statusLabel(status, true)}'.",
                    en
                )
            }
        }
    }

    fun deleteAdminTask(taskId: String) {
        viewModelScope.launch {
            repo.deleteAdminTask(taskId).onSuccess {
                _toastMessage.value = AppStrings.tr("कार्य काढून टाकले.", "Task deleted.", _isEnglish.value)
            }
        }
    }

    fun saveWork(work: WorkItem, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val en = _isEnglish.value
            repo.saveWork(work).onSuccess {
                _toastMessage.value = AppStrings.tr("विकासकाम अद्ययावत केले!", "Development work saved!", en)
                onDone(true)
            }.onFailure {
                _toastMessage.value = AppStrings.tr("विकासकाम जतन करताना त्रुटी.", "Error saving work.", en)
                onDone(false)
            }
        }
    }

    fun deleteWork(workId: String) {
        viewModelScope.launch {
            repo.deleteWork(workId).onSuccess {
                _toastMessage.value = AppStrings.tr("विकासकाम काढून टाकले.", "Development work deleted.", _isEnglish.value)
            }
        }
    }

    fun saveCategory(cat: CategoryItem, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            repo.saveCategory(cat).onSuccess {
                _toastMessage.value = AppStrings.tr("प्रवर्ग जतन केला.", "Category saved.", _isEnglish.value)
                onDone(true)
            }.onFailure { onDone(false) }
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            repo.deleteCategory(id).onSuccess {
                _toastMessage.value = AppStrings.tr("प्रवर्ग काढला.", "Category deleted.", _isEnglish.value)
            }
        }
    }

    fun saveWard(ward: WardItem, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            repo.saveWard(ward).onSuccess {
                _toastMessage.value = AppStrings.tr("प्रभाग/गाव जतन केले.", "Ward / Village saved.", _isEnglish.value)
                onDone(true)
            }.onFailure { onDone(false) }
        }
    }

    fun deleteWard(id: String) {
        viewModelScope.launch {
            repo.deleteWard(id).onSuccess {
                _toastMessage.value = AppStrings.tr("प्रभाग काढला.", "Ward removed.", _isEnglish.value)
            }
        }
    }

    fun saveRemarkTemplate(tpl: RemarkTemplate, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            repo.saveRemarkTemplate(tpl).onSuccess {
                _toastMessage.value = AppStrings.tr("तयार शेरा जतन केला.", "Remark template saved.", _isEnglish.value)
                onDone(true)
            }.onFailure { onDone(false) }
        }
    }

    fun deleteRemarkTemplate(id: String) {
        viewModelScope.launch {
            repo.deleteRemarkTemplate(id).onSuccess {
                _toastMessage.value = AppStrings.tr("तयार शेरा काढला.", "Remark template deleted.", _isEnglish.value)
            }
        }
    }

    fun savePortalConfig(cfg: PortalConfig, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val en = _isEnglish.value
            repo.savePortalConfig(cfg).onSuccess {
                _toastMessage.value = AppStrings.tr("पोर्टल सेटिंग्ज जतन केल्या!", "Portal settings saved!", en)
                onDone(true)
            }.onFailure {
                _toastMessage.value = AppStrings.tr("सेटिंग्ज जतन करताना त्रुटी.", "Failed to save settings.", en)
                onDone(false)
            }
        }
    }

    fun resendEmail(complaintId: String) {
        viewModelScope.launch {
            val en = _isEnglish.value
            val res = repo.resendEmailViaBackend(portalConfig.value.backendApiUrl, complaintId, en)
            res.onSuccess { msg -> _toastMessage.value = msg }
                .onFailure { err -> _toastMessage.value = err.localizedMessage ?: AppStrings.tr("ईमेल पाठवण्यात अडचण", "Failed to send email", en) }
        }
    }

    // ----------------- Local Session Helpers -----------------

    private fun saveUser(prefs: android.content.SharedPreferences, user: AppUser) {
        val json = JSONObject().apply {
            put("id", user.id)
            put("username", user.username)
            put("full_name", user.fullName)
            put("mobile", user.mobile)
            put("email", user.email)
            put("ward_village", user.wardVillage)
            put("role", user.role)
            put("created_at", user.createdAt)
        }.toString()
        prefs.edit().putString("session_user", json).apply()
    }

    private fun loadUser(prefs: android.content.SharedPreferences): AppUser? {
        val raw = prefs.getString("session_user", null) ?: return null
        return try {
            val j = JSONObject(raw)
            AppUser(
                id = j.optString("id"),
                username = j.optString("username"),
                fullName = j.optString("full_name"),
                mobile = j.optString("mobile"),
                email = j.optString("email"),
                wardVillage = j.optString("ward_village"),
                role = j.optString("role", "client"),
                createdAt = j.optString("created_at")
            )
        } catch (_: Exception) {
            null
        }
    }
}
