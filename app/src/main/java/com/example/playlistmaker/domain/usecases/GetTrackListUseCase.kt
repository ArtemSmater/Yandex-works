package com.example.playlistmaker.domain.usecases

import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.repositories.RemoteTrackRepository
import javax.inject.Inject

class GetTrackListUseCase @Inject constructor(
    private val repository: RemoteTrackRepository
) {
    suspend operator fun invoke(query: String): List<Track> = repository.getTrackList(query)
}