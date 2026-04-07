package com.example.dialleku

data class LeaderboardUser(
    val uid: String,
    val email: String,
    val level: Long,
    val xp: Long,
    val photoUrl: String? = null
)