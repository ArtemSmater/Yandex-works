package com.example.playlistmaker.data.mapper

import com.example.playlistmaker.data.local.database.tables.PlaylistEntity
import com.example.playlistmaker.domain.models.Playlist

fun Playlist.toDatabaseModel() = PlaylistEntity(
    playlistId = playlistId,
    title = title,
    description = description,
    coverPath = coverPath,
    trackIds = trackIds
)


fun PlaylistEntity.toDomainModel() = Playlist(
    playlistId = playlistId,
    title = title,
    description = description,
    coverPath = coverPath,
    trackIds = trackIds,
    trackCount = getTrackCount(trackIds.size)
)


fun List<PlaylistEntity>.toDomainList(): List<Playlist> = map { it.toDomainModel() }

private fun getTrackCount(count: Int): String {
    if (count == 1 || count > 20 && count % 10 == 1) return "$count трек"
    return if (count in 2..4 || count > 20 && count % 10 in 2..4) "$count трека"
    else "$count треков"
}