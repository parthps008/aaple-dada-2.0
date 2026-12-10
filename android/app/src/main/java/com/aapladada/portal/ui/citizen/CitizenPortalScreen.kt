package com.aapladada.portal.ui.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aapladada.portal.R
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.data.CitizenTab
import com.aapladada.portal.ui.components.CompactBottomBar
import com.aapladada.portal.ui.components.CompactNavTab
import com.aapladada.portal.ui.components.DynamicBase64Image
import com.aapladada.portal.ui.components.LanguageToggleCornerPill
import com.aapladada.portal.ui.theme.GoldAccent
import com.aapladada.portal.ui.theme.InkMuted
import com.aapladada.portal.ui.theme.InkPrimary
import com.aapladada.portal.ui.theme.NavyExecutive
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.ui.theme.SaffronSoft
import com.aapladada.portal.ui.theme.SoftBorder
import com.aapladada.portal.ui.theme.WarmSurfaceBg
import com.aapladada.portal.viewmodel.PortalViewModel

@Composable
fun CitizenPortalScreen(viewModel: PortalViewModel) {
    val activeTab by viewModel.citizenTab.collectAsState()
    val config by viewModel.portalConfig.collectAsState()
    val citizenUser by viewModel.citizenUser.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()
    var showCitizenAuth by remember { mutableStateOf(false) }
    var showChatbot by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = WarmSurfaceBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.selectCitizenTab(CitizenTab.COMPLAINT_FORM) }
                        ) {
                            DynamicBase64Image(
                                base64Data = config.leaderLogoBase64,
                                contentDescription = config.appName,
                                fallbackRes = R.drawable.ic_dada_logo,
                                contentScale = ContentScale.Crop,
                                isEnglish = isEnglish,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, SaffronPrimary, CircleShape)
                            )
                            Spacer(Modifier.width(9.dp))
                            Column {
                                Text(
                                    text = AppStrings.portalTitle(config.appName, isEnglish),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = AppStrings.tr("विटा-खानापूर • भारतीय जनता पार्टी", "Vita-Khanapur • BJP Office", isEnglish),
                                    fontSize = 10.5.sp,
                                    color = InkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Separated Admin Entry
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NavyExecutive)
                                    .clickable { viewModel.openAdminPortalFlow() }
                                    .padding(horizontal = 9.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AdminPanelSettings,
                                    contentDescription = AppStrings.tr("प्रशासक कक्ष", "Admin Portal", isEnglish),
                                    tint = GoldAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = AppStrings.tr("प्रशासक", "Admin", isEnglish),
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Top-right corner Language Switcher (Marathi <-> English)
                            LanguageToggleCornerPill(
                                isEnglish = isEnglish,
                                onToggle = { viewModel.toggleLanguage() }
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                }
            }
        },
        bottomBar = {
            val issuesTabLabel = if (citizenUser != null) {
                AppStrings.tr("माझ्या तक्रारी", "My Issues", isEnglish)
            } else {
                AppStrings.tr("सर्व तक्रारी", "All Issues", isEnglish)
            }
            CompactBottomBar(
                items = listOf(
                    CompactNavTab(CitizenTab.COMPLAINT_FORM, AppStrings.tr("तक्रार नोंदवा", "Report Issue", isEnglish), Icons.Rounded.Description),
                    CompactNavTab(CitizenTab.DADA_WORKS, AppStrings.tr("विकासकामे", "Works", isEnglish), Icons.Rounded.WorkspacePremium),
                    CompactNavTab(CitizenTab.MY_COMPLAINTS, issuesTabLabel, Icons.Rounded.History)
                ),
                selectedKey = activeTab,
                onSelect = { viewModel.selectCitizenTab(it) },
                containerColor = Color.White,
                dividerColor = SoftBorder,
                selectedBg = SaffronSoft,
                selectedIconColor = SaffronPrimary,
                selectedTextColor = SaffronPrimary,
                unselectedColor = InkMuted
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (activeTab) {
                CitizenTab.COMPLAINT_FORM -> ComplaintFormScreen(
                    viewModel = viewModel,
                    onRequireLogin = { showCitizenAuth = true }
                )
                CitizenTab.DADA_WORKS -> DadaWorksScreen(viewModel = viewModel)
                CitizenTab.MY_COMPLAINTS -> MyComplaintsScreen(
                    viewModel = viewModel,
                    onOpenLogin = { showCitizenAuth = true }
                )
            }

            // Floating AI Chatbot Popup Trigger
            Surface(
                color = NavyExecutive,
                shape = RoundedCornerShape(50),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 12.dp)
                    .border(1.5.dp, GoldAccent, RoundedCornerShape(50))
                    .clickable { showChatbot = true }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Chatbot",
                        tint = GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = AppStrings.tr("AI मदत", "AI Chat", isEnglish),
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }

    if (showCitizenAuth) {
        CitizenAuthSheet(
            viewModel = viewModel,
            onDismiss = { showCitizenAuth = false }
        )
    }

    if (showChatbot) {
        ChatbotPopupDialog(
            viewModel = viewModel,
            onDismiss = { showChatbot = false }
        )
    }
}
