package com.example.playlistmaker.domain.models

data class Playlist(
    val playlistId: Int,
    val title: String,
    val description: String?,
    val coverPath: String?,
    val trackIds: List<Int>,
    val trackCount: String
)
