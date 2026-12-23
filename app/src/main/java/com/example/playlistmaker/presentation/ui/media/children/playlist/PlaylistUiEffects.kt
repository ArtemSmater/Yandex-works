package com.example.playlistmaker.presentation.ui.media.children.playlist

import com.example.playlistmaker.presentation.entities.ParcelablePlaylist

sealed interface PlaylistUiEffects {
    object LaunchCreateFragment : PlaylistUiEffects
    class OpenPlaylist(val playlist: ParcelablePlaylist) : PlaylistUiEffects
}