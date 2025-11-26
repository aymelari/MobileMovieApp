package com.example.movieapp.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.RetrofitInstance
import com.example.movieapp.model.MovieEntity
import com.example.movieapp.model.WatchlistMovieEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailsFragment : Fragment(R.layout.fragment_details) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val movieId = arguments?.getInt("movieId") ?: return

        val imagePoster: ImageView = view.findViewById(R.id.imagePoster)
        val textTitle: TextView = view.findViewById(R.id.textTitle)
        val textDirector: TextView = view.findViewById(R.id.textDirector)
        val textRelease: TextView = view.findViewById(R.id.textReleaseDate)
        val textCast: TextView = view.findViewById(R.id.textCast)
        val ratingBar: RatingBar = view.findViewById(R.id.ratingBar)
        val buttonFavorite: Button = view.findViewById(R.id.buttonFavorite)
        val buttonWatchlist: Button = view.findViewById(R.id.buttonWatchlist)

        // LOAD MOVIE DETAILS

        lifecycleScope.launch(Dispatchers.IO) {

            val response = RetrofitInstance.api.getMovieDetails(movieId)
            val credits = RetrofitInstance.api.getMovieCredits(movieId)

            if (response.isSuccessful) {
                val movie = response.body()

                val title = movie?.title ?: ""
                val posterPath = movie?.poster_path
                val releaseDate = movie?.release_date ?: ""

                val director = credits.body()?.crew?.find { it.job == "Director" }?.name ?: "-"
                val castList =
                    credits.body()?.cast?.take(5)?.joinToString { it.name ?: "" } ?: "-"

                // Load previous movie (if exists) to preserve rating + favorite
                val old = MovieApp.database.movieDao().getMovieById(movieId)

                // Save updated movie to DB with full API data
                val updatedMovie = MovieEntity(
                    id = movieId,
                    title = title,
                    releaseDate = releaseDate,
                    posterPath = posterPath,
                    director = director,
                    rating = old?.rating ?: 0f,
                    isFavorite = old?.isFavorite ?: false
                )

                MovieApp.database.movieDao().insertMovie(updatedMovie)

                // UPDATE UI
                withContext(Dispatchers.Main) {
                    if (!posterPath.isNullOrEmpty()) {
                        Glide.with(this@DetailsFragment)
                            .load("https://image.tmdb.org/t/p/w500$posterPath")
                            .placeholder(R.drawable.placeholder_image)
                            .into(imagePoster)
                    }

                    textTitle.text = title
                    textDirector.text = "Director: $director"
                    textRelease.text = "Release date: $releaseDate"
                    textCast.text = "Cast: $castList"

                    ratingBar.rating = updatedMovie.rating
                    buttonFavorite.text =
                        if (updatedMovie.isFavorite) "Remove from Favorites" else "Add to Favorites"
                }
            }
        }

        // FAVORITES LOGIC

        buttonFavorite.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {

                val movie = MovieApp.database.movieDao().getMovieById(movieId)
                    ?: return@launch

                val newStatus = !movie.isFavorite
                MovieApp.database.movieDao().updateFavoriteStatus(movieId, newStatus)

                withContext(Dispatchers.Main) {
                    buttonFavorite.text =
                        if (newStatus) "Remove from Favorites" else "Add to Favorites"
                }
            }
        }

        // WATCHLIST LOGIC (ADD / REMOVE)

        buttonWatchlist.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {

                val movie = MovieApp.database.movieDao().getMovieById(movieId)
                    ?: return@launch

                val currentWatchlist =
                    MovieApp.database.watchlistDao().getCurrentWatchlist()

                if (currentWatchlist == null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            requireContext(),
                            "No active watchlist selected!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }

                val watchlistId = currentWatchlist.id
                val moviesInList =
                    MovieApp.database.watchlistMovieDao().getMovies(watchlistId)

                val isInList = moviesInList.any { it.movieId == movieId }

                if (!isInList) {
                    // ADD to watchlist
                    MovieApp.database.watchlistMovieDao().insertMovie(
                        WatchlistMovieEntity(
                            watchlistId = watchlistId,
                            movieId = movie.id,
                            title = movie.title,
                            posterPath = movie.posterPath,
                            release_date = movie.releaseDate
                        )
                    )

                    withContext(Dispatchers.Main) {
                        buttonWatchlist.text = "Remove from Watchlist"
                    }

                } else {
                    // REMOVE from watchlist
                    MovieApp.database.watchlistMovieDao().deleteMovie(movieId, watchlistId)

                    withContext(Dispatchers.Main) {
                        buttonWatchlist.text = "Add to Watchlist"
                    }
                }
            }
        }
    }
}
