package com.example.playlistmaker.presentation.ui.player

import com.example.playlistmaker.presentation.entities.ParcelablePlaylist

sealed interface PlayerUiActions {

    object Play : PlayerUiActions
    object Pause : PlayerUiActions
    object ToggleFavourite : PlayerUiActions
    object ToggleBottomSheet : PlayerUiActions
    object BackClicked : PlayerUiActions
    object CreatePlaylistClicked : PlayerUiActions
    class AddToPlaylist(val playlist: ParcelablePlaylist) : PlayerUiActions
}