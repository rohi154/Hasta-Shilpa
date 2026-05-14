package com.hastashilpa.artisan

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class HastaShilpaApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
