package com.example.dialleku

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore
import java.security.MessageDigest

class LoginActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private lateinit var progressBar: ProgressBar
    private lateinit var btnLogin: MaterialButton
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var googleSignInLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        printHashKey()

        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id)) 
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {
                    val account: GoogleSignInAccount = task.getResult(ApiException::class.java)
                    firebaseAuthWithGoogle(account.idToken!!)
                } catch (e: ApiException) {
                    Log.e("GOOGLE_AUTH", "Error: ${e.statusCode}")
                    Toast.makeText(this, "Google sign in failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        findViewById<MaterialButton>(R.id.btnGoogleSignIn).setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        }

        btnLogin.setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            tilEmail.error = null
            tilPassword.error = null

            var isValid = true

            if (email.isEmpty()) {
                tilEmail.error = "Email is required"
                isValid = false
            }
            if (pass.isEmpty()) {
                tilPassword.error = "Password is required"
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            setLoading(true)

            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener { result ->
                    val user = result.user
                    if (user != null) {
                        // ✅ SEMAKAN: Adakah email sudah disahkan?
                        if (user.isEmailVerified) {
                            val uid = user.uid
                            db.collection("users").document(uid).get()
                                .addOnSuccessListener { document ->
                                    val fullName = document.getString("fullName") ?: "Explorer"
                                    Toast.makeText(this, "Welcome back, $fullName!", Toast.LENGTH_SHORT).show()
                                    loadUserProgressAndNavigate()
                                }
                                .addOnFailureListener {
                                    loadUserProgressAndNavigate()
                                }
                        } else {
                            // JIKA BELUM: Halang user masuk dan beritahu mereka
                            setLoading(false)
                            auth.signOut() // Sign out user sekejap sebab belum sah
                            Toast.makeText(this, "Please verify your email before logging in. Check your inbox!", Toast.LENGTH_LONG).show()
                        }
                    }
                }
                .addOnFailureListener { e ->
                    setLoading(false)
                    val errorMsg = when (e) {
                        is FirebaseAuthInvalidUserException -> {
                            tilEmail.error = "No account found with this email"
                            "Account not found"
                        }
                        is FirebaseAuthInvalidCredentialsException -> {
                            tilPassword.error = "Incorrect password"
                            "Invalid credentials"
                        }
                        else -> "Login failed: ${e.localizedMessage}"
                    }
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
                }
        }

        findViewById<MaterialButton>(R.id.btnForgotPassword).setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnGoRegister).setOnClickListener {
            SoundManager.playPop() // ✅ Play pop sound
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun printHashKey() {
        try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo?.apkContentsSigners
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES).signatures
            }
            
            info?.let {
                for (signature in it) {
                    val md = MessageDigest.getInstance("SHA")
                    md.update(signature.toByteArray())
                    val hashKey = StringBuilder()
                    for (byte in md.digest()) {
                        hashKey.append(String.format("%02X:", byte))
                    }
                    Log.d("MY_SHA1_KEY", hashKey.toString().removeSuffix(":"))
                }
            }
        } catch (e: Exception) {
            Log.e("MY_SHA1_KEY", "Error:", e)
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        setLoading(true)
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val user = result.user
                val uid = user?.uid ?: ""
                
                db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                    if (!doc.exists()) {
                        val userDoc = hashMapOf(
                            "uid" to uid,
                            "fullName" to (user?.displayName ?: "Explorer"),
                            "email" to (user?.email ?: ""),
                            "xp" to 0,
                            "level" to 1,
                            "createdAt" to System.currentTimeMillis()
                        )
                        db.collection("users").document(uid).set(userDoc)
                    }
                    // Google users are usually auto-verified by Google
                    loadUserProgressAndNavigate()
                }
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Toast.makeText(this, "Authentication failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setLoading(isLoading: Boolean) {
        btnLogin.isEnabled = !isLoading
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun loadUserProgressAndNavigate() {
        val pm = ProgressManager(this)
        pm.clearProgress()

        val fs = FirestoreService()
        fs.loadProgress { data ->
            if (data != null) {
                val xp = (data["xp"] as? Long)?.toInt() ?: 0
                val level = (data["level"] as? Long)?.toInt() ?: 1
                val rawScores = data["bestScores"] as? Map<String, Any> ?: emptyMap()
                val bestScores = rawScores.mapValues { (it.value as? Long)?.toInt() ?: 0 }
                val rawStars = data["scenarioCounts"] as? Map<String, Any> ?: emptyMap()
                val starsData = rawStars.mapValues { (it.value as? Long)?.toInt() ?: 0 }

                pm.setFullProgress(xp, level, bestScores, starsData)
            }
            val intent = Intent(this, MainMenuActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
