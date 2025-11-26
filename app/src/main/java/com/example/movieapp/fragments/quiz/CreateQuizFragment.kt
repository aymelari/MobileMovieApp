package com.example.movieapp.fragments.quiz

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.model.quizModel.QuizEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CreateQuizFragment : Fragment(R.layout.fragment_create_quiz) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val nameInput: EditText = view.findViewById(R.id.inputQuizName)
        val spinnerWatchlists: Spinner = view.findViewById(R.id.spinnerWatchlists)
        val btnCreate: Button = view.findViewById(R.id.btnCreateQuizConfirm)

        lifecycleScope.launch(Dispatchers.IO) {
            val watchlists = MovieApp.database.watchlistDao().getAllWatchlists()
            withContext(Dispatchers.Main) {
                spinnerWatchlists.adapter =
                    ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_list_item_1,
                        watchlists.map { it.name })

                btnCreate.setOnClickListener {
                    val name = nameInput.text.toString()
                    val selectedWatchlist = watchlists[spinnerWatchlists.selectedItemPosition]

                    lifecycleScope.launch(Dispatchers.IO) {
                        MovieApp.database.quizDao().insertQuiz(
                            QuizEntity(
                                name = name,
                                watchlistId = selectedWatchlist.id
                            )
                        )
                        withContext(Dispatchers.Main) {
                            findNavController().popBackStack()
                        }
                    }
                }
            }
        }
    }
}
