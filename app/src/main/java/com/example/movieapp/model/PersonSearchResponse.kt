package com.example.movieapp.model

data class PersonSearchResponse(
    val results: List<Person>
)

data class Person(
    val id: Int,
    val name: String?
)
