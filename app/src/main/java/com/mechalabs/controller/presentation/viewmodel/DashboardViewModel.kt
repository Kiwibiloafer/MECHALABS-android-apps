package com.mechalabs.controller.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mechalabs.controller.domain.repository.SensorRepository
import com.mechalabs.controller.domain.repository.BleRepository
import com.mechalabs.controller.domain.repository.ConnectionState
import com.mechalabs.controller.domain.model.ActuatorMode
import com.mechalabs.controller.presentation.screen.dashboard.SensorState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.nio.charset.StandardCharsets

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val bleRepository: BleRepository,
    private val sensorRepository: SensorRepository
) : ViewModel() {

    companion object {
        const val ACTUATOR_COMMAND_ON = "1"
        const val ACTUATOR_COMMAND_OFF = "0"
    }

    val connectionState: StateFlow<ConnectionState> = bleRepository.connectionState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConnectionState.Disconnected)

    val resolvedName: StateFlow<String?> = bleRepository.deviceName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _sensorStates = MutableStateFlow<List<SensorState>>(emptyList())
    val sensorStates: StateFlow<List<SensorState>> = _sensorStates.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Assuming we have a device address passed somehow, for now hardcoded for demonstration
    fun loadDeviceData(deviceAddress: String) {
        // Initiate BLE connection
        bleRepository.connect(deviceAddress)

        viewModelScope.launch {
            // Listen for incoming data from BLE
            bleRepository.incomingData.collect { (charUuid, bytes) ->
                try {
                    val stringValue = String(bytes, StandardCharsets.UTF_8).trim()
                    // Try parsing as float or keep as string depending on your SensorData model
                    // Using SensorDataEntity directly or via SensorRepository
                    sensorRepository.saveSensorData(
                        com.mechalabs.controller.domain.model.SensorData(
                            sensorId = charUuid.toString(),
                            value = stringValue,
                            timestamp = System.currentTimeMillis()
                        )
                    )

                    // Update UI state in real-time
                    _sensorStates.update { states ->
                        states.map { state ->
                            if (state.id.equals(charUuid.toString(), ignoreCase = true) ||
                                state.controlCharacteristicUuid?.equals(charUuid.toString(), ignoreCase = true) == true) {
                                // For actuators, also update isOn state based on value
                                val isOn = if (state.type.isActuator) {
                                    val intValue = stringValue.toIntOrNull() ?: 0
                                    if (state.actuatorMode == ActuatorMode.TOGGLE) {
                                        stringValue.equals("1", ignoreCase = true) ||
                                        stringValue.equals("on", ignoreCase = true) ||
                                        stringValue.equals("true", ignoreCase = true)
                                    } else {
                                        // For slider mode, > 0 is ON
                                        intValue > 0
                                    }
                                } else {
                                    state.isOn
                                }
                                state.copy(value = stringValue, isOn = isOn)
                            } else {
                                state
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Handle parsing error
                }
            }
        }

        viewModelScope.launch {
            // Observe configurations for the device
            sensorRepository.getConfigsForDevice(deviceAddress).collect { configs ->
                // Ensure we don't overwrite existing real-time values if config re-emits
                _sensorStates.update { currentStates ->
                    configs.map { config ->
                        val existingState = currentStates.find { it.id == config.characteristicUuid }
                        val existingValue = existingState?.value ?: "--"
                        val existingIsOn = existingState?.isOn ?: false
                        SensorState(
                            id = config.characteristicUuid,
                            type = config.type,
                            name = config.name.ifEmpty { config.type.name },
                            value = existingValue,
                            serviceUuid = config.serviceUuid,
                            controlCharacteristicUuid = config.controlCharacteristicUuid,
                            isOn = existingIsOn,
                            actuatorMode = config.actuatorMode,
                            minValue = config.minValue,
                            maxValue = config.maxValue,
                            customUnit = config.customUnit,
                            isCustomActuator = config.isCustomActuator,
                            detectionOperator = config.detectionOperator,
                            detectionThreshold = config.detectionThreshold,
                            detectionThresholdMax = config.detectionThresholdMax,
                            customRulesJson = config.customRulesJson
                        )
                    }
                }
            }
        }
    }

    fun toggleActuator(sensorId: String, controlCharacteristicUuid: String?, newState: Boolean) {
        if (controlCharacteristicUuid == null) return

        viewModelScope.launch {
            try {
                val command = if (newState) ACTUATOR_COMMAND_ON else ACTUATOR_COMMAND_OFF
                val sensorState = _sensorStates.value.find { it.id == sensorId }
                val serviceUuid = sensorState?.serviceUuid ?: run {
                    _errorMessage.value = "Service UUID not found for sensor"
                    return@launch
                }

                val success = bleRepository.writeCharacteristic(
                    serviceUuid,
                    java.util.UUID.fromString(controlCharacteristicUuid),
                    command.toByteArray(StandardCharsets.UTF_8)
                )

                if (success) {
                    _sensorStates.update { states ->
                        states.map { state ->
                            if (state.id == sensorId) {
                                state.copy(isOn = newState, value = if (newState) "ON" else "OFF")
                            } else {
                                state
                            }
                        }
                    }
                } else {
                    _errorMessage.value = "Failed to toggle actuator"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            }
        }
    }

    fun setSliderValue(sensorId: String, controlCharacteristicUuid: String?, value: Int) {
        if (controlCharacteristicUuid == null) return

        viewModelScope.launch {
            try {
                val command = value.toString()
                val sensorState = _sensorStates.value.find { it.id == sensorId }
                val serviceUuid = sensorState?.serviceUuid ?: run {
                    _errorMessage.value = "Service UUID not found for sensor"
                    return@launch
                }

                val success = bleRepository.writeCharacteristic(
                    serviceUuid,
                    java.util.UUID.fromString(controlCharacteristicUuid),
                    command.toByteArray(StandardCharsets.UTF_8)
                )

                if (success) {
                    _sensorStates.update { states ->
                        states.map { state ->
                            if (state.id == sensorId) {
                                state.copy(value = command, isOn = value > 0)
                            } else {
                                state
                            }
                        }
                    }
                } else {
                    _errorMessage.value = "Failed to set slider value"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun disconnect() {
        bleRepository.disconnect()
    }

    fun deleteSensor(sensorId: String) {
        viewModelScope.launch {
            sensorRepository.removeConfig(sensorId)
        }
    }
}
