package com.example.autocallblocker

import android.app.Application
import com.example.autocallblocker.di.AppContainer

class AutoCallBlockerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
