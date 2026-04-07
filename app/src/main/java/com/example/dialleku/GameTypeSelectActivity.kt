package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class GameTypeSelectActivity : AppCompatActivity() {

    private var currentDialectId: String = "kelantan"
    private var scenarioId: String = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_type_select)

        currentDialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        scenarioId = intent.getStringExtra("scenarioId") ?: "all"

        findViewById<MaterialCardView>(R.id.cardOrdering).setOnClickListener {
            SoundManager.playPop()
            val intent = Intent(this, GameLoadingActivity::class.java)
            intent.putExtra("dialectId", currentDialectId)
            intent.putExtra("scenarioId", scenarioId)
            intent.putExtra("gameType", "ordering") // ✅ Guna skrin loading roket
            startActivity(intent)
        }

        findViewById<MaterialCardView>(R.id.cardMatching).setOnClickListener {
            SoundManager.playPop()
            val intent = Intent(this, GameLoadingActivity::class.java)
            intent.putExtra("dialectId", currentDialectId)
            intent.putExtra("scenarioId", scenarioId)
            intent.putExtra("gameType", "matching") // ✅ Guna skrin loading roket
            startActivity(intent)
        }

        findViewById<MaterialCardView>(R.id.cardTyping).setOnClickListener {
            SoundManager.playPop()
            val intent = Intent(this, GameLoadingActivity::class.java)
            intent.putExtra("dialectId", currentDialectId)
            intent.putExtra("scenarioId", scenarioId)
            intent.putExtra("gameType", "typing") // ✅ Guna skrin loading roket
            startActivity(intent)
        }
    }
}
