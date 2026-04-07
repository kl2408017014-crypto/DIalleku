package com.example.dialleku

import android.content.Intent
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
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private lateinit var progressBar: ProgressBar
    private lateinit var btnRegister: MaterialButton
    
    private lateinit var tilFullName: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout
    
    private lateinit var etFullName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPass: TextInputEditText
    private lateinit var etConfirmPass: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        tilFullName = findViewById(R.id.tilFullName)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword)

        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPass = findViewById(R.id.etPassword)
        etConfirmPass = findViewById(R.id.etConfirmPassword)
        
        btnRegister = findViewById(R.id.btnRegister)
        progressBar = findViewById(R.id.progressBar)

        btnRegister.setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            val fullName = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pass = etPass.text.toString().trim()
            val confirmPass = etConfirmPass.text.toString().trim()

            tilFullName.error = null
            tilEmail.error = null
            tilPassword.error = null
            tilConfirmPassword.error = null

            var isValid = true

            if (fullName.isEmpty()) {
                tilFullName.error = "Username is required"
                isValid = false
            }

            if (email.isEmpty()) {
                tilEmail.error = "Email is required"
                isValid = false
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Please enter a valid email address"
                isValid = false
            }

            if (pass.isEmpty()) {
                tilPassword.error = "Password is required"
                isValid = false
            } else if (pass.length < 6) {
                tilPassword.error = "Password must be at least 6 characters"
                isValid = false
            }

            if (confirmPass.isEmpty()) {
                tilConfirmPassword.error = "Please confirm your password"
                isValid = false
            } else if (pass != confirmPass) {
                tilConfirmPassword.error = "Passwords do not match"
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            setLoading(true)

            auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener { result ->
                    val user = result.user
                    val uid = user?.uid ?: return@addOnSuccessListener

                    user.sendEmailVerification()
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Log.d("Register", "Verification email sent.")
                            }
                        }

                    val userDoc = hashMapOf(
                        "uid" to uid,
                        "fullName" to fullName,
                        "email" to email,
                        "xp" to 0,
                        "level" to 1,
                        "createdAt" to System.currentTimeMillis(),
                        "bestScores" to emptyMap<String, Int>(),
                        "scenarioCounts" to emptyMap<String, Int>()
                    )

                    db.collection("users").document(uid).set(userDoc)
                        .addOnSuccessListener {
                            setLoading(false)
                            val pm = ProgressManager(this@RegisterActivity)
                            pm.clearProgress()
                            
                            Toast.makeText(this, "Success! Check your email ($email) to verify your account.", Toast.LENGTH_LONG).show()
                            
                            val intent = Intent(this, LoginActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()
                        }
                        .addOnFailureListener { e ->
                            setLoading(false)
                            auth.signOut() 
                            Toast.makeText(this, "Database Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                }
                .addOnFailureListener { e ->
                    setLoading(false)
                    val errorMsg = when (e) {
                        is FirebaseAuthWeakPasswordException -> {
                            tilPassword.error = "Password is too weak"
                            "Password is too weak"
                        }
                        is FirebaseAuthUserCollisionException -> {
                            tilEmail.error = "This email is already registered"
                            "Email already exists"
                        }
                        else -> "Registration failed: ${e.localizedMessage}"
                    }
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
                }
        }

        findViewById<MaterialButton>(R.id.btnBackLogin).setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            finish()
        }
    }

    private fun setLoading(isLoading: Boolean) {
        btnRegister.isEnabled = !isLoading
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
}
