package com.example.dialleku

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.button.MaterialButton

class GameMatchingActivity : AppCompatActivity() {

    private lateinit var gridLayout: GridLayout
    private lateinit var layoutHearts: LinearLayout
    private lateinit var pbMatching: ProgressBar
    private lateinit var btnContinue: MaterialButton
    private lateinit var lottieFeedback: LottieAnimationView
    private lateinit var heartViews: List<TextView>
    private lateinit var damageOverlay: View

    private var hearts = 3
    private var currentProgress = 0
    private var score = 0
    private var maxQuestions = 5 // levels/rounds
    private var currentDialectId = "kelantan"
    private var scenarioId = "all"
    private var levelNumber = 1
    private var comboCount = 0

    private var selectedMalayBtn: MaterialButton? = null
    private var selectedDialectBtn: MaterialButton? = null
    
    private val matchPairs = mutableMapOf<String, String>()
    private var solvedPairsInRound = 0
    private val reviewList = ArrayList<ReviewItem>()

    data class MatchingItem(val malay: String, val dialect: String, val english: String, val iconRes: Int)

    private val baseMatchingItems = listOf(
        MatchingItem("Saya", "saya", "I / Me", R.drawable.icon),
        MatchingItem("Mahu", "mahu", "Want", R.drawable.icon),
        MatchingItem("Pergi", "pergi", "Go", R.drawable.icon),
        MatchingItem("Mana", "mana", "Where", R.drawable.icon),
        MatchingItem("Berapa", "berapa", "How much", R.drawable.icon),
        MatchingItem("Makan", "makan", "Eat", R.drawable.icon),
        MatchingItem("Sedap", "sedap", "Delicious", R.drawable.icon),
        MatchingItem("Harga", "harga", "Price", R.drawable.icon),
        MatchingItem("Pasar", "pasar", "Market", R.drawable.icon),
        MatchingItem("Satu", "satu", "One", R.drawable.icon)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_matching)

        // ✅ Assigned game_sound2.mp3 for Matching Game
        SoundManager.playBGM(this, R.raw.game_sound2)

        currentDialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        scenarioId = intent.getStringExtra("scenarioId") ?: "all"
        levelNumber = intent.getIntExtra("levelNumber", 1)

        initViews()
        setupNewLevel()
    }

    private fun initViews() {
        gridLayout = findViewById(R.id.gridLayoutMatching)
        layoutHearts = findViewById(R.id.layoutHearts)
        pbMatching = findViewById(R.id.pbMatching)
        btnContinue = findViewById(R.id.btnContinue)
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
        
        btnContinue.setOnClickListener {
            SoundManager.playPop()
            if (currentProgress >= maxQuestions) {
                goResult()
            } else {
                setupNewLevel()
            }
        }
    }

    private fun setupNewLevel() {
        gridLayout.removeAllViews()
        gridLayout.columnCount = 2
        btnContinue.visibility = View.GONE
        lottieFeedback.visibility = View.GONE
        solvedPairsInRound = 0
        
        val engine = DialectEngine()
        val selectedItems = baseMatchingItems.shuffled().take(4).map { 
            it.copy(dialect = engine.convert(currentDialectId, it.malay))
        }

        matchPairs.clear()
        selectedItems.forEach { matchPairs[it.malay] = it.dialect }

        val malaySide = selectedItems.map { Triple(it.malay, it.english, it.iconRes) }.shuffled()
        val dialectSide = selectedItems.map { it.dialect }.shuffled()

        for (i in malaySide.indices) {
            gridLayout.addView(createWordButton(malaySide[i].first, malaySide[i].second, malaySide[i].third, true))
            gridLayout.addView(createWordButton(dialectSide[i], null, 0, false))
        }
        updateHUD()
    }

    private fun createWordButton(mainText: String, subText: String?, iconRes: Int, isMalay: Boolean): MaterialButton {
        val btn = MaterialButton(this)
        val params = GridLayout.LayoutParams()
        params.width = 0
        params.height = 220
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        params.setMargins(8, 8, 8, 8)
        btn.layoutParams = params
        
        val fullText = if (subText != null) "$mainText\n($subText)" else mainText
        val spannable = SpannableString(fullText)
        spannable.setSpan(StyleSpan(Typeface.BOLD), 0, mainText.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        spannable.setSpan(AbsoluteSizeSpan(16, true), 0, mainText.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        if (subText != null) {
            val start = mainText.length + 1
            spannable.setSpan(AbsoluteSizeSpan(10, true), start, fullText.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            spannable.setSpan(ForegroundColorSpan(Color.GRAY), start, fullText.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        
        btn.text = spannable
        btn.tag = mainText
        btn.setAllCaps(false)
        btn.setTextColor(Color.parseColor("#1A2B44"))
        btn.setBackgroundColor(Color.parseColor("#FDFDFD"))
        btn.cornerRadius = 24
        btn.strokeWidth = 2
        btn.strokeColor = android.content.res.ColorStateList.valueOf(Color.parseColor("#E0E0E0"))

        btn.setOnClickListener { 
            SoundManager.playPop()
            handleWordSelection(btn, isMalay) 
        }
        return btn
    }

    private fun handleWordSelection(btn: MaterialButton, isMalay: Boolean) {
        if (isMalay) {
            selectedMalayBtn?.strokeColor = android.content.res.ColorStateList.valueOf(Color.parseColor("#E0E0E0"))
            selectedMalayBtn = btn
            btn.strokeColor = android.content.res.ColorStateList.valueOf(Color.parseColor("#2196F3"))
        } else {
            selectedDialectBtn?.strokeColor = android.content.res.ColorStateList.valueOf(Color.parseColor("#E0E0E0"))
            selectedDialectBtn = btn
            btn.strokeColor = android.content.res.ColorStateList.valueOf(Color.parseColor("#FFB300"))
        }

        if (selectedMalayBtn != null && selectedDialectBtn != null) checkMatch()
    }

    private fun checkMatch() {
        val malay = selectedMalayBtn!!.tag.toString()
        val dialect = selectedDialectBtn!!.text.toString()

        if (matchPairs[malay] == dialect) {
            SoundManager.playCorrect() // ✅ Play Correct Sound
            selectedMalayBtn!!.isEnabled = false
            selectedDialectBtn!!.isEnabled = false
            selectedMalayBtn!!.alpha = 0.5f
            selectedDialectBtn!!.alpha = 0.5f
            
            reviewList.add(ReviewItem(malay, dialect, dialect, true))
            
            solvedPairsInRound++
            comboCount++

            if (comboCount > 0 && comboCount % 3 == 0) {
                val intent = Intent(this, StreakActivity::class.java)
                intent.putExtra("isCombo", true)
                intent.putExtra("comboCount", comboCount)
                startActivity(intent)
            }

            if (solvedPairsInRound == 4) handleLevelSuccess()
        } else {
            SoundManager.playWrong() // ✅ Play Wrong Sound
            comboCount = 0
            hearts--
            updateHUD()
            triggerDamageFlash() 
            
            reviewList.add(ReviewItem(malay, dialect, matchPairs[malay] ?: "", false))
            
            val shake = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
            gridLayout.startAnimation(shake)
            
            selectedMalayBtn?.strokeColor = android.content.res.ColorStateList.valueOf(Color.parseColor("#E0E0E0"))
            selectedDialectBtn?.strokeColor = android.content.res.ColorStateList.valueOf(Color.parseColor("#E0E0E0"))
            
            if (hearts <= 0) goGameOver()
        }
        selectedMalayBtn = null
        selectedDialectBtn = null
    }

    private fun handleLevelSuccess() {
        score++
        currentProgress++
        lottieFeedback.visibility = View.VISIBLE
        lottieFeedback.setAnimation(R.raw.success)
        lottieFeedback.playAnimation()
        
        btnContinue.visibility = View.VISIBLE
        btnContinue.text = if (currentProgress >= maxQuestions) "FINISH" else "CONTINUE"
        ProgressManager(this).incrementCategoryCount("matching")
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
        pbMatching.progress = (currentProgress * 100) / maxQuestions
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
        i.putExtra("gameType", "matching")
        startActivity(i)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        SoundManager.stopBGM()
    }
}
