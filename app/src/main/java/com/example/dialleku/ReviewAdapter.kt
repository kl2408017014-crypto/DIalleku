package com.example.dialleku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReviewAdapter(private val reviewList: List<ReviewItem>) :
    RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    class ReviewViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvQuestion: TextView = view.findViewById(R.id.tvReviewQuestion)
        val tvUserAnswer: TextView = view.findViewById(R.id.tvUserAnswer)
        val tvCorrectAnswer: TextView = view.findViewById(R.id.tvCorrectAnswer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review_answer, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val item = reviewList[position]
        holder.tvQuestion.text = item.question
        holder.tvUserAnswer.text = item.userAnswer
        holder.tvCorrectAnswer.text = item.correctAnswer

        // Change color based on correctness
        if (item.isCorrect) {
            holder.tvUserAnswer.setTextColor(0xFF4CAF50.toInt()) // Green
        } else {
            holder.tvUserAnswer.setTextColor(0xFFF44336.toInt()) // Red
        }
    }

    override fun getItemCount() = reviewList.size
}
