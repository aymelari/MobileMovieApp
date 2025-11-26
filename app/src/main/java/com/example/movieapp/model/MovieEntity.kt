package com.example.movieapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: Int,
    val title: String?,
    val releaseDate: String?,
    /*val overview: String?,*/
    val posterPath: String?,
    val director: String?,

    val isFavorite: Boolean = false,
    val inWatchlist: Boolean = false,
    val rating: Float = 0f
)