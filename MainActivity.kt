package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AlAqshaViewModel
import com.example.ui.AppRole
import com.example.ui.components.TopPortalHeader
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GuruScreen
import com.example.ui.screens.KesiswaanScreen
import com.example.ui.screens.OppmaScreen
import com.example.ui.screens.PengasuhanScreen
import com.example.ui.screens.PerizinanScreen
import com.example.ui.screens.PimpinanScreen
import com.example.ui.screens.WaliKelasScreen
import com.example.ui.screens.WaliSantriScreen
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenPrimary
import com.example.ui.theme.AlAqshaTheme

enum class MainNavigationTab(
    val title: String,
    val icon: ImageVector
) {
    BERANDA("Beranda", Icons.Default.Home),
    AKADEMIK("Akademik", Icons.Default.School),
    ABSENSI("Absensi", Icons.Default.CheckCircle),
    PERIZINAN("Perizinan", Icons.Default.ExitToApp),
    PEMBINAAN("Pembinaan", Icons.Default.Star)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: AlAqshaViewModel = viewModel()

            AlAqshaTheme {
                val currentUser by viewModel.currentUser.collectAsState()
                if (currentUser == null) {
                    AuthScreen(
                        viewModel = viewModel,
                        onAuthSuccess = { /* Automatically navigates via StateFlow */ }
                    )
                } else {
                    AlAqshaApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun AlAqshaApp(viewModel: AlAqshaViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableStateOf(MainNavigationTab.BERANDA) }
    var activeCustomRoleView by remember {
        mutableStateOf<AppRole?>(
            when (currentUser?.role?.uppercase()) {
                "ADMIN" -> AppRole.ADMIN
                "WALI_SANTRI" -> AppRole.WALI_SANTRI
                "OPPMA" -> AppRole.OPPMA
                "KESISWAAN" -> AppRole.KESISWAAN
                "PIMPINAN" -> AppRole.PIMPINAN
                else -> null
            }
        )
    }

    LaunchedEffect(currentUser) {
        if (currentUser?.role?.uppercase() == "ADMIN") {
            activeCustomRoleView = AppRole.ADMIN
        } else if (currentUser?.role?.uppercase() == "SANTRI") {
            activeCustomRoleView = null
            selectedTab = MainNavigationTab.BERANDA
        }
    }

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUiMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.systemBars,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopPortalHeader(
                currentRole = activeCustomRoleView ?: currentRole,
                currentUser = currentUser,
                onLogout = { viewModel.logout() },
                onRoleSelected = { role ->
                    viewModel.setRole(role)
                    when (role) {
                        AppRole.GURU -> {
                            activeCustomRoleView = null
                            selectedTab = MainNavigationTab.ABSENSI
                        }
                        AppRole.WALI_KELAS -> {
                            activeCustomRoleView = null
                            selectedTab = MainNavigationTab.AKADEMIK
                        }
                        AppRole.PENGASUHAN -> {
                            activeCustomRoleView = null
                            selectedTab = MainNavigationTab.PEMBINAAN
                        }
                        else -> {
                            activeCustomRoleView = role
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 6.dp
            ) {
                MainNavigationTab.values().forEach { tab ->
                    val isSelected = selectedTab == tab && activeCustomRoleView == null
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            selectedTab = tab
                            activeCustomRoleView = null
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AlAqshaGreenPrimary,
                            selectedTextColor = AlAqshaGreenPrimary,
                            indicatorColor = AlAqshaGreenPrimary.copy(alpha = 0.15f),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = Pair(selectedTab, activeCustomRoleView),
                animationSpec = tween(250),
                label = "MainScreenTransition"
            ) { (tab, customRole) ->
                if (customRole != null) {
                    when (customRole) {
                        AppRole.ADMIN -> AdminScreen(viewModel = viewModel)
                        AppRole.WALI_SANTRI -> WaliSantriScreen(viewModel = viewModel)
                        AppRole.OPPMA -> OppmaScreen(viewModel = viewModel)
                        AppRole.KESISWAAN -> KesiswaanScreen(viewModel = viewModel)
                        AppRole.PIMPINAN -> PimpinanScreen(viewModel = viewModel)
                        AppRole.GURU -> GuruScreen(viewModel = viewModel)
                        AppRole.WALI_KELAS -> WaliKelasScreen(viewModel = viewModel)
                        AppRole.PENGASUHAN -> PengasuhanScreen(viewModel = viewModel)
                    }
                } else {
                    when (tab) {
                        MainNavigationTab.BERANDA -> DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToAkademik = { selectedTab = MainNavigationTab.AKADEMIK },
                            onNavigateToAbsensi = { selectedTab = MainNavigationTab.ABSENSI },
                            onNavigateToPerizinan = { selectedTab = MainNavigationTab.PERIZINAN },
                            onNavigateToPembinaan = { selectedTab = MainNavigationTab.PEMBINAAN }
                        )
                        MainNavigationTab.AKADEMIK -> WaliKelasScreen(viewModel = viewModel)
                        MainNavigationTab.ABSENSI -> GuruScreen(viewModel = viewModel)
                        MainNavigationTab.PERIZINAN -> PerizinanScreen(viewModel = viewModel)
                        MainNavigationTab.PEMBINAAN -> PengasuhanScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
