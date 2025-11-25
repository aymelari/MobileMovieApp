package com.example.movieapp.model

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface QuizDao {

    @Insert
    suspend fun insertQuiz(quiz: QuizEntity): Long

    @Query("SELECT * FROM quizzes")
    suspend fun getAllQuizzes(): List<QuizEntity>

    @Query("SELECT * FROM quizzes WHERE id = :quizId LIMIT 1")
    suspend fun getQuizById(quizId: Int): QuizEntity?

    // ⭐ Add questions
    @Insert
    suspend fun insertQuestions(questions: List<QuizQuestion>)

    // ⭐ Get questions by quiz
    @Query("SELECT * FROM quiz_questions WHERE quizId = :quizId")
    suspend fun getQuestionsForQuiz(quizId: Int): List<QuizQuestion>

    @Delete
    suspend fun deleteQuiz(quiz: QuizEntity)

    @Query("SELECT * FROM watchlists WHERE id = :id LIMIT 1")
    suspend fun getWatchlistById(id: Int): WatchlistEntity?

}
