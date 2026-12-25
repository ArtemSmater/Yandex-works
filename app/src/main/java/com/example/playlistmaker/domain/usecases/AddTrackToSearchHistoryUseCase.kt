package com.example.playlistmaker.domain.usecases

import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.repositories.SearchHistoryRepository
import javax.inject.Inject

class AddTrackToSearchHistoryUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    suspend operator fun invoke(track: Track) = repository.saveToHistory(track)
}