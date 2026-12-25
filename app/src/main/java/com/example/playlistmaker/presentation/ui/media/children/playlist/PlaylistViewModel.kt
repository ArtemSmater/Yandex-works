package com.example.playlistmaker.presentation.ui.media.children.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.usecases.GetPlaylistListUseCase
import com.example.playlistmaker.presentation.utils.extensions.toParcelablePlaylistList
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

class PlaylistViewModel @Inject constructor(
    getPlaylistListUseCase: GetPlaylistListUseCase
) : ViewModel() {

    val state = getPlaylistListUseCase()
        .map { playlists ->
            if (playlists.isEmpty()) {
                PlaylistUiStates.Empty
            } else {
                PlaylistUiStates.Content(playlists.toParcelablePlaylistList())
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlaylistUiStates.Content(emptyList())
        )

    private val _effect = MutableSharedFlow<PlaylistUiEffects>(extraBufferCapacity = 1)
    val effect = _effect.asSharedFlow()

    fun action(action: PlaylistUiActions) {
        when (action) {
            is PlaylistUiActions.PlaylistClicked -> {
                _effect.tryEmit(PlaylistUiEffects.OpenPlaylist(action.playlist))
            }

            is PlaylistUiActions.CreateButtonClicked -> {
                _effect.tryEmit(PlaylistUiEffects.LaunchCreateFragment)
            }
        }
    }
}