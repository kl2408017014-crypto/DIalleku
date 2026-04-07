package com.example.dialleku

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ComboStreakActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_combo_streak)

        val comboCount = intent.getIntExtra("comboCount", 3)
        findViewById<TextView>(R.id.tvComboCount).text = comboCount.toString()

        // Auto-finish after 2 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, 2000)
    }

    override fun onBackPressed() {
        // Disable back button during streak animation
    }
}
