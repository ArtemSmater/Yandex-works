package com.example.playlistmaker.presentation.ui.creator

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.playlistmaker.App
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentCreatePlaylistBinding
import com.example.playlistmaker.presentation.utils.extensions.clearFocusAndHideKeyboard
import com.example.playlistmaker.presentation.utils.extensions.dpToPx
import com.example.playlistmaker.presentation.utils.factories.ConfirmDialogFactory
import com.example.playlistmaker.presentation.utils.factories.ViewModelFactory
import kotlinx.coroutines.launch
import javax.inject.Inject

class CreatePlaylistFragment : Fragment() {

    private val component by lazy {
        (requireActivity().application as App).appComponent
    }

    @Inject
    lateinit var viewModelFactory: ViewModelFactory

    @Inject
    lateinit var confirmDialogFactory: ConfirmDialogFactory

    private lateinit var confirmDialog: AlertDialog

    private val viewModel: CreatePlaylistViewModel by viewModels {
        viewModelFactory
    }

    private val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            viewModel.uiAction(CreatePlaylistUiActions.BackPressed)
        }
    }

    private val navHostFragment
        get() = requireActivity()
            .supportFragmentManager
            .findFragmentById(R.id.mainFragmentContainer)

    private var isPickerLaunched = false

    val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        isPickerLaunched = false
        it?.let { viewModel.uiAction(CreatePlaylistUiActions.CoverSelected(it)) }
    }

    private var _binding: FragmentCreatePlaylistBinding? = null
    private val binding: FragmentCreatePlaylistBinding
        get() = _binding ?: throw RuntimeException("FragmentCreatePlaylistBinding is null!")

    override fun onAttach(context: Context) {
        super.onAttach(context)
        component.inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreatePlaylistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        isPickerLaunched = savedInstanceState?.getBoolean(LOCK_KEY) ?: false

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            backPressedCallback
        )

        val initialBottomPadding = view.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(view) { view, insets ->
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val navBar = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val keyboardHeight = (ime.bottom - navBar.bottom).coerceAtLeast(0)
            view.updatePadding(bottom = initialBottomPadding + navBar.bottom)
            view.translationY = -keyboardHeight.toFloat()
            insets
        }
        initializeDialog()
        observeActions()
        observeChanges()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(LOCK_KEY, isPickerLaunched)
    }

    private fun initializeDialog() {
        confirmDialog = confirmDialogFactory.create(
            context = requireContext(),
            title = getString(R.string.create_playlist_dialog_title),
            message = getString(R.string.create_playlist_dialog_message),
            neutral = getString(R.string.create_playlist_dialog_neutral),
            positive = getString(R.string.create_playlist_dialog_positive),
            onPositive = { viewModel.uiAction(CreatePlaylistUiActions.Complete) }
        )
    }

    private fun observeActions() {
        with(binding) {
            etPlaylistDescription.setOnEditorActionListener { view, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    (view as EditText).clearFocusAndHideKeyboard()
                    true
                } else {
                    false
                }
            }
            ivPlaylistPlaceholder.setOnClickListener {
                viewModel.uiAction(CreatePlaylistUiActions.CoverClicked)
            }

            etPlaylistName.doOnTextChanged { text, _, _, _ ->
                viewModel.uiAction(CreatePlaylistUiActions.TitleFieldChanged(text))
            }

            etPlaylistDescription.doOnTextChanged { text, _, _, _ ->
                viewModel.uiAction(CreatePlaylistUiActions.DescriptionFieldChanged(text))
            }

            tbCreatePlaylist.setNavigationOnClickListener {
                viewModel.uiAction(CreatePlaylistUiActions.BackPressed)
            }

            btnToSavePlaylist.setOnClickListener {
                viewModel.uiAction(CreatePlaylistUiActions.SavePlaylist)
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

    private fun renderState(state: CreatePlaylistUiState) {
        with(binding) {
            state.coverUri?.let {
                val multiTransformation = MultiTransformation(
                    CenterCrop(),
                    RoundedCorners(8f.dpToPx(ivPlaylistPlaceholder.context))
                )

                Glide.with(ivPlaylistPlaceholder)
                    .load(it)
                    .apply(RequestOptions.bitmapTransform(multiTransformation))
                    .placeholder(R.drawable.placeholder)
                    .into(ivPlaylistPlaceholder)
            }

            val color = if (state.isReadyToCreate) {
                requireActivity().theme.resources.getColor(
                    R.color.light_blue,
                    requireActivity().theme
                )
            } else {
                requireActivity().theme.resources.getColor(
                    R.color.grey,
                    requireActivity().theme
                )
            }
            btnToSavePlaylist.isEnabled = state.isReadyToCreate
            btnToSavePlaylist.setBackgroundColor(color)
        }
    }

    private fun renderEffect(effect: CreatePlaylistUiEffects) {
        when (effect) {
            CreatePlaylistUiEffects.OpenDialog -> confirmDialog.show()
            CreatePlaylistUiEffects.OpenGallery -> {
                if (!isPickerLaunched) {
                    isPickerLaunched = true

                    pickMedia.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }
            }

            is CreatePlaylistUiEffects.CloseFragment -> {
                effect.title?.let { title ->
                    navHostFragment?.childFragmentManager?.setFragmentResult(
                        PLAYLIST_CREATED_REQUEST,
                        Bundle().apply { putString(PLAYLIST_TITLE_KEY, title) }
                    )
                }
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        if (::confirmDialog.isInitialized) confirmDialog.dismiss()
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val LOCK_KEY = "lock_key"
        const val PLAYLIST_CREATED_REQUEST = "playlist_created_request"
        const val PLAYLIST_TITLE_KEY = "playlist_title"
    }
}