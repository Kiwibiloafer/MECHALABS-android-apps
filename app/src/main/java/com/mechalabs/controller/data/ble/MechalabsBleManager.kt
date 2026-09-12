package com.mechalabs.controller.data.ble

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import no.nordicsemi.android.ble.BleManager
import no.nordicsemi.android.ble.ktx.suspend
import java.util.UUID

class MechalabsBleManager(context: Context) : BleManager(context) {
    
    private val GAP_SERVICE_UUID = UUID.fromString("00001800-0000-1000-8000-00805F9B34FB")
    private val GAP_DEVICE_NAME_UUID = UUID.fromString("00002A00-0000-1000-8000-00805F9B34FB")

    private val _connectionState = MutableStateFlow<com.mechalabs.controller.domain.repository.ConnectionState>(
        com.mechalabs.controller.domain.repository.ConnectionState.Disconnected
    )
    val connectionStateFlow = _connectionState.asStateFlow()

    private val _deviceName = MutableStateFlow<String?>(null)
    val deviceNameFlow = _deviceName.asStateFlow()
    
    // Flow to emit incoming data: Pair of Characteristic UUID and Data
    private val _incomingData = kotlinx.coroutines.flow.MutableSharedFlow<Pair<UUID, ByteArray>>(extraBufferCapacity = 64)
    val incomingDataFlow = _incomingData.asSharedFlow()

    // Store discovered characteristics
    private val characteristics = mutableMapOf<Pair<UUID, UUID>, BluetoothGattCharacteristic>()

    override fun getGattCallback(): BleManagerGattCallback = GattCallback()

    private inner class GattCallback : BleManagerGattCallback() {
        override fun isRequiredServiceSupported(gatt: BluetoothGatt): Boolean {
            // Here we can parse services and characteristics
            characteristics.clear()
            gatt.services.forEach { service ->
                service.characteristics.forEach { char ->
                    characteristics[Pair(service.uuid, char.uuid)] = char
                }
            }
            return true // We accept any device for now, will filter later based on universally mapped sensors
        }

        override fun initialize() {
            // Setup notifications for known sensor characteristics here if needed
            Log.d("BleManager", "Services initialized")
            
            // Attempt to read GAP Device Name
            readCharacteristic(characteristics[Pair(GAP_SERVICE_UUID, GAP_DEVICE_NAME_UUID)])
                .with { _, data ->
                    data.getStringValue(0)?.let { name ->
                        _deviceName.value = name
                        Log.d("BleManager", "Read GAP Device Name: $name")
                    }
                }
                .enqueue()
                
            // Auto-subscribe to all notify/indicate characteristics
            characteristics.values.forEach { char ->
                val properties = char.properties
                if ((properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0 || 
                    (properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0) {
                    
                    setNotificationCallback(char).with { _, data ->
                        data.value?.let { bytes ->
                            _incomingData.tryEmit(Pair(char.uuid, bytes))
                        }
                    }
                    enableNotifications(char).enqueue()
                    Log.d("BleManager", "Enabled notifications for ${char.uuid}")
                }
            }
                
            _connectionState.value = com.mechalabs.controller.domain.repository.ConnectionState.Ready
        }

        override fun onDeviceDisconnected() {
            characteristics.clear()
            _connectionState.value = com.mechalabs.controller.domain.repository.ConnectionState.Disconnected
        }

        override fun onServicesInvalidated() {
            characteristics.clear()
        }
    }

    override fun log(priority: Int, message: String) {
        Log.println(priority, "MechalabsBleManager", message)
    }

    // Wrap connect to update flow
    fun connectDevice(device: BluetoothDevice) {
        _connectionState.value = com.mechalabs.controller.domain.repository.ConnectionState.Connecting
        connect(device)
            .retry(3, 100)
            .useAutoConnect(false)
            .done {
                _connectionState.value = com.mechalabs.controller.domain.repository.ConnectionState.Connected
            }
            .fail { _, status ->
                _connectionState.value = com.mechalabs.controller.domain.repository.ConnectionState.Error("Connection failed with status $status")
            }
            .enqueue()
    }

    // Write data to a specific characteristic
    suspend fun writeData(serviceUuid: UUID, charUuid: UUID, data: ByteArray): Boolean {
        val characteristic = characteristics[Pair(serviceUuid, charUuid)]
        if (characteristic == null) {
            Log.e("MechalabsBleManager", "Characteristic not found for Pair($serviceUuid, $charUuid)")
            return false
        }

        return try {
            writeCharacteristic(characteristic, data, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT)
                .suspend()
            true
        } catch (e: Exception) {
            Log.e("MechalabsBleManager", "Failed to write data", e)
            false
        }
    }
}
