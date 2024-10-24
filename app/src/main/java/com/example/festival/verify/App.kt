package com.example.festival.verify

import android.app.Application
import android.util.Log

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FaceSdk.start(this) { ok, message -> Log.i("wristband-face-match", "engine ready=$ok ($message)") }
    }
}
