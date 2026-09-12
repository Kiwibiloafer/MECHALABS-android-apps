package com.mechalabs.controller.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mechalabs.controller.data.db.entity.SensorConfigEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorConfigDao {
    @Query("SELECT * FROM sensor_configs WHERE deviceAddress = :deviceAddress")
    fun getConfigsForDevice(deviceAddress: String): Flow<List<SensorConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfig(config: SensorConfigEntity)

    @Query("DELETE FROM sensor_configs WHERE charUuid = :charUuid")
    suspend fun deleteConfig(charUuid: String)
}
