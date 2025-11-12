package com.example.exploreo

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.exploreo.auth.FacebookCallbackRegistry
import com.google.firebase.FirebaseApp
import com.facebook.FacebookSdk
import com.facebook.appevents.AppEventsLogger

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        // Only initialize Facebook SDK if properly configured
        val facebookAppId = getString(com.example.exploreo.R.string.facebook_app_id)
        val hasFacebookConfigured = !facebookAppId.startsWith("ADD_")
        
        if (hasFacebookConfigured) {
            try {
                FacebookSdk.setAutoInitEnabled(true)
                FacebookSdk.sdkInitialize(applicationContext)
                AppEventsLogger.activateApp(application)
            } catch (e: Exception) {
                // Facebook SDK initialization failed, continue without it
                android.util.Log.e("MainActivity", "Facebook SDK initialization failed", e)
            }
        }
        
        FirebaseApp.initializeApp(this)
        setContent { ExploreoApp() }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        FacebookCallbackRegistry.callbackManager?.onActivityResult(requestCode, resultCode, data)
    }
}