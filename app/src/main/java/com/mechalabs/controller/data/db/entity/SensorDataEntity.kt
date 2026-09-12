package com.mechalabs.controller.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensor_data")
data class SensorDataEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val charUuid: String, // Foreign key to config
    val deviceAddress: String,
    val rawValue: String, // Store raw value to parse flexibly later
    val timestamp: Long
)
