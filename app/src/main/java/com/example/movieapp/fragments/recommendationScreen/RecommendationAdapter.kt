package com.example.movieapp.fragments.recommendationScreen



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

class RecommendationAdapter(
    private var movies: List<Movie>,
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<RecommendationAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val poster: ImageView = view.findViewById(R.id.imgRecPoster)
        val title: TextView = view.findViewById(R.id.txtRecTitle)

        init {
            view.setOnClickListener {
                val pos = absoluteAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    Log.d("REC_ADAPTER", "Clicked movieId=${movies[pos].id}")
                    onClick(movies[pos])
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        Log.d("REC_ADAPTER", "Creating ViewHolder...")
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recommendation_movie, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val movie = movies[position]

        Log.d("REC_ADAPTER", "Binding movie: ${movie.title}")

        holder.title.text = movie.title ?: "Unknown Title"

        Glide.with(holder.itemView)
            .load("https://image.tmdb.org/t/p/w500${movie.poster_path}")
            .placeholder(R.drawable.placeholder_image)
            .into(holder.poster)
    }

    override fun getItemCount(): Int {
        Log.d("REC_ADAPTER", "Item count = ${movies.size}")
        return movies.size
    }

    fun updateData(newData: List<Movie>) {
        Log.d("REC_ADAPTER", "Updating adapter with ${newData.size} movies")
        movies = newData
        notifyDataSetChanged()
    }
}
