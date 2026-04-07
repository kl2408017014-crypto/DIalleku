package com.example.dialleku

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.*

class ProgressManager(context: Context) {

    private val prefs = context.getSharedPreferences("dialekku_prefs", Context.MODE_PRIVATE)
    private val firestoreService = FirestoreService()

    fun clearProgress() {
        prefs.edit().clear().apply()
    }

    // XP / Level
    fun getXP(): Int = prefs.getInt("xp", 0)
    fun getLevel(): Int = prefs.getInt("level", 1)

    fun getXpThresholdForLevel(level: Int): Int {
        var totalXpNeeded = 0
        for (i in 1 until level) {
            totalXpNeeded += i * 100
        }
        return totalXpNeeded
    }

    private fun calculateLevel(totalXp: Int): Int {
        var currentLevel = 1
        while (totalXp >= getXpThresholdForLevel(currentLevel + 1)) {
            currentLevel++
        }
        return currentLevel
    }

    fun addXP(amount: Int) {
        val currentTotalXp = getXP()
        val newTotalXp = currentTotalXp + amount
        val newLevel = calculateLevel(newTotalXp)
        
        prefs.edit()
            .putInt("xp", newTotalXp)
            .putInt("level", newLevel)
            .apply()
            
        updateStreak()
        syncToFirebase()
    }

    // Streak System
    fun getStreak(): Int = prefs.getInt("streak_count", 0)

    private fun updateStreak() {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val today = sdf.format(Date())
        val lastDay = prefs.getString("last_active_day", "")

        if (lastDay == today) return 

        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterdayStr = sdf.format(yesterday.time)

        val currentStreak = getStreak()
        if (lastDay == yesterdayStr) {
            prefs.edit()
                .putInt("streak_count", currentStreak + 1)
                .putString("last_active_day", today)
                .apply()
        } else {
            prefs.edit()
                .putInt("streak_count", 1)
                .putString("last_active_day", today)
                .apply()
        }
    }

    // Sound Preference
    fun isSoundEnabled(): Boolean = prefs.getBoolean("sound_enabled", true)
    
    fun setSoundEnabled(isEnabled: Boolean) {
        prefs.edit().putBoolean("sound_enabled", isEnabled).apply()
        if (!isEnabled) {
            SoundManager.stopBGM()
        }
    }

    // Dark Mode Persistence
    fun setDarkMode(isEnabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", isEnabled).apply()
        applyTheme(isEnabled)
    }

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", true)

    fun applyTheme(isEnabled: Boolean) {
        if (isEnabled) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }

    // Stars System
    fun getStars(dialectId: String, scenarioId: String, level: Int): Int {
        val key = "stars_${dialectId}_${scenarioId}_level_$level"
        return prefs.getInt(key, 0)
    }

    fun saveStars(dialectId: String, scenarioId: String, level: Int, stars: Int) {
        val key = "stars_${dialectId}_${scenarioId}_level_$level"
        val existing = getStars(dialectId, scenarioId, level)
        if (stars > existing) {
            prefs.edit().putInt(key, stars).apply()
            syncToFirebase()
        }
    }

    fun getTotalStarsAll(): Int {
        var total = 0
        val dialects = listOf("kelantan", "kedah", "terengganu", "sabah", "sarawak")
        val scenarios = listOf("food", "directions", "shopping")
        for (d in dialects) {
            for (s in scenarios) {
                for (l in 1..10) {
                    total += getStars(d, s, l)
                }
            }
        }
        return total
    }

    fun getTotalStarsForDialect(dialectId: String): Int {
        var total = 0
        val scenarios = listOf("food", "directions", "shopping")
        for (s in scenarios) {
            for (l in 1..10) {
                total += getStars(dialectId, s, l)
            }
        }
        return total
    }

    // Game Categories
    fun incrementCategoryCount(category: String) {
        val key = "cat_count_$category"
        val current = prefs.getInt(key, 0)
        prefs.edit().putInt(key, current + 1).apply()
        syncToFirebase()
    }

    fun getCategoryCount(category: String): Int = prefs.getInt("cat_count_$category", 0)

    fun getScenarioCount(dialectId: String, scenarioId: String): Int = prefs.getInt("scenario_count_${dialectId}_${scenarioId}", 0)

    fun incrementScenarioCount(dialectId: String, scenarioId: String) {
        val key = "scenario_count_${dialectId}_${scenarioId}"
        prefs.edit().putInt(key, getScenarioCount(dialectId, scenarioId) + 1).apply()
        syncToFirebase()
    }

    fun syncToFirebase() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        
        val xp = getXP()
        val level = getLevel()
        
        val bestScores = mutableMapOf<String, Int>()
        val categories = listOf("quiz", "ordering", "matching", "typing", "video")
        categories.forEach { cat ->
            bestScores[cat] = getCategoryCount(cat)
        }

        val allStars = mutableMapOf<String, Int>()
        val dialects = listOf("kelantan", "kedah", "terengganu", "sabah", "sarawak")
        val scenarios = listOf("food", "directions", "shopping")
        for (d in dialects) {
            for (s in scenarios) {
                for (l in 1..10) {
                    val stars = getStars(d, s, l)
                    if (stars > 0) allStars["stars_${d}_${s}_level_$l"] = stars
                }
            }
        }

        // ✅ IMPORTANT: Sync XP and Level specifically so Leaderboard can see it!
        val data = hashMapOf(
            "xp" to xp,
            "level" to level,
            "bestScores" to bestScores,
            "scenarioCounts" to allStars,
            "updatedAt" to System.currentTimeMillis()
        )

        FirebaseFirestore.getInstance().collection("users")
            .document(uid)
            .set(data, SetOptions.merge())
    }

    fun setFullProgress(xp: Int, level: Int, bestScores: Map<String, Int>, scenarioCounts: Map<String, Int>) {
        val editor = prefs.edit()
        editor.putInt("xp", xp)
        editor.putInt("level", level)
        for ((key, value) in bestScores) editor.putInt("cat_count_$key", value)
        
        for ((key, value) in scenarioCounts) {
            editor.putInt(key, value)
        }
        editor.apply()
    }
}
