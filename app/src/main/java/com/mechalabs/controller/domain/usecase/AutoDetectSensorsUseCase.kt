package com.mechalabs.controller.domain.usecase

import android.bluetooth.BluetoothGattCharacteristic
import com.mechalabs.controller.domain.model.SensorConfig
import com.mechalabs.controller.domain.model.SensorType
import java.util.UUID
import javax.inject.Inject

class AutoDetectSensorsUseCase @Inject constructor() {

    // Common UUID prefixes/suffixes or full UUIDs used in popular ESP32 BLE sketches
    companion object {
        // Example base UUIDs for standard BLE profiles or custom ones
        const val ENVIRONMENTAL_SENSING_SERVICE = "0000181a-0000-1000-8000-00805f9b34fb"
        const val TEMP_CHAR = "00002a6e-0000-1000-8000-00805f9b34fb"
        const val HUMIDITY_CHAR = "00002a6f-0000-1000-8000-00805f9b34fb"
        
        // Custom UUIDs commonly used in generic tutorials (e.g. Neil Kolban ESP32 BLE)
        const val CUSTOM_RELAY_CHAR = "0000ffe1-0000-1000-8000-00805f9b34fb"
        const val CUSTOM_LIGHT_CHAR = "00002a77-0000-1000-8000-00805f9b34fb"
    }

    operator fun invoke(
        deviceAddress: String, 
        discoveredCharacteristics: List<Pair<UUID, UUID>> // Pair of <ServiceUUID, CharacteristicUUID>
    ): List<SensorConfig> {
        
        return discoveredCharacteristics.mapIndexed { index, uuidPair ->
            val serviceUuid = uuidPair.first.toString()
            val charUuid = uuidPair.second.toString()
            
            val type = determineSensorType(charUuid)
            
            SensorConfig(
                id = "${deviceAddress}_$charUuid",
                deviceAddress = deviceAddress,
                type = type,
                name = "${type.displayName} ${index + 1}",
                serviceUuid = serviceUuid,
                characteristicUuid = charUuid
            )
        }
    }

    private fun determineSensorType(characteristicUuid: String): SensorType {
        return when (characteristicUuid) {
            TEMP_CHAR -> SensorType.TEMPERATURE
            HUMIDITY_CHAR -> SensorType.HUMIDITY
            CUSTOM_RELAY_CHAR -> SensorType.RELAY
            CUSTOM_LIGHT_CHAR -> SensorType.LIGHT
            // Add more mappings here for Gas, Motion based on expected ESP32 firmware UUIDs
            else -> SensorType.UNKNOWN
        }
    }
}
