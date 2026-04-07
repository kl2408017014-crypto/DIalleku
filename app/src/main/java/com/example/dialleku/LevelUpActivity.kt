package com.example.dialleku

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class LevelUpActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_level_up)

        val newLevel = intent.getIntExtra("newLevel", 2)
        findViewById<TextView>(R.id.tvNewLevel).text = newLevel.toString()

        findViewById<MaterialButton>(R.id.btnContinueLevelUp).setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            finish()
        }
    }
}
