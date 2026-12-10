package com.aapladada.portal.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class FirebaseRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private const val PASSWORD_SALT = "aapla_dada_secure_salt_2026"

        fun hashPassword(password: String): String {
            val bytes = (password + PASSWORD_SALT).toByteArray(Charsets.UTF_8)
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            return digest.joinToString("") { "%02x".format(it) }
        }

        fun nowFormatted(): String =
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        fun todayFormatted(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // ----------------- Real-Time Snapshot Flows -----------------

    fun observePortalConfig(): Flow<PortalConfig> = callbackFlow {
        val listener = db.collection("portal_config").document("main")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                if (snap != null && snap.exists()) {
                    trySend(snap.toPortalConfig())
                }
            }
        awaitClose { listener.remove() }
    }

    fun observeCategories(): Flow<List<CategoryItem>> = callbackFlow {
        val listener = db.collection("categories")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents
                    ?.mapNotNull { it.toCategoryItem() }
                    ?.sortedBy { it.sortOrder }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun observeWards(): Flow<List<WardItem>> = callbackFlow {
        val listener = db.collection("wards")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents
                    ?.mapNotNull { it.toWardItem() }
                    ?.sortedBy { it.sortOrder }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun observeWorks(): Flow<List<WorkItem>> = callbackFlow {
        val listener = db.collection("works")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents
                    ?.mapNotNull { it.toWorkItem() }
                    ?.sortedBy { it.sortOrder }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun observeRemarkTemplates(): Flow<List<RemarkTemplate>> = callbackFlow {
        val listener = db.collection("remark_templates")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents
                    ?.mapNotNull { it.toRemarkTemplate() }
                    ?.sortedBy { it.sortOrder }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun observeComplaints(): Flow<List<ComplaintItem>> = callbackFlow {
        val listener = db.collection("complaints")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents
                    ?.mapNotNull { it.toComplaintItem() }
                    ?.sortedByDescending { it.createdAt }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun observeAdminTasks(): Flow<List<AdminTaskItem>> = callbackFlow {
        val listener = db.collection("admin_tasks")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents
                    ?.mapNotNull { it.toAdminTaskItem() }
                    ?.sortedByDescending { it.createdAt }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun observeSmtpLogs(): Flow<List<SmtpLogItem>> = callbackFlow {
        val listener = db.collection("smtp_logs")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents
                    ?.mapNotNull { it.toSmtpLogItem() }
                    ?.sortedByDescending { it.createdAt }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun observeUsers(): Flow<List<AppUser>> = callbackFlow {
        val listener = db.collection("users")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents
                    ?.mapNotNull { it.toAppUser() }
                    ?.sortedByDescending { it.createdAt }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    // ----------------- Authentication (Separated Citizen vs Admin) -----------------

    suspend fun loginCitizen(identifier: String, password: String, isEnglish: Boolean = false): Result<AppUser> {
        val cleanId = identifier.trim()
        val cleanPwd = password.trim()
        if (cleanId.isEmpty() || cleanPwd.isEmpty()) {
            return Result.failure(Exception(AppStrings.tr("कृपया मोबाईल नंबर/नाव आणि पासवर्ड प्रविष्ट करा.", "Please enter mobile number/name and password.", isEnglish)))
        }
        return try {
            val allDocs = db.collection("users").get().await()
            val users = allDocs.documents.mapNotNull { it.toAppUser() }
            val matched = users.firstOrNull { u ->
                u.role != "admin" && (
                    u.username.equals(cleanId, ignoreCase = true) ||
                        u.mobile == cleanId ||
                        u.fullName.trim().equals(cleanId, ignoreCase = true) ||
                        (u.email.isNotEmpty() && u.email.equals(cleanId, ignoreCase = true))
                    )
            } ?: return Result.failure(Exception(AppStrings.tr("हा मोबाईल नंबर किंवा नाव नागरिक खात्यात नोंदणीकृत नाही.", "This mobile number or name is not registered.", isEnglish)))

            if (matched.passwordHash != hashPassword(cleanPwd)) {
                return Result.failure(Exception(AppStrings.tr("पासवर्ड चुकीचा आहे. कृपया पुन्हा तपासा.", "Incorrect password. Please try again.", isEnglish)))
            }
            Result.success(matched)
        } catch (e: Exception) {
            Result.failure(Exception(AppStrings.tr("नेटवर्क त्रुटी: ${e.localizedMessage ?: "लॉगिन होऊ शकले नाही"}", "Network error: ${e.localizedMessage ?: "Login failed"}", isEnglish)))
        }
    }

    suspend fun registerCitizen(
        fullName: String,
        mobile: String,
        wardVillage: String,
        password: String,
        email: String,
        isEnglish: Boolean = false
    ): Result<AppUser> {
        val cleanName = fullName.trim()
        val cleanMobile = mobile.trim()
        val cleanPwd = password.trim()
        val cleanEmail = email.trim()
        val cleanWard = wardVillage.trim()

        if (cleanName.isEmpty()) return Result.failure(Exception(AppStrings.tr("कृपया पूर्ण नाव प्रविष्ट करा.", "Please enter your full name.", isEnglish)))
        if (cleanMobile.length < 10) return Result.failure(Exception(AppStrings.tr("कृपया वैध १० अंकी मोबाईल क्रमांक प्रविष्ट करा.", "Please enter a valid 10-digit mobile number.", isEnglish)))
        if (cleanPwd.length < 6) return Result.failure(Exception(AppStrings.tr("पासवर्ड किमान ६ अक्षरांचा असणे आवश्यक आहे.", "Password must be at least 6 characters long.", isEnglish)))

        return try {
            val existing = db.collection("users").document(cleanMobile).get().await()
            if (existing.exists()) {
                return Result.failure(Exception(AppStrings.tr("हा मोबाईल क्रमांक आधीच नोंदणीकृत आहे. कृपया थेट लॉगिन करा.", "This mobile number is already registered. Please log in.", isEnglish)))
            }
            val now = nowFormatted()
            val pwdHash = hashPassword(cleanPwd)
            val payload = hashMapOf(
                "id" to cleanMobile,
                "username" to cleanMobile,
                "full_name" to cleanName,
                "mobile" to cleanMobile,
                "email" to cleanEmail,
                "ward_village" to cleanWard,
                "role" to "client",
                "password_hash" to pwdHash,
                "created_at" to now
            )
            db.collection("users").document(cleanMobile).set(payload).await()
            Result.success(
                AppUser(
                    id = cleanMobile,
                    username = cleanMobile,
                    fullName = cleanName,
                    mobile = cleanMobile,
                    email = cleanEmail,
                    wardVillage = cleanWard,
                    role = "client",
                    passwordHash = pwdHash,
                    createdAt = now
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception(AppStrings.tr("नोंदणी करताना अडचण: ${e.localizedMessage ?: "पुन्हा प्रयत्न करा"}", "Registration failed: ${e.localizedMessage ?: "Please try again"}", isEnglish)))
        }
    }

    suspend fun loginAdmin(username: String, password: String, isEnglish: Boolean = false): Result<AppUser> {
        val cleanUser = username.trim()
        val cleanPwd = password.trim()
        if (cleanUser.isEmpty() || cleanPwd.isEmpty()) {
            return Result.failure(Exception(AppStrings.tr("कृपया प्रशासक युझरनेम आणि पासवर्ड प्रविष्ट करा.", "Please enter Admin username and password.", isEnglish)))
        }
        return try {
            val docs = db.collection("users").whereEqualTo("role", "admin").get().await()
            val admins = docs.documents.mapNotNull { it.toAppUser() }
            val matched = admins.firstOrNull { a ->
                a.username.equals(cleanUser, ignoreCase = true) ||
                    a.mobile == cleanUser ||
                    (a.email.isNotEmpty() && a.email.equals(cleanUser, ignoreCase = true))
            } ?: return Result.failure(Exception(AppStrings.tr("अवैध प्रशासक युझरनेम किंवा अधिकार नाहीत.", "Invalid Admin username or insufficient permissions.", isEnglish)))

            if (matched.passwordHash != hashPassword(cleanPwd)) {
                return Result.failure(Exception(AppStrings.tr("अवैध प्रशासक पासवर्ड.", "Invalid Admin password.", isEnglish)))
            }
            Result.success(matched)
        } catch (e: Exception) {
            Result.failure(Exception(AppStrings.tr("प्रशासक लॉगिन त्रुटी: ${e.localizedMessage ?: "नेटवर्क तपासा"}", "Admin login error: ${e.localizedMessage ?: "Check network"}", isEnglish)))
        }
    }

    // ----------------- Complaints Lifecycle -----------------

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
        userId: String?,
        photoBase64: String,
        config: PortalConfig,
        isEnglish: Boolean = false
    ): Result<ComplaintItem> {
        return try {
            val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
            val randomDigits = Random.nextInt(1000, 9999)
            val complaintId = "AD-$year-$randomDigits"
            val now = nowFormatted()
            val cleanWard = wardVillage.trim()
            val cleanAddress = address.trim().ifEmpty { cleanWard }

            val payload = hashMapOf<String, Any?>(
                "id" to complaintId,
                "user_id" to (userId?.ifEmpty { citizenPhone.trim() } ?: citizenPhone.trim()),
                "citizen_name" to citizenName.trim(),
                "citizen_phone" to citizenPhone.trim(),
                "citizen_email" to citizenEmail.trim(),
                "category" to category.trim(),
                "sub_category" to "",
                "ward_village" to cleanWard,
                "address" to cleanAddress,
                "title" to title.trim(),
                "description" to description.trim(),
                "priority" to priority,
                "photo_url" to "",
                "photo_base64" to photoBase64,
                "status" to "प्रलंबित",
                "admin_remarks" to "",
                "assigned_to" to "जनसंपर्क कार्यालय टीम (विटा)",
                "email_status" to "synced_firebase",
                "created_at" to now,
                "updated_at" to now,
                "resolved_at" to null,
                "source_platform" to "android"
            )

            db.collection("complaints").document(complaintId).set(payload).await()

            // Auto-create linked Admin Task so Admin Tasks view immediately reflects new work
            val taskId = "TASK-$complaintId"
            val taskPayload = hashMapOf(
                "id" to taskId,
                "title" to "तक्रार निवारण: ${title.trim()}",
                "description" to "$cleanWard ($cleanAddress) — ${description.trim()}",
                "linked_complaint_id" to complaintId,
                "ward_village" to cleanWard,
                "assigned_worker" to "प्रभाग प्रमुख (विटा कार्यालय टीम)",
                "due_date" to todayFormatted(),
                "priority" to priority,
                "status" to "प्रलंबित",
                "created_at" to now,
                "updated_at" to now
            )
            db.collection("admin_tasks").document(taskId).set(taskPayload).await()

            // Create email log & notify backend if configured dynamically in Firestore portal_config
            val recipient = config.officeEmail.ifEmpty { "sagareparth@gmail.com" }
            val subject = "[आपला दादा अ‍ॅप] नवीन तक्रार #$complaintId - $category ($cleanWard)"
            val bodyHtml = buildComplaintHtml(
                id = complaintId,
                citizenName = citizenName.trim(),
                citizenPhone = citizenPhone.trim(),
                category = category.trim(),
                ward = cleanWard,
                address = cleanAddress,
                title = title.trim(),
                description = description.trim(),
                priority = priority,
                config = config
            )

            var deliveryStatus = "SAVED_FIRESTORE_OUTBOX"
            if (config.backendApiUrl.isNotBlank()) {
                val triggered = triggerBackendResend(config.backendApiUrl, complaintId)
                if (triggered) {
                    deliveryStatus = "DELIVERED_BACKEND_API"
                }
            }

            if (deliveryStatus != "DELIVERED_BACKEND_API") {
                db.collection("smtp_logs").add(
                    hashMapOf(
                        "complaint_id" to complaintId,
                        "recipient" to recipient,
                        "subject" to subject,
                        "body_html" to bodyHtml,
                        "status" to deliveryStatus,
                        "created_at" to now
                    )
                ).await()
            }

            val created = ComplaintItem(
                id = complaintId,
                userId = userId ?: citizenPhone.trim(),
                citizenName = citizenName.trim(),
                citizenPhone = citizenPhone.trim(),
                citizenEmail = citizenEmail.trim(),
                category = category.trim(),
                wardVillage = cleanWard,
                address = cleanAddress,
                title = title.trim(),
                description = description.trim(),
                priority = priority,
                photoBase64 = photoBase64,
                status = "प्रलंबित",
                assignedTo = "जनसंपर्क कार्यालय टीम (विटा)",
                emailStatus = deliveryStatus,
                createdAt = now,
                updatedAt = now,
                sourcePlatform = "android"
            )
            Result.success(created)
        } catch (e: Exception) {
            Result.failure(Exception(AppStrings.tr("तक्रार जतन करताना त्रुटी: ${e.localizedMessage ?: "नेटवर्क तपासा"}", "Error saving grievance: ${e.localizedMessage ?: "Check network"}", isEnglish)))
        }
    }

    suspend fun updateComplaintStatus(
        complaintId: String,
        status: String,
        adminRemarks: String,
        assignedTo: String,
        isEnglish: Boolean = false
    ): Result<Unit> {
        return try {
            val now = nowFormatted()
            val updates = hashMapOf<String, Any>(
                "status" to status,
                "admin_remarks" to adminRemarks.trim(),
                "assigned_to" to assignedTo.trim(),
                "updated_at" to now
            )
            if (status == "निकाली काढली") {
                updates["resolved_at"] = now
            }
            db.collection("complaints").document(complaintId).update(updates).await()

            // Keep linked Admin Task synchronized automatically
            val linkedTaskRef = db.collection("admin_tasks").document("TASK-$complaintId")
            val taskSnap = linkedTaskRef.get().await()
            if (taskSnap.exists()) {
                val mappedTaskStatus = when (status) {
                    "निकाली काढली" -> "पूर्ण"
                    "कार्य प्रगतीपथावर", "तपासणी सुरू" -> "सुरू आहे"
                    else -> "प्रलंबित"
                }
                linkedTaskRef.update(
                    mapOf(
                        "status" to mappedTaskStatus,
                        "assigned_worker" to assignedTo.trim(),
                        "updated_at" to now
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(AppStrings.tr("अपडेट करताना त्रुटी: ${e.localizedMessage}", "Update failed: ${e.localizedMessage}", isEnglish)))
        }
    }

    suspend fun updateComplaintPhoto(
        complaintId: String,
        photoBase64: String,
        isEnglish: Boolean = false
    ): Result<Unit> {
        return try {
            val now = nowFormatted()
            db.collection("complaints").document(complaintId).update(
                mapOf(
                    "photo_base64" to photoBase64,
                    "updated_at" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    AppStrings.tr(
                        "फोटो अपलोड करताना त्रुटी: ${e.localizedMessage}",
                        "Photo upload failed: ${e.localizedMessage}",
                        isEnglish
                    )
                )
            )
        }
    }

    suspend fun updateCitizenComplaint(
        complaintId: String,
        currentStatus: String,
        title: String,
        category: String,
        priority: String,
        wardVillage: String,
        address: String,
        description: String,
        photoBase64: String? = null,
        isEnglish: Boolean = false
    ): Result<Unit> {
        return try {
            val now = nowFormatted()
            val cleanTitle = title.trim()
            val cleanWard = wardVillage.trim()
            val cleanAddress = address.trim().ifEmpty { cleanWard }
            val cleanDesc = description.trim()
            val safeStatus = currentStatus.ifBlank { "प्रलंबित" }

            val updates = hashMapOf<String, Any?>(
                "title" to cleanTitle,
                "category" to category.trim(),
                "priority" to priority,
                "ward_village" to cleanWard,
                "address" to cleanAddress,
                "description" to cleanDesc,
                "status" to safeStatus,
                "updated_at" to now
            )
            if (photoBase64 != null) {
                updates["photo_base64"] = photoBase64
            }
            db.collection("complaints").document(complaintId).update(updates).await()

            // Keep linked admin task synchronized if one exists
            val linkedTaskRef = db.collection("admin_tasks").document("TASK-$complaintId")
            val linkedSnap = runCatching { linkedTaskRef.get().await() }.getOrNull()
            if (linkedSnap != null && linkedSnap.exists()) {
                runCatching {
                    linkedTaskRef.update(
                        mapOf(
                            "title" to "तक्रार निवारण: $cleanTitle",
                            "description" to "$cleanWard ($cleanAddress) — $cleanDesc",
                            "ward_village" to cleanWard,
                            "priority" to priority,
                            "updated_at" to now
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    AppStrings.tr(
                        "तक्रार अद्ययावत करताना त्रुटी: ${e.localizedMessage}",
                        "Failed to update complaint: ${e.localizedMessage}",
                        isEnglish
                    )
                )
            )
        }
    }

    suspend fun deleteComplaint(
        complaintId: String,
        isEnglish: Boolean = false
    ): Result<Unit> {
        return try {
            db.collection("complaints").document(complaintId).delete().await()

            // Clean up linked admin task(s) & smtp logs for this complaint safely
            runCatching { db.collection("admin_tasks").document("TASK-$complaintId").delete().await() }
            runCatching {
                val linkedTasks = db.collection("admin_tasks")
                    .whereEqualTo("linked_complaint_id", complaintId)
                    .get().await()
                for (doc in linkedTasks.documents) {
                    doc.reference.delete().await()
                }
            }
            runCatching {
                val linkedLogs = db.collection("smtp_logs")
                    .whereEqualTo("complaint_id", complaintId)
                    .get().await()
                for (doc in linkedLogs.documents) {
                    doc.reference.delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    AppStrings.tr(
                        "तक्रार हटवताना त्रुटी: ${e.localizedMessage}",
                        "Delete failed: ${e.localizedMessage}",
                        isEnglish
                    )
                )
            )
        }
    }

    // ----------------- Admin Tasks CRUD -----------------

    suspend fun saveAdminTask(task: AdminTaskItem): Result<Unit> {
        return try {
            val now = nowFormatted()
            val taskId = task.id.ifBlank { "TASK-${System.currentTimeMillis() % 100000}" }
            val created = task.createdAt.ifBlank { now }
            val payload = hashMapOf(
                "id" to taskId,
                "title" to task.title.trim(),
                "description" to task.description.trim(),
                "linked_complaint_id" to task.linkedComplaintId.trim(),
                "ward_village" to task.wardVillage.trim(),
                "assigned_worker" to task.assignedWorker.trim(),
                "due_date" to task.dueDate.ifBlank { todayFormatted() },
                "priority" to task.priority,
                "status" to task.status,
                "created_at" to created,
                "updated_at" to now
            )
            db.collection("admin_tasks").document(taskId).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatus(taskId: String, newStatus: String): Result<Unit> {
        return try {
            db.collection("admin_tasks").document(taskId).update(
                mapOf("status" to newStatus, "updated_at" to nowFormatted())
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAdminTask(taskId: String): Result<Unit> {
        return try {
            db.collection("admin_tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ----------------- Dynamic Master Data CRUD (Admin) -----------------

    suspend fun saveWork(work: WorkItem): Result<Unit> {
        return try {
            val now = nowFormatted()
            val id = work.id.ifBlank { "work_${System.currentTimeMillis()}" }
            val payload = hashMapOf(
                "id" to id,
                "title" to work.title.trim(),
                "category" to work.category.trim(),
                "filter_tag" to work.filterTag.trim(),
                "image" to work.image,
                "image_base64" to work.imageBase64,
                "date" to work.date.trim(),
                "location" to work.location.trim(),
                "observation" to work.observation.trim(),
                "impact" to work.impact.trim(),
                "highlights" to work.highlights.filter { it.isNotBlank() },
                "sort_order" to work.sortOrder,
                "is_active" to work.isActive,
                "created_at" to work.createdAt.ifBlank { now }
            )
            db.collection("works").document(id).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteWork(workId: String): Result<Unit> {
        return try {
            db.collection("works").document(workId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveCategory(cat: CategoryItem): Result<Unit> {
        return try {
            val id = cat.id.ifBlank { "cat_${System.currentTimeMillis()}" }
            val payload = hashMapOf(
                "id" to id,
                "name" to cat.name.trim(),
                "description" to cat.description.trim(),
                "icon_key" to cat.iconKey.ifBlank { "other" },
                "color_hex" to cat.colorHex.ifBlank { "#EA580C" },
                "sort_order" to cat.sortOrder,
                "is_active" to cat.isActive
            )
            db.collection("categories").document(id).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(id: String): Result<Unit> {
        return try {
            db.collection("categories").document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveWard(ward: WardItem): Result<Unit> {
        return try {
            val id = ward.id.ifBlank { "ward_${System.currentTimeMillis()}" }
            val payload = hashMapOf(
                "id" to id,
                "name" to ward.name.trim(),
                "zone" to ward.zone.trim(),
                "sort_order" to ward.sortOrder,
                "is_active" to ward.isActive
            )
            db.collection("wards").document(id).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteWard(id: String): Result<Unit> {
        return try {
            db.collection("wards").document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveRemarkTemplate(tpl: RemarkTemplate): Result<Unit> {
        return try {
            val id = tpl.id.ifBlank { "rem_${System.currentTimeMillis()}" }
            val payload = hashMapOf(
                "id" to id,
                "text" to tpl.text.trim(),
                "sort_order" to tpl.sortOrder
            )
            db.collection("remark_templates").document(id).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRemarkTemplate(id: String): Result<Unit> {
        return try {
            db.collection("remark_templates").document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun savePortalConfig(cfg: PortalConfig): Result<Unit> {
        return try {
            val payload = hashMapOf(
                "app_name" to cfg.appName.trim(),
                "app_subtitle" to cfg.appSubtitle.trim(),
                "leader_name" to cfg.leaderName.trim(),
                "leader_title" to cfg.leaderTitle.trim(),
                "leader_party" to cfg.leaderParty.trim(),
                "leader_office" to cfg.leaderOffice.trim(),
                "leader_quote" to cfg.leaderQuote.trim(),
                "leader_logo_base64" to cfg.leaderLogoBase64,
                "helpline_1" to cfg.helpline1.trim(),
                "helpline_2" to cfg.helpline2.trim(),
                "helpline_display" to cfg.helplineDisplay.trim(),
                "office_email" to cfg.officeEmail.trim(),
                "backend_api_url" to cfg.backendApiUrl.trim().trimEnd('/'),
                "groq_api_key" to cfg.groqApiKey.trim(),
                "response_sla_label" to cfg.responseSlaLabel.trim(),
                "transparency_label" to cfg.transparencyLabel.trim(),
                "road_km_metric" to cfg.roadKmMetric.trim(),
                "villages_metric" to cfg.villagesMetric.trim(),
                "commitment_metric" to cfg.commitmentMetric.trim(),
                "updated_at" to nowFormatted()
            )
            db.collection("portal_config").document("main").set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resendEmailViaBackend(backendBaseUrl: String, complaintId: String, isEnglish: Boolean = false): Result<String> {
        val cleanUrl = backendBaseUrl.trim().trimEnd('/')
        if (cleanUrl.isBlank()) {
            return Result.failure(Exception(AppStrings.tr("प्रशासकीय सेटिंग्जमध्ये Backend URL कॉन्फिगर केलेली नाही.", "Backend URL is not configured in Admin Settings.", isEnglish)))
        }
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("$cleanUrl/api/complaints/$complaintId/resend-email")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 10000
                    readTimeout = 15000
                    doOutput = true
                }
                val code = conn.responseCode
                conn.disconnect()
                if (code in 200..299) {
                    Result.success(AppStrings.tr("ईमेल सर्व्हरद्वारे यशस्वीरीत्या पाठवला गेला.", "Email dispatched via backend server.", isEnglish))
                } else {
                    Result.failure(Exception(AppStrings.tr("सर्व्हर प्रतिसाद: HTTP $code", "Server returned: HTTP $code", isEnglish)))
                }
            } catch (e: Exception) {
                Result.failure(Exception(AppStrings.tr("सर्व्हर संपर्क त्रुटी: ${e.localizedMessage}", "Server connection error: ${e.localizedMessage}", isEnglish)))
            }
        }
    }

    private suspend fun triggerBackendResend(baseUrl: String, complaintId: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("${baseUrl.trimEnd('/')}/api/complaints/$complaintId/resend-email")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 5000
                    readTimeout = 8000
                    doOutput = true
                }
                val code = conn.responseCode
                conn.disconnect()
                code in 200..299
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun buildComplaintHtml(
        id: String,
        citizenName: String,
        citizenPhone: String,
        category: String,
        ward: String,
        address: String,
        title: String,
        description: String,
        priority: String,
        config: PortalConfig
    ): String {
        return """
            <html><body style="font-family: sans-serif; padding: 16px;">
            <h2 style="color:#c2410c;">${config.appName} - नवीन नागरी तक्रार #$id</h2>
            <p><strong>प्राधान्य:</strong> $priority</p>
            <p><strong>तक्रारदार:</strong> $citizenName ($citizenPhone)</p>
            <p><strong>प्रवर्ग:</strong> $category | <strong>परिसर:</strong> $ward ($address)</p>
            <p><strong>विषय:</strong> $title</p>
            <p><strong>वर्णन:</strong> $description</p>
            <hr><small>${config.leaderName} • ${config.leaderOffice}</small>
            </body></html>
        """.trimIndent()
    }

    // ----------------- Snapshot Mappers -----------------

    private fun DocumentSnapshot.toPortalConfig() = PortalConfig(
        appName = getString("app_name") ?: "आपला दादा",
        appSubtitle = getString("app_subtitle") ?: "",
        leaderName = getString("leader_name") ?: "",
        leaderTitle = getString("leader_title") ?: "",
        leaderParty = getString("leader_party") ?: "",
        leaderOffice = getString("leader_office") ?: "",
        leaderQuote = getString("leader_quote") ?: "",
        leaderLogoBase64 = getString("leader_logo_base64") ?: "",
        helpline1 = getString("helpline_1") ?: "",
        helpline2 = getString("helpline_2") ?: "",
        helplineDisplay = getString("helpline_display") ?: "",
        officeEmail = getString("office_email") ?: "",
        backendApiUrl = getString("backend_api_url") ?: "",
        groqApiKey = getString("groq_api_key") ?: "",
        responseSlaLabel = getString("response_sla_label") ?: "२४ तास",
        transparencyLabel = getString("transparency_label") ?: "१००%",
        roadKmMetric = getString("road_km_metric") ?: "",
        villagesMetric = getString("villages_metric") ?: "",
        commitmentMetric = getString("commitment_metric") ?: "",
        updatedAt = getString("updated_at") ?: ""
    )

    private fun DocumentSnapshot.toCategoryItem(): CategoryItem? {
        val name = getString("name") ?: return null
        return CategoryItem(
            id = getString("id") ?: id,
            name = name,
            description = getString("description") ?: "",
            iconKey = getString("icon_key") ?: "other",
            colorHex = getString("color_hex") ?: "#EA580C",
            sortOrder = (getLong("sort_order") ?: 99L).toInt(),
            isActive = getBoolean("is_active") ?: true
        )
    }

    private fun DocumentSnapshot.toWardItem(): WardItem? {
        val name = getString("name") ?: return null
        return WardItem(
            id = getString("id") ?: id,
            name = name,
            zone = getString("zone") ?: "",
            sortOrder = (getLong("sort_order") ?: 99L).toInt(),
            isActive = getBoolean("is_active") ?: true
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toWorkItem(): WorkItem? {
        val title = getString("title") ?: return null
        val hlRaw = get("highlights") as? List<*>
        val highlights = hlRaw?.mapNotNull { it?.toString() } ?: emptyList()
        return WorkItem(
            id = getString("id") ?: id,
            title = title,
            category = getString("category") ?: "",
            filterTag = getString("filter_tag") ?: getString("category") ?: "",
            image = getString("image") ?: "",
            imageBase64 = getString("image_base64") ?: "",
            date = getString("date") ?: "",
            location = getString("location") ?: "",
            observation = getString("observation") ?: "",
            impact = getString("impact") ?: "",
            highlights = highlights,
            sortOrder = (getLong("sort_order") ?: 99L).toInt(),
            isActive = getBoolean("is_active") ?: true,
            createdAt = getString("created_at") ?: ""
        )
    }

    private fun DocumentSnapshot.toRemarkTemplate(): RemarkTemplate? {
        val text = getString("text") ?: return null
        return RemarkTemplate(
            id = getString("id") ?: id,
            text = text,
            sortOrder = (getLong("sort_order") ?: 99L).toInt()
        )
    }

    private fun DocumentSnapshot.toAppUser(): AppUser? {
        val username = getString("username") ?: return null
        return AppUser(
            id = getString("id") ?: id,
            username = username,
            fullName = getString("full_name") ?: "",
            mobile = getString("mobile") ?: "",
            email = getString("email") ?: "",
            wardVillage = getString("ward_village") ?: "",
            role = getString("role") ?: "client",
            passwordHash = getString("password_hash") ?: "",
            createdAt = getString("created_at") ?: ""
        )
    }

    private fun DocumentSnapshot.toComplaintItem(): ComplaintItem? {
        val title = getString("title") ?: return null
        return ComplaintItem(
            id = getString("id") ?: id,
            userId = get("user_id")?.toString() ?: "",
            citizenName = getString("citizen_name") ?: "",
            citizenPhone = getString("citizen_phone") ?: "",
            citizenEmail = getString("citizen_email") ?: "",
            category = getString("category") ?: "",
            subCategory = getString("sub_category") ?: "",
            wardVillage = getString("ward_village") ?: "",
            address = getString("address") ?: "",
            title = title,
            description = getString("description") ?: "",
            priority = getString("priority") ?: "सर्वसाधारण",
            photoUrl = getString("photo_url") ?: "",
            photoBase64 = getString("photo_base64") ?: "",
            status = getString("status") ?: "प्रलंबित",
            adminRemarks = getString("admin_remarks") ?: "",
            assignedTo = getString("assigned_to") ?: "",
            emailStatus = getString("email_status") ?: "",
            createdAt = getString("created_at") ?: "",
            updatedAt = getString("updated_at") ?: "",
            resolvedAt = getString("resolved_at"),
            sourcePlatform = getString("source_platform") ?: "web"
        )
    }

    private fun DocumentSnapshot.toAdminTaskItem(): AdminTaskItem? {
        val title = getString("title") ?: return null
        return AdminTaskItem(
            id = getString("id") ?: id,
            title = title,
            description = getString("description") ?: "",
            linkedComplaintId = getString("linked_complaint_id") ?: "",
            wardVillage = getString("ward_village") ?: "",
            assignedWorker = getString("assigned_worker") ?: "",
            dueDate = getString("due_date") ?: "",
            priority = getString("priority") ?: "सर्वसाधारण",
            status = getString("status") ?: "प्रलंबित",
            createdAt = getString("created_at") ?: "",
            updatedAt = getString("updated_at") ?: ""
        )
    }

    private fun DocumentSnapshot.toSmtpLogItem(): SmtpLogItem? {
        val cid = getString("complaint_id") ?: return null
        return SmtpLogItem(
            id = id,
            complaintId = cid,
            recipient = getString("recipient") ?: "",
            subject = getString("subject") ?: "",
            bodyHtml = getString("body_html") ?: "",
            status = getString("status") ?: "",
            createdAt = getString("created_at") ?: ""
        )
    }
}
