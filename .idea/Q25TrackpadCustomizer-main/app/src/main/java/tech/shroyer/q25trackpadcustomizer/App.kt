package tech.shroyer.q25trackpadcustomizer

import android.app.Application

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Shell.init(this)
    }
}
