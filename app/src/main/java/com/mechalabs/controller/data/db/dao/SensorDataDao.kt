package com.mechalabs.controller.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mechalabs.controller.data.db.entity.SensorDataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorDataDao {
    @Query("SELECT * FROM sensor_data WHERE charUuid = :sensorId ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentDataForSensor(sensorId: String, limit: Int = 100): Flow<List<SensorDataEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertData(data: SensorDataEntity)

    @Query("DELETE FROM sensor_data WHERE timestamp < :olderThanTime")
    suspend fun clearOldData(olderThanTime: Long)
}
