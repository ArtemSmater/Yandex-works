package com.example.playlistmaker.presentation.ui.search

import com.example.playlistmaker.presentation.entities.ParcelableTrack

sealed interface SearchUiActions {
    object ClearHistory : SearchUiActions
    object RetryQuery : SearchUiActions
    class TrackClicked(val track: ParcelableTrack) : SearchUiActions
    class FieldChanged(val focused: Boolean, val s: CharSequence?) : SearchUiActions
}