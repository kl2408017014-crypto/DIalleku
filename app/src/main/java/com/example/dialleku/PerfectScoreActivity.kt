package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class PerfectScoreActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfect_score)

        findViewById<MaterialButton>(R.id.btnContinuePerfect).setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            // Ambil semua data yang ada dari intent asal yang dihantar oleh GameActivity/GameTypingActivity
            val dialectId = intent.getStringExtra("dialectId")
            val scenarioId = intent.getStringExtra("scenarioId")
            val score = intent.getIntExtra("score", 0)
            val total = intent.getIntExtra("total", 0)
            val levelNumber = intent.getIntExtra("levelNumber", 1)
            val reviewList = intent.getParcelableArrayListExtra<ReviewItem>("reviewList")

            // Hantar semua data ini ke ResultActivity
            val resultIntent = Intent(this, ResultActivity::class.java)
            resultIntent.putExtra("dialectId", dialectId)
            resultIntent.putExtra("scenarioId", scenarioId)
            resultIntent.putExtra("score", score)
            resultIntent.putExtra("total", total)
            resultIntent.putExtra("levelNumber", levelNumber)
            resultIntent.putParcelableArrayListExtra("reviewList", reviewList)
            
            startActivity(resultIntent)
            finish() // Tutup skrin Perfect Score supaya tidak boleh "Back" ke sini lagi
        }
    }
}
