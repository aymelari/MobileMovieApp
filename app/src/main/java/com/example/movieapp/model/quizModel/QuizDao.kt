package com.example.movieapp.model.quizModel

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface QuizDao {

    @Insert
    suspend fun insertQuiz(quiz: QuizEntity)

    @Query("SELECT * FROM quizzes")
    suspend fun getAllQuizzes(): List<QuizEntity>

    @Query("DELETE FROM quizzes WHERE id = :id")
    suspend fun deleteQuiz(id: Int)

    @Query("UPDATE quizzes SET name = :newName WHERE id = :id")
    suspend fun renameQuiz(id: Int, newName: String)

    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    suspend fun getQuiz(quizId: Int): QuizEntity
}
