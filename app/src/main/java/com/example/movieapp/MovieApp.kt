package com.example.movieapp
import android.app.Application
import androidx.room.Room


class MovieApp : Application() {
    companion object {
        lateinit var database: AppDatabase
            private set
    }

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "movie_database"

        ).fallbackToDestructiveMigration() // 💥 wipes and rebuilds DB when version changes
            .build()
    }
}