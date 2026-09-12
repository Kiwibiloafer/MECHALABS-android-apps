package com.mechalabs.controller.domain.model

data class BleDevice(
    val address: String,
    val name: String?,
    val rssi: Int,
    val isConnectable: Boolean = true
)
