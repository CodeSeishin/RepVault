package com.shadowhokageforge.repvault

import android.app.Application
import com.shadowhokageforge.repvault.di.AppContainer

class RepVaultApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
