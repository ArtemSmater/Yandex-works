package com.example.playlistmaker.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.playlistmaker.data.local.database.converters.PlaylistConverter
import com.example.playlistmaker.data.local.database.dao.FavouritesDao
import com.example.playlistmaker.data.local.database.dao.PlaylistTrackDao
import com.example.playlistmaker.data.local.database.dao.PlaylistsDao
import com.example.playlistmaker.data.local.database.tables.PlaylistEntity
import com.example.playlistmaker.data.local.database.tables.PlaylistTrackEntity
import com.example.playlistmaker.data.local.database.tables.TrackEntity

@Database(
    entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(PlaylistConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun getFavouritesDao(): FavouritesDao
    abstract fun getPlaylistDao(): PlaylistsDao
    abstract fun getPlaylistTracksDao(): PlaylistTrackDao
}