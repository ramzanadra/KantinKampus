package com.ramza.kantinkampus.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.databinding.ActivitySplashBinding
import com.ramza.kantinkampus.ui.auth.LoginActivity
import com.ramza.kantinkampus.ui.main.MainActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.getMainLooper()).postDelayed({
            val prefHelper = KantinKampusApp.prefHelper
            if (prefHelper.isLoggedIn() && prefHelper.getUser() != null) {
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
            finish()
        }, 1500)
    }
}
