package com.example.movieapp.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete

@Dao
interface WatchlistMovieDao {

    @Insert
    suspend fun addMovie(movie: WatchlistMovieEntity)

    @Query("SELECT * FROM watchlist_movies WHERE watchlistId = :watchlistId")
    suspend fun getMoviesInWatchlist(watchlistId: Int): List<WatchlistMovieEntity>

    @Query("DELETE FROM watchlist_movies WHERE id = :entryId")
    suspend fun deleteMovie(entryId: Int)

    @Query("SELECT * FROM watchlist_movies WHERE watchlistId = :id")
    suspend fun getMovies(id: Int): List<WatchlistMovieEntity>
}