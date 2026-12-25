package com.example.playlistmaker.domain.repositories

import com.example.playlistmaker.domain.models.Track

interface RemoteTrackRepository {
    suspend fun getTrackList(query: String): List<Track>
}