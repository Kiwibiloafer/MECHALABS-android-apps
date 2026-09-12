package com.mechalabs.controller.domain.repository

import com.mechalabs.controller.domain.model.BleDevice
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface BleRepository {
    val scannedDevices: Flow<List<BleDevice>>
    val isScanning: Flow<Boolean>
    val connectionState: Flow<ConnectionState>
    val deviceName: Flow<String?>
    val incomingData: Flow<Pair<UUID, ByteArray>>

    fun startScanning()
    fun stopScanning()
    fun connect(deviceAddress: String)
    fun disconnect()
    
    // Commands
    suspend fun writeCharacteristic(serviceUuid: String, charUuid: UUID?, payload: ByteArray): Boolean
}

sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    object Connected : ConnectionState()
    object Ready : ConnectionState() // Services discovered and initialized
    data class Error(val message: String) : ConnectionState()
}
