package com.example.playlistmaker.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.playlistmaker.data.local.database.tables.PlaylistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistsDao {

    @Query("SELECT * FROM saved_playlists")
    fun getPlaylists(): Flow<List<PlaylistEntity>>

    @Insert
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM saved_playlists WHERE playlistId =:playlistId")
    suspend fun removePlaylist(playlistId: Int)

    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)
}