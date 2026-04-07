package com.example.dialleku

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.firebase.auth.FirebaseAuth

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val pm = ProgressManager(this)
        
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val switchDarkMode = findViewById<SwitchMaterial>(R.id.switchDarkMode)
        val switchSound = findViewById<SwitchMaterial>(R.id.switchSound) // ✅ Added switchSound
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        val itemHelpSupport = findViewById<android.view.View>(R.id.itemHelpSupport)
        val itemEditProfile = findViewById<android.view.View>(R.id.itemEditProfile)

        switchDarkMode.isChecked = pm.isDarkMode()
        switchSound.isChecked = pm.isSoundEnabled() // ✅ Set initial state

        btnBack.setOnClickListener { 
            SoundManager.playPop()
            finish() 
        }

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            SoundManager.playPop()
            pm.setDarkMode(isChecked)
        }

        // ✅ Handle Sound Toggle
        switchSound.setOnCheckedChangeListener { _, isChecked ->
            pm.setSoundEnabled(isChecked)
            SoundManager.setMute(!isChecked) // Update SoundManager immediately
            if (isChecked) {
                SoundManager.playPop()
                // If we are in settings, maybe we want to resume BGM? 
                // But usually, we just leave it stopped until next screen or restart.
            }
        }

        itemHelpSupport.setOnClickListener {
            SoundManager.playPop()
            Log.d("SettingsActivity", "Help & Support clicked")
            val intent = Intent(this, SupportActivity::class.java)
            startActivity(intent)
        }

        itemEditProfile.setOnClickListener {
            SoundManager.playPop()
            val intent = Intent(this, AddProfileActivity::class.java)
            startActivity(intent)
        }

        // ✅ Logout with confirmation popup
        btnLogout.setOnClickListener {
            SoundManager.playPop()
            MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setNegativeButton("Cancel") { dialog, _ ->
                    SoundManager.playPop()
                    dialog.dismiss()
                }
                .setPositiveButton("Logout") { _, _ ->
                    SoundManager.playPop()
                    performLogout()
                }
                .show()
        }
    }

    private fun performLogout() {
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
