package com.example.dialleku

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AnimationUtils
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class MainMenuActivity : AppCompatActivity() {

    private fun pressEffect(view: View) {
        view.startAnimation(AnimationUtils.loadAnimation(this, R.anim.btn_press))
        SoundManager.playPop() // ✅ Play pop sound on button press
    }

    private fun animateXpBar(pb: ProgressBar, to: Int, max: Int) {
        pb.max = max
        ValueAnimator.ofInt(0, to).apply {
            duration = 600
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { pb.progress = it.animatedValue as Int }
            start()
        }
    }

    private fun updateXpUi(pm: ProgressManager) {
        val level = pm.getLevel()
        val totalXp = pm.getXP()

        val currentLevelStart = pm.getXpThresholdForLevel(level)
        val nextLevelStart = pm.getXpThresholdForLevel(level + 1)
        
        val xpInCurrentLevel = totalXp - currentLevelStart
        val xpNeededForNextLevel = nextLevelStart - currentLevelStart

        findViewById<TextView>(R.id.tvXpLevel).text =
            "Level $level • $xpInCurrentLevel/$xpNeededForNextLevel XP"

        val pb = findViewById<ProgressBar>(R.id.pbXp)
        animateXpBar(pb, xpInCurrentLevel, xpNeededForNextLevel)

        findViewById<TextView>(R.id.tvStars).text = "⭐ ${pm.getTotalStarsAll()}" 
    }

    private fun goTo(cls: Class<*>) {
        startActivity(Intent(this, cls))
        overridePendingTransition(
            android.R.anim.slide_in_left,
            android.R.anim.slide_out_right
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        // Ensure BGM is playing
        SoundManager.playBGM(this, R.raw.background)

        val pm = ProgressManager(this)
        updateXpUi(pm)

        val fs = FirestoreService()
        fs.loadProgress { data ->
            if (data == null) return@loadProgress

            val xp = (data["xp"] as? Long)?.toInt() ?: 0
            val level = (data["level"] as? Long)?.toInt() ?: 1

            val bestScoresRaw = data["bestScores"] as? Map<*, *> ?: emptyMap<Any, Any>()
            val scenarioCountsRaw = data["scenarioCounts"] as? Map<*, *> ?: emptyMap<Any, Any>()

            val bestScores = bestScoresRaw.mapNotNull { (k, v) ->
                val key = k as? String ?: return@mapNotNull null
                val value = (v as? Long)?.toInt() ?: 0
                key to value
            }.toMap()

            val scenarioCounts = scenarioCountsRaw.mapNotNull { (k, v) ->
                val key = k as? String ?: return@mapNotNull null
                val value = (v as? Long)?.toInt() ?: 0
                key to value
            }.toMap()

            pm.setFullProgress(
                xp = xp,
                level = level,
                bestScores = bestScores,
                scenarioCounts = scenarioCounts
            )

            runOnUiThread {
                updateXpUi(pm)
            }
        }

        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        val cardJourney = findViewById<MaterialCardView>(R.id.cardJourney)
        val cardDictionary = findViewById<MaterialCardView>(R.id.cardDictionary)
        val cardLeaderboard = findViewById<MaterialCardView>(R.id.cardLeaderboard)

        btnContinue.setOnClickListener {
            pressEffect(it)
            goTo(DialectSelectActivity::class.java)
        }

        cardJourney.setOnClickListener {
            pressEffect(it)
            goTo(DialectSelectActivity::class.java)
        }

        cardDictionary.setOnClickListener {
            pressEffect(it)
            goTo(DictionaryActivity::class.java)
        }

        cardLeaderboard.setOnClickListener {
            pressEffect(it)
            goTo(LeaderboardActivity::class.java)
        }

        findViewById<TextView>(R.id.tvNavHome).setOnClickListener { pressEffect(it) }
        findViewById<TextView>(R.id.tvNavProgress).setOnClickListener { 
            pressEffect(it)
            goTo(ProgressActivity::class.java) 
        }
        findViewById<TextView>(R.id.tvNavProfile).setOnClickListener { 
            pressEffect(it)
            goTo(ProfileActivity::class.java) 
        }
    }

    override fun onResume() {
        super.onResume()
        updateXpUi(ProgressManager(this))
        SoundManager.playBGM(this, R.raw.background)
    }
}
