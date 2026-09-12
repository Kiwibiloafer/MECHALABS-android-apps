package com.mechalabs.controller.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.mechalabs.controller.screen.splash.SplashScreen
import com.mechalabs.controller.presentation.screen.home.HomeScreen
import com.mechalabs.controller.presentation.screen.dashboard.DashboardScreen
import com.mechalabs.controller.presentation.screen.config.WidgetConfigScreen
import com.mechalabs.controller.domain.model.BleDevice
import com.mechalabs.controller.presentation.viewmodel.HomeViewModel
import com.mechalabs.controller.presentation.viewmodel.DashboardViewModel

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(route = Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(route = Screen.Home.route) {
            val viewModel: HomeViewModel = hiltViewModel()
            val devices = viewModel.devices.collectAsStateWithLifecycle().value
            
            HomeScreen(
                devices = devices,
                onScanClick = {
                    viewModel.startScan()
                },
                onDeviceClick = { device ->
                    val name = device.name?.replace("/", "_") ?: "Unknown"
                    navController.navigate(Screen.Dashboard.createRoute(device.address, name))
                }
            )
        }
        composable(route = Screen.Scan.route) {
            // Temporary placeholder
            androidx.compose.material3.Text("Scan Screen")
        }
        composable(
            route = Screen.Dashboard.route,
            arguments = listOf(
                navArgument("deviceAddress") { type = NavType.StringType },
                navArgument("deviceName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val deviceAddress = backStackEntry.arguments?.getString("deviceAddress") ?: ""
            val deviceName = backStackEntry.arguments?.getString("deviceName") ?: "Unknown"
            
            val viewModel: DashboardViewModel = hiltViewModel()
            val sensorStates = viewModel.sensorStates.collectAsStateWithLifecycle().value
            val resolvedName = viewModel.resolvedName.collectAsStateWithLifecycle().value
            val errorMessage = viewModel.errorMessage.collectAsStateWithLifecycle().value
            
            LaunchedEffect(deviceAddress) {
                if (deviceAddress.isNotEmpty()) {
                    viewModel.loadDeviceData(deviceAddress)
                }
            }
            
            DashboardScreen(
                deviceName = resolvedName ?: deviceName,
                sensorStates = sensorStates,
                onAddWidget = { navController.navigate(Screen.WidgetConfig.createRoute(deviceAddress)) },
                onBack = { navController.popBackStack() },
                onToggle = { sensorId, controlCharUuid, newState ->
                    viewModel.toggleActuator(sensorId, controlCharUuid, newState)
                },
                onSliderChange = { sensorId, controlCharUuid, value ->
                    viewModel.setSliderValue(sensorId, controlCharUuid, value)
                },
                onEdit = { sensorState ->
                    navController.navigate(Screen.WidgetConfig.createRoute(deviceAddress, sensorState.id))
                },
                onDelete = { sensorId ->
                    viewModel.deleteSensor(sensorId)
                },
                errorMessage = errorMessage,
                clearError = { viewModel.clearError() }
            )
        }
        composable(
            route = Screen.WidgetConfig.route,
            arguments = listOf(
                navArgument("deviceAddress") { type = NavType.StringType },
                navArgument("sensorId") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val deviceAddress = backStackEntry.arguments?.getString("deviceAddress") ?: ""
            val sensorId = backStackEntry.arguments?.getString("sensorId")
            WidgetConfigScreen(
                deviceAddress = deviceAddress,
                sensorId = sensorId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
