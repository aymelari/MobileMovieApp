package com.example.movieapp

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.movieapp.model.MovieDao
import com.example.movieapp.model.MovieEntity
import com.example.movieapp.model.QuizDao
import com.example.movieapp.model.WatchlistDao
import com.example.movieapp.model.WatchlistEntity
import com.example.movieapp.model.WatchlistMovieDao
import com.example.movieapp.model.WatchlistMovieEntity
import com.example.movieapp.model.QuizQuestion
import com.example.movieapp.model.QuizEntity

@Database(
    entities = [MovieEntity::class, WatchlistEntity::class, WatchlistMovieEntity::class, QuizEntity::class,          // ← ADD THIS
        QuizQuestion::class     ],
    version = 6,            // ← bump this each time schema changes
    exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun watchlistDao(): WatchlistDao

    abstract fun watchlistMovieDao(): WatchlistMovieDao
    abstract fun quizDao(): QuizDao

}