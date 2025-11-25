package com.example.movieapp.fragments.SearchScreen

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.RetrofitInstance
import com.example.movieapp.model.Movie
import kotlinx.coroutines.launch

class SearchView : ViewModel() {

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> get() = _movies

    fun searchMovies(query: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.searchMovies(
                    apiKey = "d848f20117d0a24be7970f3e3c25c3ff",
                    query = query
                )

                if (response.isSuccessful) {
                    val movieList = response.body()?.results ?: emptyList()

                    // Fetch director for each movie
                    val updatedList = movieList.map { movie ->
                        try {
                            val creditsResponse = RetrofitInstance.api.getMovieCredits(movie.id, "d848f20117d0a24be7970f3e3c25c3ff")
                            val director = creditsResponse.body()?.crew?.find { it.job == "Director" }?.name ?: "-"
                            movie.copy(director = director)
                        } catch (e: Exception) {
                            movie.copy(director = "-")
                        }
                    }

                    _movies.value = updatedList
                } else {
                    _movies.value = emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _movies.value = emptyList()
            }
        }
    }
}