package com.example.playlistmaker.presentation.ui.creator

sealed interface CreatePlaylistUiEffects {
    object OpenGallery : CreatePlaylistUiEffects
    object OpenDialog : CreatePlaylistUiEffects
    class CloseFragment(val title: String? = null) : CreatePlaylistUiEffects
}