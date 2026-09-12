package com.mechalabs.controller

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MechaLabsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialization if needed
    }
}
