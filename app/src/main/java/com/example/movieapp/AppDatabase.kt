package com.example.movieapp

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.movieapp.model.MovieEntity
import com.example.movieapp.model.MovieDao
import com.example.movieapp.model.WatchlistEntity
import com.example.movieapp.model.WatchlistDao
import com.example.movieapp.model.WatchlistMovieEntity
import com.example.movieapp.model.WatchlistMovieDao
import com.example.movieapp.model.quizModel.QuizEntity
import com.example.movieapp.model.quizModel.QuizDao

@Database(
    entities = [
        MovieEntity::class,
        WatchlistEntity::class,
        WatchlistMovieEntity::class,
        QuizEntity::class
    ],
    version = 2,        // to avoid Room crashes
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun watchlistMovieDao(): WatchlistMovieDao
    abstract fun quizDao(): QuizDao
}
