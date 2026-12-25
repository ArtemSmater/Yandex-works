package com.example.playlistmaker.presentation.ui.creator

import android.net.Uri

sealed interface CreatePlaylistUiActions {

    object CoverClicked : CreatePlaylistUiActions
    object BackPressed : CreatePlaylistUiActions
    object SavePlaylist : CreatePlaylistUiActions
    class CoverSelected(val uri: Uri) : CreatePlaylistUiActions
    class TitleFieldChanged(val s: CharSequence?) : CreatePlaylistUiActions
    class DescriptionFieldChanged(val s: CharSequence?) : CreatePlaylistUiActions

    // dialog actions
    object Complete : CreatePlaylistUiActions
}