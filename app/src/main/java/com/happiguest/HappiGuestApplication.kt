package com.happiguest

import android.app.Application
import com.happiguest.core.di.AppContainer
import com.happiguest.core.di.DefaultAppContainer

class HappiGuestApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        instance = this
    }

    companion object {
        lateinit var instance: HappiGuestApplication
            private set
    }
}
