package com.aapladada.portal.ui.citizen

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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.data.ComplaintItem
import com.aapladada.portal.ui.components.DynamicBase64Image
import com.aapladada.portal.ui.components.EmptyStateCard
import com.aapladada.portal.ui.components.FullscreenPhotoDialog
import com.aapladada.portal.ui.components.PriorityBadge
import com.aapladada.portal.ui.components.StatusBadge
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
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.ui.theme.SaffronSoft
import com.aapladada.portal.ui.theme.SoftBorder
import com.aapladada.portal.viewmodel.PortalViewModel

@Composable
fun MyComplaintsScreen(
    viewModel: PortalViewModel,
    onOpenLogin: () -> Unit
) {
    val complaints by viewModel.complaints.collectAsState()
    val citizenUser by viewModel.citizenUser.collectAsState()
    val highlightedId by viewModel.highlightedComplaintId.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    var searchPhone by remember { mutableStateOf(citizenUser?.mobile ?: "") }
    var searchQuery by remember { mutableStateOf(highlightedId) }
    var statusFilter by remember { mutableStateOf("सर्व") }
    var selectedComplaint by remember { mutableStateOf<ComplaintItem?>(null) }

    LaunchedEffect(citizenUser) {
        if (citizenUser != null && searchPhone.isBlank()) {
            searchPhone = citizenUser!!.mobile
        }
    }

    LaunchedEffect(highlightedId) {
        if (highlightedId.isNotBlank()) {
            searchQuery = highlightedId
            viewModel.clearHighlightSearch()
        }
    }

    // Dynamic Firebase filtering (live reactive updates whenever Admin changes anything!)
    val phoneFiltered = remember(complaints, searchPhone, searchQuery) {
        val cleanPhone = searchPhone.trim()
        val cleanSearch = searchQuery.trim().lowercase()
        complaints.filter { c ->
            val phoneMatch = if (cleanPhone.isNotEmpty()) {
                c.citizenPhone.contains(cleanPhone) || c.userId == cleanPhone
            } else {
                true
            }
            val queryMatch = if (cleanSearch.isNotEmpty()) {
                c.id.lowercase().contains(cleanSearch) ||
                    c.title.lowercase().contains(cleanSearch) ||
                    c.category.lowercase().contains(cleanSearch) ||
                    c.wardVillage.lowercase().contains(cleanSearch)
            } else {
                true
            }
            phoneMatch && queryMatch
        }
    }

    val filteredList = remember(phoneFiltered, statusFilter) {
        if (statusFilter == "सर्व") phoneFiltered
        else phoneFiltered.filter { it.status == statusFilter }
    }

    val totalCount = phoneFiltered.size
    val pendingCount = phoneFiltered.count { it.status == "प्रलंबित" }
    val inProgressCount = phoneFiltered.count { it.status == "तपासणी सुरू" || it.status == "कार्य प्रगतीपथावर" }
    val resolvedCount = phoneFiltered.count { it.status == "निकाली काढली" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            // Header Card + Live Sync Pill
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(AppStrings.tr("माझ्या तक्रारी व सद्यस्थिती", "My Issues & Live Status", isEnglish), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                            Text(AppStrings.tr("Firebase मधून थेट लाईव्ह अपडेट्स", "Live sync powered by Firebase", isEnglish), fontSize = 12.sp, color = InkMuted)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(EmeraldSoft)
                                .border(1.dp, EmeraldBorder, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(EmeraldSuccess))
                            Spacer(Modifier.width(5.dp))
                            Text(AppStrings.tr("थेट लाईव्ह", "Live", isEnglish), color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

                    // Search Inputs
                    OutlinedTextField(
                        value = searchPhone,
                        onValueChange = { searchPhone = it.filter { ch -> ch.isDigit() }.take(10) },
                        label = { Text(AppStrings.tr("मोबाईल क्रमांकाने शोधा", "Search by Mobile No.", isEnglish)) },
                        placeholder = { Text(AppStrings.tr("१० अंकी मोबाईल क्र. (किंवा सर्व पाहण्यासाठी रिकामे ठेवा)", "10-digit mobile no. (leave empty to show all)", isEnglish)) },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (searchPhone.isNotEmpty()) {
                                IconButton(onClick = { searchPhone = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = AppStrings.tr("साफ करा", "Clear", isEnglish), modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text(AppStrings.tr("तक्रार टोकन (AD-2026...) किंवा विषय", "Token ID (AD-2026...) or Subject", isEnglish)) },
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

                    if (citizenUser == null && searchPhone.isBlank()) {
                        Text(
                            text = AppStrings.tr(
                                "टीप: आपल्या वैयक्तिक तक्रारी पाहण्यासाठी मोबाईल नंबर टाका किंवा नागरिक लॉगिन करा.",
                                "Tip: Enter your mobile number or sign in to filter your complaints.",
                                isEnglish
                            ),
                            fontSize = 11.5.sp,
                            color = SaffronPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable { onOpenLogin() }
                        )
                    }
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
                CitizenComplaintCard(
                    complaint = comp,
                    isEnglish = isEnglish,
                    onClick = { selectedComplaint = comp }
                )
            }
        }
    }

    selectedComplaint?.let { comp ->
        ComplaintDetailDialog(
            complaint = comp,
            isEnglish = isEnglish,
            onDismiss = { selectedComplaint = null }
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(AppStrings.tr("Firebase मध्ये सुरक्षित", "Secured in Firebase", isEnglish), fontSize = 11.5.sp, color = InkMuted)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SaffronSoft)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(AppStrings.tr("तपशील पहा", "View Details", isEnglish), color = SaffronPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
private fun ComplaintDetailDialog(
    complaint: ComplaintItem,
    isEnglish: Boolean,
    onDismiss: () -> Unit
) {
    var showFullPhoto by remember { mutableStateOf(false) }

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

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyExecutive)
                ) {
                    Text(AppStrings.tr("बंद करा", "Close", isEnglish), fontWeight = FontWeight.Bold)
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
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("$label:", fontSize = 12.5.sp, color = InkMuted, modifier = Modifier.width(120.dp))
        Text(value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = InkPrimary, modifier = Modifier.weight(1f))
    }
}
