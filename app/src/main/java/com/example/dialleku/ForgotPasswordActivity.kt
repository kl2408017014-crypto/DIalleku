package com.example.dialleku

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {

    private val TAG = "ForgotPassword"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val tilEmail = findViewById<TextInputLayout>(R.id.tilForgotEmail)
        val etEmail = findViewById<TextInputEditText>(R.id.etForgotEmail)
        val btnSend = findViewById<MaterialButton>(R.id.btnSendResetLink)
        val btnBack = findViewById<MaterialButton>(R.id.btnBackToLogin)
        val progressBar = findViewById<ProgressBar>(R.id.pbForgot)

        btnSend.setOnClickListener {
            val email = etEmail.text.toString().trim()

            if (email.isEmpty()) {
                tilEmail.error = "Please enter your email"
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Please enter a valid email address"
                return@setOnClickListener
            }

            // Clear any previous error
            tilEmail.error = null
            
            // Show loading state
            progressBar.visibility = View.VISIBLE
            btnSend.isEnabled = false
            btnSend.text = "" // Hide text to show spinner clearly

            // Firebase sends the reset email automatically
            FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    // Hide loading state
                    progressBar.visibility = View.GONE
                    btnSend.isEnabled = true
                    btnSend.text = "Send Link"

                    if (task.isSuccessful) {
                        Log.d(TAG, "Password reset email sent successfully to: $email")
                        Toast.makeText(this, "Reset link sent! Check your inbox.", Toast.LENGTH_LONG).show()
                        finish() // Closes this activity and returns to Login
                    } else {
                        val exception = task.exception
                        Log.e(TAG, "Error sending reset email", exception)
                        Toast.makeText(this, "Error: ${exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
