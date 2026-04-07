package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GameLoadingActivity : AppCompatActivity() {

    private val gameTips = listOf(
        "Pay attention to the English hints if you get stuck!",
        "Each correct answer earns you 10 XP!",
        "Be careful! You only have 3 hearts per session.",
        "Getting 10/10 will reward you with a Perfect Score!",
        "Daily practice helps you master dialects faster."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_loading)

        val dialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        val scenarioId = intent.getStringExtra("scenarioId") ?: "all"
        val gameType = intent.getStringExtra("gameType") ?: "quiz"

        findViewById<TextView>(R.id.tvGameTip).text = gameTips.random()

        // Simulasi loading selama 3 saat sebelum masuk ke game
        Handler(Looper.getMainLooper()).postDelayed({
            val nextIntent = when (gameType) {
                "quiz" -> Intent(this, GameActivity::class.java)
                "ordering" -> Intent(this, GameOrderingActivity::class.java)
                "matching" -> Intent(this, GameMatchingActivity::class.java)
                "typing" -> Intent(this, GameTypingActivity::class.java)
                else -> Intent(this, GameActivity::class.java)
            }
            
            nextIntent.putExtra("dialectId", dialectId)
            nextIntent.putExtra("scenarioId", scenarioId)
            startActivity(nextIntent)
            finish()
        }, 3000)
    }
}
