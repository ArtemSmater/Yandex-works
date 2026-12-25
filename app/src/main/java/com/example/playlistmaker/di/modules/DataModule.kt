package com.example.playlistmaker.di.modules

import android.app.Application
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.os.Environment
import androidx.room.Room
import com.example.playlistmaker.data.local.cache.PrefsStorageClient
import com.example.playlistmaker.data.local.cache.StorageClient
import com.example.playlistmaker.data.local.database.AppDatabase
import com.example.playlistmaker.data.local.database.converters.PlaylistConverter
import com.example.playlistmaker.data.local.database.tables.TrackEntity
import com.example.playlistmaker.data.local.files.PlaylistImageStorage
import com.example.playlistmaker.data.local.files.PlaylistImageStorageImpl
import com.example.playlistmaker.data.remote.NetworkFactory
import com.example.playlistmaker.di.annotations.ApplicationScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.Binds
import dagger.Module
import dagger.Provides
import java.io.File

@Module
interface DataModule {

    @Binds
    @ApplicationScope
    fun bindPlaylistImageStorage(impl: PlaylistImageStorageImpl): PlaylistImageStorage

    companion object {

        private const val LOCAL_DATABASE_NAME = "playlist_maker_database.db"
        private const val LOCAL_ALBUM_DIR_NAME = "album_dir_name"
        private const val SHARED_PREFERENCE_NAME = "shared_preference_name"
        private const val SHARED_KEY_THEME = "key_of_theme_value"
        private const val SHARED_KEY_CACHE = "key_of_track_cache_list"

        @Provides
        @ApplicationScope
        fun provideSharedPreferences(application: Application): SharedPreferences {
            return application.getSharedPreferences(SHARED_PREFERENCE_NAME, MODE_PRIVATE)
        }

        @Provides
        @ApplicationScope
        fun provideAlbumFileDirectory(
            application: Application
        ): File {
            val filePath = File(
                application.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                LOCAL_ALBUM_DIR_NAME
            )
            if (!filePath.exists()) {
                filePath.mkdirs()
            }
            return filePath
        }

        @Provides
        @ApplicationScope
        fun providePlaylistConverter(gson: Gson) = PlaylistConverter(gson)

        @Provides
        @ApplicationScope
        fun provideLocalDatabase(
            application: Application,
            playlistConverter: PlaylistConverter
        ): AppDatabase {
            return Room.databaseBuilder(
                application,
                AppDatabase::class.java,
                LOCAL_DATABASE_NAME
            )
                .addTypeConverter(playlistConverter)
                .build()
        }

        @Provides
        @ApplicationScope
        fun provideFavouritesDao(database: AppDatabase) = database.getFavouritesDao()

        @Provides
        @ApplicationScope
        fun providePlaylistDao(database: AppDatabase) = database.getPlaylistDao()

        @Provides
        @ApplicationScope
        fun providePlaylistTrackDao(database: AppDatabase) = database.getPlaylistTracksDao()


        @Provides
        @ApplicationScope
        fun provideGson(): Gson = Gson()

        @Provides
        @ApplicationScope
        fun provideSearchHistoryStorageClient(
            sharedPreferences: SharedPreferences,
            gson: Gson
        ): StorageClient<List<TrackEntity>> {
            val type = object : TypeToken<ArrayList<TrackEntity>>() {}.type
            return PrefsStorageClient(
                sharedPreferences,
                SHARED_KEY_CACHE,
                type,
                gson
            )
        }

        @Provides
        @ApplicationScope
        fun provideLocalThemeStorageClient(
            sharedPreferences: SharedPreferences,
            gson: Gson
        ): StorageClient<Boolean> {
            val type = object : TypeToken<Boolean>() {}.type
            return PrefsStorageClient(
                sharedPreferences,
                SHARED_KEY_THEME,
                type,
                gson
            )
        }

        @Provides
        @ApplicationScope
        fun provideNetworkClient() = NetworkFactory.apiService
    }
}