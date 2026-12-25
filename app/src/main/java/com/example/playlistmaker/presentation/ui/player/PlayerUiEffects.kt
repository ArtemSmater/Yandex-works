package com.example.playlistmaker.presentation.ui.player

sealed interface PlayerUiEffects {
    object CloseFragment : PlayerUiEffects
    object ToggleBottomSheet : PlayerUiEffects
    object NavigateToCreate : PlayerUiEffects
    class AddedToPlaylist(val playlistName: String, val isAdded: Boolean) : PlayerUiEffects
}