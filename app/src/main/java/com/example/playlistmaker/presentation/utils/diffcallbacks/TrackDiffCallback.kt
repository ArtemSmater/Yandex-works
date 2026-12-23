package com.example.playlistmaker.presentation.utils.diffcallbacks

import androidx.recyclerview.widget.DiffUtil
import com.example.playlistmaker.presentation.entities.ParcelableTrack


class TrackDiffCallback : DiffUtil.ItemCallback<ParcelableTrack>() {
    override fun areItemsTheSame(
        oldItem: ParcelableTrack,
        newItem: ParcelableTrack
    ): Boolean {
        return oldItem.trackId == newItem.trackId
    }

    override fun areContentsTheSame(
        oldItem: ParcelableTrack,
        newItem: ParcelableTrack
    ): Boolean {
        return oldItem == newItem
    }
}