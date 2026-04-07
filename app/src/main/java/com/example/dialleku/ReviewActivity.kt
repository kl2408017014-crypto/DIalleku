package com.example.dialleku

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ReviewActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review_answers)

        // Ambil senarai dari Intent
        val reviewList = intent.getParcelableArrayListExtra<ReviewItem>("reviewList") ?: arrayListOf()

        val rv = findViewById<RecyclerView>(R.id.rvReview)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = ReviewAdapter(reviewList)

        findViewById<ImageView>(R.id.btnBackReview).setOnClickListener {
            finish()
        }
    }
}
