package com.example.dialleku

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AchievementsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_achievements)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val pm = ProgressManager(this)
        val currentXP = pm.getXP()
        val currentLevel = pm.getLevel()
        
        val dialects = listOf("kelantan", "kedah", "terengganu", "sabah", "sarawak")
        val scenarios = listOf("food", "directions", "shopping")
        var totalGames = 0
        for (d in dialects) {
            for (s in scenarios) {
                totalGames += pm.getScenarioCount(d, s)
            }
        }

        val rv = findViewById<RecyclerView>(R.id.rvAchievements)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = AchievementAdapter(AchievementProvider.allAchievements, currentXP, currentLevel, totalGames)
    }

    class AchievementAdapter(
        private val list: List<Achievement>,
        private val currentXP: Int,
        private val currentLevel: Int,
        private val totalGames: Int
    ) : RecyclerView.Adapter<AchievementAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val imgBadge: ImageView = view.findViewById(R.id.imgAchievementBadge)
            val tvName: TextView = view.findViewById(R.id.tvAchievementName)
            val tvDesc: TextView = view.findViewById(R.id.tvAchievementDesc)
            val pb: ProgressBar = view.findViewById(R.id.pbAchievement)
            val tvStatus: TextView = view.findViewById(R.id.tvStatusLabel)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_achievement, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val a = list[position]
            holder.tvName.text = a.name
            holder.tvDesc.text = a.description
            holder.imgBadge.setImageResource(a.iconResId)

            var progress = 0
            var max = 1
            var isUnlocked = false

            if (a.targetXP > 0) {
                progress = currentXP
                max = a.targetXP
                isUnlocked = currentXP >= a.targetXP
            } else if (a.targetLevel > 0) {
                // ✅ BIAR KOSONG JIKA MASIH LEVEL 1 (AKAUN BARU)
                progress = if (currentLevel <= 1) 0 else currentLevel
                max = a.targetLevel
                isUnlocked = currentLevel >= a.targetLevel
            } else if (a.targetGames > 0) {
                progress = totalGames
                max = a.targetGames
                isUnlocked = totalGames >= a.targetGames
            }

            holder.pb.max = max
            holder.pb.progress = progress

            if (isUnlocked) {
                holder.imgBadge.alpha = 1.0f
                holder.tvStatus.text = "UNLOCKED"
                holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"))
            } else {
                holder.imgBadge.alpha = 0.3f
                holder.tvStatus.text = "LOCKED"
                holder.tvStatus.setTextColor(Color.parseColor("#607D8B"))
            }
        }

        override fun getItemCount() = list.size
    }
}
