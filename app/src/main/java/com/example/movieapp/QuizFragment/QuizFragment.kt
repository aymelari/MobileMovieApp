package com.example.movieapp.QuizFragment

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QuizFragment : Fragment(R.layout.fragment_quiz) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddQuiz: Button
    private lateinit var adapter: QuizListAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.recyclerViewQuizzes)
        btnAddQuiz = view.findViewById(R.id.btnAddQuiz)

        adapter = QuizListAdapter(emptyList()) { quiz ->
            val bundle = Bundle().apply { putInt("quizId", quiz.id) }
            findNavController().navigate(R.id.quizDetailsFragment, bundle)
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        btnAddQuiz = view.findViewById(R.id.btnAddQuiz)

        btnAddQuiz.setOnClickListener {
            Toast.makeText(requireContext(), "Quiz creation disabled", Toast.LENGTH_SHORT).show()
        }


        loadQuizzes()
    }

    private fun loadQuizzes() {
        CoroutineScope(Dispatchers.IO).launch {
            val quizzes = MovieApp.database.quizDao().getAllQuizzes()
            withContext(Dispatchers.Main) {
                adapter.updateData(quizzes)
            }
        }
    }
}

