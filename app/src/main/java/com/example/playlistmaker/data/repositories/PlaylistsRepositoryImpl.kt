package com.example.playlistmaker.data.repositories

import androidx.core.net.toUri
import com.example.playlistmaker.data.local.database.dao.PlaylistTrackDao
import com.example.playlistmaker.data.local.database.dao.PlaylistsDao
import com.example.playlistmaker.data.local.files.PlaylistImageStorage
import com.example.playlistmaker.data.mapper.toDatabaseModel
import com.example.playlistmaker.data.mapper.toDomainList
import com.example.playlistmaker.data.mapper.toPlaylistModel
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.repositories.PlaylistsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PlaylistsRepositoryImpl @Inject constructor(
    private val playlistsDao: PlaylistsDao,
    private val playlistTrackDao: PlaylistTrackDao,
    private val playlistImageStorage: PlaylistImageStorage
) : PlaylistsRepository {


    override fun getPlaylistItems(): Flow<List<Playlist>> {
        return playlistsDao.getPlaylists().map { it.toDomainList() }
    }

    override suspend fun createPlaylist(playlist: Playlist, coverUri: String?) {
        val coverPath = coverUri?.let { playlistImageStorage.saveImage(it.toUri()) }
        playlistsDao.insertPlaylist(playlist.copy(coverPath = coverPath).toDatabaseModel())
    }

    override suspend fun updatePlaylist(playlist: Playlist, track: Track) {
        val updatedTrackIdsList = playlist.trackIds.toMutableList().apply {
            add(track.trackId.toInt())
        }

        val updatedPlaylist = playlist.copy(
            trackIds = updatedTrackIdsList.toList()
        )

        playlistsDao.updatePlaylist(
            updatedPlaylist.toDatabaseModel()
        )

        playlistTrackDao.insertPlaylistTrack(
            track.toPlaylistModel()
        )
    }

    override suspend fun removePlaylist(playlist: Playlist) {
        playlist.coverPath?.let { playlistImageStorage.deleteImage(it) }
        playlistsDao.removePlaylist(playlist.playlistId)
    }
}