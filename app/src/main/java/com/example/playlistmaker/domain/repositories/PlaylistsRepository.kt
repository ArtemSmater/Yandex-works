package com.example.playlistmaker.domain.repositories

import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface PlaylistsRepository {
    fun getPlaylistItems(): Flow<List<Playlist>>
    suspend fun createPlaylist(playlist: Playlist, coverUri: String?)
    suspend fun updatePlaylist(playlist: Playlist, track: Track)
    suspend fun removePlaylist(playlist: Playlist)
}