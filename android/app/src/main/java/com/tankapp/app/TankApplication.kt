package com.tankapp.app

import android.app.Application
import com.tankapp.app.data.worker.PricePollWorker
import com.tankapp.app.di.AppContainer

class TankApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer.get(this)
        PricePollWorker.schedule(this)
    }
}
