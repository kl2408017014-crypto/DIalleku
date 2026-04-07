package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class QuizLoadingActivity : AppCompatActivity() {

    private val quizTips = listOf(
        "Double check your answer before submitting!",
        "Each correct answer earns you 10 XP!",
        "Focus on the standard Malay word to find the dialect match.",
        "Take your time, accuracy is better than speed.",
        "Mastering these quizzes will level you up faster!"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_loading)

        // ✅ Stop BGM from Dashboard/previous screen
        SoundManager.stopBGM()

        val dialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        val scenarioId = intent.getStringExtra("scenarioId") ?: "food"

        findViewById<TextView>(R.id.tvQuizTip).text = quizTips.random()

        // Simulasi loading selama 3 saat sebelum masuk ke quiz
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("dialectId", dialectId)
            intent.putExtra("scenarioId", scenarioId)
            intent.putExtra("gameType", "quiz")
            startActivity(intent)
            finish()
        }, 3000)
    }
}
