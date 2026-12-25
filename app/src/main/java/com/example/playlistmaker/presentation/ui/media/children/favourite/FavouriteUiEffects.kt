package com.example.playlistmaker.presentation.ui.media.children.favourite

import com.example.playlistmaker.presentation.entities.ParcelableTrack

sealed interface FavouriteUiEffects {
    class OpenPlayer(val track: ParcelableTrack) : FavouriteUiEffects
}