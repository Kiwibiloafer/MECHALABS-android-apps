package com.mechalabs.controller.domain.model

enum class SensorType(val displayName: String, val unit: String, val isActuator: Boolean = false) {
    TEMPERATURE("Temperature", "°C"),
    HUMIDITY("Humidity", "%"),
    RELAY("Relay Switch", "", isActuator = true),
    LIGHT("Light/LDR", "lux"),
    GAS("Gas Level", "ppm"),
    DETECTION("Detection", ""),
    CUSTOM("Custom", ""),
    UNKNOWN("Unknown", ""),
}
