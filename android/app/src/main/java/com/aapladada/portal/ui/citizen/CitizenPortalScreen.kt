package com.aapladada.portal.ui.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import com.aapladada.portal.data.CitizenTab
import com.aapladada.portal.ui.components.DynamicBase64Image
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
    var showCitizenAuth by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = WarmSurfaceBg,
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
                            .padding(horizontal = 14.dp, vertical = 10.dp),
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
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, SaffronPrimary, CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = config.appName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = config.appSubtitle,
                                    fontSize = 11.sp,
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
                            if (citizenUser != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(SaffronSoft)
                                        .border(1.dp, SaffronPrimary.copy(alpha = 0.25f), RoundedCornerShape(50))
                                        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                ) {
                                    Text(
                                        text = citizenUser!!.fullName.substringBefore(" "),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SaffronPrimary,
                                        maxLines = 1
                                    )
                                    IconButton(
                                        onClick = { viewModel.logoutCitizen() },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = "लॉगआउट",
                                            tint = InkMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SaffronPrimary)
                                        .clickable { showCitizenAuth = true }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AccountCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "प्रवेश",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Discrete Admin Portal Entry (Strictly separated destination)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NavyExecutive)
                                    .clickable { viewModel.openAdminPortalFlow() }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "प्रशासक कक्ष",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "प्रशासक",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 6.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == CitizenTab.COMPLAINT_FORM,
                    onClick = { viewModel.selectCitizenTab(CitizenTab.COMPLAINT_FORM) },
                    icon = { Icon(Icons.Rounded.Description, contentDescription = null) },
                    label = { Text("तक्रार नोंदवा", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SaffronPrimary,
                        selectedTextColor = SaffronPrimary,
                        indicatorColor = SaffronSoft,
                        unselectedIconColor = InkMuted,
                        unselectedTextColor = InkMuted
                    )
                )
                NavigationBarItem(
                    selected = activeTab == CitizenTab.DADA_WORKS,
                    onClick = { viewModel.selectCitizenTab(CitizenTab.DADA_WORKS) },
                    icon = { Icon(Icons.Rounded.WorkspacePremium, contentDescription = null) },
                    label = { Text("विकासकामे", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SaffronPrimary,
                        selectedTextColor = SaffronPrimary,
                        indicatorColor = SaffronSoft,
                        unselectedIconColor = InkMuted,
                        unselectedTextColor = InkMuted
                    )
                )
                NavigationBarItem(
                    selected = activeTab == CitizenTab.MY_COMPLAINTS,
                    onClick = { viewModel.selectCitizenTab(CitizenTab.MY_COMPLAINTS) },
                    icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                    label = { Text("माझ्या तक्रारी", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SaffronPrimary,
                        selectedTextColor = SaffronPrimary,
                        indicatorColor = SaffronSoft,
                        unselectedIconColor = InkMuted,
                        unselectedTextColor = InkMuted
                    )
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .border(0.dp, SoftBorder)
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
        }
    }

    if (showCitizenAuth) {
        CitizenAuthSheet(
            viewModel = viewModel,
            onDismiss = { showCitizenAuth = false }
        )
    }
}
