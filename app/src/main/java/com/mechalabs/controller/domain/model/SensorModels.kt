package com.mechalabs.controller.domain.model

import org.json.JSONArray
import org.json.JSONObject

enum class ActuatorMode {
    TOGGLE,
    SLIDER
}

data class CustomStatusRule(
    val operator: String = "=", // "=", ">", "<", ">=", "<=", "RANGE"
    val threshold: String = "0",
    val thresholdMax: String = "100",
    val label: String = "NORMAL"
) {
    fun matches(rawValue: String): Boolean {
        val num = rawValue.trim().toDoubleOrNull()
        val threshNum = threshold.trim().toDoubleOrNull()
        val threshMaxNum = thresholdMax.trim().toDoubleOrNull()

        return when (operator) {
            "=" -> {
                if (num != null && threshNum != null) {
                    num == threshNum
                } else {
                    rawValue.trim().equals(threshold.trim(), ignoreCase = true)
                }
            }
            ">" -> if (num != null && threshNum != null) num > threshNum else false
            "<" -> if (num != null && threshNum != null) num < threshNum else false
            ">=" -> if (num != null && threshNum != null) num >= threshNum else false
            "<=" -> if (num != null && threshNum != null) num <= threshNum else false
            "RANGE" -> if (num != null && threshNum != null && threshMaxNum != null) num in threshNum..threshMaxNum else false
            else -> false
        }
    }

    companion object {
        fun listToJson(rules: List<CustomStatusRule>): String {
            val array = JSONArray()
            rules.forEach { rule ->
                val obj = JSONObject()
                obj.put("operator", rule.operator)
                obj.put("threshold", rule.threshold)
                obj.put("thresholdMax", rule.thresholdMax)
                obj.put("label", rule.label)
                array.put(obj)
            }
            return array.toString()
        }

        fun jsonToList(jsonString: String): List<CustomStatusRule> {
            if (jsonString.isBlank()) return emptyList()
            return try {
                val array = JSONArray(jsonString)
                val list = mutableListOf<CustomStatusRule>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        CustomStatusRule(
                            operator = obj.optString("operator", "="),
                            threshold = obj.optString("threshold", "0"),
                            thresholdMax = obj.optString("thresholdMax", "100"),
                            label = obj.optString("label", "")
                        )
                    )
                }
                list
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}

data class SensorConfig(
    val id: String,
    val deviceAddress: String,
    val type: SensorType,
    val name: String,
    val serviceUuid: String,
    val characteristicUuid: String,
    val controlCharacteristicUuid: String? = null, // Optional UUID for toggle/control (e.g., for Relay actuators)
    val actuatorMode: ActuatorMode = ActuatorMode.TOGGLE, // Mode for actuators: TOGGLE or SLIDER
    val minValue: Int = 0, // Minimum value for slider mode
    val maxValue: Int = 100, // Maximum value for slider mode
    val customUnit: String = "",
    val isCustomActuator: Boolean = false,
    val detectionOperator: String = "=", // "=", ">", "<", ">=", "<=", "RANGE"
    val detectionThreshold: String = "1",
    val detectionThresholdMax: String = "100",
    val customRulesJson: String = ""
)

data class SensorData(
    val id: Long = 0,
    val sensorId: String,
    val value: String,
    val timestamp: Long
)
