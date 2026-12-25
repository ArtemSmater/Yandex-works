package com.example.playlistmaker.presentation.ui.media.children.playlist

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
import com.example.playlistmaker.databinding.PlaylistViewBinding
import com.example.playlistmaker.presentation.entities.ParcelablePlaylist
import com.example.playlistmaker.presentation.utils.diffcallbacks.PlaylistDiffCallback
import com.example.playlistmaker.presentation.utils.extensions.dpToPx
import java.io.File

class PlaylistAdapter(var onPlaylistClickListener: ((ParcelablePlaylist) -> Unit)) :
    ListAdapter<ParcelablePlaylist, PlaylistAdapter.PlaylistViewHolder>(PlaylistDiffCallback()) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PlaylistViewHolder {
        val binding = PlaylistViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PlaylistViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: PlaylistViewHolder,
        position: Int
    ) {
        val item = getItem(position)
        holder.bind(item)
        holder.itemView.setOnClickListener {
            onPlaylistClickListener.invoke(item)
        }
    }


    class PlaylistViewHolder(private val binding: PlaylistViewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(model: ParcelablePlaylist) {
            with(binding) {
                tvPlaylistTitle.text = model.title
                tvPlaylistTrackCount.text = model.trackCount
                val multiTransformation = MultiTransformation(
                    CenterCrop(),
                    RoundedCorners(8f.dpToPx(itemView.context))
                )

                Glide.with(ivPlaylistCover)
                    .load(model.coverPath?.let { File(it) })
                    .apply(RequestOptions.bitmapTransform(multiTransformation))
                    .placeholder(R.drawable.placeholder)
                    .into(ivPlaylistCover)
            }
        }
    }
}