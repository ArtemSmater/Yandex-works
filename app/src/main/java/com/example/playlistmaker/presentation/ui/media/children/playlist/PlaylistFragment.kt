package com.example.playlistmaker.presentation.ui.media.children.playlist

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.playlistmaker.App
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentPlaylistBinding
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistFragment
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistFragment.Companion.PLAYLIST_TITLE_KEY
import com.example.playlistmaker.presentation.ui.media.MediaFragmentDirections
import com.example.playlistmaker.presentation.ui.search.SearchFragment.Companion.CLICK_DELAY_VALUE
import com.example.playlistmaker.presentation.utils.factories.ViewModelFactory
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class PlaylistFragment : Fragment() {

    private var isClickAllowed = true

    private val component by lazy {
        (requireActivity().application as App).appComponent
    }

    private val adapter by lazy {
        PlaylistAdapter {
            if (getClickPermission()) {
                viewModel.action(PlaylistUiActions.PlaylistClicked(it))
            }
        }
    }

    @Inject
    lateinit var viewModelFactory: ViewModelFactory

    private val viewModel: PlaylistViewModel by viewModels {
        viewModelFactory
    }

    private var _binding: FragmentPlaylistBinding? = null
    private val binding: FragmentPlaylistBinding
        get() = _binding ?: throw RuntimeException("FragmentPlaylistBinding is null!")

    override fun onAttach(context: Context) {
        component.inject(this)
        super.onAttach(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaylistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observePlaylistCreated()
        observeActions()
        observeChanges()
    }

    private fun observePlaylistCreated() {
        val navHostFragment = requireActivity()
            .supportFragmentManager
            .findFragmentById(R.id.mainFragmentContainer) as NavHostFragment

        navHostFragment.childFragmentManager.setFragmentResultListener(
            CreatePlaylistFragment.PLAYLIST_CREATED_REQUEST,
            viewLifecycleOwner
        ) { _, bundle ->
            val title = bundle
                .getString(PLAYLIST_TITLE_KEY) ?: return@setFragmentResultListener

            Snackbar.make(
                requireActivity().findViewById(R.id.mainActivityRoot),
                String.format(requireActivity().getString(R.string.playlist_created), title),
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    private fun observeActions() {
        with(binding) {
            rvPlaylists.layoutManager = GridLayoutManager(requireActivity(), 2)
            rvPlaylists.adapter = adapter
            btnToCreatePlaylist.setOnClickListener {
                viewModel.action(PlaylistUiActions.CreateButtonClicked)
            }
        }
    }

    private fun observeChanges() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect {
                        renderState(it)
                    }
                }

                launch {
                    viewModel.effect.collect {
                        renderEffect(it)
                    }
                }
            }
        }
    }

    private fun renderState(state: PlaylistUiStates) {
        when (state) {
            is PlaylistUiStates.Content -> {
                showError(false)
                adapter.submitList(state.playlists)
            }

            PlaylistUiStates.Empty -> {
                showError(true)
                adapter.submitList(emptyList())
            }
        }
    }

    private fun showError(isEmpty: Boolean) {
        with(binding) {
            ivPlaylistPlaceHolder.isVisible = isEmpty
            tvPlaylistMessage.isVisible = isEmpty
        }
    }

    private fun renderEffect(effect: PlaylistUiEffects) {
        when (effect) {
            PlaylistUiEffects.LaunchCreateFragment -> {
                findNavController().navigate(
                    MediaFragmentDirections.actionMediaFragmentToCreatePlaylistFragment()
                )
            }

            is PlaylistUiEffects.OpenPlaylist -> {
                Toast.makeText(requireActivity(), effect.playlist.title, Toast.LENGTH_SHORT).show()
            }
        }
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(): PlaylistFragment {
            return PlaylistFragment()
        }
    }
}