package com.example.playlistmaker.domain.repositories

import com.example.playlistmaker.domain.models.Track

interface SearchHistoryRepository {

    suspend fun saveToHistory(track: Track)
    suspend fun getHistory() : List<Track>
    suspend fun clearHistory()
}