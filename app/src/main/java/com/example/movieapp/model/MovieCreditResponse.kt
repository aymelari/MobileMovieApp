package com.example.movieapp.model

data class MovieCreditsResponse(
    val id: Int,
    val cast: List<CastMember>?,
    val crew: List<CrewMember>?
)

data class CastMember(
    val id: Int?,
    val name: String?,
    val character: String?
)

data class CrewMember(
    val id: Int?,
    val name: String?,
    val job: String?
)