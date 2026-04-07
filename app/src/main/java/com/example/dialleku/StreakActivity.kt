package com.example.dialleku

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class StreakActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_streak)

        val pm = ProgressManager(this)
        
        // Check if this is a combo streak or a daily streak
        val isCombo = intent.getBooleanExtra("isCombo", false)
        val comboCount = intent.getIntExtra("comboCount", 0)
        
        val tvStreakCount = findViewById<TextView>(R.id.tvStreakCount)
        val tvStreakTitle = findViewById<TextView>(R.id.tvStreakTitle)
        val tvStreakDesc = findViewById<TextView>(R.id.tvStreakDesc)

        if (isCombo) {
            tvStreakCount.text = comboCount.toString()
            tvStreakTitle.text = "COMBO STREAK!"
            tvStreakDesc.text = "Incredible! You've got $comboCount correct in a row!"
        } else {
            val streakCount = pm.getStreak()
            tvStreakCount.text = streakCount.toString()
            tvStreakTitle.text = "DAY STREAK!"
            tvStreakDesc.text = "You're on fire! Keep it up to reach your goals."
        }

        findViewById<MaterialButton>(R.id.btnContinueStreak).setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            finish()
        }
    }
}
