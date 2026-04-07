package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class GameOverActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_over)

        // ✅ Play Defeat Sound and Switch back to Main BGM
        SoundManager.playDefeat()
        SoundManager.playBGM(this, R.raw.background)

        val correct = intent.getIntExtra("correct", 0)
        val wrong = intent.getIntExtra("wrong", 3)
        val dialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        val gameType = intent.getStringExtra("gameType") ?: "ordering"

        findViewById<TextView>(R.id.tvCorrectCount).text = correct.toString()
        findViewById<TextView>(R.id.tvWrongCount).text = wrong.toString()

        findViewById<MaterialButton>(R.id.btnTryAgain).setOnClickListener {
            SoundManager.playPop()
            val nextIntent = when(gameType) {
                "ordering" -> GameOrderingActivity::class.java
                "matching" -> GameMatchingActivity::class.java
                "typing" -> GameTypingActivity::class.java
                else -> GameOrderingActivity::class.java
            }
            val intent = Intent(this, nextIntent)
            intent.putExtra("dialectId", dialectId)
            startActivity(intent)
            finish()
        }

        findViewById<MaterialButton>(R.id.btnGameOverExit).setOnClickListener {
            SoundManager.playPop()
            val intent = Intent(this, MainMenuActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }
}
