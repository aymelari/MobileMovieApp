package com.example.movieapp

import com.example.movieapp.model.Movie
import com.example.movieapp.model.MovieCreditsResponse
import com.example.movieapp.model.MovieResponse
import com.example.movieapp.model.PersonSearchResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): Response<MovieResponse>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int?
    ): Response<Movie>

    @GET("movie/{movie_id}/credits")
    suspend fun getMovieCredits(
        @Path("movie_id") movieId: Int
    ): Response<MovieCreditsResponse>
/*
    @GET("search/person")
    suspend fun searchPerson(
        @Query("query") personName: String
    ): Response<PersonSearchResponse>*/

    @GET("discover/movie")
    suspend fun searchMoviesByGenre(
        @Query("with_genres") genreId: Int,
        @Query("language") lang: String = "en-US"
    ): Response<MovieResponse>

    @GET("search/person")
    suspend fun searchPerson(
        @Query("query") query: String
    ): Response<PersonSearchResponse>

    @GET("person/{person_id}/movie_credits")
    suspend fun getPersonMovieCredits(
        @Path("person_id") personId: Int
    ): Response<MovieCreditsResponse>

    @GET("discover/movie")
    suspend fun discoverMoviesByYear(
        @Query("primary_release_year") year: Int
    ): Response<MovieResponse>

    @GET("discover/movie")
    suspend fun discoverMoviesByGenre(
        @Query("with_genres") genreId: Int
    ): Response<MovieResponse>



}
