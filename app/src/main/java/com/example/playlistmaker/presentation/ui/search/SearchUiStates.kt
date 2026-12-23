package com.example.playlistmaker.presentation.ui.search

import com.example.playlistmaker.presentation.entities.ParcelableTrack

sealed interface SearchUiStates {
    object Initial : SearchUiStates
    object Loading : SearchUiStates
    class Error(val error: SearchFragmentErrors) : SearchUiStates
    class WebTracks(val tracks: List<ParcelableTrack>) : SearchUiStates
    class HistoryTracks(val tracks: List<ParcelableTrack>) : SearchUiStates
}