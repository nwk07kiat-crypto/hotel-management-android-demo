package com.example.miniproject

import android.app.Application
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.DefaultAppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SunnyHotelApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        CoroutineScope(Dispatchers.IO).launch {
            container.supabaseSyncManager.pullAllFromSupabase()
        }
    }
}
