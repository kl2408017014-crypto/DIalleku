package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // ✅ Initialize SoundManager and start main BGM
        SoundManager.init(applicationContext)
        SoundManager.playBGM(this, R.raw.background)

        // ✅ Initialize Theme based on saved preference
        val pm = ProgressManager(this)
        pm.applyTheme(pm.isDarkMode())

        // ✅ Tunggu 3 saat supaya user boleh nampak loading screen yang cantik
        Handler(Looper.getMainLooper()).postDelayed({
            val next = if (FirebaseAuth.getInstance().currentUser != null) {
                MainMenuActivity::class.java
            } else {
                LoginActivity::class.java
            }

            startActivity(Intent(this, next))
            finish()
        }, 3000)
    }
}
