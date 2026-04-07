package com.example.dialleku

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class FirestoreService {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun saveFullProgress(
        xp: Int,
        level: Int,
        bestScores: Map<String, Int>,
        scenarioCounts: Map<String, Int>,
        onDone: (Boolean) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onDone(false)
            return
        }

        val data = hashMapOf(
            "xp" to xp,
            "level" to level,
            "bestScores" to bestScores,
            "scenarioCounts" to scenarioCounts,
            "updatedAt" to System.currentTimeMillis()
        )

        db.collection("users")
            .document(uid)
            .set(data, SetOptions.merge())
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun loadProgress(onResult: (Map<String, Any>?) -> Unit) {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    onResult(document.data)
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}