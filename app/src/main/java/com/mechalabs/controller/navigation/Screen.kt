package com.mechalabs.controller.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Scan : Screen("scan")
    object Dashboard : Screen("dashboard/{deviceAddress}/{deviceName}") {
        fun createRoute(deviceAddress: String, deviceName: String) = "dashboard/$deviceAddress/$deviceName"
    }
    object WidgetConfig : Screen("config/{deviceAddress}?sensorId={sensorId}") {
        fun createRoute(deviceAddress: String, sensorId: String? = null) =
            if (sensorId != null) "config/$deviceAddress?sensorId=$sensorId"
            else "config/$deviceAddress"
    }
}
