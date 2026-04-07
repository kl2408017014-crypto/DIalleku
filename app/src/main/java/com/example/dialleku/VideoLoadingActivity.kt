package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class VideoLoadingActivity : AppCompatActivity() {

    private val tips = listOf(
        "Listening to native speakers is the fastest way to master a dialect!",
        "Try to mimic the intonation you hear in the video.",
        "Practice these words daily to improve your fluency.",
        "Dialects are a reflection of culture and history.",
        "You're doing great! Keep going!"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_loading)

        val dialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        
        findViewById<TextView>(R.id.tvLoadingTip).text = tips.random()

        // Tunggu 3 saat (simulasi loading) kemudian buka VideoSessionActivity
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, VideoSessionActivity::class.java)
            intent.putExtra("dialectId", dialectId)
            startActivity(intent)
            finish() // Tutup loading screen
        }, 3000)
    }
}
