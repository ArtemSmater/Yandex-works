package com.example.playlistmaker.domain.usecases

import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.repositories.PlaylistsRepository
import javax.inject.Inject

class RemovePlaylistUseCase @Inject constructor(
    private val repository: PlaylistsRepository
) {
    suspend operator fun invoke(playlist: Playlist) = repository.removePlaylist(playlist)
}