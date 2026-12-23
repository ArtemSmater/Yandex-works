package com.example.playlistmaker.presentation.ui.media.children.favourite

import com.example.playlistmaker.presentation.entities.ParcelableTrack

sealed interface FavouriteUiStates {
    object Empty: FavouriteUiStates
    class Content(val tracks: List<ParcelableTrack>): FavouriteUiStates
}