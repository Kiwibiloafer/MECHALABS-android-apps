package com.mechalabs.controller.data.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.util.Log
import com.mechalabs.controller.domain.model.BleDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@SuppressLint("MissingPermission")
@Singleton
class BleScannerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val bluetoothManager by lazy {
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    }
    
    private val bluetoothAdapter by lazy { bluetoothManager.adapter }
    private val scanner by lazy { bluetoothAdapter?.bluetoothLeScanner }

    private val _scannedDevicesMap = MutableStateFlow<Map<String, BleDevice>>(emptyMap())
    
    private val _scannedDevices = MutableStateFlow<List<BleDevice>>(emptyList())
    val scannedDevices: StateFlow<List<BleDevice>> = _scannedDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Default)

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val rssi = result.rssi
            val name = result.scanRecord?.deviceName ?: device.name
            
            val bleDevice = BleDevice(
                address = device.address,
                name = name,
                rssi = rssi,
                isConnectable = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    result.isConnectable
                } else {
                    true
                }
            )

            _scannedDevicesMap.update { currentMap ->
                val newMap = currentMap.toMutableMap()
                newMap[bleDevice.address] = bleDevice
                newMap
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e("BleScanner", "Scan failed with error: $errorCode")
            _isScanning.value = false
        }
    }

    init {
        scope.launch {
            _scannedDevicesMap.collect { map ->
                _scannedDevices.value = map.values.toList().sortedByDescending { it.rssi }
            }
        }
    }

    fun startScan() {
        if (bluetoothAdapter?.isEnabled == false) return
        if (_isScanning.value) return
        
        _scannedDevicesMap.value = emptyMap()
        
        try {
            scanner?.startScan(scanCallback)
            _isScanning.value = true
        } catch (e: Exception) {
            Log.e("BleScanner", "Failed to start scan", e)
        }
    }

    fun stopScan() {
        if (!_isScanning.value) return
        
        try {
            scanner?.stopScan(scanCallback)
        } catch (e: Exception) {
            Log.e("BleScanner", "Failed to stop scan", e)
        } finally {
            _isScanning.value = false
        }
    }
}
