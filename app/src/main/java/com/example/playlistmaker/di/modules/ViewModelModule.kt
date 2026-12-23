package com.example.playlistmaker.di.modules

import com.example.playlistmaker.di.annotations.ViewModelKey
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistViewModel
import com.example.playlistmaker.presentation.ui.creator.CreatePlaylistViewModelCreator
import com.example.playlistmaker.presentation.ui.media.children.favourite.FavouriteViewModel
import com.example.playlistmaker.presentation.ui.media.children.favourite.FavouriteViewModelCreator
import com.example.playlistmaker.presentation.ui.media.children.playlist.PlaylistViewModel
import com.example.playlistmaker.presentation.ui.media.children.playlist.PlaylistViewModelCreator
import com.example.playlistmaker.presentation.ui.player.PlayerViewModel
import com.example.playlistmaker.presentation.ui.player.PlayerViewModelCreator
import com.example.playlistmaker.presentation.ui.search.SearchViewModel
import com.example.playlistmaker.presentation.ui.search.SearchViewModelCreator
import com.example.playlistmaker.presentation.ui.settings.SettingsViewModel
import com.example.playlistmaker.presentation.ui.settings.SettingsViewModelCreator
import com.example.playlistmaker.presentation.utils.factories.ViewModelCreator
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module
interface ViewModelModule {

    @Binds
    @IntoMap
    @ViewModelKey(PlayerViewModel::class)
    fun bindPlayerViewModelCreator(creator: PlayerViewModelCreator): ViewModelCreator

    @Binds
    @IntoMap
    @ViewModelKey(SearchViewModel::class)
    fun bindSearchViewModelCreator(creator: SearchViewModelCreator): ViewModelCreator

    @Binds
    @IntoMap
    @ViewModelKey(SettingsViewModel::class)
    fun bindSettingsViewModelCreator(creator: SettingsViewModelCreator): ViewModelCreator

    @Binds
    @IntoMap
    @ViewModelKey(FavouriteViewModel::class)
    fun bindFavouriteViewModelCreator(creator: FavouriteViewModelCreator): ViewModelCreator

    @Binds
    @IntoMap
    @ViewModelKey(PlaylistViewModel::class)
    fun bindPlaylistViewModelCreator(creator: PlaylistViewModelCreator): ViewModelCreator

    @Binds
    @IntoMap
    @ViewModelKey(CreatePlaylistViewModel::class)
    fun bindCreatePlaylistViewModel(creator: CreatePlaylistViewModelCreator): ViewModelCreator
}