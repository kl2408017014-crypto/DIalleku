package com.example.dialleku

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class GameOrderingActivity : AppCompatActivity() {

    private lateinit var chipGroupOrdered: ChipGroup
    private lateinit var chipGroupWords: ChipGroup
    private lateinit var tvEnglishHint: TextView
    private lateinit var pbOrdering: ProgressBar
    private lateinit var btnCheck: MaterialButton
    private lateinit var lottieFeedback: LottieAnimationView
    private lateinit var heartViews: List<TextView>
    private lateinit var damageOverlay: View

    private var hearts = 3
    private var currentProgress = 0
    private var score = 0
    private var maxQuestions = 10
    private var currentDialectId = "kelantan"
    private var scenarioId = "all"
    private var levelNumber = 1
    private var correctSentence = ""
    private var currentStandardMalay = ""
    private var comboCount = 0

    private val reviewList = ArrayList<ReviewItem>()
    private var shuffledQuestions: List<Pair<String, String>> = emptyList()

    private val baseData = listOf(
        "Saya mahu pergi ke pasar." to "I want to go to the market.",
        "Kamu buat apa itu?" to "What are you doing?",
        "Berapa harga nasi ini?" to "How much is this rice?",
        "Di mana stesen bas ini?" to "Where is this bus station?",
        "Rumah saya di depan itu." to "My house is in front there.",
        "Boleh saya tolong kamu?" to "Can I help you?",
        "Kamu mahu pergi ke mana?" to "Where are you going?",
        "Saya lapar sekarang." to "I am hungry now.",
        "Makanan ini sangat sedap." to "This food is very delicious.",
        "Selamat berkenalan dengan kamu." to "Nice to meet you."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_ordering)

        // ✅ Assigned game_sound3.mp3 for Ordering Game
        SoundManager.playBGM(this, R.raw.game_sound3)

        currentDialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        scenarioId = intent.getStringExtra("scenarioId") ?: "all"
        levelNumber = intent.getIntExtra("levelNumber", 1)

        val engine = DialectEngine()
        shuffledQuestions = baseData.map { (std, eng) ->
            engine.convert(currentDialectId, std) to eng
        }.shuffled()

        maxQuestions = minOf(10, shuffledQuestions.size)

        initViews()
        setupNewQuestion()
    }

    private fun initViews() {
        chipGroupOrdered = findViewById(R.id.chipGroupOrdered)
        chipGroupWords = findViewById(R.id.chipGroupWords)
        tvEnglishHint = findViewById(R.id.tvEnglishHint)
        pbOrdering = findViewById(R.id.pbOrdering)
        btnCheck = findViewById(R.id.btnCheck)
        lottieFeedback = findViewById(R.id.lottieFeedback)
        damageOverlay = findViewById(R.id.damageOverlay)
        
        heartViews = listOf(
            findViewById(R.id.heart1),
            findViewById(R.id.heart2),
            findViewById(R.id.heart3)
        )

        findViewById<View>(R.id.btnExit).setOnClickListener { 
            SoundManager.playPop()
            SoundManager.stopBGM()
            finish() 
        }
        btnCheck.setOnClickListener {
            SoundManager.playPop()
            if (btnCheck.text == "CONTINUE") {
                if (currentProgress >= maxQuestions) goResult() else setupNewQuestion()
            } else {
                checkAnswer()
            }
        }
    }

    private fun setupNewQuestion() {
        chipGroupOrdered.removeAllViews()
        chipGroupWords.removeAllViews()
        lottieFeedback.visibility = View.GONE
        btnCheck.text = "CHECK ANSWER"
        btnCheck.setBackgroundColor(Color.parseColor("#FFB300"))

        val (dialect, english) = shuffledQuestions[currentProgress]
        correctSentence = dialect
        tvEnglishHint.text = english

        val words = dialect.split(" ").shuffled()
        words.forEach { word -> addChipToPool(word) }
        updateHUD()
    }

    private fun addChipToPool(word: String) {
        val chip = createBaseChip(word)
        chip.setOnClickListener {
            SoundManager.playPop()
            chipGroupWords.removeView(chip)
            addChipToOrdered(word)
        }
        chipGroupWords.addView(chip)
    }

    private fun addChipToOrdered(word: String) {
        val chip = createBaseChip(word)
        chip.setOnClickListener {
            SoundManager.playPop()
            chipGroupOrdered.removeView(chip)
            addChipToPool(word)
        }
        chipGroupOrdered.addView(chip)
    }

    private fun createBaseChip(word: String): Chip {
        val chip = Chip(this)
        chip.text = word
        chip.setChipBackgroundColorResource(android.R.color.white)
        chip.setTextColor(Color.parseColor("#1A2B44"))
        chip.typeface = Typeface.DEFAULT_BOLD
        return chip
    }

    private fun checkAnswer() {
        val sb = StringBuilder()
        for (i in 0 until chipGroupOrdered.childCount) {
            sb.append((chipGroupOrdered.getChildAt(i) as Chip).text)
            if (i < chipGroupOrdered.childCount - 1) sb.append(" ")
        }
        val answer = sb.toString().trim()
        val isCorrect = answer.equals(correctSentence, ignoreCase = true)

        reviewList.add(ReviewItem(tvEnglishHint.text.toString(), answer, correctSentence, isCorrect))

        if (isCorrect) {
            SoundManager.playCorrect() // ✅ Play Correct Sound
            score++
            comboCount++
            handleSuccess()
            
            if (comboCount > 0 && comboCount % 3 == 0) {
                val intent = Intent(this, StreakActivity::class.java)
                intent.putExtra("isCombo", true)
                intent.putExtra("comboCount", comboCount)
                startActivity(intent)
            }
        } else {
            SoundManager.playWrong() // ✅ Play Wrong Sound
            comboCount = 0
            handleFailure()
        }
    }

    private fun handleSuccess() {
        lottieFeedback.visibility = View.VISIBLE
        lottieFeedback.setAnimation(R.raw.success)
        lottieFeedback.playAnimation()
        
        btnCheck.text = "CONTINUE"
        btnCheck.setBackgroundColor(Color.parseColor("#4CAF50"))
        currentProgress++
        ProgressManager(this).incrementCategoryCount("ordering")
    }

    private fun handleFailure() {
        hearts--
        updateHUD()
        triggerDamageFlash() 
        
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
        heartViews.forEachIndexed { i, tv ->
            tv.alpha = if (i < hearts) 1.0f else 0.2f
            tv.text = if (i < hearts) "❤️" else "🖤"
        }
        pbOrdering.progress = (currentProgress * 100) / maxQuestions
    }

    private fun goResult() {
        SoundManager.stopBGM()
        val target = if (score >= maxQuestions) PerfectScoreActivity::class.java else ResultActivity::class.java
        val i = Intent(this, target)
        i.putExtra("score", score)
        i.putExtra("total", maxQuestions)
        i.putExtra("dialectId", currentDialectId)
        i.putExtra("scenarioId", scenarioId)
        i.putExtra("levelNumber", levelNumber)
        i.putParcelableArrayListExtra("reviewList", reviewList)
        startActivity(i)
        finish()
    }

    private fun goGameOver() {
        SoundManager.stopBGM()
        val i = Intent(this, GameOverActivity::class.java)
        i.putExtra("correct", score)
        i.putExtra("dialectId", currentDialectId)
        i.putExtra("gameType", "ordering")
        startActivity(i)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        SoundManager.stopBGM()
    }
}
