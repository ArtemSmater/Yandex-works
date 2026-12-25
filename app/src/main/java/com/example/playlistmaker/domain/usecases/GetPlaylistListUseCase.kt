package com.example.playlistmaker.domain.usecases

import com.example.playlistmaker.domain.repositories.PlaylistsRepository
import javax.inject.Inject

class GetPlaylistListUseCase @Inject constructor(
    private val repository: PlaylistsRepository
) {
    operator fun invoke() = repository.getPlaylistItems()
}