package com.animal.kingdom

import android.app.Application
import com.animal.kingdom.data.RetrofitClient

class AnimalApp : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.initialize(this)
    }
}