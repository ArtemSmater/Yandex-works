package com.example.playlistmaker.presentation.utils.extensions

import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.presentation.entities.ParcelablePlaylist
import com.example.playlistmaker.presentation.entities.ParcelableTrack

fun Track.toParcelableTrack() = ParcelableTrack(
    trackId,
    previewUrl,
    trackName,
    artistName,
    trackTimeMillis,
    artworkUrl100,
    collectionName,
    releaseDate,
    primaryGenreName,
    country
)

fun ParcelableTrack.toDomainTrack() = Track(
    trackId,
    previewUrl,
    trackName,
    artistName,
    trackTimeMillis,
    artworkUrl100,
    collectionName,
    releaseDate,
    primaryGenreName,
    country
)

fun Playlist.toParcelablePlaylist() = ParcelablePlaylist(
    playlistId,
    title,
    description,
    coverPath,
    trackIds,
    trackCount
)

fun ParcelablePlaylist.toDomainPlaylist() = Playlist(
    playlistId,
    title,
    description,
    coverPath,
    trackIds,
    trackCount
)

fun List<Track>.toParcelableTrackList() = this.map { it.toParcelableTrack() }

fun List<Playlist>.toParcelablePlaylistList() = this.map { it.toParcelablePlaylist() }