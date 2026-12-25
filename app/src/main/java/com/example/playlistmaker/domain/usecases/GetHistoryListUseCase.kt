package com.example.playlistmaker.domain.usecases

import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.repositories.SearchHistoryRepository
import javax.inject.Inject

class GetHistoryListUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    suspend operator fun invoke(): List<Track> = repository.getHistory()
}