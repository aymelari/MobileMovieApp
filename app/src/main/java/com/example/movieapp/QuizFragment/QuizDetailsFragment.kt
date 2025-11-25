package com.example.movieapp.QuizFragment

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QuizDetailsFragment : Fragment(R.layout.fragment_quiz_details) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val quizId = arguments?.getInt("quizId") ?: return

        val textQuizName: TextView = view.findViewById(R.id.textQuizName)
        val textWatchlist: TextView = view.findViewById(R.id.textWatchlist)
        val btnStartQuiz: Button = view.findViewById(R.id.btnStartQuiz)

        CoroutineScope(Dispatchers.IO).launch {
            val quiz = MovieApp.database.quizDao().getQuizById(quizId)
            val watchlist = MovieApp.database.watchlistDao().getWatchlistById(quiz!!.watchlistId)

            withContext(Dispatchers.Main) {
                textQuizName.text = quiz.name
                textWatchlist.text = "Watchlist: ${watchlist?.name}"

                btnStartQuiz.setOnClickListener {
                    val bundle = Bundle().apply { putInt("quizId", quizId) }
                    findNavController().navigate(R.id.quizPlayFragment, bundle)
                }
            }
        }
    }
}
