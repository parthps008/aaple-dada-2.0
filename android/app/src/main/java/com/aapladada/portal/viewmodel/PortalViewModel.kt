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
            "नमस्कार! मी **आपला दादा AI सहाय्यक** आहे.\nमी तुम्हाला पोर्टल कसे वापरायचे, तक्रारीची थेट स्थिती (Firebase मधून), मा. वैभव दादांची विकासकामे, तसेच **भारतीय जनता पार्टी (BJP)** व शासकीय योजनांविषयी अचूक माहिती देऊ शकतो.",
            "Namaste! I am the **Aapla Dada AI Assistant**.\nAsk me how to use the portal, check live grievance status from Firebase, explore Hon. Vaibhav Dada's works, or learn about **BJP** & citizen welfare schemes.",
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
            _chatLoading.value = false
            val replyTime = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
            val replyText = res.getOrElse { err ->
                AppStrings.tr(
                    "सध्या सर्व्हरशी संपर्क साधताना अडचण आली: ${err.localizedMessage ?: "पुन्हा प्रयत्न करा."}",
                    "Could not reach AI service: ${err.localizedMessage ?: "Please try again."}",
                    en
                )
            }
            _chatMessages.value = _chatMessages.value + ChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = replyText,
                timestamp = replyTime
            )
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
