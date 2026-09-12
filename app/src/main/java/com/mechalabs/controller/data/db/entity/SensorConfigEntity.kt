package com.mechalabs.controller.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mechalabs.controller.domain.model.ActuatorMode
import com.mechalabs.controller.domain.model.SensorType

@Entity(tableName = "sensor_configs")
data class SensorConfigEntity(
    @PrimaryKey val charUuid: String,
    val deviceAddress: String, // Which ESP32 this sensor belongs to
    val sensorType: SensorType,
    val alias: String, // User-defined name for this sensor
    val serviceUuid: String = "", // Service UUID for the characteristic
    val isEnabled: Boolean = true,
    val controlCharacteristicUuid: String? = null, // Optional UUID for toggle/control (e.g., for Relay actuators)
    val actuatorMode: ActuatorMode = ActuatorMode.TOGGLE, // Mode for actuators: TOGGLE or SLIDER
    val minValue: Int = 0, // Minimum value for slider mode
    val maxValue: Int = 100, // Maximum value for slider mode
    val customUnit: String = "",
    val isCustomActuator: Boolean = false,
    val detectionOperator: String = "=",
    val detectionThreshold: String = "1",
    val detectionThresholdMax: String = "100",
    val customRulesJson: String = ""
)
