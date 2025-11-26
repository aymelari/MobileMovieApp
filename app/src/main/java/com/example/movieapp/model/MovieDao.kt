package com.example.movieapp.model


import androidx.room.*

@Dao
interface MovieDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: MovieEntity)


    @Query("SELECT * FROM movies WHERE inWatchlist = 1")
    suspend fun getWatchlist(): List<MovieEntity>

    @Query("SELECT * FROM movies WHERE isFavorite = 1")
    suspend fun getFavorites(): List<MovieEntity>

    @Query("UPDATE movies SET isFavorite = :isFavorite WHERE id = :movieId")
    suspend fun updateFavoriteStatus(movieId: Int, isFavorite: Boolean)

    @Query("UPDATE movies SET inWatchlist = :inWatchlist WHERE id = :movieId")
    suspend fun updateWatchlistStatus(movieId: Int, inWatchlist: Boolean)

    @Query("UPDATE movies SET rating = :rating WHERE id = :movieId")
    suspend fun updateRating(movieId: Int, rating: Float)

    @Query("SELECT * FROM movies WHERE id = :movieId LIMIT 1")
    suspend fun getMovieById(movieId: Int): MovieEntity?

    @Query("SELECT * FROM movies WHERE isFavorite = 1")
    suspend fun getFavoriteMovies(): List<MovieEntity>

    @Query("SELECT id FROM movies WHERE isFavorite = 1")
    suspend fun getFavoriteMovieIds(): List<Int>

}


