package com.example.movieapp.QuizFragment

import androidx.lifecycle.ViewModel
import com.example.movieapp.model.Movie
import com.example.movieapp.model.QuizEntity
import com.example.movieapp.model.QuizDao
import com.example.movieapp.model.QuizQuestion

class QuizViewModel(private val dao: QuizDao) : ViewModel() {

    suspend fun getAllQuizzes() = dao.getAllQuizzes()

    suspend fun createQuiz(name: String, watchlistId: Int, movies: List<Movie>): Int {
        val quiz = QuizEntity(name = name, watchlistId = watchlistId)
        val quizId = dao.insertQuiz(quiz).toInt()

        val questions = generateQuestions(quizId, movies)
        dao.insertQuestions(questions)

        return quizId
    }

    suspend fun getQuizQuestions(quizId: Int) = dao.getQuestionsForQuiz(quizId)

    private fun generateQuestions(quizId: Int, movies: List<Movie>): List<QuizQuestion> {
        return movies.map { movie ->
            val qType = listOf("year", "director", "actor").random()

            when (qType) {
                "year" -> QuizQuestion(
                    quizId = quizId,
                    movieId = movie.id,
                    question = "What is the release year of ${movie.title}?",
                    correctAnswer = movie.release_date?.take(4) ?: "Unknown"
                    ,
                    optionA = (movie.release_date?.take(4) ?: "Unknown")
                    ,
                    optionB = (movie.release_date?.take(4) ?: "Unknown")
                    ,
                    optionC = (movie.release_date?.take(4) ?: "Unknown")
                    ,
                )

                "director" -> QuizQuestion(
                    quizId = quizId,
                    movieId = movie.id,
                    question = "Who is the director of ${movie.title}?",
                    correctAnswer = movie.director,
                    optionA = "Random Guy",
                    optionB = "Unknown Director",
                    optionC = "Fake Name"
                )

                else -> QuizQuestion(
                    quizId = quizId,
                    movieId = movie.id,
                    question = "What best describes the plot of ${movie.title}?",
                    correctAnswer = (movie.overview ?: "No overview").take(20) + "...",
                    optionA = "A mysterious hero saves the world.",
                    optionB = "A romantic story between two strangers.",
                    optionC = "An adventure in a magical land."
                )

            }
        }
    }
}
