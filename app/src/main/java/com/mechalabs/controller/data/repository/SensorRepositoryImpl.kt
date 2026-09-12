package com.mechalabs.controller.data.repository

import com.mechalabs.controller.data.db.dao.SensorConfigDao
import com.mechalabs.controller.data.db.dao.SensorDataDao
import com.mechalabs.controller.data.db.entity.SensorConfigEntity
import com.mechalabs.controller.data.db.entity.SensorDataEntity
import com.mechalabs.controller.domain.model.ActuatorMode
import com.mechalabs.controller.domain.model.SensorConfig
import com.mechalabs.controller.domain.model.SensorData
import com.mechalabs.controller.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorRepositoryImpl @Inject constructor(
    private val configDao: SensorConfigDao,
    private val dataDao: SensorDataDao
) : SensorRepository {

    override fun getConfigsForDevice(deviceAddress: String): Flow<List<SensorConfig>> {
        return configDao.getConfigsForDevice(deviceAddress).map { list ->
            list.map { entity ->
                SensorConfig(
                    id = entity.charUuid,
                    deviceAddress = entity.deviceAddress,
                    type = entity.sensorType,
                    name = entity.alias,
                    serviceUuid = entity.serviceUuid,
                    characteristicUuid = entity.charUuid,
                    controlCharacteristicUuid = entity.controlCharacteristicUuid,
                    actuatorMode = entity.actuatorMode,
                    minValue = entity.minValue,
                    maxValue = entity.maxValue,
                    customUnit = entity.customUnit,
                    isCustomActuator = entity.isCustomActuator,
                    detectionOperator = entity.detectionOperator,
                    detectionThreshold = entity.detectionThreshold,
                    detectionThresholdMax = entity.detectionThresholdMax,
                    customRulesJson = entity.customRulesJson
                )
            }
        }
    }

    override suspend fun saveConfig(config: SensorConfig) {
        configDao.insertConfig(
            SensorConfigEntity(
                charUuid = config.id, // assuming id is the characteristicUuid
                deviceAddress = config.deviceAddress,
                sensorType = config.type,
                alias = config.name,
                serviceUuid = config.serviceUuid,
                isEnabled = true,
                controlCharacteristicUuid = config.controlCharacteristicUuid,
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
        )
    }

    override suspend fun removeConfig(configId: String) {
        configDao.deleteConfig(configId)
    }

    override fun getRecentDataForSensor(sensorId: String): Flow<List<SensorData>> {
        return dataDao.getRecentDataForSensor(sensorId).map { list ->
            list.map { entity ->
                SensorData(
                    id = entity.id,
                    sensorId = entity.charUuid,
                    value = entity.rawValue,
                    timestamp = entity.timestamp
                )
            }
        }
    }

    override suspend fun saveSensorData(data: SensorData) {
        dataDao.insertData(
            SensorDataEntity(
                id = data.id,
                charUuid = data.sensorId,
                deviceAddress = "", // Not present in domain model
                rawValue = data.value,
                timestamp = data.timestamp
            )
        )
    }
}
