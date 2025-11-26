package com.example.movieapp.model

data class Movie(
    val id: Int,
    val title: String?,
    val poster_path: String?,   // poster URL part
    val release_date: String?,
   /* val overview: String?,*/
    val vote_average: Double? = 0.0,
    var director: String? = "-",
    val genres: List<Genre>? = null
)

data class Genre(
    val id: Int,
    val name: String
)