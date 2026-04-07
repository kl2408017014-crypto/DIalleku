package com.example.dialleku

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ReviewItem(
    val question: String,
    val userAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean
) : Parcelable
