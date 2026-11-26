package com.bracelet.pricing

import android.app.Application
import com.bracelet.pricing.di.AppContainer
import com.bracelet.pricing.di.DefaultAppContainer

/**
 * Custom [Application] class initializing the global dependency injection [AppContainer].
 */
class BraceletApplication : Application() {

    /**
     * Singleton dependency container managing app-wide repositories and use cases.
     */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
