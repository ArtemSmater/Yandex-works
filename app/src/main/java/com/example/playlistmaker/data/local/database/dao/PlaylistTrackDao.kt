package com.example.playlistmaker.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.playlistmaker.data.local.database.tables.PlaylistTrackEntity

@Dao
interface PlaylistTrackDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaylistTrack(trackEntity: PlaylistTrackEntity)

    @Query("SELECT * FROM tracks_for_playlists WHERE trackId =:trackId LIMIT 1")
    suspend fun getPlaylistTrack(trackId: Int): PlaylistTrackEntity?

    @Query("DELETE FROM tracks_for_playlists WHERE trackId =:trackId")
    suspend fun removePlaylistTrack(trackId: Int)
}