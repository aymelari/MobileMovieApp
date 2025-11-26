package com.example.movieapp.fragments.WatchlistFragment

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movieapp.R
import com.example.movieapp.model.Movie
import com.example.movieapp.model.MovieEntity

class FavoritesAdapter(
    private var movies: List<Movie>,
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<FavoritesAdapter.ViewHolder>() {


    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val poster: ImageView = view.findViewById(R.id.imgMoviePoster)
        val title: TextView = view.findViewById(R.id.txtMovieTitle)

        init {
            view.setOnClickListener {
                val pos = absoluteAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    Log.d("FAV_ADAPTER", "Item clicked: $pos, movieId=${movies[pos].id}")
                    onClick(movies[pos])
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        Log.d("FAV_ADAPTER", "Creating ViewHolder...")
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_movie, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val movie = movies[position]

        Log.d("FAV_ADAPTER", "Binding movie: ${movie.title}")

        holder.title.text = movie.title ?: "No Title"

        holder.title.text = movie.title

        Glide.with(holder.itemView)
            .load("https://image.tmdb.org/t/p/w500${movie.poster_path}")
            .placeholder(R.drawable.placeholder_image)
            .into(holder.poster)

    }

    override fun getItemCount(): Int {
        Log.d("FAV_ADAPTER", "Item count = ${movies.size}")
        return movies.size
    }

    fun updateData(newData: List<Movie>) {
        Log.d("FAV_ADAPTER", "Updating adapter with ${newData.size} movies")
        movies = newData
        notifyDataSetChanged()
    }
}
