package com.shadowhokageforge.hevyclone

import android.app.Application
import com.shadowhokageforge.hevyclone.di.AppContainer

class HevyApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
