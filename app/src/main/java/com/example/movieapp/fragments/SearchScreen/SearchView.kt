package com.example.movieapp.fragments.SearchScreen

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.RetrofitInstance
import com.example.movieapp.model.Movie
import kotlinx.coroutines.launch

class SearchView : ViewModel() {

    companion object {
        private const val TAG = "SearchView"
    }

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> get() = _movies

    private val genreMap = mapOf(
        "Action" to 28,
        "Comedy" to 35,
        "Drama" to 18,
        "Horror" to 27,
        "Romance" to 10749
    )

    fun searchMovies(query: String, filter: String) {
        Log.d(TAG, "searchMovies called with query='$query', filter='$filter'")

        viewModelScope.launch {
            try {
                when (filter) {
                    "Title" -> {
                        Log.d(TAG, "Using TITLE filter")
                        searchByTitle(query)
                    }

                    "Year" -> {
                        Log.d(TAG, "Using YEAR filter")
                        searchByYear(query)
                    }

                    "Director" -> {
                        Log.d(TAG, "Using DIRECTOR filter")
                        searchByDirector(query)
                    }

                    "Genre" -> {
                        Log.d(TAG, "Using GENRE filter")
                        searchByGenre(query)
                    }

                    "Actor" -> {
                        Log.d(TAG, "Using ACTOR filter")
                        searchByActor(query)
                    }

                    else -> {
                        Log.w(TAG, "Unknown filter '$filter', returning empty list")
                        _movies.value = emptyList()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in searchMovies()", e)
                _movies.value = emptyList()
            }
        }
    }


    // SEARCH BY TITLE

    private suspend fun searchByTitle(query: String) {
        Log.d(TAG, "searchByTitle() called with query='$query'")
        try {
            val response = RetrofitInstance.api.searchMovies(query)
            Log.d(TAG, "searchByTitle response: isSuccessful=${response.isSuccessful}, code=${response.code()}")

            val results = response.body()?.results
            Log.d(TAG, "searchByTitle results size=${results?.size}")

            _movies.value = results ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error in searchByTitle()", e)
            _movies.value = emptyList()
        }
    }

    // ----------------------------
    // SEARCH BY RELEASE YEAR
    // ----------------------------
    private suspend fun searchByYear(query: String) {
        Log.d(TAG, "searchByYear() called with query='$query'")
        val year = query.toIntOrNull()
        if (year == null) {
            Log.e(TAG, "Invalid year: '$query'")
            _movies.value = emptyList()
            return
        }

        try {
            val response = RetrofitInstance.api.discoverMoviesByYear(year)
            Log.d(TAG, "searchByYear response: isSuccessful=${response.isSuccessful}, code=${response.code()}")

            val results = response.body()?.results
            Log.d(TAG, "searchByYear results size=${results?.size}")

            _movies.value = results ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error in searchByYear()", e)
            _movies.value = emptyList()
        }
    }

    // ----------------------------
    // SEARCH BY GENRE
    // ----------------------------
    private suspend fun searchByGenre(query: String) {
        Log.d(TAG, "searchByGenre() called with query='$query'")

        val genreId = genreMap[query]
        if (genreId == null) {
            Log.e(TAG, "Genre '$query' not found in genreMap")
            _movies.value = emptyList()
            return
        }

        Log.d(TAG, "Mapped genre '$query' to id=$genreId")

        try {
            val response = RetrofitInstance.api.discoverMoviesByGenre(genreId)
            Log.d(TAG, "searchByGenre response: isSuccessful=${response.isSuccessful}, code=${response.code()}")

            val results = response.body()?.results
            Log.d(TAG, "searchByGenre results size=${results?.size}")

            _movies.value = results ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error in searchByGenre()", e)
            _movies.value = emptyList()
        }
    }

    // SEARCH BY DIRECTOR

    private suspend fun searchByDirector(query: String) {
        Log.d(TAG, "searchByDirector() called with query='$query'")
        try {
            val personResponse = RetrofitInstance.api.searchPerson(query)
            Log.d(TAG, "searchByDirector personResponse: isSuccessful=${personResponse.isSuccessful}, code=${personResponse.code()}")

            val personSearch = personResponse.body()?.results ?: emptyList()
            Log.d(TAG, "searchByDirector personSearch size=${personSearch.size}")

            val directorMovies = mutableListOf<Movie>()

            for (person in personSearch) {
                Log.d(TAG, "Checking person id=${person.id}, name=${person.name}")

                val creditsResponse = RetrofitInstance.api.getPersonMovieCredits(person.id)
                Log.d(TAG, "creditsResponse for person ${person.id}: isSuccessful=${creditsResponse.isSuccessful}, code=${creditsResponse.code()}")

                val credits = creditsResponse.body()
                val directed = credits?.crew?.filter { it.job == "Director" } ?: emptyList()
                Log.d(TAG, "Found ${directed.size} directed movies for person ${person.id}")

                for (entry in directed) {
                    Log.d(TAG, "Fetching movie details for movieId=${entry.id}")
                    val movieResponse = RetrofitInstance.api.getMovieDetails(entry.id)
                    val movieDetail = movieResponse.body()
                    Log.d(TAG, "getMovieDetails for ${entry.id}: isSuccessful=${movieResponse.isSuccessful}, code=${movieResponse.code()}, hasBody=${movieDetail != null}")
                    if (movieDetail != null) directorMovies.add(movieDetail)
                }
            }

            Log.d(TAG, "Total directorMovies collected=${directorMovies.size}")
            _movies.value = directorMovies
        } catch (e: Exception) {
            Log.e(TAG, "Error in searchByDirector()", e)
            _movies.value = emptyList()
        }
    }

    // SEARCH BY ACTOR

    private suspend fun searchByActor(query: String) {
        Log.d(TAG, "searchByActor() called with query='$query'")
        try {
            val personResponse = RetrofitInstance.api.searchPerson(query)
            Log.d(TAG, "searchByActor personResponse: isSuccessful=${personResponse.isSuccessful}, code=${personResponse.code()}")

            val personSearch = personResponse.body()?.results ?: emptyList()
            Log.d(TAG, "searchByActor personSearch size=${personSearch.size}")

            val actorMovies = mutableListOf<Movie>()

            for (person in personSearch) {
                Log.d(TAG, "Checking actor person id=${person.id}, name=${person.name}")

                val creditsResponse = RetrofitInstance.api.getPersonMovieCredits(person.id)
                Log.d(TAG, "creditsResponse for actor ${person.id}: isSuccessful=${creditsResponse.isSuccessful}, code=${creditsResponse.code()}")

                val credits = creditsResponse.body()
                val castMovies = credits?.cast ?: emptyList()
                Log.d(TAG, "Found ${castMovies.size} castMovies for actor ${person.id}")

                for (entry in castMovies) {
                    Log.d(TAG, "Fetching movie details for movieId=${entry.id}")
                    val movieResponse = RetrofitInstance.api.getMovieDetails(entry.id)
                    val movieDetail = movieResponse.body()
                    Log.d(TAG, "getMovieDetails for ${entry.id}: isSuccessful=${movieResponse.isSuccessful}, code=${movieResponse.code()}, hasBody=${movieDetail != null}")
                    if (movieDetail != null) actorMovies.add(movieDetail)
                }
            }

            Log.d(TAG, "Total actorMovies collected=${actorMovies.size}")
            _movies.value = actorMovies
        } catch (e: Exception) {
            Log.e(TAG, "Error in searchByActor()", e)
            _movies.value = emptyList()
        }
    }
}
