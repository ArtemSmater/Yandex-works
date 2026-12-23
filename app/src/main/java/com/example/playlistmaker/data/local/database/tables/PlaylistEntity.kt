package com.example.playlistmaker.data.local.database.tables

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("saved_playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true)
    val playlistId: Int,
    val title: String,
    val description: String?,
    val coverPath: String?,
    val trackIds: List<Int>
)
