package com.example.playlistmaker.presentation.entities

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ParcelablePlaylist(
    val playlistId: Int,
    val title: String,
    val description: String?,
    val coverPath: String?,
    val trackIds: List<Int>,
    val trackCount: String
) : Parcelable
