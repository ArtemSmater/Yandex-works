package com.example.playlistmaker.presentation.utils.factories

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.example.playlistmaker.databinding.DialogPlaylistConfirmBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import javax.inject.Inject

class ConfirmDialogFactory @Inject constructor() {

    fun create(
        context: Context,
        title: String,
        message: String,
        neutral: String,
        positive: String,
        onPositive: () -> Unit
    ): AlertDialog {

        val binding = DialogPlaylistConfirmBinding.inflate(LayoutInflater.from(context))

        binding.tvTitle.text = title
        binding.tvMessage.text = message
        binding.btnNeutral.text = neutral
        binding.btnPositive.text = positive

        val dialog = MaterialAlertDialogBuilder(context)
            .setView(binding.root)
            .create()

        binding.btnNeutral.setOnClickListener { dialog.dismiss() }

        binding.btnPositive.setOnClickListener {
            onPositive()
            dialog.dismiss()
        }

        return dialog
    }
}