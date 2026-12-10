package com.aapladada.portal.ui.citizen

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aapladada.portal.R
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.data.ChatMessage
import com.aapladada.portal.ui.components.DynamicBase64Image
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
import com.aapladada.portal.ui.theme.WarmSurfaceBg
import com.aapladada.portal.viewmodel.PortalViewModel

@Composable
fun ChatbotPopupDialog(
    viewModel: PortalViewModel,
    onDismiss: () -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.chatLoading.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()
    val config by viewModel.portalConfig.collectAsState()
    val citizenUser by viewModel.citizenUser.collectAsState()
    val context = LocalContext.current

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                inputText = ""
                viewModel.sendChatMessage(spoken)
            }
        }
    }

    fun launchVoiceCommand() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isEnglish) "en-IN" else "mr-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, if (isEnglish) "en-IN" else "mr-IN")
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                AppStrings.tr(
                    "बोलून थेट तक्रार नोंदवा किंवा प्रश्न विचारा...",
                    "Speak to file a complaint or ask a question...",
                    isEnglish
                )
            )
        }
        try {
            voiceLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            viewModel.showToast(
                AppStrings.tr(
                    "या डिव्हाइसवर Voice Typing सेवा उपलब्ध नाही; कृपया संदेश टाइप करा.",
                    "Voice recognition unavailable on this device; please type.",
                    isEnglish
                )
            )
        }
    }

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickPrompts = if (isEnglish) {
        listOf(
            "How do I file a complaint by voice?",
            "About BJP & welfare schemes",
            "Hon. Vaibhav Dada works",
            "Check issue status",
            "Covered wards & categories"
        )
    } else {
        listOf(
            "बोलून थेट तक्रार कशी नोंदवायची?",
            "भाजपा (BJP) व योजना माहिती",
            "मा. वैभव दादांची विकासकामे",
            "तक्रारीची स्थिती पहा",
            "विटा-खानापूर विभाग व प्रभाग"
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = WarmSurfaceBg,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.86f)
                    .border(1.dp, GoldAccent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Executive Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(NavyExecutive, NavyCard)))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                DynamicBase64Image(
                                    base64Data = config.leaderLogoBase64,
                                    contentDescription = "AI Assistant",
                                    fallbackRes = R.drawable.ic_dada_logo,
                                    isEnglish = isEnglish,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, GoldAccent, CircleShape)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = AppStrings.tr("आपला दादा AI सहाय्यक", "Aapla Dada AI Assistant", isEnglish),
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(15.dp))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(EmeraldSuccess))
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = AppStrings.tr("व्हॉइस एजंट • थेट तक्रार • BJP माहिती", "Voice Agent • Auto-File • BJP Info", isEnglish),
                                            color = Color(0xFFCBD5E1),
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                IconButton(
                                    onClick = { viewModel.resetChat(isEnglish) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = AppStrings.tr("नवीन चॅट", "New Chat", isEnglish), tint = GoldAccent, modifier = Modifier.size(19.dp))
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = AppStrings.tr("बंद करा", "Close", isEnglish), tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Quick Prompt Suggestions Strip (with Voice-File Launcher first)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(NavyExecutive)
                                .border(1.dp, GoldAccent, RoundedCornerShape(50))
                                .clickable(enabled = !isLoading) { launchVoiceCommand() }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                AppStrings.tr("बोलून तक्रार नोंदवा", "Voice-File Issue", isEnglish),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        quickPrompts.forEach { prompt ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SaffronSoft)
                                    .border(1.dp, SaffronBorder, RoundedCornerShape(50))
                                    .clickable(enabled = !isLoading) {
                                        viewModel.sendChatMessage(prompt)
                                    }
                                    .padding(horizontal = 11.dp, vertical = 6.dp)
                            ) {
                                Text(prompt, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SaffronDark)
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)

                    // Chat Conversation Feed
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            ChatBubble(
                                msg = msg,
                                isEnglish = isEnglish,
                                citizenSignedIn = citizenUser != null,
                                onTrackComplaint = { cid ->
                                    viewModel.navigateToTrackComplaint(cid)
                                    onDismiss()
                                }
                            )
                        }

                        if (isLoading) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White)
                                        .border(1.dp, SoftBorder, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = SaffronPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = AppStrings.tr("Firebase माहिती तपासून उत्तर देत आहे...", "Checking portal & Firebase data...", isEnglish),
                                        fontSize = 12.sp,
                                        color = InkMuted,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)

                    // Input Composer Row (Voice Mic + Text Field + Send)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (!isLoading) NavyExecutive else Color(0xFFCBD5E1))
                                .border(1.5.dp, if (!isLoading) GoldAccent else Color.Transparent, CircleShape)
                                .clickable(enabled = !isLoading) { launchVoiceCommand() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Mic,
                                contentDescription = AppStrings.tr("व्हॉइस संदेश", "Voice Input", isEnglish),
                                tint = GoldAccent,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    AppStrings.tr("बोलून किंवा टाइप करून तक्रार/प्रश्न सांगा...", "Speak or type grievance/question...", isEnglish),
                                    fontSize = 12.sp
                                )
                            },
                            maxLines = 3,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = SoftBorder
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (inputText.isNotBlank() && !isLoading) SaffronPrimary else Color(0xFFCBD5E1)
                                )
                                .clickable(enabled = inputText.isNotBlank() && !isLoading) {
                                    val q = inputText.trim()
                                    inputText = ""
                                    viewModel.sendChatMessage(q)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Send,
                                contentDescription = AppStrings.tr("पाठवा", "Send", isEnglish),
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    msg: ChatMessage,
    isEnglish: Boolean,
    citizenSignedIn: Boolean,
    onTrackComplaint: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (msg.isUser) SaffronPrimary else Color.White,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (msg.isUser) 16.dp else 4.dp,
                bottomEnd = if (msg.isUser) 4.dp else 16.dp
            ),
            shadowElevation = 1.dp,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .then(
                    if (!msg.isUser) Modifier.border(
                        1.dp,
                        SoftBorder,
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
                    ) else Modifier
                )
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                Text(
                    text = formatCleanMarkdown(msg.text),
                    color = if (msg.isUser) Color.White else InkPrimary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                if (!msg.isUser && msg.actionComplaintId.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onTrackComplaint(msg.actionComplaintId) },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyExecutive),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (citizenSignedIn) {
                                AppStrings.tr("'माझ्या तक्रारी' पहा व फोटो जोडा", "Open My Issues & Add Photo", isEnglish)
                            } else {
                                AppStrings.tr("'सर्व तक्रारी' पहा (लॉगिन करून फोटो जोडा)", "Open All Issues (Sign in to add photo)", isEnglish)
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                if (msg.timestamp.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = msg.timestamp,
                        fontSize = 9.5.sp,
                        color = if (msg.isUser) Color.White.copy(alpha = 0.78f) else InkMuted
                    )
                }
            }
        }
    }
}

private fun formatCleanMarkdown(raw: String): AnnotatedString {
    val normalized = raw
        .replace("### ", "")
        .replace("## ", "")
        .replace("# ", "")
    return buildAnnotatedString {
        var idx = 0
        while (idx < normalized.length) {
            val startBold = normalized.indexOf("**", idx)
            if (startBold == -1) {
                append(normalized.substring(idx))
                break
            }
            if (startBold > idx) {
                append(normalized.substring(idx, startBold))
            }
            val endBold = normalized.indexOf("**", startBold + 2)
            if (endBold == -1) {
                append(normalized.substring(startBold + 2))
                break
            }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append(normalized.substring(startBold + 2, endBold))
            }
            idx = endBold + 2
        }
    }
}
