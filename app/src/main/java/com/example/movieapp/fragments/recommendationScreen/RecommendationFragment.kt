package com.example.movieapp.fragments.recommendationScreen

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.RetrofitInstance
import com.example.movieapp.model.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecommendationFragment : Fragment(R.layout.fragment_recommendation) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RecommendationAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.recycler_recommendations)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = RecommendationAdapter(emptyList()) { movie ->
            val bundle = Bundle()
            bundle.putInt("movieId", movie.id)
            findNavController().navigate(R.id.detailsFragment, bundle)
        }

        recyclerView.adapter = adapter

        loadRecommendations()
    }

    private fun loadRecommendations() {
        lifecycleScope.launch(Dispatchers.IO) {
            val favoriteMovies = MovieApp.database.movieDao().getFavoriteMovies()
            val favoriteIds = favoriteMovies.map { it.id }

            if (favoriteIds.isEmpty()) return@launch

            // Fetch full details
            val detailedFavs = favoriteIds.mapNotNull { id ->
                val details = RetrofitInstance.api.getMovieDetails(id).body()
                val credits = RetrofitInstance.api.getMovieCredits(id).body()
                if (details != null && credits != null) Pair(details, credits) else null
            }

            // Extract genres
            val favGenres = detailedFavs
                .flatMap { it.first.genres ?: emptyList() }
                .mapNotNull { it.id }
                .distinct()

            // Extract directors
            val favDirectors = detailedFavs
                .mapNotNull { it.second.crew?.find { crew -> crew.job == "Director" }?.name }

            val genreRecs = favGenres.flatMap { gid ->
                RetrofitInstance.api.searchMoviesByGenre(gid)
                    .body()?.results ?: emptyList()
            }

            val directorRecs = mutableListOf<Movie>()
            for (director in favDirectors) {
                val search = RetrofitInstance.api.searchMovies(director)
                    .body()?.results ?: emptyList()

                for (m in search) {
                    val creds = RetrofitInstance.api.getMovieCredits(m.id).body()
                    if (creds?.crew?.any { it.job == "Director" && it.name == director } == true) {
                        directorRecs.add(m)
                    }
                }
            }

            val finalList = (genreRecs + directorRecs)
                .distinctBy { it.id }
                .filter { it.id !in favoriteIds }

            withContext(Dispatchers.Main) {
                adapter.updateData(finalList)
            }
        }
    }
}