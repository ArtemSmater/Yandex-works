package com.example.playlistmaker.presentation.ui.player

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.playlistmaker.App
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.PlayerFragmentBinding
import com.example.playlistmaker.presentation.ui.search.SearchFragment.Companion.CLICK_DELAY_VALUE
import com.example.playlistmaker.presentation.utils.factories.ViewModelFactory
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class PlayerFragment : Fragment() {

    private var isClickAllowed = true
    private val component by lazy {
        (requireActivity().application as App).appComponent
    }

    private val adapter by lazy {
        SmallPlaylistAdapter {
            if (getClickPermission()) viewModel.uiAction(PlayerUiActions.AddToPlaylist(it))
        }
    }

    private val args: PlayerFragmentArgs by navArgs()

    @Inject
    lateinit var viewModelFactory: ViewModelFactory

    private val viewModel: PlayerViewModel by viewModels {
        viewModelFactory
    }

    private var bottomSheetBehavior: BottomSheetBehavior<View>? = null

    private var _binding: PlayerFragmentBinding? = null
    private val binding: PlayerFragmentBinding
        get() = _binding ?: throw RuntimeException("Player fragment binding is null!")


    override fun onAttach(context: Context) {
        super.onAttach(context)
        component.inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PlayerFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val navigation = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            v.updatePadding(bottom = navigation.bottom)
            insets
        }
        binding.track = args.track
        setupBottomSheet()
        observeActions()
        observeChanges()
    }

    override fun onPause() {
        super.onPause()
        viewModel.uiAction(PlayerUiActions.Pause)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        bottomSheetBehavior = null
        _binding = null
    }

    private fun observeActions() {
        with(binding.playerBottomSheet) {
            rvSmallPlaylists.adapter = adapter
            btnToCreatePlaylist.setOnClickListener {
                viewModel.uiAction(PlayerUiActions.CreatePlaylistClicked)
            }
        }

        with(binding) {
            ibStartSong.setOnClickListener {
                viewModel.uiAction(PlayerUiActions.Play)
            }

            ibAddToFavourite.setOnClickListener {
                viewModel.uiAction(PlayerUiActions.ToggleFavourite)
            }

            tbPlayer.setNavigationOnClickListener {
                viewModel.uiAction(PlayerUiActions.BackClicked)
            }

            ibPlaylist.setOnClickListener {
                viewModel.uiAction(PlayerUiActions.ToggleBottomSheet)
            }
        }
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
                    viewModel.favouriteObservable.collect {
                        binding.ibAddToFavourite.setImageDrawable(getFavouriteDrawable(it))
                    }
                }

                launch {
                    viewModel.effect.collect {
                        renderEffect(it)
                    }
                }

                launch {
                    viewModel.playlists.collect {
                        adapter.submitList(it)
                    }
                }
            }
        }
    }

    private fun renderEffect(effect: PlayerUiEffects) {
        when (effect) {
            is PlayerUiEffects.AddedToPlaylist -> {
                showSnackBar(effect.isAdded, effect.playlistName)
            }

            PlayerUiEffects.CloseFragment -> {
                findNavController().popBackStack()
            }

            PlayerUiEffects.NavigateToCreate -> {
                findNavController().navigate(
                    PlayerFragmentDirections.actionPlayerFragmentToCreatePlaylistFragment()
                )
            }

            PlayerUiEffects.ToggleBottomSheet -> {
                toggleBottomSheet()
            }
        }
    }

    private fun showSnackBar(isAdded: Boolean, playlistTitle: String) {
        val result = if (isAdded) {
            String.format(requireActivity().getString(R.string.track_added), playlistTitle)
        } else {
            String.format(requireActivity().getString(R.string.track_existed), playlistTitle)
        }
        Snackbar.make(
            requireActivity().findViewById(R.id.mainActivityRoot),
            result,
            Snackbar.LENGTH_SHORT
        ).show()
    }

    private fun setupBottomSheet() {
        bottomSheetBehavior = BottomSheetBehavior.from(binding.playerBottomSheet.root).apply {
            isHideable = true
            isFitToContents = false
            halfExpandedRatio = 0.6f
            state = BottomSheetBehavior.STATE_HIDDEN
        }

        bottomSheetBehavior?.addBottomSheetCallback(
            object : BottomSheetBehavior.BottomSheetCallback() {

                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                        binding.overlay.apply {
                            alpha = 0f
                            visibility = View.GONE
                        }
                    } else binding.overlay.visibility = View.VISIBLE
                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {
                    val parentHeight = (bottomSheet.parent as View).height
                    val currentTop = bottomSheet.top
                    val halfExpandedTop = (parentHeight * (1f - 0.6f)).toInt()
                    val progress = ((parentHeight - currentTop).toFloat() /
                            (parentHeight - halfExpandedTop).toFloat()).coerceIn(0f, 1f)

                    binding.overlay.apply {
                        visibility = View.VISIBLE
                        alpha = progress
                    }
                }
            }
        )
    }

    private fun toggleBottomSheet() {
        bottomSheetBehavior?.let { behavior ->
            behavior.state =
                if (behavior.state == BottomSheetBehavior.STATE_HALF_EXPANDED) {
                    BottomSheetBehavior.STATE_HIDDEN
                } else {
                    BottomSheetBehavior.STATE_HALF_EXPANDED
                }
        }
    }


    private fun checkScreenState(state: PlayerUiState) {
        when (state) {
            is PlayerUiState.Initial -> {
                renderScreen(state.isPlayEnabled, state.isPlaying, state.progress)
            }

            is PlayerUiState.Prepared -> {
                renderScreen(state.isPlayEnabled, state.isPlaying, state.progress)
            }

            is PlayerUiState.Playing -> {
                renderScreen(state.isPlayEnabled, state.isPlaying, state.progress)
            }

            is PlayerUiState.Paused -> {
                renderScreen(state.isPlayEnabled, state.isPlaying, state.progress)
            }

            is PlayerUiState.Error -> {
                Toast.makeText(requireActivity(), state.progress, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderScreen(isEnabled: Boolean, isPlaying: Boolean, progress: String) {
        with(binding) {
            ibStartSong.isEnabled = isEnabled
            ibStartSong.setImageDrawable(getPlayDrawable(isPlaying))
            tvSongDuration.text = progress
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

    private fun getPlayDrawable(isPlaying: Boolean): Drawable? {
        val drawableId = if (isPlaying) {
            R.drawable.pause_button
        } else {
            R.drawable.play_button
        }
        return AppCompatResources.getDrawable(requireActivity(), drawableId)
    }

    private fun getFavouriteDrawable(isFavourite: Boolean): Drawable? {
        val drawableId = if (isFavourite) {
            R.drawable.favourite_button_enabled
        } else {
            R.drawable.favourite_button_disabled
        }
        return AppCompatResources.getDrawable(requireActivity(), drawableId)
    }
}