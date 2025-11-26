package com.example.movieapp.fragments.quiz

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class QuizType { RELEASE_DATE, DIRECTOR }

data class QuizQuestion(
    val question: String,
    val correct: String,
    val options: List<String>,
    val type: QuizType
)

class QuizPlayFragment : Fragment(R.layout.fragment_quiz_play) {

    private lateinit var questionText: TextView
    private lateinit var btnOption1: Button
    private lateinit var btnOption2: Button
    private lateinit var btnOption3: Button
    private lateinit var btnOption4: Button

    private var questions = mutableListOf<QuizQuestion>()
    private var index = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        questionText = view.findViewById(R.id.textQuestion)
        btnOption1 = view.findViewById(R.id.btnOption1)
        btnOption2 = view.findViewById(R.id.btnOption2)
        btnOption3 = view.findViewById(R.id.btnOption3)
        btnOption4 = view.findViewById(R.id.btnOption4)

        val quizId = arguments?.getInt("quizId") ?: return

        lifecycleScope.launch(Dispatchers.IO) {

            // 1) Load IDs from watchlist
            val quiz = MovieApp.database.quizDao().getQuiz(quizId)
            val movieIds = MovieApp.database.watchlistMovieDao().getMovieIds(quiz.watchlistId)

            if (movieIds.isEmpty()) {
                showToastAndExit("Watchlist is empty.")
                return@launch
            }

            // 2) Fetch details + credits in parallel
            val movies = movieIds.map { id ->
                async {
                    val details = RetrofitInstance.api.getMovieDetails(id).body()
                    val credits = RetrofitInstance.api.getMovieCredits(id).body()

                    if (details != null) {
                        val director = credits?.crew?.firstOrNull { it.job == "Director" }?.name
                        details.copy(director = director ?: "-")
                    } else null
                }
            }.mapNotNull { it.await() }

            if (movies.isEmpty()) {
                showToastAndExit("Could not load movie details.")
                return@launch
            }

            // Prepare pools for wrong answers
            val allDates = movies.mapNotNull { it.release_date }.filter { it.isNotBlank() }
            val allDirectors = movies.mapNotNull { it.director }.filter { it.isNotBlank() && it != "-" }

            // 3) Build questions (DATE + DIRECTOR for each movie)
            questions = movies.flatMap { movie ->

                val qList = mutableListOf<QuizQuestion>()

                // --- Release Date Question ---
                val correctDate = movie.release_date ?: "-"
                val wrongDates = buildWrongOptions(
                    correct = correctDate,
                    pool = allDates,
                    type = QuizType.RELEASE_DATE
                )

                qList.add(
                    QuizQuestion(
                        question = "What is the release date of ${movie.title}?",
                        correct = correctDate,
                        options = wrongDates,
                        type = QuizType.RELEASE_DATE
                    )
                )

                // --- Director Question ---
                val correctDirector = movie.director ?: "-"
                val wrongDirectors = buildWrongOptions(
                    correct = correctDirector,
                    pool = allDirectors,
                    type = QuizType.DIRECTOR
                )

                qList.add(
                    QuizQuestion(
                        question = "Who directed ${movie.title}?",
                        correct = correctDirector,
                        options = wrongDirectors,
                        type = QuizType.DIRECTOR
                    )
                )

                qList
            }.toMutableList()

            // Mix all questions
            questions.shuffle()

            withContext(Dispatchers.Main) {
                index = 0
                showQuestion()
            }
        }
    }

    private fun buildWrongOptions(correct: String, pool: List<String>, type: QuizType): List<String> {

        // Start with valid wrong answers from pool
        val wrongPool = pool
            .filter { it != correct }
            .distinct()
            .toMutableList()

        // Add fake options if needed
        while (wrongPool.size < 3) {

            val fake = when (type) {

                QuizType.RELEASE_DATE -> {
                    val y = (1980..2025).random()
                    val m = (1..12).random().toString().padStart(2, '0')
                    val d = (1..28).random().toString().padStart(2, '0')
                    "$y-$m-$d"
                }

                QuizType.DIRECTOR -> {
                    val names = listOf(
                        "John Carter", "Emily Wright", "Michael Adams",
                        "Daniel Walker", "Sarah Collins", "Laura Jenkins"
                    )
                    names.random()
                }
            }

            if (!wrongPool.contains(fake) && fake != correct)
                wrongPool.add(fake)
        }

        // We have at least 3 wrong answers
        val finalOptions = wrongPool.shuffled().take(3).toMutableList()

        // Add correct answer
        finalOptions.add(correct)

        // Shuffle for random order
        finalOptions.shuffle()

        return finalOptions
    }

    private suspend fun showToastAndExit(msg: String) {
        withContext(Dispatchers.Main) {
            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
            findNavController().popBackStack()
        }
    }

    private fun showQuestion() {
        val q = questions[index]
        questionText.text = q.question

        val buttons = listOf(btnOption1, btnOption2, btnOption3, btnOption4)

        for (i in 0..3) {
            buttons[i].text = q.options[i]

            buttons[i].setOnClickListener {
                if (q.options[i] == q.correct) {
                    Toast.makeText(requireContext(), "Correct!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Wrong!", Toast.LENGTH_SHORT).show()
                }

                index++
                if (index < questions.size) {
                    showQuestion()
                } else {
                    questionText.text = "Quiz finished!"
                    buttons.forEach { it.isEnabled = false }
                }
            }
        }
    }
}
