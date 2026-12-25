package com.example.playlistmaker.presentation.ui.creator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.usecases.CreatePlaylistUseCase
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistUiActions.BackPressed
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistUiActions.Complete
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistUiActions.CoverClicked
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistUiActions.CoverSelected
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistUiActions.DescriptionFieldChanged
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistUiActions.TitleFieldChanged
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class CreatePlaylistViewModel @Inject constructor(
    private val createPlaylistUseCase: CreatePlaylistUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CreatePlaylistUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<CreatePlaylistUiEffects>(extraBufferCapacity = 1)
    val effect = _effect.asSharedFlow()


    fun uiAction(action: CreatePlaylistUiActions) {
        when (action) {
            is Complete -> _effect.tryEmit(CreatePlaylistUiEffects.CloseFragment())


            is CoverSelected -> {
                action.uri.let { u ->
                    _state.update {
                        it.copy(coverUri = u)
                    }
                }
            }

            is TitleFieldChanged -> {
                action.s?.let { s ->
                    _state.update {
                        it.copy(
                            title = s.toString()
                        )
                    }

                    _state.update {
                        it.copy(
                            isReadyToCreate = it.title.isNotBlank()
                        )
                    }
                }
            }

            is DescriptionFieldChanged -> {
                action.s?.let { s ->
                    _state.update {
                        it.copy(
                            description = s.toString()
                        )
                    }

                    _state.update {
                        it.copy(
                            description =
                                if (it.description.isNullOrBlank()) null
                                else it.description
                        )
                    }
                }

            }

            is CoverClicked -> _effect.tryEmit(CreatePlaylistUiEffects.OpenGallery)


            is BackPressed -> {
                val current = _state.value
                if (
                    current.title.isNotEmpty() ||
                    current.coverUri != null ||
                    !current.description.isNullOrEmpty()
                ) {
                    _effect.tryEmit(CreatePlaylistUiEffects.OpenDialog)
                } else {
                    _effect.tryEmit(CreatePlaylistUiEffects.CloseFragment())
                }
            }

            is CreatePlaylistUiActions.SavePlaylist -> {
                viewModelScope.launch {
                    val current = _state.value
                    val uri = current.coverUri?.toString()
                    val playlist = Playlist(
                        0,
                        current.title,
                        current.description,
                        null,
                        emptyList(),
                        ""
                    )
                    createPlaylistUseCase(playlist, uri)
                    _effect.emit(CreatePlaylistUiEffects.CloseFragment(current.title))
                }
            }
        }
    }
}