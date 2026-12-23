package com.example.playlistmaker.data.local.files

import android.net.Uri

interface PlaylistImageStorage {
    suspend fun saveImage(uri: Uri): String
    suspend fun deleteImage(path: String)
}