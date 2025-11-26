package com.example.movieapp.fragments.WatchlistFragment

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movieapp.R
import com.example.movieapp.model.WatchlistDisplayModel

class WatchlistMoviesAdapter(
    private var movies: List<WatchlistDisplayModel>,
    private val onDelete: (Int) -> Unit,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<WatchlistMoviesAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val poster: ImageView = view.findViewById(R.id.imagePoster)
        val title: TextView = view.findViewById(R.id.textTitle)
        val delete: ImageView = view.findViewById(R.id.btnDelete)

        init {
            view.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onClick(movies[adapterPosition].movieId)
                }
            }
            delete.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onDelete(movies[adapterPosition].movieId)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_watchlist_movie, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val m = movies[position]
        holder.title.text = m.title

        Glide.with(holder.poster.context)
            .load("https://image.tmdb.org/t/p/w500${m.posterPath}")
            .into(holder.poster)
    }

    override fun getItemCount() = movies.size

    fun updateData(newList: List<WatchlistDisplayModel>) {
        movies = newList
        notifyDataSetChanged()
    }
}
