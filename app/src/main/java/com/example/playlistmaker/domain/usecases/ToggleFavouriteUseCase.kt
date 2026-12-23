package com.example.playlistmaker.domain.usecases

import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.repositories.FavouriteTracksRepository
import javax.inject.Inject

class ToggleFavouriteUseCase @Inject constructor(
    private val repository: FavouriteTracksRepository
) {
    suspend operator fun invoke(track: Track) = repository.toggleFavourite(track)
}