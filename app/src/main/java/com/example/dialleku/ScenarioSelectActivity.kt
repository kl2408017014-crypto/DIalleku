package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class ScenarioSelectActivity : AppCompatActivity() {

    private var currentDialectId: String = "kelantan"
    private var learningStyle: String = "quiz"
    private lateinit var btnChangeDialect: MaterialButton
    private lateinit var imgCurrentFlag: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scenario_select)

        currentDialectId = intent.getStringExtra("dialectId") ?: "kelantan"
        learningStyle = intent.getStringExtra("learningStyle") ?: "quiz"
        
        btnChangeDialect = findViewById(R.id.btnChangeDialect)
        imgCurrentFlag = findViewById(R.id.imgCurrentFlag)

        updateDialectUi()

        btnChangeDialect.setOnClickListener {
            SoundManager.playPop()
            showDialectPopup()
        }

        findViewById<MaterialCardView>(R.id.btnFood).setOnClickListener {
            SoundManager.playPop()
            handleNavigation("food")
        }
        findViewById<MaterialCardView>(R.id.btnDirections).setOnClickListener {
            SoundManager.playPop()
            handleNavigation("directions")
        }
        findViewById<MaterialCardView>(R.id.btnShopping).setOnClickListener {
            SoundManager.playPop()
            handleNavigation("shopping")
        }
    }

    private fun handleNavigation(scenarioId: String) {
        when (learningStyle) {
            "quiz" -> {
                // ✅ SEKARANG: Buka QuizLoadingActivity dahulu
                val intent = Intent(this, QuizLoadingActivity::class.java)
                intent.putExtra("dialectId", currentDialectId)
                intent.putExtra("scenarioId", scenarioId)
                startActivity(intent)
            }
            "video" -> {
                val intent = Intent(this, VideoLoadingActivity::class.java)
                intent.putExtra("dialectId", currentDialectId)
                startActivity(intent)
            }
            "game_adventure" -> {
                // Untuk Game Mode, bawa ke GameTypeSelectActivity dahulu
                val intent = Intent(this, GameTypeSelectActivity::class.java)
                intent.putExtra("dialectId", currentDialectId)
                intent.putExtra("scenarioId", scenarioId)
                startActivity(intent)
            }
        }
    }

    private fun showDialectPopup() {
        val popup = PopupMenu(this, btnChangeDialect)
        popup.menu.add("Kelantan")
        popup.menu.add("Kedah")
        popup.menu.add("Terengganu")
        popup.menu.add("Sabah")
        popup.menu.add("Sarawak")

        popup.setOnMenuItemClickListener { item ->
            val selected = item.title.toString().lowercase()
            if (currentDialectId != selected) {
                currentDialectId = selected
                updateDialectUi()
                Toast.makeText(this, "Switched to ${item.title}", Toast.LENGTH_SHORT).show()
            }
            true
        }
        popup.show()
    }

    private fun updateDialectUi() {
        btnChangeDialect.text = currentDialectId.uppercase()
        val flagRes = when (currentDialectId) {
            "kelantan" -> R.drawable.kelatey2
            "kedah" -> R.drawable.kedah1
            "terengganu" -> R.drawable.ganu1
            "sabah" -> R.drawable.sabah1
            "sarawak" -> R.drawable.sarawak
            else -> R.drawable.logo
        }
        imgCurrentFlag.setImageResource(flagRes)
    }
}
