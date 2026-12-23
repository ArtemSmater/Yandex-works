package com.example.playlistmaker.domain.usecases

import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.repositories.FavouriteTracksRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavouriteTracksUseCase @Inject constructor(
    private val repository: FavouriteTracksRepository
) {
    operator fun invoke(): Flow<List<Track>> = repository.getFavouriteTracks()
}