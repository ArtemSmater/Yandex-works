package com.example.playlistmaker.presentation.ui.media.children.favourite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.playlistmaker.presentation.utils.factories.ViewModelCreator
import javax.inject.Inject
import javax.inject.Provider

class FavouriteViewModelCreator @Inject constructor(
    private val provider: Provider<FavouriteViewModel>
) : ViewModelCreator {
    override fun create(extras: CreationExtras): ViewModel {
        return provider.get()
    }
}