package com.example.playlistmaker.domain.repositories

import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface FavouriteTracksRepository {

    fun getFavouriteTracks(): Flow<List<Track>>
    fun checkFavouriteTrack(trackId: String): Flow<Boolean>
    suspend fun toggleFavourite(track: Track)
}