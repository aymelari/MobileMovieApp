package com.example.movieapp.QuizFragment

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.model.QuizEntity
import com.example.movieapp.model.QuizQuestion
import com.example.movieapp.model.WatchlistMovieEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CreateQuizFragment : Fragment(R.layout.fragment_create_quiz) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val textWatchlist: TextView = view.findViewById(R.id.textWatchlistName)
        val editQuizName: EditText = view.findViewById(R.id.editQuizName)
        val btnCreate: Button = view.findViewById(R.id.buttonCreateQuiz)

        CoroutineScope(Dispatchers.IO).launch {

            val watchlist = MovieApp.database.watchlistDao().getCurrentWatchlist()
                ?: return@launch

            val movies = MovieApp.database.watchlistMovieDao()
                .getMoviesInWatchlist(watchlist.id)

            withContext(Dispatchers.Main) {

                textWatchlist.text = getString(R.string.watchlist_label, watchlist.name)

                btnCreate.setOnClickListener {

                    val quizName = editQuizName.text.toString().trim()
                    if (quizName.isEmpty()) {
                        Toast.makeText(requireContext(), "Quiz name required!", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }

                    CoroutineScope(Dispatchers.IO).launch {

                        val quizId = MovieApp.database.quizDao()
                            .insertQuiz(QuizEntity(name = quizName, watchlistId = watchlist.id))
                            .toInt()

                        val questions = generateQuestions(quizId, movies)
                        MovieApp.database.quizDao().insertQuestions(questions)

                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "Quiz created!", Toast.LENGTH_SHORT).show()
                            findNavController().navigateUp()
                        }
                    }
                }
            }
        }
    }

    private fun generateQuestions(
        quizId: Int,
        movies: List<WatchlistMovieEntity>
    ): List<QuizQuestion> {

        return movies.map { movie ->

            val type = listOf("director", "year").random()

            when (type) {

                "director" -> QuizQuestion(
                    quizId = quizId,
                    movieId = movie.movieId,
                    question = "Who is the director of ${movie.title}?",
                    correctAnswer = "Unknown",
                    optionA = "Unknown",
                    optionB = "Someone else",
                    optionC = "No idea"
                )

                else -> QuizQuestion(
                    quizId = quizId,
                    movieId = movie.movieId,
                    question = "What year was ${movie.title} released?",
                    correctAnswer = "Unknown",
                    optionA = "2020",
                    optionB = "1999",
                    optionC = "2007"
                )
            }
        }
    }
}
