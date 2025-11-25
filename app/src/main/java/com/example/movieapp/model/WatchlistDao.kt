package com.example.movieapp.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlists")
    suspend fun getAllWatchlists(): List<WatchlistEntity>

    @Insert
    suspend fun insertWatchlist(watchlist: WatchlistEntity)

    @Query("UPDATE watchlists SET isCurrent = 0")
    suspend fun clearCurrent()

    @Query("UPDATE watchlists SET isCurrent = 1 WHERE id = :watchlistId")
    suspend fun setCurrent(watchlistId: Int)

    @Query("SELECT * FROM watchlists WHERE isCurrent = 1 LIMIT 1")
    suspend fun getCurrentWatchlist(): WatchlistEntity?

    @Update
    suspend fun updateWatchlist(watchlist: WatchlistEntity)


    @Query("SELECT * FROM watchlists WHERE id = :id LIMIT 1")
    suspend fun getWatchlistById(id: Int): WatchlistEntity?





}