package com.example.dialleku

data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val targetXP: Int = 0,
    val targetLevel: Int = 0,
    val targetGames: Int = 0,
    val iconResId: Int
)

object AchievementProvider {
    val allAchievements = listOf(
        Achievement(
            id = "first_100",
            name = "Beginner Explorer",
            description = "Earn your first 100 XP",
            targetXP = 100,
            iconResId = R.drawable.bexplorer // Make sure these icons exist or use default ones
        ),
        Achievement(
            id = "level_5",
            name = "Dialect Student",
            description = "Reach Level 5",
            targetLevel = 5,
            iconResId = R.drawable.dselek
        ),
        Achievement(
            id = "game_10",
            name = "Active Traveler",
            description = "Complete 10 game sessions",
            targetGames = 10,
            iconResId = R.drawable.atraveler
        ),
        Achievement(
            id = "xp_500",
            name = "XP Collector",
            description = "Earn a total of 500 XP",
            targetXP = 500,
            iconResId = R.drawable.xpcollector
        ),
        Achievement(
            id = "level_10",
            name = "Dialect Master",
            description = "Reach Level 10",
            targetLevel = 10,
            iconResId = R.drawable.dmaster
        )
    )
}
