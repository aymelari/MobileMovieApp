package com.example.movieapp.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface WatchlistMovieDao {

    @Insert
    suspend fun insertMovie(movie: WatchlistMovieEntity)

    @Query("SELECT * FROM watchlist_movies WHERE watchlistId = :watchlistId")
    suspend fun getMovies(watchlistId: Int): List<WatchlistMovieEntity>


    @Query("DELETE FROM watchlist_movies WHERE movieId = :movieId AND watchlistId = :watchlistId")
    suspend fun deleteMovie(movieId: Int, watchlistId: Int)

    @Query("SELECT movieId FROM watchlist_movies WHERE watchlistId = :watchlistId")
    suspend fun getMovieIds(watchlistId: Int): List<Int>


}
