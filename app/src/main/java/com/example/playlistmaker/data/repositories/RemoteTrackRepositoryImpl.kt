package com.example.playlistmaker.data.repositories

import com.example.playlistmaker.data.mapper.mapDtoListToDomainList
import com.example.playlistmaker.data.remote.NetworkClient
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.repositories.RemoteTrackRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RemoteTrackRepositoryImpl @Inject constructor(
    private val service: NetworkClient
) : RemoteTrackRepository {

    override suspend fun getTrackList(query: String): List<Track> {
        return withContext(Dispatchers.IO) {
            service.getSongs(query).results.orEmpty().mapDtoListToDomainList()
        }
    }
}