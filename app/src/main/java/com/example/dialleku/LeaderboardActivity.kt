package com.example.dialleku

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class LeaderboardActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        val rv = findViewById<RecyclerView>(R.id.rvLeaderboard)
        rv.layoutManager = LinearLayoutManager(this)

        val currentUid = FirebaseAuth.getInstance().currentUser?.uid

        // 1. Fetch REAL users from Firestore (Sorted by XP)
        db.collection("users")
            .orderBy("xp", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { result ->
                val allUsers = result.documents.map { doc ->
                    LeaderboardUser(
                        uid = doc.id,
                        email = doc.getString("displayName") ?: doc.getString("fullName") ?: doc.getString("email")?.substringBefore("@") ?: "Explorer",
                        level = doc.getLong("level") ?: 1,
                        xp = doc.getLong("xp") ?: 0,
                        photoUrl = doc.getString("photoUrl")
                    )
                }

                // 2. Setup the Podium with the real top 3
                if (allUsers.isNotEmpty()) {
                    setupPodium(allUsers)
                }

                // 3. Show users from rank 4 to 10 in the list
                val listUsers = if (allUsers.size > 3) allUsers.subList(3, allUsers.size) else emptyList()
                rv.adapter = LeaderboardAdapter(listUsers, currentUid)
            }
            .addOnFailureListener {
                // Handle case where fetch fails (no internet, etc)
                findViewById<TextView>(R.id.tvNameRank1).text = "No Connection"
            }
    }

    private fun setupPodium(users: List<LeaderboardUser>) {
        // Rank 1
        if (users.size >= 1) {
            val user = users[0]
            val container = findViewById<LinearLayout>(R.id.containerRank1)
            container.visibility = View.VISIBLE
            container.alpha = 1f
            findViewById<TextView>(R.id.tvNameRank1).text = user.email
            loadProfileImage(user.photoUrl, findViewById(R.id.imgRank1))
        }

        // Rank 2
        if (users.size >= 2) {
            val user = users[1]
            val container = findViewById<LinearLayout>(R.id.containerRank2)
            container.visibility = View.VISIBLE
            container.alpha = 1f
            findViewById<TextView>(R.id.tvNameRank2).text = user.email
            loadProfileImage(user.photoUrl, findViewById(R.id.imgRank2))
        }

        // Rank 3
        if (users.size >= 3) {
            val user = users[2]
            val container = findViewById<LinearLayout>(R.id.containerRank3)
            container.visibility = View.VISIBLE
            container.alpha = 1f
            findViewById<TextView>(R.id.tvNameRank3).text = user.email
            loadProfileImage(user.photoUrl, findViewById(R.id.imgRank3))
        }
    }

    private fun loadProfileImage(photoUrl: String?, imageView: ImageView) {
        if (!photoUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(photoUrl)
                .circleCrop()
                .placeholder(android.R.drawable.ic_menu_myplaces)
                .into(imageView)
        } else {
            imageView.setImageResource(android.R.drawable.ic_menu_myplaces)
        }
    }
}
