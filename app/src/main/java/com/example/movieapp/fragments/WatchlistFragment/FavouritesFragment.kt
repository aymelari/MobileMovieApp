package com.example.movieapp.fragments.WatchlistFragment

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: FavoritesAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewFavorites)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = FavoritesAdapter(emptyList()) { movie ->
            val bundle = Bundle().apply { putInt("movieId", movie.id) }
            findNavController().navigate(R.id.detailsFragment, bundle)
        }
        recyclerView.adapter = adapter

        loadFavoriteMovies()
    }

    private fun loadFavoriteMovies() {
        lifecycleScope.launch(Dispatchers.IO) {

            // Load favorite IDs
            val favoriteIds = MovieApp.database.movieDao().getFavoriteMovieIds()
            Log.d("FAV", "Favorite IDs = $favoriteIds")

            if (favoriteIds.isEmpty()) {
                withContext(Dispatchers.Main) {
                    adapter.updateData(emptyList())
                }
                return@launch
            }

            // Fetch details from API
            val movies = favoriteIds.mapNotNull { id ->
                try {
                    val response = RetrofitInstance.api.getMovieDetails(id)
                    if (response.isSuccessful) response.body()
                    else null
                } catch (e: Exception) {
                    Log.e("FAV", "API error for movie $id: ${e.message}")
                    null
                }
            }

            Log.d("FAV", "Loaded ${movies.size} movies from API")

            // Update UI
            withContext(Dispatchers.Main) {
                adapter.updateData(movies)
            }
        }
    }
}
