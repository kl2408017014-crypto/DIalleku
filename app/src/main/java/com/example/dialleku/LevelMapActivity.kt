package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class LevelMapActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_level_map)

        val dialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        val scenarioId = intent.getStringExtra("scenarioId") ?: "food"

        val pm = ProgressManager(this)

        // Setup Header
        findViewById<TextView>(R.id.tvDialectName).text = "${dialectId.uppercase()} LEVELS"
        findViewById<TextView>(R.id.tvStarsCount).text = "${pm.getTotalStarsForDialect(dialectId)} ⭐"

        // ✅ FIXED IDs: Matching with XML levelX_card
        val levels = listOf(
            findViewById<MaterialCardView>(R.id.level1_card),
            findViewById<MaterialCardView>(R.id.level2_card),
            findViewById<MaterialCardView>(R.id.level3_card),
            findViewById<MaterialCardView>(R.id.level4_card)
        )

        for (i in levels.indices) {
            val levelNum = i + 1
            val view = levels[i]

            view?.setOnClickListener {
                SoundManager.playPop() // ✅ Play pop sound
                val intent = Intent(this, GameActivity::class.java)
                intent.putExtra("dialectId", dialectId)
                intent.putExtra("scenarioId", scenarioId)
                intent.putExtra("levelNumber", levelNum)
                startActivity(intent)
            }
        }
    }
}
