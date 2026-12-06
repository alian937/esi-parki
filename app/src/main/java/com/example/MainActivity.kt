package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.ParkingViewModel
import com.example.ui.components.CheckoutReceiptDialog
import com.example.ui.components.SpotActionSheet
import com.example.ui.screens.DailyReportsScreen
import com.example.ui.screens.ParkingDashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.EsiParkiTheme

const val ROUTE_PARKING = "parking_dashboard"
const val ROUTE_REPORTS = "daily_reports"
const val ROUTE_SETTINGS = "settings"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val parkingViewModel: ParkingViewModel = viewModel(
                factory = ParkingViewModel.factory(application)
            )
            val tariffConfig by parkingViewModel.tariffConfig.collectAsStateWithLifecycle()

            EsiParkiTheme(themeMode = tariffConfig.themeModeEnum) {
                EsiParkiApp(viewModel = parkingViewModel)
            }
        }
    }
}

@Composable
fun EsiParkiApp(viewModel: ParkingViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_PARKING

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val reportState by viewModel.dailyReportState.collectAsStateWithLifecycle()
    val tariffConfig by viewModel.tariffConfig.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navItems = remember {
        listOf(
            NavDestinationItem(
                route = ROUTE_PARKING,
                label = "جایگاه‌ها",
                selectedIcon = Icons.Filled.LocalParking,
                unselectedIcon = Icons.Outlined.LocalParking,
                testTag = "nav_parking"
            ),
            NavDestinationItem(
                route = ROUTE_REPORTS,
                label = "گزارش روزانه",
                selectedIcon = Icons.Filled.Assessment,
                unselectedIcon = Icons.Outlined.Assessment,
                testTag = "nav_reports"
            ),
            NavDestinationItem(
                route = ROUTE_SETTINGS,
                label = "تنظیمات",
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "nav_settings"
            )
        )
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(0.1f))
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_PARKING,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_PARKING) {
                        ParkingDashboardScreen(
                            uiState = dashboardState,
                            onSpotClick = viewModel::openSpot,
                            onQuickEntryClick = viewModel::openQuickEntry,
                            onFilterChange = viewModel::setFilterStatus,
                            onSearchChange = viewModel::setSearchQuery
                        )
                    }
                    composable(ROUTE_REPORTS) {
                        DailyReportsScreen(
                            uiState = reportState,
                            onShiftDay = viewModel::shiftReportDay,
                            onResetToToday = viewModel::resetReportDayToToday,
                            onSearchChange = viewModel::setReportSearchQuery
                        )
                    }
                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            tariffConfig = tariffConfig,
                            onSaveTariff = viewModel::saveTariffConfig,
                            onThemeModeChange = viewModel::updateThemeMode,
                            onClearHistory = viewModel::clearFinishedHistory
                        )
                    }
                }
            }
        }
    }

    dashboardState.selectedSpot?.let { spot ->
        SpotActionSheet(
            spot = spot,
            tariffConfig = dashboardState.tariffConfig,
            nowMillis = dashboardState.nowMillis,
            onDismiss = viewModel::dismissSpotSheet,
            onRegister = viewModel::registerVehicle,
            onConvertReservation = viewModel::convertReservationToOccupied,
            onCancelReservation = viewModel::cancelReservation,
            onCheckout = viewModel::checkoutSpot,
            onUpdateDetails = viewModel::updateSpotContactAndNotes
        )
    }

    dashboardState.lastReceipt?.let { receipt ->
        CheckoutReceiptDialog(
            receipt = receipt,
            onDismiss = viewModel::dismissReceipt
        )
    }
}
