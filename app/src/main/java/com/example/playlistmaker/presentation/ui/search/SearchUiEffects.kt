package com.example.playlistmaker.presentation.ui.search

import com.example.playlistmaker.presentation.entities.ParcelableTrack

sealed interface SearchUiEffects {
    class OpenPlayer(val track: ParcelableTrack) : SearchUiEffects
}