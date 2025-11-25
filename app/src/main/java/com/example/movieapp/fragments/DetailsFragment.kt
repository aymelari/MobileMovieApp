package com.example.movieapp.fragments
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.RetrofitInstance
import kotlinx.coroutines.CoroutineScope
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
        val textSynopsis: TextView = view.findViewById(R.id.textSynopsis)
        val ratingBar: RatingBar = view.findViewById(R.id.ratingBar)
        val buttonFavorite: Button = view.findViewById(R.id.buttonFavorite)
        val buttonWatchlist: Button = view.findViewById(R.id.buttonWatchlist)

        // Load movie details
        CoroutineScope(Dispatchers.IO).launch {
            val response = RetrofitInstance.api.getMovieDetails(movieId, "d848f20117d0a24be7970f3e3c25c3ff")
            val credits = RetrofitInstance.api.getMovieCredits(movieId, "d848f20117d0a24be7970f3e3c25c3ff")

            if (response.isSuccessful) {
                val movie = response.body()
                val director = credits.body()?.crew?.find { it.job == "Director" }?.name ?: "-"
                val castList = credits.body()?.cast?.take(5)?.joinToString { it.name ?: "" } ?: "-"

                requireActivity().runOnUiThread {
                    val posterUrl = movie?.poster_path
                    if (!posterUrl.isNullOrEmpty()) {
                        Glide.with(this@DetailsFragment)
                            .load("https://image.tmdb.org/t/p/w500$posterUrl")
                            .placeholder(R.drawable.placeholder_image)   // optional
                            .error(R.drawable.placeholder_image)         // optional
                            .into(imagePoster)
                    } else {
                        imagePoster.setImageResource(R.drawable.placeholder_image)
                    }

                    textTitle.text = movie?.title
                    textDirector.text = "Director: $director"
                    textRelease.text = "Release date: ${movie?.release_date}"
                    textCast.text = "Cast: $castList"
                    textSynopsis.text = movie?.overview
                }

            }
        }

        CoroutineScope(Dispatchers.IO).launch {
            val movieEntity = MovieApp.database.movieDao().getMovieById(movieId)
            withContext(Dispatchers.Main) {
                if (movieEntity != null) {
                    buttonFavorite.text = if (movieEntity.isFavorite)
                        "Remove from Favorites" else "Add to Favorites"

                    buttonWatchlist.text = if (movieEntity.inWatchlist)
                        "Remove from Watchlist" else "Add to Watchlist"

                    ratingBar.rating = movieEntity.rating
                }
            }
        }



        // Rating logic
        ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            CoroutineScope(Dispatchers.IO).launch {
                MovieApp.database.movieDao().updateRating(movieId, rating)
            }
            Toast.makeText(requireContext(), "You rated: $rating ⭐", Toast.LENGTH_SHORT).show()
        }

        // Favorite button
        buttonFavorite.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                val movieEntity = MovieApp.database.movieDao().getMovieById(movieId)
                val newStatus = !(movieEntity?.isFavorite ?: false)
                MovieApp.database.movieDao().updateFavoriteStatus(movieId, newStatus)

                withContext(Dispatchers.Main) {
                    buttonFavorite.text = if (newStatus) "Remove from Favorites" else "Add to Favorites"
                    Toast.makeText(requireContext(),
                        if (newStatus) "Added to Favorites" else "Removed from Favorites",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Watchlist button
        buttonWatchlist.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                val movieEntity = MovieApp.database.movieDao().getMovieById(movieId)
                val newStatus = !(movieEntity?.inWatchlist ?: false)
                MovieApp.database.movieDao().updateWatchlistStatus(movieId, newStatus)

                withContext(Dispatchers.Main) {
                    buttonWatchlist.text = if (newStatus) "Remove from Watchlist" else "Add to Watchlist"
                    Toast.makeText(requireContext(),
                        if (newStatus) "Added to Watchlist" else "Removed from Watchlist",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    }
}