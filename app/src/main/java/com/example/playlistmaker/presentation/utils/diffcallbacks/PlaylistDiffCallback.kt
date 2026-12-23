package com.example.playlistmaker.presentation.utils.diffcallbacks

import androidx.recyclerview.widget.DiffUtil
import com.example.playlistmaker.presentation.entities.ParcelablePlaylist

class PlaylistDiffCallback: DiffUtil.ItemCallback<ParcelablePlaylist>() {
    override fun areItemsTheSame(
        oldItem: ParcelablePlaylist,
        newItem: ParcelablePlaylist
    ): Boolean {
        return oldItem.playlistId == newItem.playlistId
    }

    override fun areContentsTheSame(
        oldItem: ParcelablePlaylist,
        newItem: ParcelablePlaylist
    ): Boolean {
        return oldItem == newItem
    }
}