package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.data.UserPreferences
import com.example.repository.CommerceRepository
import com.example.ui.analytics.AnalyticsMainScreen
import com.example.ui.auth.*
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.insights.InsightsScreen
import com.example.ui.insights.InsightsViewModel
import com.example.ui.notifications.NotificationsScreen
import com.example.ui.notifications.NotificationsViewModel
import com.example.ui.reports.ReportsScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferences = UserPreferences(this)
        // Read theme configuration during launch
        val initialTheme = runBlocking { preferences.theme.first() }
        val hasToken = runBlocking { !preferences.jwtToken.first().isNullOrEmpty() }

        setContent {
            val userThemeFlow = preferences.theme.collectAsState(initial = initialTheme)
            val isDarkTheme = when (userThemeFlow.value) {
                "Dark" -> true
                "Light" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val startDestination = if (hasToken) "main_container" else "login"

                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("login") {
                        val authVm: AuthViewModel = viewModel()
                        LoginScreen(
                            viewModel = authVm,
                            onLoginSuccess = {
                                navController.navigate("main_container") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToRegister = { navController.navigate("register") },
                            onNavigateToForgotPassword = { navController.navigate("forgot_password") }
                        )
                    }

                    composable("register") {
                        val authVm: AuthViewModel = viewModel()
                        RegisterScreen(
                            viewModel = authVm,
                            onRegisterSuccess = {
                                navController.navigate("main_container") {
                                    popUpTo("register") { inclusive = true }
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToLogin = { navController.navigate("login") }
                        )
                    }

                    composable("forgot_password") {
                        val authVm: AuthViewModel = viewModel()
                        ForgotPasswordScreen(
                            viewModel = authVm,
                            onOtpSent = { email ->
                                navController.navigate("otp_verification/$email")
                            },
                            onNavigateBack = { navController.navigateUp() }
                        )
                    }

                    composable("otp_verification/{email}") { backStackEntry ->
                        val email = backStackEntry.arguments?.getString("email") ?: ""
                        val authVm: AuthViewModel = viewModel()
                        OtpVerificationScreen(
                            viewModel = authVm,
                            email = email,
                            onOtpVerified = {
                                navController.navigate("reset_password")
                            },
                            onNavigateBack = { navController.navigateUp() }
                        )
                    }

                    composable("reset_password") {
                        val authVm: AuthViewModel = viewModel()
                        ResetPasswordScreen(
                            viewModel = authVm,
                            onResetSuccess = {
                                navController.navigate("login") {
                                    popUpTo("reset_password") { inclusive = true }
                                }
                            },
                            onNavigateBack = { navController.navigateUp() }
                        )
                    }

                    composable("main_container") {
                        MainWorkspaceContainer(
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("main_container") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainWorkspaceContainer(onLogout: () -> Unit) {
    var selectedTab by remember { mutableStateOf("Dashboard") }
    var deepTabArg by remember { mutableStateOf("Sales") }

    // Navigation targets with labels, active icons and inactive icons
    val tabs = listOf(
        TabItem("Dashboard", "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        TabItem("Analytics", "Analytics", Icons.Filled.BarChart, Icons.Outlined.BarChart),
        TabItem("AI Advisor", "AI Advisor", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
        TabItem("Reports", "Reports", Icons.Filled.Article, Icons.Outlined.Article),
        TabItem("Alerts", "Alerts", Icons.Filled.Notifications, Icons.Outlined.Notifications),
        TabItem("Settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
    )

    val dbViewModel: DashboardViewModel = viewModel()
    val insightsViewModel: InsightsViewModel = viewModel()
    val notificationsViewModel: NotificationsViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val isTablet = maxWidth >= 600.dp

        if (isTablet) {
            // Adaptive Layout for Large Screens / Tablets (Side Rail + Screen Content)
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    tabs.forEach { tab ->
                        NavigationRailItem(
                            selected = selectedTab == tab.id,
                            onClick = { selectedTab = tab.id },
                            icon = { Icon(if (selectedTab == tab.id) tab.activeIcon else tab.inactiveIcon, tab.title) },
                            label = { Text(tab.title, fontSize = 11.sp) },
                            modifier = Modifier.testTag("tablet_nav_rail_${tab.id}")
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    WorkspaceScreenSwitcher(
                        selectedTab = selectedTab,
                        deepTabArg = deepTabArg,
                        dbViewModel = dbViewModel,
                        insightsViewModel = insightsViewModel,
                        notificationsViewModel = notificationsViewModel,
                        settingsViewModel = settingsViewModel,
                        onNavigateToAnalytics = { tabName ->
                            deepTabArg = tabName
                            selectedTab = "Analytics"
                        },
                        onLogout = onLogout
                    )
                }
            }
        } else {
            // Adaptive Layout for Compact Screens / Phones (Scaffold with Bottom Bar)
            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = selectedTab == tab.id,
                                onClick = { selectedTab = tab.id },
                                icon = { Icon(if (selectedTab == tab.id) tab.activeIcon else tab.inactiveIcon, tab.title) },
                                label = { Text(tab.title, fontSize = 10.sp) },
                                modifier = Modifier.testTag("bottom_nav_bar_${tab.id}")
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
                    WorkspaceScreenSwitcher(
                        selectedTab = selectedTab,
                        deepTabArg = deepTabArg,
                        dbViewModel = dbViewModel,
                        insightsViewModel = insightsViewModel,
                        notificationsViewModel = notificationsViewModel,
                        settingsViewModel = settingsViewModel,
                        onNavigateToAnalytics = { tabName ->
                            deepTabArg = tabName
                            selectedTab = "Analytics"
                        },
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}

@Composable
fun WorkspaceScreenSwitcher(
    selectedTab: String,
    deepTabArg: String,
    dbViewModel: DashboardViewModel,
    insightsViewModel: InsightsViewModel,
    notificationsViewModel: NotificationsViewModel,
    settingsViewModel: SettingsViewModel,
    onNavigateToAnalytics: (String) -> Unit,
    onLogout: () -> Unit
) {
    when (selectedTab) {
        "Dashboard" -> DashboardScreen(dbViewModel, onNavigateToAnalytics)
        "Analytics" -> AnalyticsMainScreen(dbViewModel, deepTabArg)
        "AI Advisor" -> InsightsScreen(insightsViewModel)
        "Reports" -> ReportsScreen()
        "Alerts" -> NotificationsScreen(notificationsViewModel)
        "Settings" -> SettingsScreen(settingsViewModel, onLogout)
    }
}

data class TabItem(
    val id: String,
    val title: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)
