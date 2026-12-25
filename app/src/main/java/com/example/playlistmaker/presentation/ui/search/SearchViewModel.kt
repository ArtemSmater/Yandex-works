package com.example.playlistmaker.presentation.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.usecases.AddTrackToSearchHistoryUseCase
import com.example.playlistmaker.domain.usecases.ClearHistoryUseCase
import com.example.playlistmaker.domain.usecases.GetHistoryListUseCase
import com.example.playlistmaker.domain.usecases.GetTrackListUseCase
import com.example.playlistmaker.presentation.entities.ParcelableTrack
import com.example.playlistmaker.presentation.utils.extensions.toDomainTrack
import com.example.playlistmaker.presentation.utils.extensions.toParcelableTrackList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

class SearchViewModel @Inject constructor(
    private val getTrackListUseCase: GetTrackListUseCase,
    private val getHistoryListUseCase: GetHistoryListUseCase,
    private val addTrackToSearchHistoryUseCase: AddTrackToSearchHistoryUseCase,
    private val clearHistoryUseCase: ClearHistoryUseCase
) : ViewModel() {
    private var lastQuery: String = EMPTY_STRING_VALUE

    // main observable query field
    private val queryValue = MutableStateFlow(EMPTY_STRING_VALUE)

    // for ui state subscribers
    private val _searchViewModelState = MutableStateFlow<SearchUiStates>(SearchUiStates.Initial)
    val state = _searchViewModelState.asStateFlow()

    // for effects subscribers
    private val _searchViewModelEffect = MutableSharedFlow<SearchUiEffects>(extraBufferCapacity = 1)
    val effect = _searchViewModelEffect.asSharedFlow()

    init {
        getTrackList()
    }


    fun uiAction(action: SearchUiActions) {
        when (action) {
            is SearchUiActions.ClearHistory -> {
                clearTrackHistory()
            }

            is SearchUiActions.RetryQuery -> {
                retryQuery()
            }

            is SearchUiActions.TrackClicked -> {
                trackClicked(action.track)
            }

            is SearchUiActions.FieldChanged -> {
                fieldChanged(action.s, action.focused)
            }
        }
    }

    private fun fieldChanged(charSequence: CharSequence?, isFocused: Boolean) {
        viewModelScope.launch {
            if (charSequence == null) {
                _searchViewModelState.value = SearchUiStates.Initial
                return@launch
            }

            if (charSequence.isEmpty() && isFocused && getHistoryListUseCase().isNotEmpty()) {
                _searchViewModelState.value = SearchUiStates.HistoryTracks(
                    getHistoryListUseCase().toParcelableTrackList()
                )
                return@launch
            }

            if (_searchViewModelState.value is SearchUiStates.HistoryTracks) {
                _searchViewModelState.value = SearchUiStates.WebTracks(emptyList())
            }

            queryValue.tryEmit(charSequence.toString())
        }
    }

    private fun trackClicked(track: ParcelableTrack) {
        viewModelScope.launch {
            addTrackToSearchHistoryUseCase(track.toDomainTrack())
            _searchViewModelEffect.emit(SearchUiEffects.OpenPlayer(track))
        }
    }

    private fun retryQuery() {
        viewModelScope.launch {
            createSearchFlow(lastQuery)
                .collect {
                    _searchViewModelState.value = it
                }
        }
    }

    private fun clearTrackHistory() {
        _searchViewModelState.value = SearchUiStates.HistoryTracks(emptyList())
        viewModelScope.launch {
            clearHistoryUseCase()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun getTrackList() {
        viewModelScope.launch {
            queryValue
                .debounce(SEARCH_DELAY_VALUE.milliseconds)
                .map { it.trim() }
                .distinctUntilChanged()
                .flatMapLatest { createSearchFlow(it) }
                .collect { _searchViewModelState.value = it }
        }
    }

    private fun createSearchFlow(query: String): Flow<SearchUiStates> {
        return createSearchRequest(query).takeWhile { query.length > 2 }
    }

    private fun createSearchRequest(query: String): Flow<SearchUiStates> = flow {
        lastQuery = query
        emit(SearchUiStates.Loading)
        val tracks = getTrackListUseCase(query).toParcelableTrackList()
        emit(createSuccessState(tracks))
    }.catch {
        if (it is CancellationException) throw it
        emit(SearchUiStates.Error(SearchFragmentErrors.InternetConnection()))
    }

    private fun createSuccessState(tracks: List<ParcelableTrack>): SearchUiStates {
        return if (tracks.isEmpty()) {
            SearchUiStates.Error(SearchFragmentErrors.EmptyResponse())
        } else {
            SearchUiStates.WebTracks(tracks)
        }
    }

    companion object {
        private const val SEARCH_DELAY_VALUE = 2000L
        private const val EMPTY_STRING_VALUE = ""
    }
}