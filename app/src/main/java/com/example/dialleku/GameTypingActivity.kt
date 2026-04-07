package com.example.dialleku

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class GameTypingActivity : AppCompatActivity() {

    private lateinit var tvStandardWord: TextView
    private lateinit var tvEnglishStandard: TextView 
    private lateinit var etAnswer: TextInputEditText
    private lateinit var tvFeedback: TextView
    private lateinit var tvHearts: TextView
    private lateinit var pbTyping: ProgressBar
    private lateinit var btnCheck: MaterialButton
    private lateinit var lottieFeedback: LottieAnimationView
    private lateinit var damageOverlay: View

    private var hearts = 3
    private var currentProgress = 0
    private var correctCount = 0
    private var maxQuestions = 10
    private var currentDialectId = "kelantan"
    private var scenarioId = "all"
    private var levelNumber = 1
    private var correctDialectWord = ""
    private var currentStandardMalay = ""
    private var comboCount = 0

    private val reviewList = ArrayList<ReviewItem>()
    private var shuffledQuestions: List<Pair<String, String>> = emptyList()

    private val typingData = listOf(
        "Saya" to "I / Me",
        "Kamu" to "You",
        "Mahu" to "Want",
        "Pergi" to "Go",
        "Mana" to "Where",
        "Makan" to "Eat",
        "Berapa" to "How much",
        "Harga" to "Price",
        "Satu" to "One",
        "Sedap" to "Delicious",
        "Tidak" to "No / Not",
        "Hendak" to "Want (Formal)",
        "Pasar" to "Market",
        "Sangat" to "Very",
        "Ini" to "This",
        "Cantik" to "Beautiful",
        "Lapar" to "Hungry",
        "Haus" to "Thirsty",
        "Kanan" to "Right",
        "Kiri" to "Left"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_typing)

        // ✅ Assigned game_sound.mp3 for Typing Game
        SoundManager.playBGM(this, R.raw.game_sound)

        currentDialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        scenarioId = intent.getStringExtra("scenarioId") ?: "all"
        levelNumber = intent.getIntExtra("levelNumber", 1)

        shuffledQuestions = typingData.shuffled()
        maxQuestions = minOf(10, shuffledQuestions.size)

        initViews()
        setupNewQuestion()
    }

    private fun initViews() {
        tvStandardWord = findViewById(R.id.tvStandardWord)
        tvEnglishStandard = findViewById(R.id.tvEnglishStandard)
        etAnswer = findViewById(R.id.etTypingAnswer)
        tvFeedback = findViewById(R.id.tvTypingFeedback)
        tvHearts = findViewById(R.id.tvHearts)
        pbTyping = findViewById(R.id.pbTyping)
        btnCheck = findViewById(R.id.btnCheckTyping)
        lottieFeedback = findViewById(R.id.lottieFeedback)
        damageOverlay = findViewById(R.id.damageOverlay)

        findViewById<View>(R.id.btnExit).setOnClickListener { 
            SoundManager.playPop()
            SoundManager.stopBGM()
            finish() 
        }

        btnCheck.setOnClickListener {
            SoundManager.playPop()
            if (btnCheck.text == "CONTINUE") {
                if (currentProgress >= maxQuestions) {
                    goResult()
                } else {
                    setupNewQuestion()
                }
            } else {
                checkAnswer()
            }
        }
    }

    private fun setupNewQuestion() {
        if (currentProgress >= shuffledQuestions.size) {
            goResult()
            return
        }

        etAnswer.setText("")
        tvFeedback.visibility = View.INVISIBLE
        lottieFeedback.visibility = View.GONE
        btnCheck.text = "CHECK ANSWER"
        btnCheck.setBackgroundColor(Color.parseColor("#FFB300"))

        val selected = shuffledQuestions[currentProgress]
        currentStandardMalay = selected.first
        val english = selected.second
        
        tvStandardWord.text = currentStandardMalay
        tvEnglishStandard.text = english 

        val engine = DialectEngine()
        correctDialectWord = engine.convert(currentDialectId, currentStandardMalay)

        updateHUD()
    }

    private fun checkAnswer() {
        val userAnswer = etAnswer.text.toString().trim()
        val isCorrect = userAnswer.equals(correctDialectWord, ignoreCase = true)

        reviewList.add(ReviewItem(currentStandardMalay, if (userAnswer.isEmpty()) "(Tiada jawapan)" else userAnswer, correctDialectWord, isCorrect))

        if (isCorrect) {
            SoundManager.playCorrect() 
            handleSuccess()
        } else {
            SoundManager.playWrong() 
            handleFailure()
        }
    }

    private fun handleSuccess() {
        correctCount++
        comboCount++
        lottieFeedback.visibility = View.VISIBLE
        lottieFeedback.setAnimation(R.raw.success)
        lottieFeedback.playAnimation()
        
        tvFeedback.text = "Correct! 🎉"
        tvFeedback.setTextColor(Color.parseColor("#4CAF50"))
        tvFeedback.visibility = View.VISIBLE
        btnCheck.text = "CONTINUE"
        btnCheck.setBackgroundColor(Color.parseColor("#4CAF50"))
        currentProgress++
        ProgressManager(this).incrementCategoryCount("typing")
    }

    private fun handleFailure() {
        hearts--
        comboCount = 0
        updateHUD()
        triggerDamageFlash() 
        
        tvFeedback.text = "Correct dialect: $correctDialectWord"
        tvFeedback.setTextColor(Color.RED)
        tvFeedback.visibility = View.VISIBLE
        lottieFeedback.visibility = View.VISIBLE
        lottieFeedback.setAnimation(R.raw.error)
        lottieFeedback.playAnimation()
        
        if (hearts <= 0) goGameOver()
    }

    private fun triggerDamageFlash() {
        damageOverlay.visibility = View.VISIBLE
        damageOverlay.alpha = 1.0f
        damageOverlay.animate()
            .alpha(0f)
            .setDuration(400)
            .withEndAction { damageOverlay.visibility = View.GONE }
            .start()
    }

    private fun updateHUD() {
        tvHearts.text = "❤️ $hearts"
        pbTyping.progress = (currentProgress * 100) / maxQuestions
    }

    private fun goResult() {
        SoundManager.stopBGM()
        val target = if (correctCount >= maxQuestions) PerfectScoreActivity::class.java else ResultActivity::class.java
        val i = Intent(this, target)
        i.putExtra("score", correctCount)
        i.putExtra("total", maxQuestions)
        i.putExtra("dialectId", currentDialectId)
        i.putExtra("scenarioId", scenarioId)
        i.putExtra("levelNumber", levelNumber)
        i.putExtra("gameType", "typing")
        i.putParcelableArrayListExtra("reviewList", reviewList)
        startActivity(i)
        finish()
    }

    private fun goGameOver() {
        SoundManager.stopBGM()
        val i = Intent(this, GameOverActivity::class.java)
        i.putExtra("correct", correctCount)
        i.putExtra("dialectId", currentDialectId)
        i.putExtra("scenarioId", scenarioId)
        i.putExtra("gameType", "typing")
        startActivity(i)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        SoundManager.stopBGM()
    }
}
