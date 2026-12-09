package com.aapladada.portal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aapladada.portal.data.AdminTab
import com.aapladada.portal.data.AppDestination
import com.aapladada.portal.data.CitizenTab
import com.aapladada.portal.ui.admin.AdminLoginScreen
import com.aapladada.portal.ui.admin.AdminPortalScreen
import com.aapladada.portal.ui.citizen.CitizenPortalScreen
import com.aapladada.portal.ui.theme.AaplaDadaTheme
import com.aapladada.portal.ui.theme.SaffronPrimary
import com.aapladada.portal.viewmodel.PortalViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AaplaDadaApplication
        setContent {
            AaplaDadaTheme {
                val storageReady by app.isStorageReady.collectAsState()
                if (!storageReady) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SaffronPrimary)
                    }
                } else {
                    AaplaDadaAppRoot()
                }
            }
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
