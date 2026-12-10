package com.aapladada.portal

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aapladada.portal.data.AdminTab
import com.aapladada.portal.data.AppDestination
import com.aapladada.portal.data.AppStrings
import com.aapladada.portal.data.CitizenTab
import com.aapladada.portal.ui.admin.AdminLoginScreen
import com.aapladada.portal.ui.admin.AdminPortalScreen
import com.aapladada.portal.ui.citizen.CitizenPortalScreen
import com.aapladada.portal.ui.theme.AaplaDadaTheme
import com.aapladada.portal.ui.theme.GoldAccent
import com.aapladada.portal.ui.theme.NavyCard
import com.aapladada.portal.ui.theme.NavyExecutive
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.viewmodel.PortalViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AaplaDadaApplication
        setContent {
            AaplaDadaTheme {
                val storageReady by app.isStorageReady.collectAsState()
                var minSplashDone by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    delay(1250)
                    minSplashDone = true
                }

                Crossfade(
                    targetState = storageReady && minSplashDone,
                    animationSpec = tween(420),
                    label = "SplashToApp"
                ) { ready ->
                    if (!ready) {
                        BrandedSplashLoadingScreen()
                    } else {
                        AaplaDadaAppRoot()
                    }
                }
            }
        }
    }
}

@Composable
fun BrandedSplashLoadingScreen() {
    val context = LocalContext.current
    val isEnglish = remember {
        context.getSharedPreferences("aapla_dada_app_meta", Context.MODE_PRIVATE)
            .getBoolean("app_lang_en", false)
    }

    var targetProgress by remember { mutableFloatStateOf(0.12f) }
    var targetScale by remember { mutableFloatStateOf(0.86f) }

    LaunchedEffect(Unit) {
        targetScale = 1f
        targetProgress = 0.45f
        delay(320)
        targetProgress = 0.78f
        delay(350)
        targetProgress = 1.0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "SplashProgress"
    )
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "LogoScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(NavyExecutive, NavyCard, Color(0xFF172033))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(animatedScale)
                    .size(126.dp)
                    .clip(CircleShape)
                    .background(SaffronPrimary.copy(alpha = 0.16f))
                    .padding(6.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_dada_logo),
                    contentDescription = "मा. वैभव दादा पाटील",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(2.5.dp, GoldAccent, CircleShape)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = AppStrings.tr("आपला दादा", "Aapla Dada", isEnglish),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SaffronPrimary.copy(alpha = 0.2f))
                    .border(1.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = AppStrings.tr(
                        "लोकनेते मा. श्री. वैभव (दादा) पाटील जनसंपर्क कक्ष",
                        "Hon. Shri. Vaibhav (Dada) Patil Citizen Portal",
                        isEnglish
                    ),
                    color = Color(0xFFFDE68A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = AppStrings.tr(
                    "विटा-खानापूर विधानसभा मतदारसंघ • भारतीय जनता पार्टी (BJP)",
                    "Vita-Khanapur Constituency • Bharatiya Janata Party (BJP)",
                    isEnglish
                ),
                color = Color(0xFF94A3B8),
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .width(220.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = SaffronPrimary,
                trackColor = Color.White.copy(alpha = 0.16f)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = AppStrings.tr(
                    "पोर्टल व Firebase डेटा लोड होत आहे... ${(animatedProgress * 100).toInt()}%",
                    "Loading Interface & Firebase Data... ${(animatedProgress * 100).toInt()}%",
                    isEnglish
                ),
                color = Color(0xFFCBD5E1),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun AaplaDadaAppRoot(viewModel: PortalViewModel = viewModel()) {
    val destination by viewModel.destination.collectAsState()
    val citizenTab by viewModel.citizenTab.collectAsState()
    val adminTab by viewModel.adminTab.collectAsState()
    val toastMsg by viewModel.toastMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMsg!!)
            viewModel.clearToast()
        }
    }

    // Proper Android Back Button handling respecting strictly separated Admin & Citizen flows
    BackHandler(enabled = destination != AppDestination.CITIZEN_PORTAL || citizenTab != CitizenTab.COMPLAINT_FORM) {
        when (destination) {
            AppDestination.ADMIN_LOGIN -> viewModel.returnToCitizenPortal()
            AppDestination.ADMIN_PORTAL -> {
                if (adminTab != AdminTab.DASHBOARD_TASKS) {
                    viewModel.selectAdminTab(AdminTab.DASHBOARD_TASKS)
                } else {
                    viewModel.returnToCitizenPortal()
                }
            }
            AppDestination.CITIZEN_PORTAL -> {
                if (citizenTab != CitizenTab.COMPLAINT_FORM) {
                    viewModel.selectCitizenTab(CitizenTab.COMPLAINT_FORM)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(targetState = destination, label = "AppDestinationTransition") { screen ->
            when (screen) {
                AppDestination.CITIZEN_PORTAL -> CitizenPortalScreen(viewModel = viewModel)
                AppDestination.ADMIN_LOGIN -> AdminLoginScreen(viewModel = viewModel)
                AppDestination.ADMIN_PORTAL -> AdminPortalScreen(viewModel = viewModel)
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 66.dp, start = 12.dp, end = 12.dp)
        )
    }
}
