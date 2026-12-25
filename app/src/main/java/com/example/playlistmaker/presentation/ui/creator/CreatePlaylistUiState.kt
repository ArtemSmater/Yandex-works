package com.example.playlistmaker.presentation.ui.creator

import android.net.Uri

data class CreatePlaylistUiState(
    val title: String = "",
    val description: String? = null,
    val coverUri: Uri? = null,
    val isReadyToCreate: Boolean = false,
)
