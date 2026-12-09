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
                    viewModel.showToast("फोटो प्रक्रिया करताना अडचण आली.")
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
                    "तक्रार यशस्वीरित्या नोंदवली!",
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
                            Text("तक्रार टोकन क्रमांक (Token ID)", fontSize = 11.sp, color = SaffronDark, fontWeight = FontWeight.Bold)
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
                        text = "आपली तक्रार थेट Firebase क्लाऊड डेटाबेसवर नोंदवली गेली असून कार्यालयाच्या प्रशासकीय कक्षात पाठवली आहे. काम पूर्ण झाल्यावर 'निकाली काढली (Done)' शेरा येथे दिसेल.",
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
                    Text("माझ्या तक्रारी पहा", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            },
            dismissButton = {
                TextButton(onClick = { submittedComplaint = null }) {
                    Text("नवीन तक्रार करा", color = InkSecondary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Dynamic Leader & Helpline Banner (Loaded cleanly from Firestore portal_config)
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SoftBorder, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DynamicBase64Image(
                        base64Data = config.leaderLogoBase64,
                        contentDescription = config.leaderName,
                        fallbackRes = R.drawable.ic_dada_logo,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .border(2.dp, SaffronPrimary, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(SaffronSoft)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = config.leaderTitle.ifBlank { "जनसंपर्क कार्यालय" },
                                fontSize = 11.sp,
                                color = SaffronDark,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = config.leaderName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = InkPrimary
                        )
                        Text(
                            text = config.leaderOffice,
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                    }
                }

                if (config.leaderQuote.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "\"${config.leaderQuote}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC))
                            .padding(10.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldSoft)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${config.responseSlaLabel} तत्परता • ${config.transparencyLabel} पारदर्शक",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSuccess,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (config.helpline2.isNotBlank() || config.helpline1.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                dialPhoneNumber(context, config.helpline2.ifBlank { config.helpline1 })
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("संपर्क", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SaffronPrimary)
                        }
                    }
                }
            }
        }

        // Quick Sign-in Tip if guest
        if (citizenUser == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyExecutive)
                    .clickable { onRequireLogin() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "नागरिक खाते लॉगिन / नवीन नोंदणी करा",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        "लॉगिन केल्यास सर्व माहिती आपोआप भरली जाते आणि ट्रॅकिंग सोपे होते.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.5.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SaffronPrimary)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("लॉगिन", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2. Complaint Submission Structured Card
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SoftBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("नागरी तक्रार अर्ज", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("समस्या व तक्रार नोंदणी फॉर्म", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Text("कृपया खालील सर्व तपशील अचूक भरा", fontSize = 12.5.sp, color = InkMuted)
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
                    Text("१. तक्रारीचा प्रवर्ग निवडा *", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkPrimary)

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
                                            .padding(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(catColor.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = categoryIconFor(cat.iconKey),
                                                contentDescription = null,
                                                tint = catColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = cat.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = if (isSelected) SaffronDark else InkPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (cat.description.isNotBlank()) {
                                            Text(
                                                text = cat.description,
                                                fontSize = 10.5.sp,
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
                    Text("२. तक्रारीचे प्राधान्य", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkPrimary)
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
                                    text = label,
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
                        Text("३. तक्रारदाराचा संपर्क तपशील", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    OutlinedTextField(
                        value = citizenName,
                        onValueChange = { citizenName = it },
                        label = { Text("पूर्ण नाव *") },
                        placeholder = { Text("उदा. रमेश तुकाराम पाटील") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = citizenPhone,
                        onValueChange = { input -> citizenPhone = input.filter { it.isDigit() }.take(10) },
                        label = { Text("मोबाईल क्रमांक (+९१) *") },
                        placeholder = { Text("१० अंकी मोबाईल क्रमांक") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = citizenEmail,
                        onValueChange = { citizenEmail = it },
                        label = { Text("ईमेल पत्ता (ऐच्छिक)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Dynamic Ward Dropdown from Firebase wards collection
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedWard.ifBlank { "गाव / प्रभाग निवडा..." },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("गाव / प्रभाग / परिसर *") },
                            trailingIcon = {
                                IconButton(onClick = { wardMenuExpanded = true }) {
                                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = "प्रभाग निवडा")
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
                                    text = { Text(w.name, fontSize = 13.5.sp) },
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
                        Text("४. समस्येचे अचूक ठिकाण व वर्णन", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("अचूक ठिकाण / लँडमार्क *") },
                        placeholder = { Text("उदा. सोनार गल्ली, मारुती मंदिराशेजारी") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("तक्रारीचा विषय / शीर्षक *") },
                        placeholder = { Text("उदा. मुख्य रस्त्यावरील खड्डे दुरुस्तीबाबत") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("समस्येचे सविस्तर वर्णन *") },
                        placeholder = { Text("आपल्या समस्येचे सविस्तर वर्णन मराठीत लिहा...") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Photo Picker Box
                    Text("समस्येचे छायाचित्र (ऐच्छिक)", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = InkSecondary)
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
                                    contentDescription = "निवडलेला फोटो",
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
                                    Text("फोटो काढून टाका", color = RedUrgent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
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
                                Text("येथे टॅप करून गॅलरीतून फोटो जोडा", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("PNG किंवा JPG फोटो थेट संलग्न होईल", color = InkMuted, fontSize = 11.5.sp)
                            }
                        }
                    }
                }

                // Submit CTA
                Button(
                    onClick = {
                        errorMsg = ""
                        when {
                            selectedCategory.isBlank() -> errorMsg = "कृपया तक्रारीचा प्रवर्ग निवडा."
                            citizenName.trim().isEmpty() -> errorMsg = "कृपया आपले पूर्ण नाव प्रविष्ट करा."
                            citizenPhone.trim().length < 10 -> errorMsg = "कृपया वैध १० अंकी मोबाईल क्रमांक प्रविष्ट करा."
                            selectedWard.isBlank() -> errorMsg = "कृपया गाव किंवा प्रभाग निवडा."
                            address.trim().isEmpty() -> errorMsg = "कृपया समस्येचे अचूक ठिकाण प्रविष्ट करा."
                            title.trim().isEmpty() -> errorMsg = "कृपया तक्रारीचा विषय प्रविष्ट करा."
                            description.trim().isEmpty() -> errorMsg = "कृपया समस्येचे सविस्तर वर्णन प्रविष्ट करा."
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
                                        errorMsg = err.localizedMessage ?: "तक्रार नोंदवताना अडचण आली."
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
                        Text("Firebase वर तक्रार नोंदवत आहे...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("तक्रार सादर करा (Submit)", fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }
}
