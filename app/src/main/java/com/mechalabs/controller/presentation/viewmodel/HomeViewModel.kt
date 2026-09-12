package com.mechalabs.controller.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mechalabs.controller.domain.model.BleDevice
import com.mechalabs.controller.domain.repository.BleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val bleRepository: BleRepository
) : ViewModel() {

    val devices: StateFlow<List<BleDevice>> = bleRepository.scannedDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isScanning: StateFlow<Boolean> = bleRepository.isScanning
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun startScan() {
        bleRepository.startScanning()
    }

    fun stopScan() {
        bleRepository.stopScanning()
    }

    fun connectDevice(address: String) {
        bleRepository.connect(address)
    }
}
