package com.example.playlistmaker.presentation.ui.media.children.playlist

import com.example.playlistmaker.presentation.entities.ParcelablePlaylist

sealed interface PlaylistUiActions {
    object CreateButtonClicked : PlaylistUiActions
    class PlaylistClicked(val playlist: ParcelablePlaylist) : PlaylistUiActions
}