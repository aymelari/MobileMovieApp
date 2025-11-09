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
                    apiKey = "YOUR_API_KEY",
                    query = query
                )
                if (response.isSuccessful) {
                    _movies.value = response.body()?.results ?: emptyList()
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