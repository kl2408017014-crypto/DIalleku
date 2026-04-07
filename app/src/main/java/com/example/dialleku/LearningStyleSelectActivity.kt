package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class LearningStyleSelectActivity : AppCompatActivity() {

    private var selectedDialect: String = "kelantan"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_learning_style_select)

        selectedDialect = intent.getStringExtra("dialectId") ?: "kelantan"

        val tvSubHeader = findViewById<TextView>(R.id.tvSubHeader)
        val cardQuiz = findViewById<MaterialCardView>(R.id.cardQuiz)
        val cardVideo = findViewById<MaterialCardView>(R.id.cardVideo)
        val cardGame = findViewById<MaterialCardView>(R.id.cardGame)

        tvSubHeader.text = "Mastering the ${selectedDialect.uppercase()} dialect"

        // Quiz tetap melalui ScenarioSelectActivity
        cardQuiz.setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            goToScenario("quiz")
        }

        // ✅ VIDEO: Terus ke VideoLoadingActivity tanpa melalui ScenarioSelectActivity
        cardVideo.setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            val intent = Intent(this, VideoLoadingActivity::class.java)
            intent.putExtra("dialectId", selectedDialect)
            startActivity(intent)
        }

        // Terus ke GameTypeSelectActivity
        cardGame.setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            val intent = Intent(this, GameTypeSelectActivity::class.java)
            intent.putExtra("dialectId", selectedDialect)
            intent.putExtra("scenarioId", "all")
            startActivity(intent)
        }
    }

    private fun goToScenario(style: String) {
        val intent = Intent(this, ScenarioSelectActivity::class.java)
        intent.putExtra("dialectId", selectedDialect)
        intent.putExtra("learningStyle", style)
        startActivity(intent)
    }
}
