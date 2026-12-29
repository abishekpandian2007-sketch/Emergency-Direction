package com.team.emergencydirection

import android.app.Application
import com.team.emergencydirection.core.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Android Application subclass for Emergency Direction.
 * Initializes Koin Dependency Injection framework for shared KMP modules.
 */
class EmergencyDirectionApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@EmergencyDirectionApp)
            modules(sharedModule)
        }
    }
}
