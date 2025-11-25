package com.example.movieapp.quizfragment

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QuizPlayFragment : Fragment(R.layout.fragment_quiz_play) {

    private lateinit var textQuestion: TextView
    private lateinit var btnNext: Button

    private var currentIndex = 0

    // question → correct answer
    private var questions: List<Pair<String, String>> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val quizId = arguments?.getInt("quizId") ?: return

        textQuestion = view.findViewById(R.id.textQuestion)
        btnNext = view.findViewById(R.id.btnNext)

        CoroutineScope(Dispatchers.IO).launch {

            val quiz = MovieApp.database.quizDao().getQuizById(quizId)
            if (quiz == null) return@launch

            // Load the movies inside its associated watchlist
            val movieLinks = MovieApp.database.watchlistMovieDao()
                .getMovies(quiz.watchlistId)

            // Each entry has: title, posterPath, movieId
            // But to generate quiz questions, we must load MovieEntity too:
            val movieDao = MovieApp.database.movieDao()

            val movieEntities = movieLinks.mapNotNull { link ->
                movieDao.getMovieById(link.movieId)  // you MUST have this DAO method
            }

            questions = movieEntities.map { movie ->
                val question = "What is the release year of \"${movie.title}\"?"
                val answer = movie.releaseDate?.take(4) ?: "Unknown"
                question to answer
            }

            withContext(Dispatchers.Main) {
                if (questions.isEmpty()) {
                    textQuestion.text = "No questions available"
                } else {
                    showQuestion()
                }

                btnNext.setOnClickListener {
                    currentIndex++
                    if (currentIndex < questions.size)
                        showQuestion()
                    else
                        textQuestion.text = "Quiz Finished!"
                }
            }
        }
    }

    private fun showQuestion() {
        textQuestion.text = questions[currentIndex].first
    }
}
