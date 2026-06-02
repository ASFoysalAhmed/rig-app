package com.example

import android.app.Application

class WorkshopApplication : Application() {
    companion object {
        lateinit var instance: WorkshopApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
