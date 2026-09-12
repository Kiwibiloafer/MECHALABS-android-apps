package com.mechalabs.controller.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mechalabs.controller.data.db.dao.SensorConfigDao
import com.mechalabs.controller.data.db.dao.SensorDataDao
import com.mechalabs.controller.data.db.entity.SensorConfigEntity
import com.mechalabs.controller.data.db.entity.SensorDataEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN serviceUuid TEXT NOT NULL DEFAULT ''")
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN isEnabled INTEGER NOT NULL DEFAULT 1")
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN controlCharacteristicUuid TEXT")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN actuatorMode TEXT NOT NULL DEFAULT 'TOGGLE'")
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN minValue INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN maxValue INTEGER NOT NULL DEFAULT 100")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN customUnit TEXT NOT NULL DEFAULT ''")
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN isCustomActuator INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN detectionOperator TEXT NOT NULL DEFAULT '='")
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN detectionThreshold TEXT NOT NULL DEFAULT '1'")
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN detectionThresholdMax TEXT NOT NULL DEFAULT '100'")
        database.execSQL("ALTER TABLE sensor_configs ADD COLUMN customRulesJson TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("DROP TABLE IF EXISTS devices")
    }
}

@Database(
    entities = [SensorConfigEntity::class, SensorDataEntity::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sensorConfigDao(): SensorConfigDao
    abstract fun sensorDataDao(): SensorDataDao
}
