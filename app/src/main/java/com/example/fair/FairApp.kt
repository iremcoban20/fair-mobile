package com.example.fair

import android.app.Application

class FairApp : Application() {
    override fun onCreate() {
        super.onCreate()
        OturumDeposu.baslat(this)
    }
}