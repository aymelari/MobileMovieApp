package com.example.movieapp.fragments.SearchScreen

import MovieAdapter
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.model.Movie
import com.example.movieapp.model.MovieEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.navigation.fragment.findNavController

class SearchFragment : Fragment(R.layout.fragment_search) {

    companion object {
        private const val TAG = "SearchFragment"
    }

    private val viewModel: SearchView by viewModels()
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var filterSpinner: Spinner
    private lateinit var recyclerViewMovies: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(TAG, "onViewCreated called")

        searchEditText = view.findViewById(R.id.searchEditText)
        searchButton = view.findViewById(R.id.searchButton)
        filterSpinner = view.findViewById(R.id.filterSpinner)
        recyclerViewMovies = view.findViewById(R.id.recyclerViewMovies)

        val adapter = MovieAdapter(
            movies = emptyList(),
            onItemClick = { movie ->
                Log.d(TAG, "Movie clicked: id=${movie.id}, title=${movie.title}")
                val bundle = Bundle().apply { putInt("movieId", movie.id) }
                findNavController().navigate(R.id.detailsFragment, bundle)
            },
            onItemLongClick = { movie ->
                Log.d(TAG, "Movie long-clicked (add to watchlist): id=${movie.id}, title=${movie.title}")
                addToWatchlist(movie)
            }
        )

        recyclerViewMovies.layoutManager = LinearLayoutManager(requireContext())
        recyclerViewMovies.adapter = adapter

        searchButton.setOnClickListener {
            val query = searchEditText.text.toString().trim()
            val filter = filterSpinner.selectedItem?.toString() ?: ""

            Log.d(TAG, "Search button clicked. query='$query', filter='$filter'")

            if (query.isNotEmpty()) {
                viewModel.searchMovies(query, filter)
            } else {
                Log.w(TAG, "Empty query, ignoring search")
            }
        }

        // Observe results
        viewModel.movies.observe(viewLifecycleOwner) { movies ->
            Log.d(TAG, "Observer triggered. Movies list size=${movies.size}")
            adapter.updateMovies(movies)
        }
    }

    private fun addToWatchlist(movie: Movie) {
        Log.d(TAG, "addToWatchlist called for movieId=${movie.id}, title=${movie.title}")

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val entity = MovieEntity(
                    id = movie.id,
                    title = movie.title,
                    posterPath = movie.poster_path,
                    releaseDate = movie.release_date,
                    director = movie.director,
                    inWatchlist = true
                )

                Log.d(TAG, "Inserting movie into DB: $entity")
                MovieApp.database.movieDao().insertMovie(entity)

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        requireContext(),
                        "${movie.title} added to Watchlist",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error adding to Watchlist", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        requireContext(),
                        "Error adding to Watchlist",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
