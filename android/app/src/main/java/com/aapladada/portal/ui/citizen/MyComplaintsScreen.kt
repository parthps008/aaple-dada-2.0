package com.aapladada.portal.ui.citizen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.data.AppUser
import com.aapladada.portal.data.CategoryItem
import com.aapladada.portal.data.ComplaintItem
import com.aapladada.portal.data.WardItem
import com.aapladada.portal.ui.components.DynamicBase64Image
import com.aapladada.portal.ui.components.EmptyStateCard
import com.aapladada.portal.ui.components.FullscreenPhotoDialog
import com.aapladada.portal.ui.components.PriorityBadge
import com.aapladada.portal.ui.components.StatusBadge
import com.aapladada.portal.ui.components.compressUriToBase64
import com.aapladada.portal.ui.theme.AmberSoft
import com.aapladada.portal.ui.theme.AmberWarning
import com.aapladada.portal.ui.theme.BlueInfo
import com.aapladada.portal.ui.theme.BlueSoft
import com.aapladada.portal.ui.theme.EmeraldBorder
import com.aapladada.portal.ui.theme.EmeraldSoft
import com.aapladada.portal.ui.theme.EmeraldSuccess
import com.aapladada.portal.ui.theme.InkMuted
import com.aapladada.portal.ui.theme.InkPrimary
import com.aapladada.portal.ui.theme.InkSecondary
import com.aapladada.portal.ui.theme.NavyExecutive
import com.aapladada.portal.ui.theme.SaffronBorder
import com.aapladada.portal.ui.theme.SaffronDark
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.ui.theme.SaffronSoft
import com.aapladada.portal.ui.theme.SoftBorder
import com.aapladada.portal.viewmodel.PortalViewModel
import kotlinx.coroutines.launch

@Composable
fun MyComplaintsScreen(
    viewModel: PortalViewModel,
    onOpenLogin: () -> Unit
) {
    val complaints by viewModel.complaints.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val wards by viewModel.wards.collectAsState()
    val citizenUser by viewModel.citizenUser.collectAsState()
    val highlightedId by viewModel.highlightedComplaintId.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    var searchQuery by remember { mutableStateOf(highlightedId) }
    var onlyMine by remember { mutableStateOf(citizenUser != null) }
    var statusFilter by remember { mutableStateOf("सर्व") }
    var selectedComplaintId by remember { mutableStateOf<String?>(null) }
    var editingComplaintId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(citizenUser) {
        onlyMine = (citizenUser != null)
    }

    LaunchedEffect(highlightedId, citizenUser) {
        if (highlightedId.isNotBlank()) {
            searchQuery = highlightedId
            val target = complaints.firstOrNull { it.id == highlightedId }
            onlyMine = if (citizenUser != null) {
                target == null || target.citizenPhone == citizenUser!!.mobile || target.userId == citizenUser!!.id
            } else {
                false
            }
            viewModel.clearHighlightSearch()
        }
    }

    // Unified live Firebase search across Token ID, Mobile No., Title, Category & Ward
    val scopeFiltered = remember(complaints, citizenUser, onlyMine, searchQuery) {
        val cleanSearch = searchQuery.trim().lowercase()
        complaints.filter { c ->
            val ownerOk = if (onlyMine && citizenUser != null) {
                c.citizenPhone == citizenUser!!.mobile || c.userId == citizenUser!!.id
            } else {
                true
            }
            val queryMatch = if (cleanSearch.isNotEmpty()) {
                c.id.lowercase().contains(cleanSearch) ||
                    c.citizenPhone.contains(cleanSearch) ||
                    c.title.lowercase().contains(cleanSearch) ||
                    c.category.lowercase().contains(cleanSearch) ||
                    c.wardVillage.lowercase().contains(cleanSearch)
            } else {
                true
            }
            ownerOk && queryMatch
        }
    }

    val filteredList = remember(scopeFiltered, statusFilter) {
        if (statusFilter == "सर्व") scopeFiltered
        else scopeFiltered.filter { it.status == statusFilter }
    }

    val totalCount = scopeFiltered.size
    val pendingCount = scopeFiltered.count { it.status == "प्रलंबित" }
    val inProgressCount = scopeFiltered.count { it.status == "तपासणी सुरू" || it.status == "कार्य प्रगतीपथावर" }
    val resolvedCount = scopeFiltered.count { it.status == "निकाली काढली" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 72.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            // Header Card + Live Sync Pill
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftBorder, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val showingMyAccountIssues = citizenUser != null && onlyMine
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (showingMyAccountIssues) {
                                    AppStrings.tr("माझ्या तक्रारी व सद्यस्थिती", "My Issues & Live Status", isEnglish)
                                } else {
                                    AppStrings.tr("सर्व तक्रारी व सद्यस्थिती", "All Issues & Live Status", isEnglish)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = if (citizenUser == null) {
                                    AppStrings.tr(
                                        "सर्व तक्रारी दिसत आहेत • फोटो व 'माझ्या तक्रारी' साठी लॉगिन करा",
                                        "Viewing All Issues • Sign in for My Issues & photo upload",
                                        isEnglish
                                    )
                                } else {
                                    AppStrings.tr("Firebase मधून थेट लाईव्ह अपडेट्स", "Live updates synced from Firebase", isEnglish)
                                },
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                        }
                        if (citizenUser != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (onlyMine) SaffronSoft else Color(0xFFF1F5F9))
                                    .border(1.dp, if (onlyMine) SaffronPrimary else SoftBorder, RoundedCornerShape(50))
                                    .clickable { onlyMine = !onlyMine }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (onlyMine) AppStrings.tr("केवळ माझ्या", "Only Mine", isEnglish) else AppStrings.tr("सर्व तक्रारी", "All Issues", isEnglish),
                                    color = if (onlyMine) SaffronPrimary else InkSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SaffronSoft)
                                    .border(1.dp, SaffronPrimary.copy(alpha = 0.4f), RoundedCornerShape(50))
                                    .clickable { onOpenLogin() }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(AppStrings.tr("नागरिक लॉगिन", "Citizen Login", isEnglish), color = SaffronPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Dynamic 4-Tile KPI Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniKpiBox(AppStrings.tr("एकूण", "Total", isEnglish), "$totalCount", Color(0xFFF8FAFC), InkPrimary, Modifier.weight(1f))
                        MiniKpiBox(AppStrings.tr("प्रलंबित", "Pending", isEnglish), "$pendingCount", AmberSoft, AmberWarning, Modifier.weight(1f))
                        MiniKpiBox(AppStrings.tr("काम सुरू", "Active", isEnglish), "$inProgressCount", BlueSoft, BlueInfo, Modifier.weight(1f))
                        MiniKpiBox(AppStrings.tr("निकाली", "Done", isEnglish), "$resolvedCount", EmeraldSoft, EmeraldSuccess, Modifier.weight(1f))
                    }

                    // Single Unified Smart Search Input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text(AppStrings.tr("टोकन क्र., मोबाईल क्र. किंवा विषय शोधा", "Search Token, Mobile No., or Subject", isEnglish)) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = AppStrings.tr("साफ करा", "Clear", isEnglish), modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }

        // Status Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("सर्व", "प्रलंबित", "तपासणी सुरू", "कार्य प्रगतीपथावर", "निकाली काढली").forEach { st ->
                    val isSelected = statusFilter == st
                    val chipText = if (st == "सर्व") AppStrings.tr("सर्व", "All", isEnglish) else AppStrings.statusLabel(st, isEnglish)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) SaffronPrimary else Color.White)
                            .border(
                                1.dp,
                                if (isSelected) SaffronPrimary else SoftBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { statusFilter = st }
                            .padding(horizontal = 13.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = chipText,
                            color = if (isSelected) Color.White else InkSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (filteredList.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.History,
                    title = AppStrings.tr("कोणतीही तक्रार नोंद आढळली नाही", "No Complaints Found", isEnglish),
                    subtitle = AppStrings.tr("मोबाईल नंबर तपासा किंवा पहिल्या टॅबवरून नवीन तक्रार नोंदवा.", "Check your mobile number filter or file a new complaint in the first tab.", isEnglish)
                )
            }
        } else {
            items(filteredList, key = { it.id }) { comp ->
                val isOwner = citizenUser != null && (comp.citizenPhone == citizenUser!!.mobile || comp.userId == citizenUser!!.id)
                CitizenComplaintCard(
                    complaint = comp,
                    isEnglish = isEnglish,
                    isOwner = isOwner,
                    isOwnerWithoutPhoto = isOwner && comp.photoBase64.isBlank(),
                    onEditClick = { editingComplaintId = comp.id },
                    onClick = { selectedComplaintId = comp.id }
                )
            }
        }
    }

    val activeDetail = selectedComplaintId?.let { id -> complaints.firstOrNull { it.id == id } }
    activeDetail?.let { comp ->
        ComplaintDetailDialog(
            complaint = comp,
            citizenUser = citizenUser,
            isEnglish = isEnglish,
            onEditClick = {
                selectedComplaintId = null
                editingComplaintId = comp.id
            },
            onUploadPhoto = { b64, onDone ->
                viewModel.uploadComplaintPhoto(comp.id, b64) { ok, _ ->
                    onDone(ok)
                }
            },
            onOpenLogin = {
                selectedComplaintId = null
                onOpenLogin()
            },
            onDismiss = { selectedComplaintId = null }
        )
    }

    val activeEdit = editingComplaintId?.let { id -> complaints.firstOrNull { it.id == id } }
    activeEdit?.let { comp ->
        EditCitizenComplaintDialog(
            complaint = comp,
            categories = categories.filter { it.isActive }.ifEmpty { categories },
            wards = wards.filter { it.isActive }.ifEmpty { wards },
            isEnglish = isEnglish,
            onSave = { title, category, priority, ward, address, desc, photoBase64, onDone ->
                viewModel.updateCitizenComplaint(
                    complaintId = comp.id,
                    currentStatus = comp.status,
                    title = title,
                    category = category,
                    priority = priority,
                    wardVillage = ward,
                    address = address,
                    description = desc,
                    photoBase64 = photoBase64
                ) { ok, _ ->
                    onDone(ok)
                    if (ok) editingComplaintId = null
                }
            },
            onDismiss = { editingComplaintId = null }
        )
    }
}

@Composable
private fun MiniKpiBox(
    label: String,
    value: String,
    bg: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, SoftBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = valueColor, fontWeight = FontWeight.Black, fontSize = 18.sp)
        Text(label, color = InkMuted, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
private fun CitizenComplaintCard(
    complaint: ComplaintItem,
    isEnglish: Boolean,
    isOwner: Boolean,
    isOwnerWithoutPhoto: Boolean,
    onEditClick: () -> Unit,
    onClick: () -> Unit
) {
    val isResolved = complaint.status == "निकाली काढली"
    Surface(
        color = if (isResolved) Color(0xFFF6FEF9) else Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isResolved) 1.5.dp else 1.dp,
                color = if (isResolved) EmeraldBorder else SoftBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "#${complaint.id}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = InkPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                    PriorityBadge(complaint.priority, isEnglish = isEnglish)
                }
                StatusBadge(complaint.status, isEnglish = isEnglish)
            }

            Text(
                text = complaint.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${AppStrings.wardLabel(complaint.wardVillage, isEnglish)} (${complaint.address})", fontSize = 12.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = InkMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${AppStrings.tr("प्रवर्ग", "Category", isEnglish)}: ${AppStrings.categoryLabel(complaint.category, isEnglish)} • ${complaint.createdAt}", fontSize = 11.5.sp, color = InkMuted)
                }
            }

            Text(
                text = "\"${complaint.description}\"",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC))
                    .padding(10.dp)
            )

            if (complaint.adminRemarks.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isResolved) EmeraldSoft else AmberSoft)
                        .border(
                            1.dp,
                            if (isResolved) EmeraldBorder else Color(0xFFFCD34D),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(11.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.DoneAll,
                            contentDescription = null,
                            tint = if (isResolved) EmeraldSuccess else AmberWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (isResolved) {
                                AppStrings.tr("दादांच्या कार्यालयाचा अधिकृत अहवाल:", "Official Resolution Report:", isEnglish)
                            } else {
                                AppStrings.tr("कार्यालयीन कृती शेरा:", "Office Action Note:", isEnglish)
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isResolved) EmeraldSuccess else AmberWarning
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = AppStrings.workTextLabel(complaint.adminRemarks, isEnglish),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary
                    )
                    if (!complaint.resolvedAt.isNullOrBlank()) {
                        Spacer(Modifier.height(3.dp))
                        Text("${AppStrings.tr("निकाली तारीख", "Resolved on", isEnglish)}: ${complaint.resolvedAt}", fontSize = 11.sp, color = EmeraldSuccess)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(AppStrings.tr("Firebase सुरक्षित", "Secured", isEnglish), fontSize = 11.sp, color = InkMuted, maxLines = 1)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isOwner) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFE2E8F0))
                                .clickable { onEditClick() }
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = NavyExecutive, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(AppStrings.tr("अपडेट करा", "Update", isEnglish), color = NavyExecutive, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SaffronSoft)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isOwnerWithoutPhoto) {
                                AppStrings.tr("फोटो जोडा", "Add Photo", isEnglish)
                            } else {
                                AppStrings.tr("तपशील पहा", "Details", isEnglish)
                            },
                            color = SaffronPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            if (isOwnerWithoutPhoto) Icons.Rounded.AddPhotoAlternate else Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComplaintDetailDialog(
    complaint: ComplaintItem,
    citizenUser: AppUser?,
    isEnglish: Boolean,
    onEditClick: () -> Unit,
    onUploadPhoto: (String, (Boolean) -> Unit) -> Unit,
    onOpenLogin: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showFullPhoto by remember { mutableStateOf(false) }
    var uploadingPhoto by remember { mutableStateOf(false) }
    val isOwner = citizenUser != null && (complaint.citizenPhone == citizenUser.mobile || complaint.userId == citizenUser.id)

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            uploadingPhoto = true
            scope.launch {
                val b64 = compressUriToBase64(context, uri)
                if (b64.isNotBlank()) {
                    onUploadPhoto(b64) {
                        uploadingPhoto = false
                    }
                } else {
                    uploadingPhoto = false
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(24.dp)),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "#${complaint.id}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SaffronPrimary
                        )
                        Text(AppStrings.tr("तक्रारीचा सविस्तर तपशील", "Detailed Grievance View", isEnglish), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = AppStrings.tr("बंद करा", "Close", isEnglish))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8FAFC))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(AppStrings.tr("सद्यस्थिती:", "Current Status:", isEnglish), fontWeight = FontWeight.SemiBold, color = InkMuted, fontSize = 13.sp)
                    StatusBadge(complaint.status, isEnglish = isEnglish)
                }

                Text(complaint.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8FAFC))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DetailRow(AppStrings.tr("प्रवर्ग", "Category", isEnglish), AppStrings.categoryLabel(complaint.category, isEnglish))
                    DetailRow(AppStrings.tr("प्राधान्य", "Priority", isEnglish), AppStrings.priorityLabel(complaint.priority, isEnglish))
                    DetailRow(AppStrings.tr("गाव / प्रभाग", "Ward / Area", isEnglish), AppStrings.wardLabel(complaint.wardVillage, isEnglish))
                    DetailRow(AppStrings.tr("पत्ता / ठिकाण", "Address", isEnglish), complaint.address)
                    DetailRow(AppStrings.tr("नोंदणी दिनांक", "Filed Date", isEnglish), complaint.createdAt)
                    if (complaint.assignedTo.isNotBlank()) {
                        DetailRow(AppStrings.tr("नियुक्त जबाबदारी", "Assigned To", isEnglish), AppStrings.workTextLabel(complaint.assignedTo, isEnglish))
                    }
                }

                Column {
                    Text(AppStrings.tr("तक्रार विवरण:", "Complaint Description:", isEnglish), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        complaint.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC))
                            .padding(12.dp)
                    )
                }

                if (complaint.photoBase64.isNotBlank()) {
                    Column {
                        Text(AppStrings.tr("संलग्न छायाचित्र (मोठे पाहण्यासाठी टॅप करा):", "Attached Photo (Tap to enlarge):", isEnglish), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkMuted)
                        Spacer(Modifier.height(6.dp))
                        DynamicBase64Image(
                            base64Data = complaint.photoBase64,
                            contentDescription = AppStrings.tr("तक्रार फोटो", "Issue photo", isEnglish),
                            isEnglish = isEnglish,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showFullPhoto = true },
                            contentScale = ContentScale.Crop
                        )
                        if (isOwner) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { photoPicker.launch("image/*") },
                                enabled = !uploadingPhoto,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (uploadingPhoto) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = SaffronPrimary)
                                } else {
                                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (uploadingPhoto) AppStrings.tr("अपलोड होत आहे...", "Uploading photo...", isEnglish)
                                    else AppStrings.tr("फोटो बदला / नवीन फोटो जोडा", "Replace / Update Photo", isEnglish),
                                    color = SaffronPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else if (isOwner) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SaffronSoft)
                            .border(1.dp, SaffronBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            AppStrings.tr(
                                "📸 या तक्रारीचा फोटो अजून जोडलेला नाही",
                                "📸 No photo uploaded for this grievance yet",
                                isEnglish
                            ),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaffronDark
                        )
                        Button(
                            onClick = { photoPicker.launch("image/*") },
                            enabled = !uploadingPhoto,
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (uploadingPhoto) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (uploadingPhoto) AppStrings.tr("फोटो अपलोड होत आहे...", "Uploading photo...", isEnglish)
                                else AppStrings.tr("'माझ्या तक्रारी' मध्ये फोटो अपलोड करा", "Upload Photo to My Issue", isEnglish),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else if (citizenUser == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, SoftBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = AppStrings.tr(
                                "तुमच्या तक्रारीत फोटो जोडण्यासाठी कृपया लॉगिन करा.",
                                "Sign in with your account to upload a photo here.",
                                isEnglish
                            ),
                            fontSize = 11.5.sp,
                            color = InkSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = AppStrings.tr("लॉगिन", "Sign in", isEnglish),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaffronPrimary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SaffronSoft)
                                .clickable { onOpenLogin() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                if (complaint.adminRemarks.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldSoft)
                            .border(1.dp, EmeraldBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(AppStrings.tr("कार्यालयाचा अधिकृत अहवाल:", "Official Action Report:", isEnglish), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                        Spacer(Modifier.height(4.dp))
                        Text(AppStrings.workTextLabel(complaint.adminRemarks, isEnglish), fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isOwner) {
                        OutlinedButton(
                            onClick = onEditClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(AppStrings.tr("तक्रार सुधारा", "Update Issue", isEnglish), color = SaffronPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyExecutive)
                    ) {
                        Text(AppStrings.tr("बंद करा", "Close", isEnglish), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showFullPhoto && complaint.photoBase64.isNotBlank()) {
        FullscreenPhotoDialog(
            base64Image = complaint.photoBase64,
            title = "#${complaint.id} - ${complaint.title}",
            onDismiss = { showFullPhoto = false }
        )
    }
}

@Composable
private fun EditCitizenComplaintDialog(
    complaint: ComplaintItem,
    categories: List<CategoryItem>,
    wards: List<WardItem>,
    isEnglish: Boolean,
    onSave: (
        title: String,
        category: String,
        priority: String,
        wardVillage: String,
        address: String,
        description: String,
        photoBase64: String?,
        onDone: (Boolean) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(complaint.id) { mutableStateOf(complaint.title) }
    var category by remember(complaint.id) { mutableStateOf(complaint.category) }
    var priority by remember(complaint.id) { mutableStateOf(complaint.priority) }
    var ward by remember(complaint.id) { mutableStateOf(complaint.wardVillage) }
    var address by remember(complaint.id) { mutableStateOf(complaint.address) }
    var description by remember(complaint.id) { mutableStateOf(complaint.description) }
    var editedPhoto by remember(complaint.id) { mutableStateOf<String?>(null) }

    var catExpanded by remember { mutableStateOf(false) }
    var wardExpanded by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var processingPhoto by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            processingPhoto = true
            scope.launch {
                val b64 = compressUriToBase64(context, uri)
                if (b64.isNotBlank()) editedPhoto = b64
                processingPhoto = false
            }
        }
    }

    val activePreviewPhoto = editedPhoto ?: complaint.photoBase64

    Dialog(
        onDismissRequest = { if (!saving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(22.dp)),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "#${complaint.id}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = SaffronPrimary
                        )
                        Text(
                            AppStrings.tr("तक्रार तपशील अद्ययावत करा", "Update My Complaint", isEnglish),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                    }
                    IconButton(onClick = { if (!saving) onDismiss() }) {
                        Icon(Icons.Rounded.Close, contentDescription = AppStrings.tr("बंद करा", "Close", isEnglish))
                    }
                }

                if (errorMsg.isNotBlank()) {
                    Text(
                        text = errorMsg,
                        color = Color(0xFFB91C1C),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEE2E2))
                            .padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = "" },
                    label = { Text(AppStrings.tr("तक्रारीचा विषय (Title) *", "Complaint Title *", isEnglish)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Category Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = AppStrings.categoryLabel(category, isEnglish),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(AppStrings.tr("प्रवर्ग (Category)", "Category", isEnglish)) },
                        trailingIcon = {
                            Icon(Icons.Rounded.ExpandMore, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { catExpanded = true }
                    )
                    DropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(AppStrings.categoryLabel(cat.name, isEnglish), fontSize = 13.sp) },
                                onClick = { category = cat.name; catExpanded = false }
                            )
                        }
                    }
                }

                // Priority Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(AppStrings.tr("प्राधान्य (Priority)", "Priority", isEnglish), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkMuted)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("सर्वसाधारण", "तातडीची", "अतितातडीची").forEach { p ->
                            val selected = priority == p
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) SaffronPrimary else Color(0xFFF1F5F9))
                                    .clickable { priority = p }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    AppStrings.priorityLabel(p, isEnglish),
                                    color = if (selected) Color.White else InkSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Ward Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = AppStrings.wardLabel(ward, isEnglish),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(AppStrings.tr("गाव / प्रभाग", "Ward / Village", isEnglish)) },
                        trailingIcon = {
                            Icon(Icons.Rounded.ExpandMore, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { wardExpanded = true }
                    )
                    DropdownMenu(expanded = wardExpanded, onDismissRequest = { wardExpanded = false }) {
                        wards.forEach { w ->
                            DropdownMenuItem(
                                text = { Text(AppStrings.wardLabel(w.name, isEnglish), fontSize = 13.sp) },
                                onClick = { ward = w.name; wardExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; errorMsg = "" },
                    label = { Text(AppStrings.tr("पत्ता / जवळचे ठिकाण *", "Address / Landmark *", isEnglish)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMsg = "" },
                    label = { Text(AppStrings.tr("सविस्तर तक्रार वर्णन *", "Detailed Description *", isEnglish)) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Optional Photo Update Preview
                if (activePreviewPhoto.isNotBlank()) {
                    DynamicBase64Image(
                        base64Data = activePreviewPhoto,
                        contentDescription = AppStrings.tr("तक्रार फोटो", "Issue photo", isEnglish),
                        isEnglish = isEnglish,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                OutlinedButton(
                    onClick = { photoPicker.launch("image/*") },
                    enabled = !saving && !processingPhoto,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (processingPhoto) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = SaffronPrimary)
                    } else {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (activePreviewPhoto.isNotBlank()) {
                            AppStrings.tr("तक्रारीचा फोटो बदला", "Change Complaint Photo", isEnglish)
                        } else {
                            AppStrings.tr("तक्रारीचा फोटो जोडा", "Attach Complaint Photo", isEnglish)
                        },
                        color = SaffronPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { if (!saving) onDismiss() },
                        enabled = !saving,
                        modifier = Modifier.weight(0.75f)
                    ) {
                        Text(AppStrings.tr("रद्द करा", "Cancel", isEnglish), color = InkSecondary, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (title.trim().length < 3 || description.trim().length < 4 || address.trim().isEmpty()) {
                                errorMsg = AppStrings.tr(
                                    "कृपया विषय, ठिकाण आणि सविस्तर वर्णन अचूक भरा.",
                                    "Please enter valid Title, Address/Landmark, and Description.",
                                    isEnglish
                                )
                                return@Button
                            }
                            saving = true
                            onSave(title, category, priority, ward, address, description, editedPhoto) {
                                saving = false
                            }
                        },
                        enabled = !saving && !processingPhoto,
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(46.dp)
                    ) {
                        if (saving) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = if (saving) AppStrings.tr("जतन करत आहे...", "Saving...", isEnglish)
                            else AppStrings.tr("बदल जतन करा", "Save Updates", isEnglish),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("$label:", fontSize = 12.5.sp, color = InkMuted, modifier = Modifier.width(120.dp))
        Text(value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = InkPrimary, modifier = Modifier.weight(1f))
    }
}
