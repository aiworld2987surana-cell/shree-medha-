package com.example

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class CollegeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                val app = FirebaseApp.initializeApp(this)
                Log.d("CollegeApp", "FirebaseApp initialized: $app")
            }
        } catch (e: Exception) {
            Log.w("CollegeApp", "Firebase initialization info: ${e.message}")
        }
    }
}
