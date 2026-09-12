package com.mechalabs.controller.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mechalabs.controller.domain.model.SensorConfig
import com.mechalabs.controller.domain.model.SensorType
import com.mechalabs.controller.domain.repository.SensorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class WidgetConfigViewModel @Inject constructor(
    private val sensorRepository: SensorRepository
) : ViewModel() {

    fun saveWidget(
        deviceAddress: String,
        name: String,
        serviceUuid: String,
        charUuid: String,
        type: SensorType,
        controlCharacteristicUuid: String? = null,
        actuatorMode: com.mechalabs.controller.domain.model.ActuatorMode = com.mechalabs.controller.domain.model.ActuatorMode.TOGGLE,
        minValue: Int = 0,
        maxValue: Int = 100,
        customUnit: String = "",
        isCustomActuator: Boolean = false,
        detectionOperator: String = "=",
        detectionThreshold: String = "1",
        detectionThresholdMax: String = "100",
        customRulesJson: String = ""
    ) {
        viewModelScope.launch {
            val config = SensorConfig(
                id = charUuid, // using charUuid as id as requested by earlier refactor
                deviceAddress = deviceAddress,
                type = type,
                name = name,
                serviceUuid = serviceUuid,
                characteristicUuid = charUuid,
                controlCharacteristicUuid = controlCharacteristicUuid,
                actuatorMode = actuatorMode,
                minValue = minValue,
                maxValue = maxValue,
                customUnit = customUnit,
                isCustomActuator = isCustomActuator,
                detectionOperator = detectionOperator,
                detectionThreshold = detectionThreshold,
                detectionThresholdMax = detectionThresholdMax,
                customRulesJson = customRulesJson
            )
            sensorRepository.saveConfig(config)
        }
    }

    suspend fun loadSensorConfig(deviceAddress: String, sensorId: String): SensorConfig? {
        return sensorRepository.getConfigsForDevice(deviceAddress).firstOrNull()?.find { it.id == sensorId }
    }
}
