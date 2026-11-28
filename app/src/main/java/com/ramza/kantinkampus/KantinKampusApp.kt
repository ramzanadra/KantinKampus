package com.ramza.kantinkampus

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.ramza.kantinkampus.utils.PreferenceHelper

class KantinKampusApp : Application() {

    companion object {
        lateinit var instance: KantinKampusApp
            private set
        lateinit var prefHelper: PreferenceHelper
            private set
        var isFirebaseAvailable: Boolean = false
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefHelper = PreferenceHelper(this)

        try {
            FirebaseApp.initializeApp(this)
            isFirebaseAvailable = true
            Log.d("KantinKampusApp", "Firebase successfully initialized.")
        } catch (e: Exception) {
            isFirebaseAvailable = false
            Log.w("KantinKampusApp", "Firebase initialization deferred or unavailable: ${e.message}")
        }
    }
}
