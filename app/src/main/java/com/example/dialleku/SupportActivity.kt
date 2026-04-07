package com.example.dialleku

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class SupportActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_support)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val etSubject = findViewById<AutoCompleteTextView>(R.id.etSubject)
        val etMessage = findViewById<TextInputEditText>(R.id.etMessage)
        val btnSend = findViewById<MaterialButton>(R.id.btnSendSupport)

        // Setup Dropdown Subjects
        val subjects = arrayOf("Bug Report", "Dialect Suggestion", "Account Issue", "General Feedback")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, subjects)
        etSubject.setAdapter(adapter)

        btnBack.setOnClickListener { finish() }

        btnSend.setOnClickListener {
            val subject = etSubject.text.toString().trim()
            val message = etMessage.text.toString().trim()
            val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "Anonymous User"

            if (subject.isEmpty() || message.isEmpty()) {
                Toast.makeText(this, "Please select a subject and type your message", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            sendEmailViaEmailJS(userEmail, subject, message)
        }
    }

    private fun sendEmailViaEmailJS(userEmail: String, subject: String, message: String) {
        val client = OkHttpClient()

        val serviceId = "service_xkwbbme"
        val templateId = "template_s1g34vc"
        val publicKey = "kXPhrLa_wP5jPll2Y"

        val json = """
            {
                "service_id": "$serviceId",
                "template_id": "$templateId",
                "user_id": "$publicKey",
                "template_params": {
                    "from_name": "$userEmail",
                    "subject": "$subject",
                    "message": "$message"
                }
            }
        """.trimIndent()

        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url("https://api.emailjs.com/api/v1.0/email/send")
            .post(body)
            .build()

        Toast.makeText(this, "Sending message...", Toast.LENGTH_SHORT).show()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@SupportActivity, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@SupportActivity, "Message sent! We'll get back to you soon.", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@SupportActivity, "Failed to send.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}
