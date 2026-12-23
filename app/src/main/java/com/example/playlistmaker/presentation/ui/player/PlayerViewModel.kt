package com.example.playlistmaker.presentation.ui.player

import android.media.MediaPlayer
import android.os.Handler
import android.os.HandlerThread
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.usecases.CheckFavouriteTrackUseCase
import com.example.playlistmaker.domain.usecases.GetPlaylistListUseCase
import com.example.playlistmaker.domain.usecases.ToggleFavouriteUseCase
import com.example.playlistmaker.domain.usecases.UpdatePlaylistUseCase
import com.example.playlistmaker.presentation.entities.ParcelablePlaylist
import com.example.playlistmaker.presentation.entities.ParcelableTrack
import com.example.playlistmaker.presentation.ui.player.PlayerStates.DEFAULT
import com.example.playlistmaker.presentation.ui.player.PlayerStates.PAUSED
import com.example.playlistmaker.presentation.ui.player.PlayerStates.PLAYING
import com.example.playlistmaker.presentation.ui.player.PlayerStates.PREPARED
import com.example.playlistmaker.presentation.utils.extensions.millsToMins
import com.example.playlistmaker.presentation.utils.extensions.toDomainPlaylist
import com.example.playlistmaker.presentation.utils.extensions.toDomainTrack
import com.example.playlistmaker.presentation.utils.extensions.toParcelablePlaylistList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.android.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class PlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val mediaPlayerFactory: () -> MediaPlayer,
    checkFavouriteTrackUseCase: CheckFavouriteTrackUseCase,
    private val toggleFavouriteUseCase: ToggleFavouriteUseCase,
    private val getPlaylistListUseCase: GetPlaylistListUseCase,
    private val updatePlaylistUseCase: UpdatePlaylistUseCase
) : ViewModel() {

    private lateinit var mediaPlayer: MediaPlayer

    private val track: ParcelableTrack = checkNotNull(savedStateHandle["track"]) {
        "Track was not passed to PlayerViewModel"
    }
    private val playerThread = HandlerThread("Player thread").apply {
        start()
    }
    private val playerHandler = Handler(playerThread.looper)
    private val playerDispatcher =
        playerHandler.asCoroutineDispatcher()
    private val coroutineScope = CoroutineScope(
        playerDispatcher + SupervisorJob()
    )

    private var playerState = DEFAULT

    private var progressJob: Job? = null
    private var playerControlJob: Job? = null

    // for ui state subscribers
    val favouriteObservable = checkFavouriteTrackUseCase(track.trackId)
    private val _state = MutableStateFlow<PlayerUiState>(PlayerUiState.Initial)
    val state = _state.asStateFlow()

    private val _playlists = MutableStateFlow<List<ParcelablePlaylist>>(emptyList())
    val playlists = _playlists.asStateFlow()

    private val _effect = MutableSharedFlow<PlayerUiEffects>(extraBufferCapacity = 1)
    val effect = _effect.asSharedFlow()

    init {
        coroutineScope.launch {
            mediaPlayer = mediaPlayerFactory()
            preparePlayer()
        }

        viewModelScope.launch {
            getPlaylistListUseCase().collect { playlists ->
                _playlists.value = playlists.toParcelablePlaylistList()
            }
        }
    }

    fun uiAction(action: PlayerUiActions) {
        when (action) {
            is PlayerUiActions.Play,
            is PlayerUiActions.Pause -> {
                playerControlJob?.cancel()
                playerControlJob = coroutineScope.launch {
                    when (action) {
                        is PlayerUiActions.Play -> playbackControl()
                        is PlayerUiActions.Pause -> checkPlaying()
                    }
                }
            }

            is PlayerUiActions.ToggleFavourite -> {
                viewModelScope.launch {
                    toggleFavouriteUseCase(track.toDomainTrack())
                }
            }

            is PlayerUiActions.ToggleBottomSheet -> {
                _effect.tryEmit(PlayerUiEffects.ToggleBottomSheet)
            }

            is PlayerUiActions.AddToPlaylist -> {
                viewModelScope.launch {
                    if (isContains(action.playlist)) {
                        _effect.emit(
                            PlayerUiEffects.AddedToPlaylist(
                                action.playlist.title,
                                false
                            )
                        )
                    } else {
                        _effect.emit(PlayerUiEffects.ToggleBottomSheet)
                        updatePlaylistUseCase(
                            action.playlist.toDomainPlaylist(),
                            track.toDomainTrack()
                        )
                        _effect.emit(
                            PlayerUiEffects.AddedToPlaylist(
                                action.playlist.title,
                                true
                            )
                        )
                    }
                }
            }

            is PlayerUiActions.BackClicked -> {
                _effect.tryEmit(PlayerUiEffects.CloseFragment)
            }

            is PlayerUiActions.CreatePlaylistClicked -> {
                _effect.tryEmit(PlayerUiEffects.NavigateToCreate)
            }
        }
    }

    private fun isContains(playlist: ParcelablePlaylist): Boolean {
        return playlist.trackIds.contains(track.trackId.toInt())
    }

    private fun checkPlaying() {
        if (playerState == PLAYING) {
            pause()
        }
    }

    private fun preparePlayer() {
        setListeners()
        mediaPlayer.setDataSource(track.previewUrl)
        mediaPlayer.prepareAsync()
    }

    private fun startProgressChecking() {
        progressJob?.cancel()
        progressJob = coroutineScope.launch {
            while (isActive && playerState == PLAYING) {
                sendNewProgress(getPlayerProgress())
                delay(PLAYER_DELAY_VALUE.milliseconds)
            }
        }
    }

    private fun stopProgressChecking() {
        progressJob?.cancel()
    }

    private fun playbackControl() {
        when (playerState) {
            PLAYING -> pause()
            PAUSED, PREPARED -> play()
            else -> throw RuntimeException("Unknown player state!")
        }
    }

    private fun play() {
        mediaPlayer.start()
        playerState = PLAYING
        _state.value = PlayerUiState.Playing(getPlayerProgress())
        startProgressChecking()

    }

    private fun pause() {
        mediaPlayer.pause()
        playerState = PAUSED
        _state.value = PlayerUiState.Paused(getPlayerProgress())
        stopProgressChecking()

    }

    private fun setListeners() {
        mediaPlayer.setOnPreparedListener {
            playerState = PREPARED
            _state.value = PlayerUiState.Prepared
        }

        mediaPlayer.setOnCompletionListener {
            playerState = PREPARED
            stopProgressChecking()
            _state.value = PlayerUiState.Prepared
        }

        mediaPlayer.setOnErrorListener { _, _, _ ->
            stopProgressChecking()
            playerState = DEFAULT
            _state.value = PlayerUiState.Error("Unable to play track!")
            true
        }
    }

    private fun sendNewProgress(progress: String) {
        _state.value = PlayerUiState.Playing(progress)
    }

    private fun getPlayerProgress(): String {
        val progress = mediaPlayer.currentPosition
        return progress.toLong().millsToMins()
    }

    private fun releasePlayer() {
        stopProgressChecking()

        mediaPlayer.apply {
            setOnPreparedListener(null)
            setOnCompletionListener(null)
            setOnErrorListener(null)
            release()
        }
    }


    override fun onCleared() {
        coroutineScope.cancel()
        playerHandler.post {
            try {
                if (::mediaPlayer.isInitialized) {
                    releasePlayer()
                    playerState = DEFAULT
                }
            } finally {
                playerThread.quitSafely()
            }
        }
    }

    companion object {
        private const val PLAYER_DELAY_VALUE = 300L
    }
}