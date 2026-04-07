package com.example.dialleku

import android.content.Intent
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.card.MaterialCardView

class VideoQuizActivity : AppCompatActivity() {

    private lateinit var tvWord: TextView
    private lateinit var tvProgress: TextView
    private lateinit var lottieFeedback: LottieAnimationView
    private lateinit var btnPlaySound: MaterialCardView
    
    private lateinit var cards: List<MaterialCardView>
    private lateinit var texts: List<TextView>

    private var correctAnswer: String = ""
    private var dialectWord: String = ""
    private var currentIndex: Int = 0
    private var dialectId: String = ""
    private var videoResId: Int = 0
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_quiz)

        dialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        dialectWord = intent.getStringExtra("word") ?: ""
        correctAnswer = intent.getStringExtra("answer") ?: ""
        currentIndex = intent.getIntExtra("index", 0)
        videoResId = intent.getIntExtra("videoResId", 0)

        initViews()
        setupQuiz()
    }

    private fun initViews() {
        tvWord = findViewById(R.id.tvQuizWord)
        tvProgress = findViewById(R.id.tvQuizProgress)
        lottieFeedback = findViewById(R.id.lottieFeedback)
        btnPlaySound = findViewById(R.id.btnPlayQuizSound)

        cards = listOf(
            findViewById(R.id.cardOption1),
            findViewById(R.id.cardOption2),
            findViewById(R.id.cardOption3),
            findViewById(R.id.cardOption4)
        )

        texts = listOf(
            findViewById(R.id.tvOption1),
            findViewById(R.id.tvOption2),
            findViewById(R.id.tvOption3),
            findViewById(R.id.tvOption4)
        )

        findViewById<View>(R.id.btnExitQuiz).setOnClickListener { finish() }
        
        btnPlaySound.setOnClickListener { playSound() }
    }

    private fun playSound() {
        if (videoResId != 0) {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(this, videoResId)
            mediaPlayer?.start()
        } else {
            Toast.makeText(this, "Sound not available", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupQuiz() {
        tvWord.text = dialectWord.uppercase()
        tvProgress.text = "Review Question ${currentIndex + 1}/5"

        val wrongAnswers = listOf("Makan", "Minum", "Tidur", "Lari", "Jalan", "Duduk", "Main", "Beli", "Sini", "Sana")
            .filter { it != correctAnswer }
            .shuffled()
            .take(3)

        val options = (wrongAnswers + correctAnswer).shuffled()

        for (i in 0..3) {
            texts[i].text = options[i]
            val currentOption = options[i]
            cards[i].setOnClickListener { checkAnswer(currentOption, cards[i]) }
            cards[i].strokeColor = Color.parseColor("#E0E0E0")
            cards[i].isClickable = true
        }
        
        // Auto play sound once when quiz starts
        Handler(Looper.getMainLooper()).postDelayed({ playSound() }, 500)
    }

    private fun checkAnswer(selected: String, selectedCard: MaterialCardView) {
        cards.forEach { it.isClickable = false }
        val isCorrect = selected == correctAnswer

        if (isCorrect) {
            selectedCard.strokeColor = Color.parseColor("#4CAF50")
            showFeedback(true)
        } else {
            selectedCard.strokeColor = Color.parseColor("#F44336")
            val correctIdx = texts.indexOfFirst { it.text == correctAnswer }
            if (correctIdx != -1) cards[correctIdx].strokeColor = Color.parseColor("#4CAF50")
            showFeedback(false)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            val resultIntent = Intent()
            resultIntent.putExtra("isCorrect", isCorrect)
            resultIntent.putExtra("userAnswer", selected)
            resultIntent.putExtra("correctAnswer", correctAnswer)
            resultIntent.putExtra("word", dialectWord)
            setResult(RESULT_OK, resultIntent)
            finish()
        }, 1500)
    }

    private fun showFeedback(isCorrect: Boolean) {
        lottieFeedback.visibility = View.VISIBLE
        lottieFeedback.setAnimation(if (isCorrect) R.raw.success else R.raw.error)
        lottieFeedback.playAnimation()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
