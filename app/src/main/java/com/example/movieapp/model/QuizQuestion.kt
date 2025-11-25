package com.example.movieapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,

    val quizId: Int,
    val movieId: Int,

    val question: String,
    val correctAnswer: String?,

    val optionA: String,
    val optionB: String,
    val optionC: String
)