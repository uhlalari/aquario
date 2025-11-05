package com.br.aquario

import android.app.Application
import com.br.aquario.AquariumApp.Companion.DEBUG
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class AquariumApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        if (DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
    
    companion object {
        const val DEBUG = true
    }
}
