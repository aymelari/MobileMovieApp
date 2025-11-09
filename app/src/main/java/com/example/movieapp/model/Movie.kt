package com.example.movieapp.model

data class Movie(
    val id: Int,
    val title: String,
    val director: String,
    val releaseDate: String,
    val posterUrl: String,
    val synopsis: String,
    val genre: String,
    val actors: List<String>
)