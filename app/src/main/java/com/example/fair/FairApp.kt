package com.example.fair

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class FairApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        OturumDeposu.baslat(this)
    }
}