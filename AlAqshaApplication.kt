package com.example

import android.app.Application
import com.example.di.DatabaseModule

/**
 * AlAqshaApplication - Application class for initialization
 */
class AlAqshaApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize local database connection via DatabaseModule
        DatabaseModule.provideDatabase(this)
    }
}
