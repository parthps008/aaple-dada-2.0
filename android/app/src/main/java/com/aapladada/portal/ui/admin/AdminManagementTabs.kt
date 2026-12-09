package com.aapladada.portal.ui.admin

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aapladada.portal.data.CategoryItem
import com.aapladada.portal.data.PortalConfig
import com.aapladada.portal.data.RemarkTemplate
import com.aapladada.portal.data.WardItem
import com.aapladada.portal.data.WorkItem
import com.aapladada.portal.ui.components.DynamicBase64Image
import com.aapladada.portal.ui.components.EmptyStateCard
import com.aapladada.portal.ui.components.categoryIconFor
import com.aapladada.portal.ui.components.compressUriToBase64
import com.aapladada.portal.ui.theme.EmeraldSoft
import com.aapladada.portal.ui.theme.EmeraldSuccess
import com.aapladada.portal.ui.theme.GoldAccent
import com.aapladada.portal.ui.theme.InkMuted
import com.aapladada.portal.ui.theme.InkPrimary
import com.aapladada.portal.ui.theme.InkSecondary
import com.aapladada.portal.ui.theme.NavyExecutive
import com.aapladada.portal.ui.theme.RedSoft
import com.aapladada.portal.ui.theme.RedUrgent
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.ui.theme.SaffronSoft
import com.aapladada.portal.ui.theme.SoftBorder
import com.aapladada.portal.viewmodel.PortalViewModel
import kotlinx.coroutines.launch

// ----------------- TAB 3: DYNAMIC DADA WORKS CMS -----------------

@Composable
fun AdminWorksCmsTab(viewModel: PortalViewModel) {
    val works by viewModel.works.collectAsState()
    var editingWork by remember { mutableStateOf<WorkItem?>(null) }
    var creatingNew by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("विकासकामे व्यवस्थापन (${works.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                    Text("येथील सर्व बदल थेट नागरिक पोर्टलवर त्वरित दिसतात", fontSize = 12.sp, color = InkMuted)
                }
                Button(
                    onClick = { creatingNew = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("नवीन काम", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (works.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = "कोणतीही विकासकामे नोंदवलेली नाहीत",
                    subtitle = "'नवीन काम' वर क्लिक करून फोटो व माहिती जोडा."
                )
            }
        } else {
            items(works, key = { it.id }) { work ->
                var confirmDel by remember { mutableStateOf(false) }
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SoftBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            DynamicBase64Image(
                                base64Data = work.imageBase64,
                                contentDescription = work.title,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (work.isActive) EmeraldSoft else Color(0xFFF1F5F9))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (work.isActive) "प्रसिद्ध (Active)" else "लपवलेले (Hidden)",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (work.isActive) EmeraldSuccess else InkMuted
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(work.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${work.date} • ${work.location}", fontSize = 11.5.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = { confirmDel = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = RedUrgent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("काढा", color = RedUrgent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { editingWork = work },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyExecutive),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("संपादित करा", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (confirmDel) {
                    AlertDialog(
                        onDismissRequest = { confirmDel = false },
                        containerColor = Color.White,
                        title = { Text("विकासकाम काढायचे का?") },
                        text = { Text("'${work.title}' कायमचे काढून टाकले जाईल.") },
                        confirmButton = {
                            Button(onClick = { confirmDel = false; viewModel.deleteWork(work.id) }, colors = ButtonDefaults.buttonColors(containerColor = RedUrgent)) {
                                Text("हो, काढा")
                            }
                        },
                        dismissButton = { TextButton(onClick = { confirmDel = false }) { Text("रद्द करा") } }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (creatingNew || editingWork != null) {
        WorkEditorDialog(
            initialWork = editingWork,
            nextOrder = works.size + 1,
            onDismiss = { creatingNew = false; editingWork = null },
            onSave = { w ->
                viewModel.saveWork(w) { ok ->
                    if (ok) {
                        creatingNew = false
                        editingWork = null
                    }
                }
            }
        )
    }
}

@Composable
private fun WorkEditorDialog(
    initialWork: WorkItem?,
    nextOrder: Int,
    onDismiss: () -> Unit,
    onSave: (WorkItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(initialWork?.title ?: "") }
    var category by remember { mutableStateOf(initialWork?.category ?: "नागरी सुविधा व स्वच्छता") }
    var filterTag by remember { mutableStateOf(initialWork?.filterTag ?: "नागरी सुविधा") }
    var date by remember { mutableStateOf(initialWork?.date ?: "") }
    var location by remember { mutableStateOf(initialWork?.location ?: "") }
    var impact by remember { mutableStateOf(initialWork?.impact ?: "") }
    var observation by remember { mutableStateOf(initialWork?.observation ?: "") }
    var highlightsRaw by remember { mutableStateOf(initialWork?.highlights?.joinToString("\n") ?: "") }
    var imageBase64 by remember { mutableStateOf(initialWork?.imageBase64 ?: "") }
    var isActive by remember { mutableStateOf(initialWork?.isActive ?: true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = compressUriToBase64(context, uri, maxDim = 900, quality = 76)
                if (b64.isNotEmpty()) imageBase64 = b64
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(if (initialWork == null) "नवीन विकासकाम जोडा" else "विकासकाम संपादित करा", fontWeight = FontWeight.Black, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9))
                        .clickable { picker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageBase64.isNotBlank()) {
                        DynamicBase64Image(
                            base64Data = imageBase64,
                            contentDescription = "Work photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(4.dp))
                            Text("गॅलरीतून फोटो निवडा", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SaffronPrimary)
                        }
                    }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("शीर्षक *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("प्रवर्ग") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = filterTag, onValueChange = { filterTag = it }, label = { Text("फिल्टर टॅग (उदा. नागरी सुविधा)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("दिनांक / महिना (उदा. डिसेंबर २०२६)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("ठिकाण") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = impact, onValueChange = { impact = it }, label = { Text("प्रभाव / आकडेवारी सारांश") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = observation, onValueChange = { observation = it }, label = { Text("सविस्तर मराठी निरीक्षण *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = highlightsRaw, onValueChange = { highlightsRaw = it }, label = { Text("वैशिष्ट्ये (प्रत्येक ओळीवर एक)") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("पोर्टलवर दाखवा (Active)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && observation.isNotBlank()) {
                        onSave(
                            WorkItem(
                                id = initialWork?.id ?: "",
                                title = title,
                                category = category,
                                filterTag = filterTag,
                                image = initialWork?.image ?: "",
                                imageBase64 = imageBase64,
                                date = date,
                                location = location,
                                observation = observation,
                                impact = impact,
                                highlights = highlightsRaw.lines().map { it.trim() }.filter { it.isNotEmpty() },
                                sortOrder = initialWork?.sortOrder ?: nextOrder,
                                isActive = isActive,
                                createdAt = initialWork?.createdAt ?: ""
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
            ) {
                Text("Firebase वर जतन करा", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करा") } }
    )
}

// ----------------- TAB 4: DYNAMIC MASTER DATA & SETTINGS -----------------

private enum class MasterSubTab { CATEGORIES, WARDS, PORTAL_CONFIG, CITIZENS_EMAILS }

@Composable
fun AdminMasterSettingsTab(viewModel: PortalViewModel) {
    var subTab by remember { mutableStateOf(MasterSubTab.CATEGORIES) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-tab selector inside Admin
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                MasterSubTab.CATEGORIES to "प्रवर्ग",
                MasterSubTab.WARDS to "प्रभाग / गावे",
                MasterSubTab.PORTAL_CONFIG to "शेरे व सेटिंग्ज",
                MasterSubTab.CITIZENS_EMAILS to "नागरिक & ईमेल"
            ).forEach { (tab, label) ->
                val sel = subTab == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) SaffronPrimary else Color(0xFFF1F5F9))
                        .clickable { subTab = tab }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(label, color = if (sel) Color.White else InkSecondary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }

        when (subTab) {
            MasterSubTab.CATEGORIES -> CategoriesCrudSection(viewModel)
            MasterSubTab.WARDS -> WardsCrudSection(viewModel)
            MasterSubTab.PORTAL_CONFIG -> PortalConfigAndRemarksSection(viewModel)
            MasterSubTab.CITIZENS_EMAILS -> CitizensAndEmailsSection(viewModel)
        }
    }
}

@Composable
private fun CategoriesCrudSection(viewModel: PortalViewModel) {
    val categories by viewModel.categories.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var iconKey by remember { mutableStateOf("roads") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("डायनॅमिक तक्रार प्रवर्ग (${categories.size})", fontWeight = FontWeight.Black, fontSize = 15.sp)
                Button(
                    onClick = { showAdd = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("प्रवर्ग जोडा", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(categories, key = { it.id }) { cat ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SoftBorder, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(SaffronSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(categoryIconFor(cat.iconKey), contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(cat.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            Text(cat.description, fontSize = 11.5.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = cat.isActive,
                            onCheckedChange = { checked -> viewModel.saveCategory(cat.copy(isActive = checked)) }
                        )
                        IconButton(onClick = { viewModel.deleteCategory(cat.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = RedUrgent)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = Color.White,
            title = { Text("नवीन तक्रार प्रवर्ग जोडा", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("प्रवर्गाचे नाव *") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("संक्षिप्त वर्णन") }, singleLine = true)
                    Text("आयकॉन प्रकार निवडा:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("roads", "water", "municipality", "electricity", "schemes", "sanitation", "other").forEach { key ->
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (iconKey == key) SaffronPrimary else Color(0xFFF1F5F9))
                                    .clickable { iconKey = key },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(categoryIconFor(key), contentDescription = null, tint = if (iconKey == key) Color.White else InkPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            viewModel.saveCategory(CategoryItem(name = name, description = desc, iconKey = iconKey, sortOrder = categories.size + 1, isActive = true)) {
                                name = ""; desc = ""; showAdd = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) { Text("जोडा") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("रद्द") } }
        )
    }
}

@Composable
private fun WardsCrudSection(viewModel: PortalViewModel) {
    val wards by viewModel.wards.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var zone by remember { mutableStateOf("विटा शहर") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("डायनॅमिक प्रभाग व गावे (${wards.size})", fontWeight = FontWeight.Black, fontSize = 15.sp)
                Button(
                    onClick = { showAdd = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("प्रभाग जोडा", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(wards, key = { it.id }) { ward ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SoftBorder, RoundedCornerShape(14.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ward.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (ward.zone.isNotBlank()) Text("विभाग: ${ward.zone}", fontSize = 11.5.sp, color = InkMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = ward.isActive, onCheckedChange = { viewModel.saveWard(ward.copy(isActive = it)) })
                        IconButton(onClick = { viewModel.deleteWard(ward.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = RedUrgent)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = Color.White,
            title = { Text("नवीन गाव / प्रभाग जोडा", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("प्रभाग / गावाचे नाव *") }, singleLine = true)
                    OutlinedTextField(value = zone, onValueChange = { zone = it }, label = { Text("झोन (उदा. विटा शहर / ग्रामीण)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            viewModel.saveWard(WardItem(name = name, zone = zone, sortOrder = wards.size + 1, isActive = true)) {
                                name = ""; showAdd = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) { Text("जोडा") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("रद्द") } }
        )
    }
}

@Composable
private fun PortalConfigAndRemarksSection(viewModel: PortalViewModel) {
    val config by viewModel.portalConfig.collectAsState()
    val templates by viewModel.remarkTemplates.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var cfgState by remember { mutableStateOf(config) }
    var newRemark by remember { mutableStateOf("") }

    LaunchedEffect(config) {
        cfgState = config
    }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = compressUriToBase64(context, uri, maxDim = 512, quality = 85)
                if (b64.isNotEmpty()) cfgState = cfgState.copy(leaderLogoBase64 = b64)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SoftBorder, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("डायनॅमिक पोर्टल व कार्यालय सेटिंग्ज", fontWeight = FontWeight.Black, fontSize = 15.sp)

                    OutlinedButton(onClick = { logoPicker.launch("image/*") }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("लोकनेते लोगो / फोटो बदला", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(value = cfgState.appName, onValueChange = { cfgState = cfgState.copy(appName = it) }, label = { Text("पोर्टल नाव") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cfgState.appSubtitle, onValueChange = { cfgState = cfgState.copy(appSubtitle = it) }, label = { Text("उपशीर्षक") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cfgState.leaderName, onValueChange = { cfgState = cfgState.copy(leaderName = it) }, label = { Text("लोकनेते नाव") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cfgState.leaderOffice, onValueChange = { cfgState = cfgState.copy(leaderOffice = it) }, label = { Text("कार्यालय पत्ता") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cfgState.leaderQuote, onValueChange = { cfgState = cfgState.copy(leaderQuote = it) }, label = { Text("जनसंपर्क संदेश") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cfgState.helpline2, onValueChange = { cfgState = cfgState.copy(helpline2 = it) }, label = { Text("हेल्पलाईन मोबाईल नंबर") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cfgState.officeEmail, onValueChange = { cfgState = cfgState.copy(officeEmail = it) }, label = { Text("कार्यालयीन ईमेल (सूचना)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cfgState.backendApiUrl, onValueChange = { cfgState = cfgState.copy(backendApiUrl = it) }, label = { Text("ईमेल सर्व्हर URL (ऐच्छिक Render URL)") }, placeholder = { Text("https://your-app.onrender.com") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = cfgState.roadKmMetric, onValueChange = { cfgState = cfgState.copy(roadKmMetric = it) }, label = { Text("रस्ते आकडा") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = cfgState.villagesMetric, onValueChange = { cfgState = cfgState.copy(villagesMetric = it) }, label = { Text("गावे आकडा") }, modifier = Modifier.weight(1f))
                    }

                    Button(
                        onClick = { viewModel.savePortalConfig(cfgState) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("सेटिंग्ज Firebase वर जतन करा", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Dynamic Remark Templates CRUD
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SoftBorder, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("तयार निवारण शेरे (Quick Remarks)", fontWeight = FontWeight.Black, fontSize = 14.5.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newRemark,
                            onValueChange = { newRemark = it },
                            label = { Text("नवीन शेरा मजकूर") },
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (newRemark.isNotBlank()) {
                                    viewModel.saveRemarkTemplate(RemarkTemplate(text = newRemark, sortOrder = templates.size + 1)) {
                                        newRemark = ""
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyExecutive),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("जोडा") }
                    }

                    templates.forEach { tpl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF8FAFC))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tpl.text, fontSize = 12.sp, color = InkSecondary, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.deleteRemarkTemplate(tpl.id) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = RedUrgent, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SoftBorder, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("अ‍ॅप कॅश व स्थानिक डेटा व्यवस्थापन", fontWeight = FontWeight.Black, fontSize = 14.5.sp)
                    Text(
                        "अ‍ॅपमधील जुना ऑफलाईन कॅश, तात्पुरत्या प्रतिमा व लॉगिन सत्रे साफ करण्यासाठी खालील बटण वापरा (Firebase डेटा सुरक्षित राहील).",
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                    OutlinedButton(
                        onClick = { viewModel.clearLocalAppData(context) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = RedUrgent)
                        Spacer(Modifier.width(6.dp))
                        Text("अ‍ॅप कॅश व सत्रे साफ करा (Clear App)", color = RedUrgent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun CitizensAndEmailsSection(viewModel: PortalViewModel) {
    val users by viewModel.users.collectAsState()
    val complaints by viewModel.complaints.collectAsState()
    val smtpLogs by viewModel.smtpLogs.collectAsState()

    val citizens = remember(users) { users.filter { it.role != "admin" } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Text("नोंदणीकृत नागरिक (${citizens.size})", fontWeight = FontWeight.Black, fontSize = 15.sp)
        }

        items(citizens, key = { it.id }) { u ->
            val userComps = complaints.count { it.citizenPhone == u.mobile }
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SoftBorder, RoundedCornerShape(14.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(u.fullName, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            Text("${u.mobile} • ${u.wardVillage}", fontSize = 11.5.sp, color = InkMuted)
                        }
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(SaffronSoft).padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("$userComps तक्रारी", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("ईमेल व सूचना लॉग्स (${smtpLogs.size})", fontWeight = FontWeight.Black, fontSize = 15.sp)
        }

        items(smtpLogs, key = { it.id }) { log ->
            val delivered = log.status.contains("DELIVERED")
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SoftBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("#${log.complaintId}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            text = if (delivered) "ईमेल पाठवला" else "Firebase आउटबॉक्स",
                            color = if (delivered) EmeraldSuccess else InkMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (delivered) EmeraldSoft else Color(0xFFF1F5F9))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(log.subject, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = InkMuted, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${log.recipient} • ${log.createdAt}", fontSize = 11.sp, color = InkMuted)
                        }
                        TextButton(onClick = { viewModel.resendEmail(log.complaintId) }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("पुन्हा पाठवा", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
