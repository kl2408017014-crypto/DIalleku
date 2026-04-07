package com.example.dialleku

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlin.math.roundToInt

class DialectSelectActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dialect_select)

        val pm = ProgressManager(this)
        val prefs = getSharedPreferences("culture_discovery", Context.MODE_PRIVATE)

        // UI Components
        val cardKelantan = findViewById<MaterialCardView>(R.id.cardKelantan)
        val cardKedah = findViewById<MaterialCardView>(R.id.cardKedah)
        val cardTerengganu = findViewById<MaterialCardView>(R.id.cardTerengganu)
        val cardSabah = findViewById<MaterialCardView>(R.id.cardSabah)
        val cardSarawak = findViewById<MaterialCardView>(R.id.cardSarawak)

        // Info Buttons
        val btnInfoKelantan = findViewById<MaterialButton>(R.id.btnInfoKelantan)
        val btnInfoKedah = findViewById<MaterialButton>(R.id.btnInfoKedah)
        val btnInfoTerengganu = findViewById<MaterialButton>(R.id.btnInfoTerengganu)
        val btnInfoSabah = findViewById<MaterialButton>(R.id.btnInfoSabah)
        val btnInfoSarawak = findViewById<MaterialButton>(R.id.btnInfoSarawak)

        // Helper to update progress UI
        fun updateDialectUi(dialectId: String, tvStatus: TextView?, pb: ProgressBar?) {
            val totalStars = pm.getTotalStarsForDialect(dialectId)
            val maxStars = 30 
            val percent = ((totalStars.toFloat() / maxStars.toFloat()) * 100).roundToInt().coerceIn(0, 100)
            tvStatus?.text = "$percent% Complete"
            pb?.progress = percent
        }

        updateDialectUi("kelantan", findViewById(R.id.tvKelantanPercent), findViewById(R.id.pbKelantan))
        updateDialectUi("kedah", findViewById(R.id.tvKedahStatus), findViewById(R.id.pbKedah))
        updateDialectUi("terengganu", findViewById(R.id.tvTerengganuStatus), findViewById(R.id.pbTerengganu))
        updateDialectUi("sabah", findViewById(R.id.tvSabahStatus), findViewById(R.id.pbSabah))
        updateDialectUi("sarawak", findViewById(R.id.tvSarawakStatus), findViewById(R.id.pbSarawak))

        // Show Cultural Dialog Function
        fun showCulturalDialog(dialectId: String, isAuto: Boolean) {
            val culture = CultureProvider.data[dialectId] ?: return
            
            val builder = MaterialAlertDialogBuilder(this, R.style.Theme_DIalleku)
            builder.setTitle("Explore ${culture.stateName}")
            
            val message = "🏛️ HERITAGE\n${culture.description}\n\n" +
                          "🍲 SIGNATURE DISH\n${culture.food}\n\n" +
                          "📍 MUST VISIT\n${culture.landmark}\n\n" +
                          "💡 FUN FACT\n${culture.funFact}"
            
            builder.setMessage(message)
            builder.setPositiveButton(if (isAuto) "START LEARNING" else "CLOSE") { _, _ ->
                if (isAuto) {
                    // Mark as discovered
                    prefs.edit().putBoolean("discovered_$dialectId", true).apply()
                    SoundManager.playPop()
                    val i = Intent(this, LearningStyleSelectActivity::class.java)
                    i.putExtra("dialectId", dialectId)
                    startActivity(i)
                }
            }
            if (isAuto) builder.setNegativeButton("BACK", null)
            builder.show()
        }

        // Logic for Main Card Click (Auto show if first time)
        fun handleCardClick(dialectId: String) {
            val isDiscovered = prefs.getBoolean("discovered_$dialectId", false)
            if (!isDiscovered) {
                showCulturalDialog(dialectId, true)
            } else {
                SoundManager.playPop()
                val i = Intent(this, LearningStyleSelectActivity::class.java)
                i.putExtra("dialectId", dialectId)
                startActivity(i)
            }
        }

        // Card Listeners
        cardKelantan.setOnClickListener { handleCardClick("kelantan") }
        cardKedah.setOnClickListener { handleCardClick("kedah") }
        cardTerengganu.setOnClickListener { handleCardClick("terengganu") }
        cardSabah.setOnClickListener { handleCardClick("sabah") }
        cardSarawak.setOnClickListener { handleCardClick("sarawak") }

        // Info Button Listeners (Manual show)
        btnInfoKelantan.setOnClickListener { SoundManager.playPop(); showCulturalDialog("kelantan", false) }
        btnInfoKedah.setOnClickListener { SoundManager.playPop(); showCulturalDialog("kedah", false) }
        btnInfoTerengganu.setOnClickListener { SoundManager.playPop(); showCulturalDialog("terengganu", false) }
        btnInfoSabah.setOnClickListener { SoundManager.playPop(); showCulturalDialog("sabah", false) }
        btnInfoSarawak.setOnClickListener { SoundManager.playPop(); showCulturalDialog("sarawak", false) }
    }
}
