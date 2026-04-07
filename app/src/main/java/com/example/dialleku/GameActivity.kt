package com.example.dialleku

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.button.MaterialButton

class GameActivity : AppCompatActivity() {

    private val engine = DialectEngine()
    private var maxQuestions = 10 
    private var score = 0
    private var totalAnswered = 0
    private var correctAnswer: String = ""
    private var currentQuestionText: String = ""
    private var currentEnglishText: String = ""
    private var currentDialectId = "kelantan"
    private var currentLevelNumber = 1
    
    private var comboCount = 0
    private val reviewList = ArrayList<ReviewItem>()
    private var shuffledQuestions: List<Pair<String, String>> = emptyList()

    private val sentencesWithEnglish = mapOf(
        "food" to listOf(
            "Saya mahu nasi lemak satu." to "I want one nasi lemak.",
            "Berapa harga air ini?" to "How much is this drink?",
            "Boleh bungkus?" to "Can I pack this?",
            "Saya mahu tambah ayam." to "I want to add chicken.",
            "Makanan ini sangat pedas." to "This food is very spicy.",
            "Saya hendak makan nasi kerabu." to "I want to eat nasi kerabu.",
            "Beri saya sudu dan garpu." to "Give me a spoon and fork.",
            "Air ini manis sangat." to "This drink is very sweet.",
            "Saya kenyang sudah." to "I am already full.",
            "Kedai makan ini di mana?" to "Where is this restaurant?"
        ),
        "directions" to listOf(
            "Di mana stesen bas?" to "Where is the bus station?",
            "Belok kiri atau kanan?" to "Turn left or right?",
            "Bagaimana saya pergi ke hospital?" to "How do I go to the hospital?",
            "Jauh lagi ke bandar?" to "Is the city still far?",
            "Saya sesat, boleh tolong?" to "I am lost, can you help?",
            "Simpang depan itu ada masjid." to "There is a mosque at the junction ahead.",
            "Terus sahaja jalan ini." to "Just go straight this way.",
            "Di mana tandas awam?" to "Where is the public toilet?",
            "Pasar malam dekat sini kah?" to "Is the night market near here?",
            "Saya mahu balik rumah." to "I want to go back home."
        ),
        "shopping" to listOf(
            "Berapa harga baju ini?" to "How much is this shirt?",
            "Ada warna lain?" to "Are there other colors?",
            "Boleh kurang harga?" to "Can you lower the price?",
            "Saya mahu saiz besar." to "I want a large size.",
            "Saya mahu bayar dengan tunai." to "I want to pay with cash.",
            "Kedai ini tutup pukul berapa?" to "What time does this shop close?",
            "Mahal sangat harga ini." to "This price is too expensive.",
            "Ada jual beg plastik?" to "Do you sell plastic bags?",
            "Saya mahu beli selipar." to "I want to buy slippers.",
            "Boleh saya cuba baju ini?" to "Can I try this shirt on?"
        )
    )

    private lateinit var btnA: MaterialButton
    private lateinit var btnB: MaterialButton
    private lateinit var btnC: MaterialButton
    private lateinit var btnNext: MaterialButton
    private lateinit var tvStandard: TextView
    private lateinit var tvEnglishStandard: TextView
    private lateinit var pbQuestion: ProgressBar
    private lateinit var lottieFeedback: LottieAnimationView
    private lateinit var damageOverlay: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        // Find the damageOverlay if it exists in the XML
        damageOverlay = findViewById<View>(R.id.damageOverlay) ?: View(this).apply { visibility = View.GONE }

        // ✅ Start Game BGM
        SoundManager.playBGM(this, R.raw.game_background)

        currentDialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        val scenarioId = intent.getStringExtra("scenarioId") ?: "food"
        currentLevelNumber = intent.getIntExtra("levelNumber", 1)

        val rawList = sentencesWithEnglish[scenarioId] ?: sentencesWithEnglish["food"]!!
        shuffledQuestions = rawList.shuffled()
        maxQuestions = minOf(10, shuffledQuestions.size)

        pbQuestion = findViewById(R.id.pbQuestion)
        tvStandard = findViewById(R.id.tvStandard)
        tvEnglishStandard = findViewById(R.id.tvEnglishStandard)
        lottieFeedback = findViewById(R.id.lottieFeedback)
        
        btnA = findViewById(R.id.btnOptionA)
        btnB = findViewById(R.id.btnOptionB)
        btnC = findViewById(R.id.btnOptionC)
        btnNext = findViewById(R.id.btnNext)

        findViewById<ImageView>(R.id.btnExit).setOnClickListener { 
            SoundManager.playPop()
            SoundManager.stopBGM() 
            finish() 
        }

        btnA.setOnClickListener { 
            SoundManager.playPop()
            handleAnswer(btnA, scenarioId) 
        }
        btnB.setOnClickListener { 
            SoundManager.playPop()
            handleAnswer(btnB, scenarioId) 
        }
        btnC.setOnClickListener { 
            SoundManager.playPop()
            handleAnswer(btnC, scenarioId) 
        }
        btnNext.setOnClickListener { 
            SoundManager.playPop()
            if (totalAnswered >= maxQuestions) {
                finishGame(scenarioId)
            } else {
                generateQuestion(scenarioId)
            }
        }

        generateQuestion(scenarioId)
    }

    private fun generateQuestion(scenarioId: String) {
        pbQuestion.max = maxQuestions
        pbQuestion.progress = totalAnswered + 1
        btnNext.visibility = View.GONE
        lottieFeedback.visibility = View.GONE

        resetOptionStyle(btnA)
        resetOptionStyle(btnB)
        resetOptionStyle(btnC)
        setOptionsEnabled(true)

        if (totalAnswered < shuffledQuestions.size) {
            val (standard, english) = shuffledQuestions[totalAnswered]
            currentQuestionText = standard
            currentEnglishText = english
            
            tvStandard.text = currentQuestionText
            tvEnglishStandard.text = currentEnglishText

            val correct = engine.convert(currentDialectId, currentQuestionText)
            correctAnswer = correct

            val dialects = listOf("kelantan", "kedah", "terengganu", "sabah", "sarawak")
            val otherDialect = dialects.filter { it != currentDialectId }.random()
            val wrong1 = engine.convert(otherDialect, currentQuestionText)
            
            val options = mutableSetOf(correct, wrong1, currentQuestionText).toMutableList()
            while (options.size < 3) options.add(correct + " ")
            options.shuffle()

            btnA.text = options[0]
            btnB.text = options[1]
            btnC.text = options[2]
        }
    }

    private fun handleAnswer(clicked: MaterialButton, scenarioId: String) {
        setOptionsEnabled(false)
        val chosen = clicked.text.toString()
        val isCorrect = chosen == correctAnswer
        
        reviewList.add(ReviewItem(currentQuestionText, chosen, correctAnswer, isCorrect))

        if (isCorrect) {
            SoundManager.playCorrect() 
            score++
            comboCount++
            markCorrect(clicked)
            showLottieFeedback(true)

            if (comboCount > 0 && comboCount % 3 == 0) {
                try {
                    val intent = Intent(this, StreakActivity::class.java)
                    intent.putExtra("isCombo", true)
                    intent.putExtra("comboCount", comboCount)
                    startActivity(intent)
                } catch (e: Exception) {
                    Log.e("GameActivity", "StreakActivity not found")
                }
            }
        } else {
            SoundManager.playWrong() 
            comboCount = 0
            markWrong(clicked)
            showLottieFeedback(false)
            triggerDamageFlash() 
            
            if (btnA.text == correctAnswer) markCorrect(btnA)
            if (btnB.text == correctAnswer) markCorrect(btnB)
            if (btnC.text == correctAnswer) markCorrect(btnC)
        }

        totalAnswered++
        btnNext.visibility = View.VISIBLE
        btnNext.text = if (totalAnswered >= maxQuestions) "FINISH" else "NEXT"
    }

    private fun triggerDamageFlash() {
        if (::damageOverlay.isInitialized) {
            damageOverlay.visibility = View.VISIBLE
            damageOverlay.alpha = 1.0f
            damageOverlay.animate()
                .alpha(0f)
                .setDuration(400)
                .withEndAction { damageOverlay.visibility = View.GONE }
                .start()
        }
    }

    private fun finishGame(scenarioId: String) {
        SoundManager.stopBGM() 
        val target = if (score >= maxQuestions) PerfectScoreActivity::class.java else ResultActivity::class.java
        val intent = Intent(this, target)
        intent.putExtra("dialectId", currentDialectId)
        intent.putExtra("scenarioId", scenarioId)
        intent.putExtra("score", score)
        intent.putExtra("total", maxQuestions)
        intent.putExtra("levelNumber", currentLevelNumber)
        intent.putExtra("gameType", "quiz")
        intent.putParcelableArrayListExtra("reviewList", reviewList)
        
        startActivity(intent)
        finish() 
    }

    override fun onDestroy() {
        super.onDestroy()
        SoundManager.stopBGM() 
    }

    private fun setOptionsEnabled(enabled: Boolean) {
        btnA.isEnabled = enabled
        btnB.isEnabled = enabled
        btnC.isEnabled = enabled
    }

    private fun resetOptionStyle(btn: MaterialButton) {
        btn.setBackgroundColor(Color.WHITE)
        btn.setTextColor(Color.parseColor("#1A2B44"))
    }

    private fun markCorrect(btn: MaterialButton) {
        btn.setBackgroundColor(Color.parseColor("#4CAF50"))
        btn.setTextColor(Color.WHITE)
    }

    private fun markWrong(btn: MaterialButton) {
        btn.setBackgroundColor(Color.parseColor("#F44336"))
        btn.setTextColor(Color.WHITE)
    }

    private fun showLottieFeedback(isCorrect: Boolean) {
        lottieFeedback.visibility = View.VISIBLE
        lottieFeedback.setAnimation(if (isCorrect) R.raw.success else R.raw.error)
        lottieFeedback.playAnimation()
    }
}
