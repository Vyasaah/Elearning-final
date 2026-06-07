package com.example.elearning

import android.app.Application
import com.google.firebase.FirebaseApp
import com.example.elearning.api.RetrofitClient

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        FirebaseApp.initializeApp(this)
        RetrofitClient.init(this)
    }
}