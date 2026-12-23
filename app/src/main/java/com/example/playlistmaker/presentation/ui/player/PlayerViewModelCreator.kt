package com.example.playlistmaker.presentation.ui.player

import android.media.MediaPlayer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.playlistmaker.domain.usecases.CheckFavouriteTrackUseCase
import com.example.playlistmaker.domain.usecases.GetPlaylistListUseCase
import com.example.playlistmaker.domain.usecases.ToggleFavouriteUseCase
import com.example.playlistmaker.domain.usecases.UpdatePlaylistUseCase
import com.example.playlistmaker.presentation.utils.factories.ViewModelCreator
import javax.inject.Inject

class PlayerViewModelCreator @Inject constructor(
    private val mediaPlayerFactory: () -> @JvmSuppressWildcards MediaPlayer,
    private val checkFavouriteTrackUseCase: CheckFavouriteTrackUseCase,
    private val toggleFavouriteUseCase: ToggleFavouriteUseCase,
    private val getPlaylistListUseCase: GetPlaylistListUseCase,
    private val updatePlaylistUseCase: UpdatePlaylistUseCase
) : ViewModelCreator {
    override fun create(extras: CreationExtras): ViewModel {
        return PlayerViewModel(
            extras.createSavedStateHandle(),
            mediaPlayerFactory,
            checkFavouriteTrackUseCase,
            toggleFavouriteUseCase,
            getPlaylistListUseCase,
            updatePlaylistUseCase
        )
    }
}