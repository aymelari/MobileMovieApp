package com.example.movieapp.fragments.quiz

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.model.quizModel.QuizListModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.android.material.floatingactionbutton.FloatingActionButton

class QuizFragment : Fragment(R.layout.fragment_quiz_list) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: QuizListAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.recyclerQuizList)

        adapter = QuizListAdapter(
            quizzes = emptyList(),
            onStart = { quiz ->
                val bundle = Bundle().apply { putInt("quizId", quiz.id) }
                findNavController().navigate(R.id.quizPlayFragment, bundle)
            },
            onDelete = { quiz ->
                lifecycleScope.launch(Dispatchers.IO) {
                    MovieApp.database.quizDao().deleteQuiz(quiz.id)
                    loadQuizzes()
                }
            },
            onRename = { quiz, newName ->
                lifecycleScope.launch(Dispatchers.IO) {
                    MovieApp.database.quizDao().renameQuiz(quiz.id, newName)
                    loadQuizzes()
                }
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        view.findViewById<FloatingActionButton>(R.id.btnCreateQuiz).setOnClickListener {
            findNavController().navigate(R.id.action_quizFragment_to_createQuizFragment)
        }

        loadQuizzes()
    }

    private fun loadQuizzes() {
        lifecycleScope.launch(Dispatchers.IO) {
            val quizzes = MovieApp.database.quizDao().getAllQuizzes()
            val quizModels = quizzes.map { q ->
                val watchlist = MovieApp.database.watchlistDao().getWatchlistById(q.watchlistId)
                QuizListModel(
                    q.id,
                    q.name,
                    watchlist?.name ?: "Unknown Watchlist"
                )

            }

            withContext(Dispatchers.Main) {
                adapter.updateData(quizModels)
            }
        }
    }
}
