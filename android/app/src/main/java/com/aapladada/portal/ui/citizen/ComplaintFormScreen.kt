package com.aapladada.portal.ui.citizen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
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
import com.aapladada.portal.R
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.data.ComplaintItem
import com.aapladada.portal.ui.components.DynamicBase64Image
import com.aapladada.portal.ui.components.categoryIconFor
import com.aapladada.portal.ui.components.compressUriToBase64
import com.aapladada.portal.ui.components.dialPhoneNumber
import com.aapladada.portal.ui.components.parseHexColor
import com.aapladada.portal.ui.theme.AmberSoft
import com.aapladada.portal.ui.theme.AmberWarning
import com.aapladada.portal.ui.theme.BlueInfo
import com.aapladada.portal.ui.theme.BlueSoft
import com.aapladada.portal.ui.theme.EmeraldSoft
import com.aapladada.portal.ui.theme.EmeraldSuccess
import com.aapladada.portal.ui.theme.InkMuted
import com.aapladada.portal.ui.theme.InkPrimary
import com.aapladada.portal.ui.theme.InkSecondary
import com.aapladada.portal.ui.theme.NavyExecutive
import com.aapladada.portal.ui.theme.RedSoft
import com.aapladada.portal.ui.theme.RedUrgent
import com.aapladada.portal.ui.theme.SaffronBorder
import com.aapladada.portal.ui.theme.SaffronDark
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.ui.theme.SaffronSoft
import com.aapladada.portal.ui.theme.SoftBorder
import com.aapladada.portal.viewmodel.PortalViewModel
import kotlinx.coroutines.launch

@Composable
fun ComplaintFormScreen(
    viewModel: PortalViewModel,
    onRequireLogin: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val config by viewModel.portalConfig.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val wards by viewModel.wards.collectAsState()
    val citizenUser by viewModel.citizenUser.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    val activeCategories = remember(categories) { categories.filter { it.isActive } }
    val activeWards = remember(wards) { wards.filter { it.isActive } }

    var selectedCategory by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("सर्वसाधारण") }
    var citizenName by remember { mutableStateOf("") }
    var citizenPhone by remember { mutableStateOf("") }
    var citizenEmail by remember { mutableStateOf("") }
    var selectedWard by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var photoBase64 by remember { mutableStateOf("") }
    var wardMenuExpanded by remember { mutableStateOf(false) }

    var submitting by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var submittedComplaint by remember { mutableStateOf<ComplaintItem?>(null) }

    LaunchedEffect(activeCategories) {
        if (selectedCategory.isBlank() && activeCategories.isNotEmpty()) {
            selectedCategory = activeCategories.first().name
        }
    }

    LaunchedEffect(activeWards) {
        if (selectedWard.isBlank() && activeWards.isNotEmpty()) {
            selectedWard = activeWards.first().name
        }
    }

    LaunchedEffect(citizenUser) {
        citizenUser?.let { u ->
            if (citizenName.isBlank()) citizenName = u.fullName
            if (citizenPhone.isBlank()) citizenPhone = u.mobile
            if (citizenEmail.isBlank()) citizenEmail = u.email
            if (u.wardVillage.isNotBlank()) selectedWard = u.wardVillage
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val compressed = compressUriToBase64(context, uri)
                if (compressed.isNotEmpty()) {
                    photoBase64 = compressed
                } else {
                    viewModel.showToast(AppStrings.tr("फोटो प्रक्रिया करताना अडचण आली.", "Failed to process image.", isEnglish))
                }
            }
        }
    }

    // Confirmation Success Dialog
    submittedComplaint?.let { comp ->
        AlertDialog(
            onDismissRequest = { submittedComplaint = null },
            containerColor = Color.White,
            icon = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(EmeraldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(34.dp))
                }
            },
            title = {
                Text(
                    AppStrings.tr("तक्रार यशस्वीरित्या नोंदवली!", "Grievance Submitted Successfully!", isEnglish),
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SaffronSoft)
                            .border(1.dp, SaffronBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(AppStrings.tr("तक्रार टोकन क्रमांक (Token ID)", "Complaint Token ID", isEnglish), fontSize = 11.sp, color = SaffronDark, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = comp.id,
                                fontSize = 22.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                color = SaffronDark
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = AppStrings.tr(
                            "आपली तक्रार थेट Firebase क्लाऊड डेटाबेसवर नोंदवली गेली असून कार्यालयाच्या प्रशासकीय कक्षात पाठवली आहे. काम पूर्ण झाल्यावर 'निकाली काढली (Done)' शेरा येथे दिसेल.",
                            "Your grievance is saved directly to Firebase Cloud and routed to the Admin team. Once resolved, 'Resolved (Done)' will appear under My Issues.",
                            isEnglish
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trackId = comp.id
                        submittedComplaint = null
                        viewModel.navigateToTrackComplaint(trackId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(AppStrings.tr("माझ्या तक्रारी पहा", "Track My Issues", isEnglish), fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            },
            dismissButton = {
                TextButton(onClick = { submittedComplaint = null }) {
                    Text(AppStrings.tr("नवीन तक्रार करा", "File Another", isEnglish), color = InkSecondary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Compact Executive Leader & Contact Header Card
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SoftBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DynamicBase64Image(
                        base64Data = config.leaderLogoBase64,
                        contentDescription = config.leaderName,
                        fallbackRes = R.drawable.ic_dada_logo,
                        isEnglish = isEnglish,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, SaffronPrimary, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.leaderNameLabel(config.leaderName, isEnglish),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.leaderTitleLabel(config.leaderTitle.ifBlank { "लोकनेते • विटा-खानापूर" }, isEnglish),
                            fontSize = 11.5.sp,
                            color = SaffronDark,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.leaderOfficeLabel(config.leaderOffice, isEnglish),
                            fontSize = 11.sp,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (config.helpline2.isNotBlank() || config.helpline1.isNotBlank()) {
                        Spacer(Modifier.width(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SaffronSoft)
                                .border(1.dp, SaffronBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    dialPhoneNumber(context, config.helpline2.ifBlank { config.helpline1 })
                                }
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(AppStrings.tr("संपर्क", "Call", isEnglish), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = SaffronDark)
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldSoft)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = AppStrings.tr(
                            "${config.responseSlaLabel} तत्परता • ${config.transparencyLabel} पारदर्शक थेट निवारण",
                            "${AppStrings.slaLabel(config.responseSlaLabel, true)} Response SLA • ${AppStrings.toEnglishDigits(config.transparencyLabel)} Transparent Resolution",
                            isEnglish
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldSuccess,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Quick Sign-in Tip if guest (Sleek 1-line bar)
        if (citizenUser == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyExecutive)
                    .clickable { onRequireLogin() }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    AppStrings.tr(
                        "लॉगिन केल्यास तपशील आपोआप भरतो व ट्रॅकिंग सोपे होते",
                        "Sign in for auto-filled details & quick grievance tracking",
                        isEnglish
                    ),
                    color = Color(0xFFE2E8F0),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SaffronPrimary)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(AppStrings.tr("प्रवेश करा", "Login", isEnglish), color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2. Complaint Submission Structured Card
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SoftBorder, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(AppStrings.tr("समस्या व तक्रार नोंदणी अर्ज", "Civic Grievance Filing Form", isEnglish), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                        Text(AppStrings.tr("खालील ४ टप्प्यांत तक्रार थेट नोंदवा", "Submit your issue directly in 4 steps", isEnglish), fontSize = 11.5.sp, color = InkMuted)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SaffronSoft)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(AppStrings.tr("मराठी पोर्टल", "English Mode", isEnglish), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = SaffronDark)
                    }
                }

                if (errorMsg.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RedSoft)
                            .border(1.dp, RedUrgent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = RedUrgent)
                        Spacer(Modifier.width(8.dp))
                        Text(errorMsg, color = RedUrgent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // Section 1: Dynamic Category Selector from Firestore
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(AppStrings.tr("१. तक्रारीचा प्रवर्ग निवडा *", "1. Select Grievance Category *", isEnglish), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkPrimary)

                    if (activeCategories.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = SaffronPrimary, modifier = Modifier.size(24.dp))
                        }
                    } else {
                        activeCategories.chunked(2).forEach { rowCats ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowCats.forEach { cat ->
                                    val isSelected = selectedCategory == cat.name
                                    val catColor = parseHexColor(cat.colorHex, SaffronPrimary)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (isSelected) SaffronSoft else Color(0xFFF8FAFC))
                                            .border(
                                                width = if (isSelected) 1.6.dp else 1.dp,
                                                color = if (isSelected) SaffronPrimary else SoftBorder,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { selectedCategory = cat.name }
                                            .padding(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(catColor.copy(alpha = 0.12f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = categoryIconFor(cat.iconKey),
                                                    contentDescription = null,
                                                    tint = catColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(7.dp))
                                            Text(
                                                text = AppStrings.categoryLabel(cat.name, isEnglish),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (isSelected) SaffronDark else InkPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (cat.description.isNotBlank()) {
                                            Spacer(Modifier.height(5.dp))
                                            Text(
                                                text = AppStrings.categoryDescLabel(cat.description, isEnglish),
                                                fontSize = 10.sp,
                                                color = InkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (rowCats.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Section 2: Priority Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(AppStrings.tr("२. तक्रारीचे प्राधान्य", "2. Select Priority", isEnglish), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val priorities = listOf(
                            Triple("सर्वसाधारण", BlueInfo, BlueSoft),
                            Triple("तातडीची", AmberWarning, AmberSoft),
                            Triple("अतितातडीची", RedUrgent, RedSoft)
                        )
                        priorities.forEach { (label, accent, softBg) ->
                            val isSelected = selectedPriority == label
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) softBg else Color.White)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) accent else SoftBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedPriority = label }
                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = AppStrings.priorityLabel(label, isEnglish),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) accent else InkSecondary
                                )
                            }
                        }
                    }
                }

                // Section 3: Citizen Contact Info
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppStrings.tr("३. तक्रारदाराचा संपर्क तपशील", "3. Citizen Contact Details", isEnglish), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    OutlinedTextField(
                        value = citizenName,
                        onValueChange = { citizenName = it },
                        label = { Text(AppStrings.tr("पूर्ण नाव *", "Full Name *", isEnglish)) },
                        placeholder = { Text(AppStrings.tr("आपले संपूर्ण नाव लिहा", "Enter your full name", isEnglish)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = citizenPhone,
                        onValueChange = { input -> citizenPhone = input.filter { it.isDigit() }.take(10) },
                        label = { Text(AppStrings.tr("मोबाईल क्रमांक (+९१) *", "Mobile Number (+91) *", isEnglish)) },
                        placeholder = { Text(AppStrings.tr("१० अंकी मोबाईल क्रमांक", "10-digit mobile number", isEnglish)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = citizenEmail,
                        onValueChange = { citizenEmail = it },
                        label = { Text(AppStrings.tr("ईमेल पत्ता (ऐच्छिक)", "Email Address (Optional)", isEnglish)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Dynamic Ward Dropdown from Firebase wards collection
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (selectedWard.isBlank()) AppStrings.tr("गाव / प्रभाग निवडा...", "Select Village / Ward...", isEnglish) else AppStrings.wardLabel(selectedWard, isEnglish),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(AppStrings.tr("गाव / प्रभाग / परिसर *", "Village / Ward / Area *", isEnglish)) },
                            trailingIcon = {
                                IconButton(onClick = { wardMenuExpanded = true }) {
                                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = AppStrings.tr("प्रभाग निवडा", "Select ward", isEnglish))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { wardMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = wardMenuExpanded,
                            onDismissRequest = { wardMenuExpanded = false }
                        ) {
                            activeWards.forEach { w ->
                                DropdownMenuItem(
                                    text = { Text(AppStrings.wardLabel(w.name, isEnglish), fontSize = 13.5.sp) },
                                    onClick = {
                                        selectedWard = w.name
                                        wardMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Section 4: Location, Title, Description, Photo
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppStrings.tr("४. समस्येचे अचूक ठिकाण व वर्णन", "4. Exact Location & Issue Details", isEnglish), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text(AppStrings.tr("अचूक ठिकाण / लँडमार्क *", "Exact Location / Landmark *", isEnglish)) },
                        placeholder = { Text(AppStrings.tr("उदा. सोनार गल्ली, मारुती मंदिराशेजारी", "Street, lane or nearby landmark", isEnglish)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(AppStrings.tr("तक्रारीचा विषय / शीर्षक *", "Complaint Subject / Title *", isEnglish)) },
                        placeholder = { Text(AppStrings.tr("उदा. मुख्य रस्त्यावरील खड्डे दुरुस्तीबाबत", "Short summary of the issue", isEnglish)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(AppStrings.tr("समस्येचे सविस्तर वर्णन *", "Detailed Description *", isEnglish)) },
                        placeholder = { Text(AppStrings.tr("आपल्या समस्येचे सविस्तर वर्णन मराठीत लिहा...", "Describe your issue in detail...", isEnglish)) },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Photo Picker Box
                    Text(AppStrings.tr("समस्येचे छायाचित्र (ऐच्छिक)", "Issue Photo Attachment (Optional)", isEnglish), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = InkSecondary)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, SoftBorder, RoundedCornerShape(14.dp))
                            .clickable { photoPickerLauncher.launch("image/*") }
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoBase64.isNotEmpty()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                DynamicBase64Image(
                                    base64Data = photoBase64,
                                    contentDescription = AppStrings.tr("निवडलेला फोटो", "Selected image", isEnglish),
                                    isEnglish = isEnglish,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(8.dp))
                                TextButton(onClick = { photoBase64 = "" }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = RedUrgent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(AppStrings.tr("फोटो काढून टाका", "Remove Photo", isEnglish), color = RedUrgent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(SaffronSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(AppStrings.tr("येथे टॅप करून गॅलरीतून फोटो जोडा", "Tap to attach a photo from gallery", isEnglish), color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(AppStrings.tr("PNG किंवा JPG फोटो थेट संलग्न होईल", "PNG or JPG image attaches directly", isEnglish), color = InkMuted, fontSize = 11.5.sp)
                            }
                        }
                    }
                }

                // Submit CTA
                Button(
                    onClick = {
                        errorMsg = ""
                        when {
                            selectedCategory.isBlank() -> errorMsg = AppStrings.tr("कृपया तक्रारीचा प्रवर्ग निवडा.", "Please select a complaint category.", isEnglish)
                            citizenName.trim().isEmpty() -> errorMsg = AppStrings.tr("कृपया आपले पूर्ण नाव प्रविष्ट करा.", "Please enter your full name.", isEnglish)
                            citizenPhone.trim().length < 10 -> errorMsg = AppStrings.tr("कृपया वैध १० अंकी मोबाईल क्रमांक प्रविष्ट करा.", "Please enter a valid 10-digit mobile number.", isEnglish)
                            selectedWard.isBlank() -> errorMsg = AppStrings.tr("कृपया गाव किंवा प्रभाग निवडा.", "Please select your village or ward.", isEnglish)
                            address.trim().isEmpty() -> errorMsg = AppStrings.tr("कृपया समस्येचे अचूक ठिकाण प्रविष्ट करा.", "Please enter the exact location.", isEnglish)
                            title.trim().isEmpty() -> errorMsg = AppStrings.tr("कृपया तक्रारीचा विषय प्रविष्ट करा.", "Please enter a subject title.", isEnglish)
                            description.trim().isEmpty() -> errorMsg = AppStrings.tr("कृपया समस्येचे सविस्तर वर्णन प्रविष्ट करा.", "Please describe the issue.", isEnglish)
                            else -> {
                                submitting = true
                                scope.launch {
                                    val res = viewModel.submitComplaint(
                                        citizenName = citizenName,
                                        citizenPhone = citizenPhone,
                                        citizenEmail = citizenEmail,
                                        category = selectedCategory,
                                        wardVillage = selectedWard,
                                        address = address,
                                        title = title,
                                        description = description,
                                        priority = selectedPriority,
                                        photoBase64 = photoBase64
                                    )
                                    submitting = false
                                    res.onSuccess { created ->
                                        submittedComplaint = created
                                        address = ""
                                        title = ""
                                        description = ""
                                        photoBase64 = ""
                                    }.onFailure { err ->
                                        errorMsg = err.localizedMessage ?: AppStrings.tr("तक्रार नोंदवताना अडचण आली.", "Failed to submit complaint.", isEnglish)
                                    }
                                }
                            }
                        }
                    },
                    enabled = !submitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    if (submitting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.tr("Firebase वर तक्रार नोंदवत आहे...", "Submitting to Firebase...", isEnglish), fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.tr("तक्रार सादर करा (Submit)", "Submit Grievance", isEnglish), fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                    }
                }
            }
        }
    }
}
