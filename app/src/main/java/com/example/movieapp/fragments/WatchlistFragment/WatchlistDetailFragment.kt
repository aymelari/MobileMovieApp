package com.example.movieapp.fragments.WatchlistFragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.model.WatchlistMovieEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WatchlistDetailFragment : Fragment(R.layout.fragment_watchlist_details) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WatchlistMoviesAdapter
    private var watchlistId: Int = -1

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        watchlistId = arguments?.getInt("watchlistId") ?: return

        recyclerView = view.findViewById(R.id.recyclerViewWatchlistMovies)

        adapter = WatchlistMoviesAdapter(
            movies = emptyList(),

            // DELETE MOVIE
            onDelete = { movie ->
                CoroutineScope(Dispatchers.IO).launch {
                    MovieApp.database.watchlistMovieDao().deleteMovie(movie.id)
                    loadMovies()
                }
            },

            // OPEN DETAILS
            onClick = { movie ->
                val bundle = Bundle().apply { putInt("movieId", movie.movieId) }
                findNavController().navigate(R.id.detailsFragment, bundle)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadMovies()
    }

    private fun loadMovies() {
        CoroutineScope(Dispatchers.IO).launch {
            val movies = MovieApp.database.watchlistMovieDao().getMovies(watchlistId)
            withContext(Dispatchers.Main) {
                adapter.updateData(movies)
            }
        }
    }
}
