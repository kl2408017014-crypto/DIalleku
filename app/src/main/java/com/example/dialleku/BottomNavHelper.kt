package com.example.dialleku

import android.app.Activity
import android.content.Intent
import com.google.android.material.bottomnavigation.BottomNavigationView

object BottomNavHelper {

    fun setup(activity: Activity, bottomNav: BottomNavigationView, selectedId: Int) {
        bottomNav.selectedItemId = selectedId

        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == selectedId) return@setOnItemSelectedListener true

            when (item.itemId) {
                R.id.nav_home -> activity.startActivity(Intent(activity, MainMenuActivity::class.java))
                R.id.nav_play -> activity.startActivity(Intent(activity, DialectSelectActivity::class.java))
                R.id.nav_progress -> activity.startActivity(Intent(activity, ProgressActivity::class.java))
                R.id.nav_profile -> activity.startActivity(Intent(activity, ProfileActivity::class.java))
            }

            activity.overridePendingTransition(0, 0)
            activity.finish()
            true
        }
    }
}