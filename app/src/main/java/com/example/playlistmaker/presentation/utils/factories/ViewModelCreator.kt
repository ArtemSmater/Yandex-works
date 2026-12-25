package com.example.playlistmaker.presentation.utils.factories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.CreationExtras

interface ViewModelCreator {
    fun create(extras: CreationExtras): ViewModel
}