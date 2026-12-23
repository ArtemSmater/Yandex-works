package com.example.playlistmaker.presentation.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.TrackViewBinding
import com.example.playlistmaker.presentation.entities.ParcelableTrack
import com.example.playlistmaker.presentation.utils.diffcallbacks.TrackDiffCallback
import com.example.playlistmaker.presentation.utils.extensions.dpToPx
import com.example.playlistmaker.presentation.utils.extensions.millsToMins

class TrackAdapter(var onTrackClickListener: ((ParcelableTrack) -> Unit)) :
    ListAdapter<ParcelableTrack, TrackAdapter.TrackViewHolder>(TrackDiffCallback()) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TrackViewHolder {
        val binding = TrackViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: TrackViewHolder,
        position: Int
    ) {
        val item = getItem(position)
        holder.bind(item)
        holder.itemView.setOnClickListener {
            onTrackClickListener.invoke(item)
        }
    }

    class TrackViewHolder(private val binding: TrackViewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(model: ParcelableTrack) {
            with(binding) {
                tvTrackName.text = model.trackName
                tvTrackAuthor.text = model.artistName
                tvDuration.text = model.trackTimeMillis.millsToMins()

                val multiTransformation = MultiTransformation(
                    CenterCrop(),
                    RoundedCorners(2f.dpToPx(itemView.context))
                )

                Glide.with(itemView)
                    .load(model.artworkUrl100)
                    .apply(RequestOptions.bitmapTransform(multiTransformation))
                    .placeholder(R.drawable.placeholder)
                    .into(ivTrackIcon)
            }
        }
    }
}