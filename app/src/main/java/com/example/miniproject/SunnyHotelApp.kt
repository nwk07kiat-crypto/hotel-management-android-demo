package com.example.miniproject

import android.app.Application
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.DefaultAppContainer

class SunnyHotelApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
