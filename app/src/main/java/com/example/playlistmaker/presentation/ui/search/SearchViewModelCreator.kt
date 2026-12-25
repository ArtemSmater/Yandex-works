package com.example.playlistmaker.presentation.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.playlistmaker.presentation.utils.factories.ViewModelCreator
import javax.inject.Inject
import javax.inject.Provider

class SearchViewModelCreator @Inject constructor(
    private val provider: Provider<SearchViewModel>
) : ViewModelCreator {
    override fun create(extras: CreationExtras): ViewModel {
        return provider.get()
    }
}