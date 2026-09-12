package com.mechalabs.controller.domain.repository

import com.mechalabs.controller.domain.model.SensorConfig
import com.mechalabs.controller.domain.model.SensorData
import kotlinx.coroutines.flow.Flow

interface SensorRepository {
    fun getConfigsForDevice(deviceAddress: String): Flow<List<SensorConfig>>
    suspend fun saveConfig(config: SensorConfig)
    suspend fun removeConfig(configId: String)
    
    fun getRecentDataForSensor(sensorId: String): Flow<List<SensorData>>
    suspend fun saveSensorData(data: SensorData)
}
