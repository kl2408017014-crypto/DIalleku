package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class ProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView
    private lateinit var tvUserDisplayName: TextView
    private lateinit var tvUserBio: TextView
    private lateinit var tvJoinedDate: TextView
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val pm = ProgressManager(this)
        val user = FirebaseAuth.getInstance().currentUser
        val email = user?.email ?: "Guest"
        
        imgProfile = findViewById(R.id.imgProfile)
        tvUserDisplayName = findViewById(R.id.tvUserDisplayName)
        tvUserBio = findViewById(R.id.tvUserBio)
        tvJoinedDate = findViewById(R.id.tvJoinedDate)
        
        val cardProfileImage = findViewById<MaterialCardView>(R.id.cardProfileImage)
        val btnEditProfileBadge = findViewById<View>(R.id.btnEditProfileBadge)
        val tvSeeAll = findViewById<TextView>(R.id.tvSeeAllAchievements)

        updateProfileImage()

        tvUserDisplayName.text = user?.displayName ?: email.substringBefore("@")
        // Default text sementara tunggu data dari Firestore
        tvJoinedDate.text = "@${email.substringBefore("@").lowercase()}"

        val goToEdit = View.OnClickListener {
            startActivity(Intent(this, AddProfileActivity::class.java))
        }
        cardProfileImage.setOnClickListener(goToEdit)
        btnEditProfileBadge?.setOnClickListener(goToEdit)

        tvSeeAll?.setOnClickListener {
            startActivity(Intent(this, AchievementsActivity::class.java))
        }

        val currentLevel = pm.getLevel()
        val currentXP = pm.getXP()
        
        val dialects = listOf("kelantan", "kedah", "terengganu", "sabah", "sarawak")
        val scenarios = listOf("food", "directions", "shopping")
        var totalGames = 0
        for (d in dialects) {
            for (s in scenarios) {
                totalGames += pm.getScenarioCount(d, s)
            }
        }

        findViewById<TextView>(R.id.tvLevelValue).text = "Level $currentLevel"
        findViewById<TextView>(R.id.tvTotalXP).text = "$currentXP XP"
        findViewById<TextView>(R.id.tvTotalGames).text = "$totalGames Games"
        findViewById<TextView>(R.id.tvStreak).text = "${pm.getStreak()} Days"

        val achievementViews = listOf<ImageView>(
            findViewById(R.id.imgBadge1), 
            findViewById(R.id.imgBadge2),
            findViewById(R.id.imgBadge3)
        )

        val allAchievements = AchievementProvider.allAchievements
        for (i in allAchievements.indices) {
            if (i < achievementViews.size) {
                val achievement = allAchievements[i]
                val view = achievementViews[i]
                
                var isUnlocked = false
                if (achievement.targetXP > 0) isUnlocked = currentXP >= achievement.targetXP
                else if (achievement.targetLevel > 0) isUnlocked = currentLevel >= achievement.targetLevel
                else if (achievement.targetGames > 0) isUnlocked = totalGames >= achievement.targetGames

                view.alpha = if (isUnlocked) 1.0f else 0.3f
                view.setImageResource(achievement.iconResId)
            }
        }

        findViewById<ImageView>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Bottom Navigation logic
        findViewById<TextView>(R.id.tvNavHome).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.tvNavProgress).setOnClickListener {
            startActivity(Intent(this, ProgressActivity::class.java))
            finish()
        }
        
        loadUserData()
    }

    private fun updateProfileImage() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user?.photoUrl != null) {
            Glide.with(this)
                .load(user.photoUrl)
                .placeholder(android.R.drawable.ic_menu_camera)
                .into(imgProfile)
            imgProfile.imageTintList = null
        }
    }

    private fun loadUserData() {
        val user = FirebaseAuth.getInstance().currentUser
        val uid = user?.uid ?: return
        val email = user.email ?: ""

        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // 1. Bio
                    val bio = document.getString("bio") ?: "Learning dialects is fun!"
                    tvUserBio.text = bio
                    
                    // 2. Joined Date (Tukar timestamp ke Tahun)
                    val createdAt = document.getLong("createdAt")
                    if (createdAt != null) {
                        val sdf = SimpleDateFormat("yyyy", Locale.getDefault())
                        val year = sdf.format(Date(createdAt))
                        tvJoinedDate.text = "@${email.substringBefore("@").lowercase()} • JOINED $year"
                    } else {
                        tvJoinedDate.text = "@${email.substringBefore("@").lowercase()} • JOINED 2025"
                    }
                    
                    // 3. Profile Image
                    if (FirebaseAuth.getInstance().currentUser?.photoUrl == null) {
                        val photoUrl = document.getString("photoUrl")
                        if (photoUrl != null) {
                            Glide.with(this)
                                .load(photoUrl)
                                .placeholder(android.R.drawable.ic_menu_camera)
                                .into(imgProfile)
                            imgProfile.imageTintList = null
                        }
                    }
                }
            }
    }

    override fun onResume() {
        super.onResume()
        val user = FirebaseAuth.getInstance().currentUser
        tvUserDisplayName.text = user?.displayName ?: user?.email?.substringBefore("@")
        updateProfileImage()
        loadUserData()
    }
}
