package com.aapladada.portal.data

enum class AppDestination {
    CITIZEN_PORTAL,
    ADMIN_LOGIN,
    ADMIN_PORTAL
}

enum class CitizenTab {
    COMPLAINT_FORM,
    DADA_WORKS,
    MY_COMPLAINTS
}

enum class AdminTab {
    DASHBOARD_TASKS,
    COMPLAINTS,
    WORKS_CMS,
    MASTER_SETTINGS
}

data class PortalConfig(
    val appName: String = "आपला दादा",
    val appSubtitle: String = "नागरी तक्रार निवारण कक्ष • विटा-खानापूर",
    val leaderName: String = "मा. श्री. वैभव (दादा) पाटील",
    val leaderTitle: String = "लोकनेते • विटा-खानापूर विधानसभा मतदारसंघ",
    val leaderParty: String = "भारतीय जनता पार्टी (BJP)",
    val leaderOffice: String = "जनसंपर्क कार्यालय, शिवाजी चौक, विटा - ४१५३११",
    val leaderQuote: String = "",
    val leaderLogoBase64: String = "",
    val helpline1: String = "",
    val helpline2: String = "",
    val helplineDisplay: String = "",
    val officeEmail: String = "",
    val backendApiUrl: String = "",
    val groqApiKey: String = "",
    val responseSlaLabel: String = "२४ तास",
    val transparencyLabel: String = "१००%",
    val roadKmMetric: String = "",
    val villagesMetric: String = "",
    val commitmentMetric: String = "",
    val updatedAt: String = ""
)

data class CategoryItem(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconKey: String = "other",
    val colorHex: String = "#EA580C",
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)

data class WardItem(
    val id: String = "",
    val name: String = "",
    val zone: String = "",
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)

data class WorkItem(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val filterTag: String = "",
    val image: String = "",
    val imageBase64: String = "",
    val date: String = "",
    val location: String = "",
    val observation: String = "",
    val impact: String = "",
    val highlights: List<String> = emptyList(),
    val sortOrder: Int = 0,
    val isActive: Boolean = true,
    val createdAt: String = ""
)

data class RemarkTemplate(
    val id: String = "",
    val text: String = "",
    val sortOrder: Int = 0
)

data class AppUser(
    val id: String = "",
    val username: String = "",
    val fullName: String = "",
    val mobile: String = "",
    val email: String = "",
    val wardVillage: String = "",
    val role: String = "client",
    val passwordHash: String = "",
    val createdAt: String = ""
)

data class ComplaintItem(
    val id: String = "",
    val userId: String = "",
    val citizenName: String = "",
    val citizenPhone: String = "",
    val citizenEmail: String = "",
    val category: String = "",
    val subCategory: String = "",
    val wardVillage: String = "",
    val address: String = "",
    val title: String = "",
    val description: String = "",
    val priority: String = "सर्वसाधारण",
    val photoUrl: String = "",
    val photoBase64: String = "",
    val status: String = "प्रलंबित",
    val adminRemarks: String = "",
    val assignedTo: String = "",
    val emailStatus: String = "pending",
    val createdAt: String = "",
    val updatedAt: String = "",
    val resolvedAt: String? = null,
    val sourcePlatform: String = "android"
)

data class AdminTaskItem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val linkedComplaintId: String = "",
    val wardVillage: String = "",
    val assignedWorker: String = "",
    val dueDate: String = "",
    val priority: String = "सर्वसाधारण",
    val status: String = "प्रलंबित",
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class SmtpLogItem(
    val id: String = "",
    val complaintId: String = "",
    val recipient: String = "",
    val subject: String = "",
    val bodyHtml: String = "",
    val status: String = "",
    val createdAt: String = ""
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: String = "",
    val actionComplaintId: String = ""
)
