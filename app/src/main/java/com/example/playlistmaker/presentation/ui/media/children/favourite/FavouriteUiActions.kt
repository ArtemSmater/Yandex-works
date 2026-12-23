package com.example.playlistmaker.presentation.ui.media.children.favourite

import com.example.playlistmaker.presentation.entities.ParcelableTrack

sealed interface FavouriteUiActions {
    class TrackClicked(val track: ParcelableTrack): FavouriteUiActions
}