package com.aapladada.portal.ui.admin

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.aapladada.portal.data.AdminTab
import com.aapladada.portal.data.AdminTaskItem
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.data.ComplaintItem
import com.aapladada.portal.data.ExcelExportResult
import com.aapladada.portal.data.ExcelExporter
import com.aapladada.portal.ui.components.CompactBottomBar
import com.aapladada.portal.ui.components.CompactNavTab
import com.aapladada.portal.ui.components.DynamicBase64Image
import com.aapladada.portal.ui.components.EmptyStateCard
import com.aapladada.portal.ui.components.FullscreenPhotoDialog
import com.aapladada.portal.ui.components.LanguageToggleCornerPill
import com.aapladada.portal.ui.components.PriorityBadge
import com.aapladada.portal.ui.components.StatusBadge
import com.aapladada.portal.ui.components.dialPhoneNumber
import com.aapladada.portal.ui.theme.AmberSoft
import com.aapladada.portal.ui.theme.AmberWarning
import com.aapladada.portal.ui.theme.BlueInfo
import com.aapladada.portal.ui.theme.BlueSoft
import com.aapladada.portal.ui.theme.EmeraldBorder
import com.aapladada.portal.ui.theme.EmeraldSoft
import com.aapladada.portal.ui.theme.EmeraldSuccess
import com.aapladada.portal.ui.theme.GoldAccent
import com.aapladada.portal.ui.theme.InkMuted
import com.aapladada.portal.ui.theme.InkPrimary
import com.aapladada.portal.ui.theme.InkSecondary
import com.aapladada.portal.ui.theme.NavyCard
import com.aapladada.portal.ui.theme.NavyExecutive
import com.aapladada.portal.ui.theme.RedSoft
import com.aapladada.portal.ui.theme.RedUrgent
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.ui.theme.SaffronSoft
import com.aapladada.portal.ui.theme.SoftBorder
import com.aapladada.portal.ui.theme.WarmSurfaceBg
import com.aapladada.portal.viewmodel.PortalViewModel
import kotlinx.coroutines.launch

/**
 * COMPLETELY SEPARATED Admin Portal Workspace.
 * Does NOT include any citizen complaint filing tabs or citizen-only chrome.
 */
@Composable
fun AdminPortalScreen(viewModel: PortalViewModel) {
    val activeTab by viewModel.adminTab.collectAsState()
    val adminUser by viewModel.adminUser.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    Scaffold(
        containerColor = WarmSurfaceBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = NavyExecutive,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(GoldAccent.copy(alpha = 0.16f))
                                .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = AppStrings.tr("प्रशासकीय नियंत्रण कक्ष", "Admin Control Room", isEnglish),
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = AppStrings.workTextLabel(adminUser?.fullName ?: AppStrings.tr("कार्यालय प्रमुख", "Office Admin", isEnglish), isEnglish),
                                color = GoldAccent,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable { viewModel.returnToCitizenPortal() }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(AppStrings.tr("पोर्टल", "Home", isEnglish), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Corner Language Switcher inside Admin Portal
                        LanguageToggleCornerPill(
                            isEnglish = isEnglish,
                            onToggle = { viewModel.toggleLanguage() },
                            darkMode = true
                        )

                        IconButton(
                            onClick = { viewModel.logoutAdmin() },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(RedUrgent.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = AppStrings.tr("प्रशासक लॉगआउट", "Admin Logout", isEnglish),
                                tint = Color(0xFFFCA5A5),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            CompactBottomBar(
                items = listOf(
                    CompactNavTab(AdminTab.DASHBOARD_TASKS, AppStrings.tr("कार्ये & कक्ष", "Tasks Hub", isEnglish), Icons.AutoMirrored.Rounded.Assignment),
                    CompactNavTab(AdminTab.COMPLAINTS, AppStrings.tr("तक्रारी", "Grievances", isEnglish), Icons.Rounded.Inbox),
                    CompactNavTab(AdminTab.WORKS_CMS, AppStrings.tr("विकासकामे", "Works", isEnglish), Icons.Rounded.WorkspacePremium),
                    CompactNavTab(AdminTab.MASTER_SETTINGS, AppStrings.tr("डेटा & सेटिंग्ज", "Settings", isEnglish), Icons.Rounded.Settings)
                ),
                selectedKey = activeTab,
                onSelect = { viewModel.selectAdminTab(it) },
                containerColor = NavyExecutive,
                dividerColor = Color(0xFF1E293B),
                selectedBg = GoldAccent.copy(alpha = 0.16f),
                selectedIconColor = GoldAccent,
                selectedTextColor = GoldAccent,
                unselectedColor = Color(0xFF94A3B8)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (activeTab) {
                AdminTab.DASHBOARD_TASKS -> AdminDashboardTasksTab(viewModel = viewModel)
                AdminTab.COMPLAINTS -> AdminComplaintsTab(viewModel = viewModel)
                AdminTab.WORKS_CMS -> AdminWorksCmsTab(viewModel = viewModel)
                AdminTab.MASTER_SETTINGS -> AdminMasterSettingsTab(viewModel = viewModel)
            }
        }
    }
}

// ----------------- TAB 1: DASHBOARD & ADMIN TASKS HUB -----------------

@Composable
fun AdminDashboardTasksTab(viewModel: PortalViewModel) {
    val complaints by viewModel.complaints.collectAsState()
    val tasks by viewModel.adminTasks.collectAsState()
    val wards by viewModel.wards.collectAsState()
    val works by viewModel.works.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    var taskFilter by remember { mutableStateOf("सर्व") }
    var editingTask by remember { mutableStateOf<AdminTaskItem?>(null) }
    var creatingNewTask by remember { mutableStateOf(false) }

    val totalComplaints = complaints.size
    val pendingComplaints = complaints.count { it.status == "प्रलंबित" }
    val inProgressComplaints = complaints.count { it.status == "कार्य प्रगतीपथावर" || it.status == "तपासणी सुरू" }
    val resolvedComplaints = complaints.count { it.status == "निकाली काढली" }
    val resolutionRate = if (totalComplaints > 0) (resolvedComplaints * 100f / totalComplaints) else 0f

    val filteredTasks = remember(tasks, taskFilter) {
        if (taskFilter == "सर्व") tasks else tasks.filter { it.status == taskFilter }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(10.dp))
                // Executive KPI Overview Card
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(AppStrings.tr("प्रशासकीय कार्यप्रगती व आढावा", "Admin Operations & Progress", isEnglish), color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                Text(AppStrings.tr("Firebase Live Synchronization सक्रिय", "Firebase Live Sync Active", isEnglish), color = EmeraldSuccess, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "${resolutionRate.toInt()}% ${AppStrings.tr("पूर्ण", "Done", isEnglish)}",
                                color = GoldAccent,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (resolutionRate / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = EmeraldSuccess,
                            trackColor = Color.White.copy(alpha = 0.14f)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminStatTile(AppStrings.tr("एकूण तक्रारी", "Total", isEnglish), "$totalComplaints", Color.White, Modifier.weight(1f))
                            AdminStatTile(AppStrings.tr("प्रलंबित", "Pending", isEnglish), "$pendingComplaints", GoldAccent, Modifier.weight(1f))
                            AdminStatTile(AppStrings.tr("सुरू", "Active", isEnglish), "$inProgressComplaints", Color(0xFF60A5FA), Modifier.weight(1f))
                            AdminStatTile(AppStrings.tr("निकाली", "Resolved", isEnglish), "$resolvedComplaints", Color(0xFF34D399), Modifier.weight(1f))
                        }

                        // Quick Jump Shortcuts for Admin Aspects
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuickAdminJump(
                                label = AppStrings.tr("तक्रारी पहा ($pendingComplaints नवीन)", "View Issues ($pendingComplaints new)", isEnglish),
                                onClick = { viewModel.selectAdminTab(AdminTab.COMPLAINTS) },
                                modifier = Modifier.weight(1f)
                            )
                            QuickAdminJump(
                                label = AppStrings.tr("विकासकामे (${works.size})", "Works (${works.size})", isEnglish),
                                onClick = { viewModel.selectAdminTab(AdminTab.WORKS_CMS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Tasks Header & Filter
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(AppStrings.tr("प्रशासकीय कार्ये व जबाबदाऱ्या (${tasks.size})", "Admin Tasks & Assignments (${tasks.size})", isEnglish), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                        Text(AppStrings.tr("कार्यालयीन टीम व प्रभाग प्रमुखांची सर्व कामे", "Office team & ward coordinator duties", isEnglish), fontSize = 12.sp, color = InkMuted)
                    }
                    Button(
                        onClick = { creatingNewTask = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(AppStrings.tr("नवीन कार्य", "New Task", isEnglish), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("सर्व", "प्रलंबित", "सुरू आहे", "पूर्ण").forEach { st ->
                        val isSel = taskFilter == st
                        val label = if (st == "सर्व") AppStrings.tr("सर्व", "All", isEnglish) else AppStrings.statusLabel(st, isEnglish)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSel) NavyExecutive else Color.White)
                                .border(1.dp, if (isSel) NavyExecutive else SoftBorder, RoundedCornerShape(12.dp))
                                .clickable { taskFilter = st }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (isSel) GoldAccent else InkSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.AssignmentTurnedIn,
                        title = AppStrings.tr("कोणतेही प्रलंबित कार्य नाही", "No Admin Tasks Found", isEnglish),
                        subtitle = AppStrings.tr("'नवीन कार्य' बटनावर क्लिक करून काम नेमू शकता किंवा तक्रारी मधून कार्य तयार करू शकता.", "Tap 'New Task' to create a task or assign directly from grievances.", isEnglish)
                    )
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    AdminTaskCard(
                        task = task,
                        isEnglish = isEnglish,
                        onEdit = { editingTask = task },
                        onToggleStatus = { nextStatus -> viewModel.updateTaskStatus(task.id, nextStatus) },
                        onDelete = { viewModel.deleteAdminTask(task.id) },
                        onJumpComplaint = {
                            viewModel.selectAdminTab(AdminTab.COMPLAINTS)
                        }
                    )
                }
            }

            item { Spacer(Modifier.height(64.dp)) }
        }

        FloatingActionButton(
            onClick = { creatingNewTask = true },
            containerColor = SaffronPrimary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Rounded.AddTask, contentDescription = AppStrings.tr("नवीन कार्य जोडा", "Add new task", isEnglish))
        }
    }

    if (creatingNewTask || editingTask != null) {
        AdminTaskFormDialog(
            initialTask = editingTask,
            wards = wards.map { it.name },
            isEnglish = isEnglish,
            onDismiss = {
                creatingNewTask = false
                editingTask = null
            },
            onSave = { item ->
                viewModel.saveAdminTask(item) { ok ->
                    if (ok) {
                        creatingNewTask = false
                        editingTask = null
                    }
                }
            }
        )
    }
}

@Composable
private fun AdminStatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontWeight = FontWeight.Black, fontSize = 18.sp)
        Text(label, color = Color(0xFFCBD5E1), fontSize = 10.5.sp, maxLines = 1)
    }
}

@Composable
private fun QuickAdminJump(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(1.dp, GoldAccent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 9.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AdminTaskCard(
    task: AdminTaskItem,
    isEnglish: Boolean,
    onEdit: () -> Unit,
    onToggleStatus: (String) -> Unit,
    onDelete: () -> Unit,
    onJumpComplaint: () -> Unit
) {
    val isDone = task.status == "पूर्ण"
    val nextStatus = when (task.status) {
        "प्रलंबित" -> "सुरू आहे"
        "सुरू आहे" -> "पूर्ण"
        else -> "प्रलंबित"
    }
    var confirmDelete by remember { mutableStateOf(false) }

    Surface(
        color = if (isDone) Color(0xFFF6FEF9) else Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (isDone) EmeraldBorder else SoftBorder, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = task.id,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyExecutive,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE2E8F0))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                    PriorityBadge(task.priority, isEnglish = isEnglish)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            when (task.status) {
                                "पूर्ण" -> EmeraldSoft
                                "सुरू आहे" -> AmberSoft
                                else -> BlueSoft
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = AppStrings.statusLabel(task.status, isEnglish),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (task.status) {
                            "पूर्ण" -> EmeraldSuccess
                            "सुरू आहे" -> AmberWarning
                            else -> BlueInfo
                        }
                    )
                }
            }

            Text(task.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = InkPrimary)
            if (task.description.isNotBlank()) {
                Text(task.description, fontSize = 12.5.sp, color = InkSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (task.assignedWorker.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("${AppStrings.tr("जबाबदारी", "Assigned", isEnglish)}: ${AppStrings.workTextLabel(task.assignedWorker, isEnglish)}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (task.wardVillage.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = InkMuted, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(AppStrings.wardLabel(task.wardVillage, isEnglish), fontSize = 12.sp, color = InkMuted)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = InkMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("${AppStrings.tr("अंतिम मुदत", "Due", isEnglish)}: ${task.dueDate}", fontSize = 11.5.sp, color = InkMuted)
                    if (task.linkedComplaintId.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "• #${task.linkedComplaintId}",
                            color = SaffronPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.clickable { onJumpComplaint() }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = AppStrings.tr("संपादित करा", "Edit", isEnglish), tint = InkSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { confirmDelete = true }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = AppStrings.tr("हटवा", "Delete", isEnglish), tint = RedUrgent, modifier = Modifier.size(18.dp))
                    }
                }

                Button(
                    onClick = { onToggleStatus(nextStatus) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDone) Color(0xFFE2E8F0) else EmeraldSuccess,
                        contentColor = if (isDone) InkPrimary else Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = AppStrings.taskActionLabel(task.status, isEnglish),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = Color.White,
            title = { Text(AppStrings.tr("कार्य काढून टाकायचे का?", "Delete Admin Task?", isEnglish)) },
            text = { Text(AppStrings.tr("'${task.title}' कायमचे काढून टाकले जाईल.", "'${task.title}' will be permanently removed.", isEnglish)) },
            confirmButton = {
                Button(
                    onClick = { confirmDelete = false; onDelete() },
                    colors = ButtonDefaults.buttonColors(containerColor = RedUrgent)
                ) { Text(AppStrings.tr("हो, काढा", "Delete", isEnglish)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(AppStrings.tr("रद्द करा", "Cancel", isEnglish)) }
            }
        )
    }
}

@Composable
private fun AdminTaskFormDialog(
    initialTask: AdminTaskItem?,
    wards: List<String>,
    isEnglish: Boolean,
    onDismiss: () -> Unit,
    onSave: (AdminTaskItem) -> Unit
) {
    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var desc by remember { mutableStateOf(initialTask?.description ?: "") }
    var worker by remember { mutableStateOf(initialTask?.assignedWorker ?: "प्रभाग प्रमुख (विटा टीम)") }
    var ward by remember { mutableStateOf(initialTask?.wardVillage ?: (wards.firstOrNull() ?: "")) }
    var dueDate by remember { mutableStateOf(initialTask?.dueDate ?: "") }
    var priority by remember { mutableStateOf(initialTask?.priority ?: "सर्वसाधारण") }
    var status by remember { mutableStateOf(initialTask?.status ?: "प्रलंबित") }
    var wardExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                if (initialTask == null) AppStrings.tr("नवीन प्रशासकीय कार्य जोडा", "Add Admin Task", isEnglish) else AppStrings.tr("कार्य अद्ययावत करा", "Update Task", isEnglish),
                fontWeight = FontWeight.Black,
                fontSize = 17.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(AppStrings.tr("कार्याचा विषय *", "Task Title *", isEnglish)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text(AppStrings.tr("तपशील", "Description", isEnglish)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = worker,
                    onValueChange = { worker = it },
                    label = { Text(AppStrings.tr("जबाबदार अधिकारी / कार्यकर्ता", "Assigned Worker / Lead", isEnglish)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = AppStrings.wardLabel(ward, isEnglish),
                        onValueChange = { ward = it },
                        label = { Text(AppStrings.tr("प्रभाग / गाव", "Ward / Village", isEnglish)) },
                        trailingIcon = {
                            IconButton(onClick = { wardExpanded = true }) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(expanded = wardExpanded, onDismissRequest = { wardExpanded = false }) {
                        wards.forEach { w ->
                            DropdownMenuItem(text = { Text(AppStrings.wardLabel(w, isEnglish), fontSize = 12.5.sp) }, onClick = { ward = w; wardExpanded = false })
                        }
                    }
                }
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text(AppStrings.tr("मुदत तारीख (YYYY-MM-DD)", "Due Date (YYYY-MM-DD)", isEnglish)) },
                    placeholder = { Text("2026-12-15") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("प्रलंबित", "सुरू आहे", "पूर्ण").forEach { st ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (status == st) NavyExecutive else Color(0xFFF1F5F9))
                                .clickable { status = st }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(AppStrings.statusLabel(st, isEnglish), color = if (status == st) GoldAccent else InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            AdminTaskItem(
                                id = initialTask?.id ?: "",
                                title = title,
                                description = desc,
                                linkedComplaintId = initialTask?.linkedComplaintId ?: "",
                                wardVillage = ward,
                                assignedWorker = worker,
                                dueDate = dueDate,
                                priority = priority,
                                status = status,
                                createdAt = initialTask?.createdAt ?: ""
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
            ) {
                Text(AppStrings.tr("जतन करा", "Save", isEnglish), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.tr("रद्द करा", "Cancel", isEnglish)) }
        }
    )
}

// ----------------- TAB 2: COMPLAINTS ACTION CENTER -----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminComplaintsTab(viewModel: PortalViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val complaints by viewModel.complaints.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val templates by viewModel.remarkTemplates.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("सर्व") }
    var categoryFilter by remember { mutableStateOf("सर्व") }
    var editingComplaint by remember { mutableStateOf<ComplaintItem?>(null) }
    var deletingComplaint by remember { mutableStateOf<ComplaintItem?>(null) }
    var previewPhoto by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportingExcel by remember { mutableStateOf(false) }
    var readyExport by remember { mutableStateOf<ExcelExportResult?>(null) }

    val completedComplaints = remember(complaints) {
        complaints.filter { it.status == "निकाली काढली" }
    }

    val filtered = remember(complaints, searchQuery, statusFilter, categoryFilter) {
        val q = searchQuery.trim().lowercase()
        complaints.filter { c ->
            val stOk = statusFilter == "सर्व" || c.status == statusFilter
            val catOk = categoryFilter == "सर्व" || c.category == categoryFilter
            val qOk = q.isEmpty() ||
                c.id.lowercase().contains(q) ||
                c.citizenName.lowercase().contains(q) ||
                c.citizenPhone.contains(q) ||
                c.title.lowercase().contains(q) ||
                c.wardVillage.lowercase().contains(q)
            stOk && catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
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
                        Text(
                            text = AppStrings.tr("नागरी तक्रार निवारण कक्ष (${filtered.size})", "Citizen Grievances Queue (${filtered.size})", isEnglish),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldSuccess)
                                .clickable { showExportDialog = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.TableView, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = AppStrings.tr("Excel निर्यात", "Export Excel", isEnglish),
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(AppStrings.tr("तक्रार क्र., नाव, फोन किंवा विषय शोधा...", "Search token, name, mobile, or subject...", isEnglish)) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("सर्व", "प्रलंबित", "तपासणी सुरू", "कार्य प्रगतीपथावर", "निकाली काढली").forEach { st ->
                            val isSel = statusFilter == st
                            val label = if (st == "सर्व") AppStrings.tr("सर्व", "All", isEnglish) else AppStrings.statusLabel(st, isEnglish)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) SaffronPrimary else Color(0xFFF1F5F9))
                                    .clickable { statusFilter = st }
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                            ) {
                                Text(label, color = if (isSel) Color.White else InkSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (listOf("सर्व") + categories.map { it.name }).forEach { cat ->
                            val isSel = categoryFilter == cat
                            val catLabel = if (cat == "सर्व") AppStrings.tr("सर्व", "All Categories", isEnglish) else AppStrings.categoryLabel(cat, isEnglish)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) NavyExecutive else Color(0xFFF8FAFC))
                                    .border(1.dp, SoftBorder, RoundedCornerShape(10.dp))
                                    .clickable { categoryFilter = cat }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(catLabel, color = if (isSel) GoldAccent else InkMuted, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Inbox,
                    title = AppStrings.tr("कोणतीही तक्रार सापडली नाही", "No Complaints Found", isEnglish),
                    subtitle = AppStrings.tr("निवडलेले फिल्टर तपासा.", "Check your search or status filter.", isEnglish)
                )
            }
        } else {
            items(filtered, key = { it.id }) { comp ->
                AdminComplaintCard(
                    complaint = comp,
                    isEnglish = isEnglish,
                    onCall = { dialPhoneNumber(context, comp.citizenPhone) },
                    onViewPhoto = { previewPhoto = comp.photoBase64 to "#${comp.id} - ${comp.title}" },
                    onCreateTask = {
                        viewModel.saveAdminTask(
                            AdminTaskItem(
                                id = "TASK-${comp.id}",
                                title = "तक्रार निवारण: ${comp.title}",
                                description = "${comp.wardVillage} (${comp.address}) — ${comp.description}",
                                linkedComplaintId = comp.id,
                                wardVillage = comp.wardVillage,
                                assignedWorker = comp.assignedTo.ifBlank { "प्रभाग प्रमुख (विटा टीम)" },
                                priority = comp.priority,
                                status = "प्रलंबित"
                            )
                        )
                    },
                    onUpdateStatus = { editingComplaint = comp },
                    onDelete = { deletingComplaint = comp }
                )
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }

    // Export to Excel Options Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { if (!exportingExcel) showExportDialog = false },
            containerColor = Color.White,
            icon = {
                Icon(Icons.Rounded.TableView, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(30.dp))
            },
            title = {
                Text(
                    AppStrings.tr("Excel (.xlsx) अहवाल निर्यात", "Export to Excel (.xlsx)", isEnglish),
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        AppStrings.tr(
                            "नागरिकांची तक्रार माहिती थेट Microsoft Excel (.xlsx) फॉरमॅटमध्ये डाउनलोड व शेअर करण्यासाठी निवडा:",
                            "Choose which citizen records to export directly into Microsoft Excel (.xlsx):",
                            isEnglish
                        ),
                        fontSize = 12.5.sp,
                        color = InkSecondary
                    )
                    Button(
                        onClick = {
                            exportingExcel = true
                            scope.launch {
                                val res = ExcelExporter.exportComplaintsToXlsx(
                                    context = context,
                                    complaints = completedComplaints,
                                    sheetTitle = "Completed_Users",
                                    filePrefix = "AaplaDada_Completed",
                                    isEnglish = isEnglish
                                )
                                exportingExcel = false
                                showExportDialog = false
                                res.onSuccess { readyExport = it }
                                    .onFailure { err ->
                                        viewModel.showToast(err.localizedMessage ?: "Export failed")
                                    }
                            }
                        },
                        enabled = !exportingExcel && completedComplaints.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            AppStrings.tr(
                                "निकाली / पूर्ण झालेले (${completedComplaints.size})",
                                "Export Completed Users (${completedComplaints.size})",
                                isEnglish
                            ),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }

                    Button(
                        onClick = {
                            exportingExcel = true
                            scope.launch {
                                val res = ExcelExporter.exportComplaintsToXlsx(
                                    context = context,
                                    complaints = filtered,
                                    sheetTitle = "Filtered_Grievances",
                                    filePrefix = "AaplaDada_Filtered",
                                    isEnglish = isEnglish
                                )
                                exportingExcel = false
                                showExportDialog = false
                                res.onSuccess { readyExport = it }
                                    .onFailure { err ->
                                        viewModel.showToast(err.localizedMessage ?: "Export failed")
                                    }
                            }
                        },
                        enabled = !exportingExcel && filtered.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyExecutive),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp), tint = GoldAccent)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            AppStrings.tr(
                                "सध्याची फिल्टर यादी (${filtered.size})",
                                "Export Current List (${filtered.size})",
                                isEnglish
                            ),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = GoldAccent
                        )
                    }

                    if (filtered.size != complaints.size) {
                        OutlinedButton(
                            onClick = {
                                exportingExcel = true
                                scope.launch {
                                    val res = ExcelExporter.exportComplaintsToXlsx(
                                        context = context,
                                        complaints = complaints,
                                        sheetTitle = "All_Grievances",
                                        filePrefix = "AaplaDada_All",
                                        isEnglish = isEnglish
                                    )
                                    exportingExcel = false
                                    showExportDialog = false
                                    res.onSuccess { readyExport = it }
                                        .onFailure { err ->
                                            viewModel.showToast(err.localizedMessage ?: "Export failed")
                                        }
                                }
                            },
                            enabled = !exportingExcel && complaints.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                AppStrings.tr(
                                    "सर्व एकूण तक्रारी (${complaints.size})",
                                    "Export All Grievances (${complaints.size})",
                                    isEnglish
                                ),
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { if (!exportingExcel) showExportDialog = false },
                    enabled = !exportingExcel
                ) {
                    Text(AppStrings.tr("बंद करा", "Close", isEnglish))
                }
            }
        )
    }

    // Ready Excel Result Dialog (Open or Share)
    readyExport?.let { exportRes ->
        AlertDialog(
            onDismissRequest = { readyExport = null },
            containerColor = Color.White,
            icon = {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(32.dp))
            },
            title = {
                Text(
                    AppStrings.tr("Excel फाईल तयार आहे!", "Excel File Ready!", isEnglish),
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        exportRes.fileName,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = NavyExecutive
                    )
                    Text(
                        AppStrings.tr(
                            "एकूण ${exportRes.rowCount} नोंदी Microsoft Excel (.xlsx) मध्ये निर्यात केल्या आहेत.",
                            "Exported ${exportRes.rowCount} citizen record(s) to Microsoft Excel (.xlsx).",
                            isEnglish
                        ),
                        fontSize = 13.sp,
                        color = InkSecondary
                    )
                    if (exportRes.savedToDownloads) {
                        Text(
                            AppStrings.tr(
                                "📁 Downloads/AaplaDada/ मध्ये जतन केले आहे.",
                                "📁 Saved in Downloads/AaplaDada/ on this device.",
                                isEnglish
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldSuccess
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        ExcelExporter.openShareSheet(context, exportRes, isEnglish)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(AppStrings.tr("शेअर / सेव्ह करा", "Share / Save", isEnglish), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            ExcelExporter.openInSpreadsheetApp(context, exportRes) {
                                viewModel.showToast(
                                    AppStrings.tr(
                                        "Excel/Sheets अ‍ॅप सापडले नाही; कृपया 'शेअर / सेव्ह करा' वापरा.",
                                        "No Excel/Sheets app found; please use Share / Save.",
                                        isEnglish
                                    )
                                )
                            }
                        }
                    ) {
                        Text(AppStrings.tr("Excel उघडा", "Open App", isEnglish), color = SaffronPrimary, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { readyExport = null }) {
                        Text(AppStrings.tr("बंद", "Done", isEnglish))
                    }
                }
            }
        )
    }

    // Delete Grievance Confirmation Dialog
    deletingComplaint?.let { comp ->
        var deleting by remember(comp.id) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { if (!deleting) deletingComplaint = null },
            containerColor = Color.White,
            icon = {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = RedUrgent, modifier = Modifier.size(30.dp))
            },
            title = {
                Text(
                    AppStrings.tr("तक्रार #${comp.id} हटवायची का?", "Delete Grievance #${comp.id}?", isEnglish),
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    AppStrings.tr(
                        "'${comp.title}' (${comp.citizenName}) ही तक्रार आणि संबंधित प्रशासकीय कार्य Firebase मधून कायमचे हटवले जाईल.",
                        "'${comp.title}' (${comp.citizenName}) and any linked admin task will be permanently deleted from Firebase.",
                        isEnglish
                    ),
                    fontSize = 13.sp,
                    color = InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deleting = true
                        viewModel.deleteComplaint(comp.id) { _, _ ->
                            deleting = false
                            deletingComplaint = null
                        }
                    },
                    enabled = !deleting,
                    colors = ButtonDefaults.buttonColors(containerColor = RedUrgent),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        if (deleting) AppStrings.tr("हटवत आहे...", "Deleting...", isEnglish)
                        else AppStrings.tr("हो, कायमचे हटवा", "Yes, Delete", isEnglish),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingComplaint = null },
                    enabled = !deleting
                ) {
                    Text(AppStrings.tr("रद्द करा", "Cancel", isEnglish))
                }
            }
        )
    }

    // Status Update Bottom Sheet
    editingComplaint?.let { comp ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var status by remember(comp.id) {
            mutableStateOf(if (comp.status == "प्रलंबित") "निकाली काढली" else comp.status)
        }
        var remarks by remember(comp.id) {
            mutableStateOf(
                comp.adminRemarks.ifBlank {
                    templates.firstOrNull()?.text ?: "मा. वैभव दादांच्या सूचनेनुसार कार्यवाही पूर्ण झाली आहे."
                }
            )
        }
        var assignedTo by remember(comp.id) {
            mutableStateOf(comp.assignedTo.ifBlank { "जनसंपर्क कार्यालय टीम (विटा)" })
        }
        var saving by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { editingComplaint = null },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("#${comp.id} • ${AppStrings.tr("तक्रार स्थिती अद्ययावत करा", "Update Grievance Status", isEnglish)}", fontWeight = FontWeight.Black, fontSize = 16.sp)
                Text(comp.title, color = InkSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                Text(AppStrings.tr("सद्यस्थिती निवडा *", "Select Status *", isEnglish), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("निकाली काढली", "कार्य प्रगतीपथावर", "तपासणी सुरू", "प्रलंबित").chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { st ->
                                val sel = status == st
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (sel) SaffronPrimary else Color(0xFFF1F5F9))
                                        .clickable { status = st }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(AppStrings.statusLabel(st, isEnglish), color = if (sel) Color.White else InkPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = assignedTo,
                    onValueChange = { assignedTo = it },
                    label = { Text(AppStrings.tr("नियुक्त अधिकारी / प्रभाग प्रमुख", "Assigned Officer / Ward Lead", isEnglish)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text(AppStrings.tr("कार्यालयीन निवारण शेरा (नागरिकाला दिसणारा अहवाल) *", "Official Resolution Note (Visible to Citizen) *", isEnglish)) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (templates.isNotEmpty()) {
                    Text(AppStrings.tr("Firebase मधील तयार शेरे (निवडण्यासाठी टॅप करा):", "Quick Templates from Firebase (Tap to apply):", isEnglish), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkMuted)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        templates.forEach { tpl ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SaffronSoft)
                                    .clickable { remarks = tpl.text }
                                    .padding(10.dp)
                            ) {
                                Text("• ${AppStrings.workTextLabel(tpl.text, isEnglish)}", fontSize = 12.sp, color = InkPrimary)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (remarks.isNotBlank()) {
                            saving = true
                            viewModel.updateComplaintStatus(comp.id, status, remarks, assignedTo) { ok, _ ->
                                saving = false
                                if (ok) editingComplaint = null
                            }
                        }
                    },
                    enabled = !saving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
                ) {
                    Text(if (saving) AppStrings.tr("जतन करत आहे...", "Saving...", isEnglish) else AppStrings.tr("स्थिती अद्ययावत करा व जतन करा", "Update & Save Status", isEnglish), fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                }
            }
        }
    }

    previewPhoto?.let { (b64, title) ->
        FullscreenPhotoDialog(base64Image = b64, title = title, onDismiss = { previewPhoto = null })
    }
}

@Composable
private fun AdminComplaintCard(
    complaint: ComplaintItem,
    isEnglish: Boolean,
    onCall: () -> Unit,
    onViewPhoto: () -> Unit,
    onCreateTask: () -> Unit,
    onUpdateStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val isResolved = complaint.status == "निकाली काढली"
    Surface(
        color = if (isResolved) Color(0xFFF6FEF9) else Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (isResolved) EmeraldBorder else SoftBorder, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "#${complaint.id}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                    PriorityBadge(complaint.priority, isEnglish = isEnglish)
                }
                StatusBadge(complaint.status, isEnglish = isEnglish)
            }

            Text(complaint.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkPrimary)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${AppStrings.tr("तक्रारदार", "Citizen", isEnglish)}: ${complaint.citizenName}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SaffronSoft)
                            .clickable { onCall() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(complaint.citizenPhone, color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Text("${AppStrings.tr("परिसर", "Area", isEnglish)}: ${AppStrings.wardLabel(complaint.wardVillage, isEnglish)} (${complaint.address})", fontSize = 12.sp, color = InkSecondary)
                Text("${AppStrings.tr("प्रवर्ग", "Category", isEnglish)}: ${AppStrings.categoryLabel(complaint.category, isEnglish)} • ${complaint.createdAt}", fontSize = 11.5.sp, color = InkMuted)
            }

            Text(
                text = "\"${complaint.description}\"",
                fontSize = 13.sp,
                color = InkPrimary
            )

            if (complaint.photoBase64.isNotBlank()) {
                DynamicBase64Image(
                    base64Data = complaint.photoBase64,
                    contentDescription = AppStrings.tr("तक्रार फोटो", "Issue photo", isEnglish),
                    isEnglish = isEnglish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onViewPhoto() },
                    contentScale = ContentScale.Crop
                )
            }

            if (complaint.adminRemarks.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldSoft)
                        .padding(10.dp)
                ) {
                    Text(AppStrings.tr("निवारण शेरा:", "Resolution Note:", isEnglish), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                    Text(AppStrings.workTextLabel(complaint.adminRemarks, isEnglish), fontSize = 12.5.sp, color = InkPrimary, fontWeight = FontWeight.SemiBold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(RedSoft)
                        .border(1.dp, RedUrgent.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        .clickable { onDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = AppStrings.tr("हटवा", "Delete", isEnglish),
                        tint = RedUrgent,
                        modifier = Modifier.size(19.dp)
                    )
                }

                OutlinedButton(
                    onClick = onCreateTask,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.AddTask, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(AppStrings.tr("कार्य नेमा", "Assign Task", isEnglish), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                Button(
                    onClick = onUpdateStatus,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1.25f)
                ) {
                    Text(AppStrings.tr("स्थिती बदला", "Update / Resolve", isEnglish), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
