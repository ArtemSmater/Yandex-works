package com.example.playlistmaker.presentation.ui.search

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.playlistmaker.App
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.SearchFragmentBinding
import com.example.playlistmaker.presentation.entities.ParcelableTrack
import com.example.playlistmaker.presentation.utils.extensions.clearFocusAndHideKeyboard
import com.example.playlistmaker.presentation.utils.factories.ViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class SearchFragment : Fragment() {

    private var isClickAllowed = true

    private val component by lazy {
        (requireActivity().application as App).appComponent
    }

    private val trackAdapter by lazy {
        TrackAdapter {
            if (getClickPermission()) {
                viewModel.uiAction(SearchUiActions.TrackClicked(it))
            }
        }
    }

    private val cacheAdapter by lazy {
        TrackAdapter {
            if (getClickPermission()) {
                viewModel.uiAction(SearchUiActions.TrackClicked(it))
            }
        }
    }

    @Inject
    lateinit var viewModelFactory: ViewModelFactory

    private val viewModel: SearchViewModel by viewModels {
        viewModelFactory
    }

    // view binding
    private var _binding: SearchFragmentBinding? = null
    private val binding: SearchFragmentBinding
        get() = _binding ?: throw RuntimeException("Search fragment binding is null!")

    override fun onAttach(context: Context) {
        super.onAttach(context)
        component.inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SearchFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setAdapters()
        observeActions()
        observeChanges()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun getClickPermission(): Boolean {
        val current = isClickAllowed
        if (isClickAllowed) {
            isClickAllowed = false
            lifecycleScope.launch {
                delay(CLICK_DELAY_VALUE.milliseconds)
                isClickAllowed = true
            }
        }
        return current
    }

    private fun observeChanges() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect {
                        checkScreenState(it)
                    }
                }

                launch {
                    viewModel.effect.collect {
                        checkScreenEffect(it)
                    }
                }
            }
        }
    }

    private fun observeActions() {
        with(binding) {
            ivClear.isVisible = etSearch.text.isNotEmpty()
            etSearch.doOnTextChanged { text, _, _, _ ->
                ivClear.isVisible = !text.isNullOrEmpty()
                viewModel.uiAction(
                    SearchUiActions.FieldChanged(etSearch.isFocused, text)
                )
            }

            etSearch.onFocusChangeListener = View.OnFocusChangeListener { view, bool ->
                viewModel.uiAction(
                    SearchUiActions.FieldChanged(bool, (view as EditText).text.toString())
                )
            }

            btnToClearCache.setOnClickListener {
                viewModel.uiAction(SearchUiActions.ClearHistory)
            }

            btnToUpload.setOnClickListener {
                viewModel.uiAction(SearchUiActions.RetryQuery)
            }

            ivClear.setOnClickListener {
                viewModel.uiAction(SearchUiActions.FieldChanged(false, null))
            }
        }
    }

    private fun checkScreenEffect(state: SearchUiEffects) {
        when (state) {
            is SearchUiEffects.OpenPlayer -> {
                findNavController().navigate(
                    SearchFragmentDirections.actionSearchFragmentToPlayerFragment(state.track)
                )
            }
        }
    }

    private fun checkScreenState(state: SearchUiStates) {
        when (state) {
            is SearchUiStates.Initial -> {
                showInitialScreen()
            }

            is SearchUiStates.Loading -> {
                showLoadingScreen()
            }

            is SearchUiStates.WebTracks -> {
                showTracksScreen(state.tracks)
            }

            is SearchUiStates.HistoryTracks -> {
                showCacheScreen(state.tracks)
            }

            is SearchUiStates.Error -> {
                showErrorScreen(state.error)
            }
        }
    }

    // main ui states methods
    private fun showInitialScreen() {
        binding.pbSearch?.isVisible = false
        defaultField(binding.etSearch)
        trackAdapter.submitList(emptyList())
        cacheVisibility(false)
        checkErrorState(SearchFragmentErrors.HideSearchErrors)
    }

    private fun showCacheScreen(tracks: List<ParcelableTrack>) {
        binding.pbSearch?.isVisible = false
        cacheAdapter.submitList(tracks)
        trackAdapter.submitList(emptyList())
        cacheVisibility(tracks.isNotEmpty())
        checkErrorState(SearchFragmentErrors.HideSearchErrors)
    }

    private fun showLoadingScreen() {
        binding.etSearch.clearFocusAndHideKeyboard()
        binding.pbSearch?.isVisible = true
        trackAdapter.submitList(emptyList())
        cacheVisibility(false)
        checkErrorState(SearchFragmentErrors.HideSearchErrors)
    }

    private fun showTracksScreen(tracks: List<ParcelableTrack>) {
        binding.pbSearch?.isVisible = false
        trackAdapter.submitList(tracks)
        cacheVisibility(false)
        checkErrorState(SearchFragmentErrors.HideSearchErrors)
    }

    private fun showErrorScreen(state: SearchFragmentErrors) {
        binding.pbSearch?.isVisible = false
        trackAdapter.submitList(emptyList())
        cacheVisibility(false)
        when (state) {
            is SearchFragmentErrors.InternetConnection -> {
                checkErrorState(state)
                setErrorsRes(false)
            }

            is SearchFragmentErrors.HideSearchErrors -> {
                checkErrorState(state)
            }

            is SearchFragmentErrors.EmptyResponse -> {
                checkErrorState(state)
                setErrorsRes(true)
            }
        }
    }

    // visibility settings
    private fun cacheVisibility(visibility: Boolean) {
        with(binding) {
            tvCacheTitle.isVisible = visibility
            rvTracksCache.isVisible = visibility
            btnToClearCache.isVisible = visibility
        }
    }

    private fun setErrorsRes(isEmpty: Boolean) {
        with(binding) {
            tvErrorMessage.text = getErrorMessage(isEmpty)
            ivErrorPlaceholder.setImageDrawable(getErrorDrawable(isEmpty))
        }
    }


    private fun checkErrorState(state: SearchFragmentErrors) {
        with(binding) {
            tvErrorMessage.isVisible = state.tvVisible
            ivErrorPlaceholder.isVisible = state.ivVisible
            btnToUpload.isVisible = state.bnVisible
        }
    }

    private fun getErrorDrawable(isEmpty: Boolean): Drawable {
        return if (isEmpty) {
            requireActivity().theme.getDrawable(R.drawable.empty_light)
        } else {
            requireActivity().theme.getDrawable(R.drawable.error_light)
        }
    }

    private fun getErrorMessage(isEmpty: Boolean): StringBuilder {
        return if (isEmpty) {
            StringBuilder(requireActivity().getString(R.string.empty_list))
        } else {
            StringBuilder(requireActivity().getString(R.string.internet_error))
                .append(requireActivity().getString(R.string.spaces))
                .append(requireActivity().getString(R.string.download_error))
        }
    }

    private fun defaultField(editText: EditText) {
        editText.clearFocusAndHideKeyboard()
        editText.setText("")
    }

    private fun setAdapters() {
        binding.rvTracks.adapter = trackAdapter
        binding.rvTracksCache.adapter = cacheAdapter
    }

    companion object {
        const val CLICK_DELAY_VALUE = 1000L
    }
}