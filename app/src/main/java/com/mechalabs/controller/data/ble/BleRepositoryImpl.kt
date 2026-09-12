package com.mechalabs.controller.data.ble

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import com.mechalabs.controller.domain.model.BleDevice
import com.mechalabs.controller.domain.repository.BleRepository
import com.mechalabs.controller.domain.repository.ConnectionState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scanner: BleScannerImpl
) : BleRepository {

    private val bluetoothManager by lazy {
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    }
    
    private val bluetoothAdapter: BluetoothAdapter? by lazy { bluetoothManager.adapter }
    
    private var bleManager: MechalabsBleManager? = null

    override val scannedDevices: Flow<List<BleDevice>> = scanner.scannedDevices
    
    override val isScanning: Flow<Boolean> = scanner.isScanning

    // We can expose the manager's connection flow if it exists, otherwise disconnected
    override val connectionState: Flow<ConnectionState>
        get() = bleManager?.connectionStateFlow ?: kotlinx.coroutines.flow.MutableStateFlow(ConnectionState.Disconnected)

    override val deviceName: Flow<String?>
        get() = bleManager?.deviceNameFlow ?: kotlinx.coroutines.flow.MutableStateFlow(null)

    override val incomingData: Flow<Pair<UUID, ByteArray>>
        get() = bleManager?.incomingDataFlow ?: kotlinx.coroutines.flow.emptyFlow()

    override fun startScanning() {
        scanner.startScan()
    }

    override fun stopScanning() {
        scanner.stopScan()
    }

    override fun connect(deviceAddress: String) {
        val device = bluetoothAdapter?.getRemoteDevice(deviceAddress) ?: return
        
        // Stop scanning before connecting
        stopScanning()
        
        // Initialize new manager if needed
        if (bleManager == null) {
            bleManager = MechalabsBleManager(context)
        }
        
        bleManager?.connectDevice(device)
    }

    override fun disconnect() {
        bleManager?.disconnect()?.enqueue()
    }

    override suspend fun writeCharacteristic(
        serviceUuid: String,
        charUuid: UUID?,
        payload: ByteArray
    ): Boolean {
        return bleManager?.writeData(
            UUID.fromString(serviceUuid),
            charUuid ?: return false,
            payload
        ) ?: false
    }
}
