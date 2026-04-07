package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProgressActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progress)

        val pm = ProgressManager(this)

        // --- 1. Header: Level & XP ---
        val currentLevel = pm.getLevel()
        val currentXP = pm.getXP()
        
        // Use the same logic as ProgressManager or a fixed scale
        val nextLevelXP = currentLevel * 100 
        
        findViewById<TextView>(R.id.tvLevel).text = currentLevel.toString()
        findViewById<TextView>(R.id.tvXP).text = "$currentXP / $nextLevelXP XP"
        
        val pbXpMain = findViewById<ProgressBar>(R.id.pbXpMain)
        pbXpMain.max = nextLevelXP
        pbXpMain.progress = currentXP

        // --- 2. Category Mastery Section ---
        val quizCount = pm.getCategoryCount("quiz")
        val orderingCount = pm.getCategoryCount("ordering")
        val matchingCount = pm.getCategoryCount("matching")
        val typingCount = pm.getCategoryCount("typing")
        val videoCount = pm.getCategoryCount("video")

        // Set progress (Example: 10 sessions = 100%)
        findViewById<ProgressBar>(R.id.pbCatQuiz).progress = (quizCount * 10).coerceAtMost(100)
        findViewById<ProgressBar>(R.id.pbCatOrdering).progress = (orderingCount * 10).coerceAtMost(100)
        findViewById<ProgressBar>(R.id.pbCatMatching).progress = (matchingCount * 10).coerceAtMost(100)
        findViewById<ProgressBar>(R.id.pbCatTyping).progress = (typingCount * 10).coerceAtMost(100)
        findViewById<ProgressBar>(R.id.pbCatVideo).progress = (videoCount * 10).coerceAtMost(100)

        // Navigation bar logic
        findViewById<TextView>(R.id.tvNavHome).setOnClickListener {
            finish()
        }

        
        findViewById<TextView>(R.id.tvNavProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }

        // tvNavProgress is current page
    }
}
