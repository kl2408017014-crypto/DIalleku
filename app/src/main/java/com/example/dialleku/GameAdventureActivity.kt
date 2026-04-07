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

class GameAdventureActivity : AppCompatActivity() {

    private lateinit var imgMascot: ImageView
    private lateinit var tvPrompt: TextView
    private lateinit var tvEnglishHint: TextView
    private lateinit var pbAdventure: ProgressBar
    private lateinit var btnCheck: MaterialButton
    private lateinit var lottieFeedback: LottieAnimationView
    private lateinit var heartViews: List<TextView>

    private lateinit var layoutOrdering: LinearLayout
    private lateinit var layoutMatching: GridLayout
    private lateinit var layoutTyping: LinearLayout

    private var hearts = 3
    private var currentProgress = 0
    private var score = 0
    private var maxQuestions = 10
    private var currentDialectId = "kelantan"
    private var scenarioId = "all"
    private var gameType = 1 
    private var correctSentence = ""
    private var currentStandardMalay = ""
    private var comboCount = 0

    private val matchPairs = mutableMapOf<String, String>()
    private var selectedMalayBtn: MaterialButton? = null
    private var selectedDialectBtn: MaterialButton? = null
    private var solvedPairs = 0

    private val reviewList = ArrayList<ReviewItem>()

    private val categorizedData = mapOf(
        "food" to listOf(
            "Saya mahu makan nasi lemak." to "I want to eat nasi lemak.",
            "Makanan ini sangat sedap." to "This food is very delicious.",
            "Saya lapar sekarang." to "I am hungry now.",
            "Boleh saya tambah nasi?" to "Can I add more rice?",
            "Air ini manis sangat." to "This drink is very sweet."
        ),
        "directions" to listOf(
            "Di mana stesen bas ini?" to "Where is this bus station?",
            "Rumah saya di depan itu." to "My house is in front there.",
            "Kamu mahu pergi ke mana?" to "Where are you going?",
            "Terus sahaja jalan ini." to "Just go straight this way.",
            "Belok kiri di simpang itu." to "Turn left at that junction."
        ),
        "shopping" to listOf(
            "Berapa harga nasi ini?" to "How much is this rice?",
            "Mahal sangat harga ini." to "This price is too expensive.",
            "Ada jual baju besar?" to "Do you sell large shirts?",
            "Boleh kurang harga?" to "Can you lower the price?",
            "Saya mahu beli satu." to "I want to buy one."
        )
    )

    private var shuffledAdventureData: List<Triple<String, String, String>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_adventure)

        currentDialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        scenarioId = intent.getStringExtra("scenarioId") ?: "all"
        gameType = intent.getIntExtra("gameType", 1)

        val engine = DialectEngine()
        val baseData = if (scenarioId == "all") {
            categorizedData.values.flatten()
        } else {
            categorizedData[scenarioId] ?: categorizedData["food"]!!
        }
        
        shuffledAdventureData = baseData.map { (standard, english) ->
            val dialectVersion = engine.convert(currentDialectId, standard)
            Triple(dialectVersion, english, standard)
        }.shuffled()

        // Tetapkan had soalan (contoh: 10 soalan)
        maxQuestions = minOf(10, shuffledAdventureData.size)

        initViews()
        setupQuestion()
    }

    private fun initViews() {
        imgMascot = findViewById(R.id.imgMascot)
        tvPrompt = findViewById(R.id.tvAdventurePrompt)
        tvEnglishHint = findViewById(R.id.tvEnglishHint)
        pbAdventure = findViewById(R.id.pbAdventure)
        btnCheck = findViewById(R.id.btnAdvCheck)
        lottieFeedback = findViewById(R.id.lottieFeedback)
        
        heartViews = listOf(
            findViewById(R.id.heart1),
            findViewById(R.id.heart2),
            findViewById(R.id.heart3)
        )

        layoutOrdering = findViewById(R.id.layoutOrdering)
        layoutMatching = findViewById(R.id.layoutMatching)
        layoutTyping = findViewById(R.id.layoutTyping)

        findViewById<View>(R.id.btnExit).setOnClickListener { finish() }
        btnCheck.setOnClickListener {
            if (btnCheck.text == "CONTINUE") setupQuestion() else checkAnswer()
        }
    }

    private fun setupQuestion() {
        if (currentProgress >= maxQuestions || currentProgress >= shuffledAdventureData.size) {
            goResult()
            return
        }

        layoutOrdering.visibility = View.GONE
        layoutMatching.visibility = View.GONE
        layoutTyping.visibility = View.GONE
        lottieFeedback.visibility = View.GONE
        btnCheck.text = "CHECK ANSWER"
        btnCheck.setBackgroundColor(Color.parseColor("#FFB300"))
        
        selectedMalayBtn = null
        selectedDialectBtn = null

        val (dialect, english, malay) = shuffledAdventureData[currentProgress]
        correctSentence = dialect
        currentStandardMalay = malay
        tvEnglishHint.text = english

        when (gameType) {
            1 -> setupOrdering(dialect)
            2 -> setupMatching()
            3 -> setupTyping(malay)
        }
        updateHUD()
    }

    private fun setupOrdering(sentence: String) {
        layoutOrdering.visibility = View.VISIBLE
        tvPrompt.text = "Arrange the words correctly:"
        val words = sentence.split(" ").shuffled()
        findViewById<ChipGroup>(R.id.chipGroupWords).apply {
            removeAllViews()
            words.forEach { addView(createChip(it, true)) }
        }
        findViewById<ChipGroup>(R.id.chipGroupOrdered).removeAllViews()
    }

    private fun setupMatching() {
        layoutMatching.visibility = View.VISIBLE
        tvPrompt.text = "Match the correct pairs:"
        layoutMatching.removeAllViews()
        layoutMatching.columnCount = 2
        solvedPairs = 0
        matchPairs.clear()
        
        val items = mutableListOf<Triple<String, String, String>>()
        val dataSize = shuffledAdventureData.size
        for (i in 0 until 3) {
            items.add(shuffledAdventureData[(currentProgress + i) % dataSize])
        }
        
        items.forEach { matchPairs[it.third] = it.first }

        val malaySide = items.map { it.third }.shuffled()
        val dialectSide = items.map { it.first }.shuffled()

        for (i in malaySide.indices) {
            layoutMatching.addView(createMatchBtn(malaySide[i], true))
            layoutMatching.addView(createMatchBtn(dialectSide[i], false))
        }
    }

    private fun setupTyping(malay: String) {
        layoutTyping.visibility = View.VISIBLE
        tvPrompt.text = "Translate this to Dialect:"
        val et = findViewById<EditText>(R.id.etAdvAnswer)
        et.setText("")
        et.hint = malay
    }

    private fun createChip(word: String, isPool: Boolean): Chip {
        val chip = Chip(this)
        chip.text = word
        chip.setChipBackgroundColorResource(android.R.color.white)
        chip.setTextColor(Color.parseColor("#1A2B44"))
        chip.typeface = Typeface.DEFAULT_BOLD
        chip.setOnClickListener {
            val pool = findViewById<ChipGroup>(R.id.chipGroupWords)
            val ordered = findViewById<ChipGroup>(R.id.chipGroupOrdered)
            if (isPool) {
                pool.removeView(chip)
                ordered.addView(createChip(word, false))
            } else {
                ordered.removeView(chip)
                pool.addView(createChip(word, true))
            }
        }
        return chip
    }

    private fun createMatchBtn(text: String, isMalay: Boolean): MaterialButton {
        val btn = MaterialButton(this)
        val params = GridLayout.LayoutParams()
        params.width = 0
        params.height = 180
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        params.setMargins(8, 8, 8, 8)
        btn.layoutParams = params
        btn.text = text
        btn.setAllCaps(false)
        btn.cornerRadius = 20
        btn.setBackgroundColor(Color.WHITE)
        btn.setTextColor(Color.BLACK)
        btn.strokeWidth = 2
        btn.strokeColor = android.content.res.ColorStateList.valueOf(Color.LTGRAY)
        
        btn.setOnClickListener {
            if (isMalay) {
                selectedMalayBtn?.strokeColor = android.content.res.ColorStateList.valueOf(Color.LTGRAY)
                selectedMalayBtn = btn
            } else {
                selectedDialectBtn?.strokeColor = android.content.res.ColorStateList.valueOf(Color.LTGRAY)
                selectedDialectBtn = btn
            }
            btn.strokeColor = android.content.res.ColorStateList.valueOf(Color.BLUE)
            if (selectedMalayBtn != null && selectedDialectBtn != null) checkMatch()
        }
        return btn
    }

    private fun checkMatch() {
        val m = selectedMalayBtn?.text?.toString() ?: ""
        val d = selectedDialectBtn?.text?.toString() ?: ""
        
        if (matchPairs[m] == d) {
            selectedMalayBtn?.visibility = View.INVISIBLE
            selectedDialectBtn?.visibility = View.INVISIBLE
            solvedPairs++
            
            reviewList.add(ReviewItem(m, d, d, true))

            selectedMalayBtn = null
            selectedDialectBtn = null
            if (solvedPairs == 3) {
                score++
                handleSuccess()
            }
        } else {
            reviewList.add(ReviewItem(m, d, matchPairs[m] ?: "", false))
            handleFailure()
            selectedMalayBtn?.strokeColor = android.content.res.ColorStateList.valueOf(Color.LTGRAY)
            selectedDialectBtn?.strokeColor = android.content.res.ColorStateList.valueOf(Color.LTGRAY)
            selectedMalayBtn = null
            selectedDialectBtn = null
        }
    }

    private fun checkAnswer() {
        val answer = if (gameType == 1) {
            val ordered = findViewById<ChipGroup>(R.id.chipGroupOrdered)
            (0 until ordered.childCount).joinToString(" ") { (ordered.getChildAt(it) as Chip).text }
        } else if (gameType == 3) {
            findViewById<EditText>(R.id.etAdvAnswer).text.toString().trim()
        } else ""

        val isCorrect = answer.equals(correctSentence, ignoreCase = true)
        
        reviewList.add(ReviewItem(
            question = if (gameType == 1) tvEnglishHint.text.toString() else currentStandardMalay,
            userAnswer = if (answer.isEmpty()) "(No Answer)" else answer,
            correctAnswer = correctSentence,
            isCorrect = isCorrect
        ))

        if (isCorrect) {
            score++
            handleSuccess()
        } else {
            handleFailure()
        }
    }

    private fun handleSuccess() {
        lottieFeedback.visibility = View.VISIBLE
        lottieFeedback.setAnimation(R.raw.success)
        lottieFeedback.playAnimation()
        
        comboCount++
        if (comboCount > 0 && comboCount % 3 == 0) {
            val intent = Intent(this, StreakActivity::class.java)
            intent.putExtra("isCombo", true)
            intent.putExtra("comboCount", comboCount)
            startActivity(intent)
        }
        
        btnCheck.text = "CONTINUE"
        btnCheck.setBackgroundColor(Color.parseColor("#4CAF50"))
        currentProgress++
        ProgressManager(this).incrementCategoryCount("adventure")
    }

    private fun handleFailure() {
        hearts--
        comboCount = 0
        updateHUD()
        lottieFeedback.visibility = View.VISIBLE
        lottieFeedback.setAnimation(R.raw.error)
        lottieFeedback.playAnimation()
        lottieFeedback.postDelayed({
            if (!isFinishing) {
                lottieFeedback.visibility = View.GONE
                if (hearts <= 0) {
                    val intent = Intent(this, GameOverActivity::class.java)
                    intent.putExtra("correct", score)
                    intent.putExtra("dialectId", currentDialectId)
                    intent.putExtra("scenarioId", scenarioId)
                    intent.putExtra("gameType", "adventure")
                    startActivity(intent)
                    finish()
                }
            }
        }, 1500)
    }

    private fun updateHUD() {
        heartViews.forEachIndexed { index, textView ->
            if (index < hearts) {
                textView.alpha = 1.0f
                textView.text = "❤️"
            } else {
                textView.alpha = 0.2f
                textView.text = "🖤" 
            }
        }
        pbAdventure.progress = (currentProgress * 100) / maxQuestions
    }

    private fun goResult() {
        // ✅ SEMAKAN: Jika markah penuh, pergi ke PerfectScoreActivity dahulu
        val intent: Intent = if (score >= maxQuestions) {
            Intent(this, PerfectScoreActivity::class.java)
        } else {
            Intent(this, ResultActivity::class.java)
        }
        
        intent.putExtra("score", score)
        intent.putExtra("total", maxQuestions)
        intent.putExtra("dialectId", currentDialectId)
        intent.putExtra("scenarioId", scenarioId)
        intent.putExtra("levelNumber", 1)
        intent.putParcelableArrayListExtra("reviewList", reviewList)
        
        startActivity(intent)
        finish()
    }
}
