package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // 1. Ambil data dengan selamat
        val score = intent.getIntExtra("score", 0)
        val total = intent.getIntExtra("total", 10)
        val dialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        val scenarioId = intent.getStringExtra("scenarioId") ?: "food"
        val levelNumber = intent.getIntExtra("levelNumber", 1)
        val gameType = intent.getStringExtra("gameType") ?: "quiz"
        val reviewList = intent.getParcelableArrayListExtra<ReviewItem>("reviewList") ?: arrayListOf()

        val pm = ProgressManager(this)
        val oldLevel = pm.getLevel()

        val lottieResult = findViewById<LottieAnimationView>(R.id.lottieResult)
        val tvTitle = findViewById<TextView>(R.id.tvResultTitle)
        val tvScore = findViewById<TextView>(R.id.tvScore)
        val tvXP = findViewById<TextView>(R.id.tvXP)
        val tvLevel = findViewById<TextView>(R.id.tvLevel)
        val tvStars = findViewById<TextView>(R.id.tvStarsResult)

        // 2. Kira ganjaran
        val percent = if (total > 0) (score.toFloat() / total.toFloat()) * 100 else 0f
        val xpEarned = score * 10
        val starsEarned = when {
            percent >= 100f -> 3
            percent >= 70f -> 2
            percent >= 40f -> 1
            else -> 0
        }

        // 3. Simpan Progress
        try {
            pm.addXP(xpEarned)
            pm.saveStars(dialectId, scenarioId, levelNumber, starsEarned)
            pm.incrementScenarioCount(dialectId, scenarioId)
            pm.incrementCategoryCount(gameType)
            
            // ✅ Check for newly unlocked achievements
            checkForAchievements(pm)
            
        } catch (e: Exception) {
            Log.e("ResultActivity", "Error saving progress: ${e.message}")
        }

        val newLevel = pm.getLevel()

        // 4. Update UI
        tvScore.text = "Score: $score / $total"
        tvXP.text = "+$xpEarned"
        tvLevel.text = newLevel.toString()
        tvStars.text = "⭐".repeat(starsEarned).ifEmpty { "No Stars" }

        // ✅ Reward sound for the result
        if (starsEarned > 0) SoundManager.playReward()

        if (percent >= 50f) {
            tvTitle.text = "EXCELLENT! 🎉"
            lottieResult.setAnimation(R.raw.success)
        } else {
            tvTitle.text = "KEEP TRYING! 💪"
            lottieResult.setAnimation(R.raw.error)
        }
        lottieResult.playAnimation()

        // Check Level Up
        if (newLevel > oldLevel) {
            SoundManager.playLevelUp()
            try {
                val levelUpIntent = Intent(this, LevelUpActivity::class.java)
                levelUpIntent.putExtra("newLevel", newLevel)
                startActivity(levelUpIntent)
            } catch (e: Exception) {
                Log.e("ResultActivity", "Error opening LevelUp: ${e.message}")
            }
        }

        // 5. Button Logic
        findViewById<MaterialButton>(R.id.btnReviewAnswers).setOnClickListener {
            SoundManager.playPop()
            val intent = Intent(this, ReviewActivity::class.java)
            intent.putParcelableArrayListExtra("reviewList", reviewList)
            startActivity(intent)
        }

        findViewById<MaterialButton>(R.id.btnPlayAgain).setOnClickListener {
            SoundManager.playPop()
            val nextIntent = when(gameType) {
                "quiz" -> GameActivity::class.java
                "typing" -> GameTypingActivity::class.java
                "matching" -> GameMatchingActivity::class.java
                "ordering" -> GameOrderingActivity::class.java
                else -> GameActivity::class.java
            }
            val intent = Intent(this, nextIntent)
            intent.putExtra("dialectId", dialectId)
            intent.putExtra("scenarioId", scenarioId)
            intent.putExtra("levelNumber", levelNumber)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        findViewById<MaterialButton>(R.id.btnFinish).setOnClickListener {
            SoundManager.playPop()
            // ✅ Correct Navigation Flow:
            // If gameType is "quiz", go back to ScenarioSelectActivity
            // If it's a game (ordering, matching, typing), go back to GameTypeSelectActivity
            val nextIntentClass = if (gameType == "quiz") {
                ScenarioSelectActivity::class.java
            } else {
                GameTypeSelectActivity::class.java
            }
            
            val intent = Intent(this, nextIntentClass)
            intent.putExtra("dialectId", dialectId)
            intent.putExtra("scenarioId", scenarioId)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun checkForAchievements(pm: ProgressManager) {
        val currentXP = pm.getXP()
        val currentLevel = pm.getLevel()
        
        // Get all achievements from provider
        AchievementProvider.allAchievements.forEach { achievement ->
            // Check if user has already unlocked this (using a simple key in prefs for this example)
            val prefs = getSharedPreferences("achievements_unlocked", android.content.Context.MODE_PRIVATE)
            val isUnlocked = prefs.getBoolean(achievement.id, false)
            
            if (!isUnlocked) {
                var metCriteria = false
                if (achievement.targetXP > 0 && currentXP >= achievement.targetXP) metCriteria = true
                if (achievement.targetLevel > 0 && currentLevel >= achievement.targetLevel) metCriteria = true
                
                if (metCriteria) {
                    // Mark as unlocked
                    prefs.edit().putBoolean(achievement.id, true).apply()
                    // Show Notification
                    showAchievementDialog(achievement)
                }
            }
        }
    }

    private fun showAchievementDialog(achievement: Achievement) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_achievement_unlocked, null)
        val dialog = MaterialAlertDialogBuilder(this, R.style.Theme_DIalleku)
            .setView(dialogView)
            .create()

        dialogView.findViewById<TextView>(R.id.tvAchievementName).text = achievement.name
        dialogView.findViewById<TextView>(R.id.tvAchievementDesc).text = achievement.description
        dialogView.findViewById<ImageView>(R.id.imgAchievementIcon).setImageResource(achievement.iconResId)

        dialogView.findViewById<MaterialButton>(R.id.btnCollectAchievement).setOnClickListener {
            SoundManager.playPop()
            dialog.dismiss()
        }

        SoundManager.playReward() 
        dialog.show()
    }
}
