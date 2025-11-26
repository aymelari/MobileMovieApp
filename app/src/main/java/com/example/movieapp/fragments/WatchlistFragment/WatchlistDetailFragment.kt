package com.example.movieapp.fragments.WatchlistFragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.RetrofitInstance
import com.example.movieapp.model.WatchlistDisplayModel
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
            onDelete = { movieId ->
                CoroutineScope(Dispatchers.IO).launch {
                    MovieApp.database.watchlistMovieDao().deleteMovie(movieId, watchlistId)
                    loadMovies()
                }
            },

            // OPEN DETAILS
            onClick = { movieId ->
                val bundle = Bundle().apply { putInt("movieId", movieId) }
                findNavController().navigate(R.id.detailsFragment, bundle)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadMovies()
    }

    private fun loadMovies() {
        CoroutineScope(Dispatchers.IO).launch {

            try {
                // Get list of movieIds for this watchlist
                val movieIds = MovieApp.database.watchlistMovieDao().getMovieIds(watchlistId)

                // Fetch movie details using Bearer Token (no apiKey needed)
                val movieResults = movieIds.mapNotNull { id ->
                    try {
                        val response = RetrofitInstance.api.getMovieDetails(id)

                        if (response.isSuccessful) {
                            response.body()?.let { apiMovie ->
                                WatchlistDisplayModel(
                                    movieId = id,
                                    title = apiMovie.title ?: "-",
                                    posterPath = apiMovie.poster_path
                                )
                            }
                        } else null
                    } catch (e: Exception) {
                        null // API fail → skip this movie
                    }
                }

                withContext(Dispatchers.Main) {
                    adapter.updateData(movieResults)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    adapter.updateData(emptyList())
                }
            }
        }
    }

}
