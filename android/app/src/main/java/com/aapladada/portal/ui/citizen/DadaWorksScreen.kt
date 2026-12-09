package com.aapladada.portal.ui.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aapladada.portal.R
import com.aapladada.portal.data.WorkItem
import com.aapladada.portal.ui.components.DynamicBase64Image
import com.aapladada.portal.ui.components.EmptyStateCard
import com.aapladada.portal.ui.theme.EmeraldSuccess
import com.aapladada.portal.ui.theme.GoldAccent
import com.aapladada.portal.ui.theme.InkMuted
import com.aapladada.portal.ui.theme.InkPrimary
import com.aapladada.portal.ui.theme.InkSecondary
import com.aapladada.portal.ui.theme.NavyCard
import com.aapladada.portal.ui.theme.NavyExecutive
import com.aapladada.portal.ui.theme.SaffronBorder
import com.aapladada.portal.ui.theme.SaffronDark
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.ui.theme.SaffronSoft
import com.aapladada.portal.ui.theme.SoftBorder
import com.aapladada.portal.viewmodel.PortalViewModel

@Composable
fun DadaWorksScreen(viewModel: PortalViewModel) {
    val works by viewModel.works.collectAsState()
    val config by viewModel.portalConfig.collectAsState()
    val complaints by viewModel.complaints.collectAsState()

    val activeWorks = remember(works) { works.filter { it.isActive } }
    val dynamicTags = remember(activeWorks) {
        listOf("सर्व") + activeWorks.map { it.filterTag }.filter { it.isNotBlank() }.distinct()
    }

    var selectedTag by remember { mutableStateOf("सर्व") }
    var selectedWork by remember { mutableStateOf<WorkItem?>(null) }

    val filteredWorks = remember(activeWorks, selectedTag) {
        if (selectedTag == "सर्व") activeWorks
        else activeWorks.filter { it.filterTag == selectedTag }
    }

    val resolvedTotal = remember(complaints) {
        complaints.count { it.status == "निकाली काढली" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            // Dynamic Leadership Executive Banner from portal_config
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(listOf(NavyExecutive, NavyCard, Color(0xFF292524)))
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DynamicBase64Image(
                            base64Data = config.leaderLogoBase64,
                            contentDescription = config.leaderName,
                            fallbackRes = R.drawable.ic_dada_logo,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, SaffronPrimary, CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SaffronPrimary.copy(alpha = 0.22f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = config.leaderTitle,
                                    color = Color(0xFFFED7AA),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = config.leaderName,
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "विकासकामे व मतदारसंघातील महत्त्वाचे टप्पे",
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Dynamic Stats Strip (Live Firebase metrics + complaints resolution count)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BannerMetricBox(
                            value = config.roadKmMetric.ifBlank { "${activeWorks.size}" },
                            label = if (config.roadKmMetric.isNotBlank()) "किमी रस्ते विकास" else "प्रमुख विकासकामे",
                            modifier = Modifier.weight(1f)
                        )
                        BannerMetricBox(
                            value = config.villagesMetric.ifBlank { "सर्व" },
                            label = "गावे पाणीपुरवठा",
                            modifier = Modifier.weight(1f)
                        )
                        BannerMetricBox(
                            value = "$resolvedTotal+",
                            label = "तक्रारी निकाली",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Dynamic Filter Chips
        if (dynamicTags.size > 1) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dynamicTags.forEach { tag ->
                        val isSelected = selectedTag == tag
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) SaffronPrimary else Color.White)
                                .border(
                                    1.dp,
                                    if (isSelected) SaffronPrimary else SoftBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedTag = tag }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = if (tag == "सर्व") "सर्व विकासकामे (${activeWorks.size})" else tag,
                                color = if (isSelected) Color.White else InkSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (filteredWorks.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = "विकासकामे लोड होत आहेत",
                    subtitle = "Firebase मधून अद्ययावत माहिती मिळवली जात आहे."
                )
            }
        } else {
            items(filteredWorks, key = { it.id }) { work ->
                WorkCard(
                    work = work,
                    onClick = { selectedWork = work }
                )
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    selectedWork?.let { work ->
        WorkDetailDialog(
            work = work,
            onDismiss = { selectedWork = null }
        )
    }
}

@Composable
private fun BannerMetricBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, color = GoldAccent, fontWeight = FontWeight.Black, fontSize = 17.sp)
        Text(
            text = label,
            color = Color(0xFFE2E8F0),
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WorkCard(
    work: WorkItem,
    onClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SoftBorder, RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Column {
            // Photo Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(NavyExecutive)
            ) {
                DynamicBase64Image(
                    base64Data = work.imageBase64,
                    contentDescription = work.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f)),
                                startY = 80f
                            )
                        )
                )

                // Category Pill
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(NavyExecutive.copy(alpha = 0.88f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = work.category,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Bottom Overlay Metadata
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = SaffronBorder, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(text = work.date, color = SaffronBorder, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = SaffronBorder, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = work.location,
                            color = SaffronBorder,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = work.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Content Body
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "मराठीतील विशेष निरीक्षण:",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = SaffronDark
                )
                Text(
                    text = work.observation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8FAFC))
                        .padding(11.dp)
                )

                if (work.highlights.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        work.highlights.take(3).forEach { hl ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = hl,
                                    fontSize = 12.sp,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = work.impact,
                        fontSize = 11.5.sp,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("सविस्तर पहा", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        Spacer(Modifier.width(3.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkDetailDialog(
    work: WorkItem,
    onDismiss: () -> Unit
) {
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
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .background(Color.Black)
                ) {
                    DynamicBase64Image(
                        base64Data = work.imageBase64,
                        contentDescription = work.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "बंद करा", tint = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(SaffronPrimary)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(work.category, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = InkMuted, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(work.date, fontSize = 12.sp, color = InkMuted, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = InkMuted, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(work.location, fontSize = 12.sp, color = InkMuted)
                    }

                    Text(
                        text = work.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SaffronSoft)
                            .border(1.dp, SaffronBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Text("मा. दादांचे योगदान व प्रत्यक्ष निरीक्षण:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SaffronDark)
                        Spacer(Modifier.height(4.dp))
                        Text(work.observation, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                    }

                    if (work.highlights.isNotEmpty()) {
                        Text("महत्त्वाचे पैलू:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            work.highlights.forEach { hl ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF8FAFC))
                                        .padding(10.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(hl, fontSize = 13.sp, color = InkSecondary)
                                }
                            }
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
                        Text("बंद करा", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
