package com.example.movieapp.model


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watchlist_movies")
data class WatchlistMovieEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val watchlistId: Int,
    val movieId: Int,

    val title: String?,
    val posterPath: String?,

    val release_date: String?

)
