package com.example.movieapp.fragments.SearchScreen

import MovieAdapter
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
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


class SearchFragment : Fragment(R.layout.fragment_search) {
    private val viewModel: SearchView by viewModels()
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var recyclerViewMovies: RecyclerView
    private lateinit var adapter: MovieAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        searchEditText = view.findViewById(R.id.searchEditText)
        searchButton = view.findViewById(R.id.searchButton)
        recyclerViewMovies = view.findViewById(R.id.recyclerViewMovies)

        val adapter = MovieAdapter(
            movies = emptyList(),
            onItemClick = { movie ->
                val bundle = Bundle().apply { putInt("movieId", movie.id) }
                findNavController().navigate(R.id.detailsFragment, bundle)
            },
            onItemLongClick = { movie ->
                addToWatchlist(movie)
            }
        )
        recyclerViewMovies.layoutManager = LinearLayoutManager(requireContext())
        recyclerViewMovies.adapter = adapter

        searchButton.setOnClickListener {
            val query = searchEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                Log.d("SearchFragment", "Searching for: $query")
                viewModel.searchMovies(query)
            }
        }

        viewModel.movies.observe(viewLifecycleOwner, Observer { movies ->
            Log.d("SearchFragment", "Received ${movies.size} movies")
            adapter.updateMovies(movies)
        })
    }

    // ⬇️ Moved OUTSIDE onViewCreated
    private fun addToWatchlist(movie: Movie) {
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
                MovieApp.database.movieDao().insertMovie(entity)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "${movie.title} added to Watchlist", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error adding to Watchlist", Toast.LENGTH_SHORT).show()
                }
                e.printStackTrace()
            }
        }
    }
}
