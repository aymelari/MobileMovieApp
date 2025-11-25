package com.example.movieapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: Int,
    val title: String?,
    val releaseDate: String?,     // FIX
    val overview: String?,
    val posterPath: String?,      // FIX
    val director: String?
)