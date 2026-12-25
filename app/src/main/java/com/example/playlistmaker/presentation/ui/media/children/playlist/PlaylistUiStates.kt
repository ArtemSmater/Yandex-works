package com.example.playlistmaker.presentation.ui.media.children.playlist

import com.example.playlistmaker.presentation.entities.ParcelablePlaylist

sealed interface PlaylistUiStates {
    object Empty : PlaylistUiStates
    class Content(val playlists: List<ParcelablePlaylist>) : PlaylistUiStates
}