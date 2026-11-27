package com.undip.dalangku

import android.app.Application

/**
 * Application class DALANGKU.
 * Menginisialisasi [AppContainer] untuk dependency injection manual.
 */
class DalangkuApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
