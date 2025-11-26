package com.example.movieapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "watchlists")
data class WatchlistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var name: String,
    var isCurrent: Boolean = false

)