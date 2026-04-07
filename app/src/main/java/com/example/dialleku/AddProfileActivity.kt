package com.example.dialleku

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.io.ByteArrayOutputStream

class AddProfileActivity : AppCompatActivity() {

    private lateinit var ivProfile: ShapeableImageView
    private lateinit var etDisplayName: TextInputEditText
    private lateinit var etBio: TextInputEditText
    private lateinit var btnSave: View
    private lateinit var btnBack: View
    private lateinit var btnChangePhoto: FloatingActionButton
    private lateinit var progressBar: ProgressBar

    private var selectedImageUri: Uri? = null
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            ivProfile.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_profile)

        ivProfile = findViewById(R.id.ivProfile)
        etDisplayName = findViewById(R.id.etDisplayName)
        etBio = findViewById(R.id.etBio)
        btnSave = findViewById(R.id.btnSave)
        btnBack = findViewById(R.id.btnBack)
        btnChangePhoto = findViewById(R.id.btnChangePhoto)
        progressBar = findViewById<ProgressBar>(R.id.progressBar) ?: ProgressBar(this)

        loadUserData()

        btnChangePhoto.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        btnBack.setOnClickListener { finish() }

        btnSave.setOnClickListener {
            saveProfile()
        }
    }

    private fun loadUserData() {
        val user = auth.currentUser
        etDisplayName.setText(user?.displayName ?: "")
        
        val uid = user?.uid ?: return
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val bio = document.getString("bio") ?: ""
                    etBio.setText(bio)
                    val photoBase64 = document.getString("photoUrl")
                    if (photoBase64 != null && photoBase64.startsWith("data:image")) {
                        try {
                            val imageBytes = Base64.decode(photoBase64.substringAfter(","), Base64.DEFAULT)
                            val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            if (decodedImage != null) {
                                ivProfile.setImageBitmap(decodedImage)
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("AddProfile", "Error decoding photo: ${e.message}")
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load profile: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveProfile() {
        val name = etDisplayName.text.toString().trim()
        val bio = etBio.text.toString().trim()

        if (name.isEmpty()) {
            etDisplayName.error = "Display name is required"
            return
        }

        setLoading(true)

        if (selectedImageUri != null) {
            val base64Image = uriToBase64(selectedImageUri!!)
            if (base64Image != null) {
                updateAuthAndFirestore(name, bio, base64Image)
            } else {
                setLoading(false)
                Toast.makeText(this, "Error processing image. Try a different one.", Toast.LENGTH_SHORT).show()
            }
        } else {
            // No new photo selected, fetch existing one to maintain it
            val uid = auth.currentUser?.uid ?: return
            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    val existingPhoto = doc.getString("photoUrl")
                    updateAuthAndFirestore(name, bio, existingPhoto)
                }
                .addOnFailureListener {
                    updateAuthAndFirestore(name, bio, null)
                }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        btnSave.isEnabled = !isLoading
        btnChangePhoto.isEnabled = !isLoading
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun uriToBase64(uri: Uri): String? {
        return try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val originalBitmap = BitmapFactory.decodeStream(inputStream) ?: return null
                
                // Keep ratio while resizing
                val ratio = originalBitmap.width.toFloat() / originalBitmap.height.toFloat()
                val width = 400
                val height = (width / ratio).toInt()
                
                val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, true)
                val outputStream = ByteArrayOutputStream()
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
                val bytes = outputStream.toByteArray()
                
                "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.DEFAULT)
            }
        } catch (e: Exception) {
            android.util.Log.e("AddProfile", "Image conversion error: ${e.message}")
            null
        }
    }

    private fun updateAuthAndFirestore(name: String, bio: String, photoUrl: String?) {
        val user = auth.currentUser
        if (user == null) {
            setLoading(false)
            Toast.makeText(this, "User session expired. Please login again.", Toast.LENGTH_SHORT).show()
            return
        }
        
        val profileUpdates = userProfileChangeRequest {
            displayName = name
        }

        user.updateProfile(profileUpdates).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val data = mutableMapOf<String, Any>(
                    "displayName" to name,
                    "bio" to bio,
                    "updatedAt" to System.currentTimeMillis()
                )
                if (photoUrl != null) data["photoUrl"] = photoUrl

                db.collection("users").document(user.uid)
                    .set(data, SetOptions.merge())
                    .addOnSuccessListener {
                        setLoading(false)
                        Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        setLoading(false)
                        Toast.makeText(this, "Failed to save data: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
            } else {
                setLoading(false)
                Toast.makeText(this, "Profile update failed: ${task.exception?.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
