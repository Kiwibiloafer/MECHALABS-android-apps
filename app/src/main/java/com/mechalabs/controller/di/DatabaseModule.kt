package com.mechalabs.controller.di

import android.content.Context
import androidx.room.Room
import com.mechalabs.controller.data.db.AppDatabase
import com.mechalabs.controller.data.db.MIGRATION_1_2
import com.mechalabs.controller.data.db.MIGRATION_2_3
import com.mechalabs.controller.data.db.MIGRATION_3_4
import com.mechalabs.controller.data.db.MIGRATION_4_5
import com.mechalabs.controller.data.db.dao.SensorConfigDao
import com.mechalabs.controller.data.db.dao.SensorDataDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "mechalabs_db"
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
        .build()
    }

    @Provides
    fun provideSensorConfigDao(appDatabase: AppDatabase): SensorConfigDao {
        return appDatabase.sensorConfigDao()
    }

    @Provides
    fun provideSensorDataDao(appDatabase: AppDatabase): SensorDataDao {
        return appDatabase.sensorDataDao()
    }
}
