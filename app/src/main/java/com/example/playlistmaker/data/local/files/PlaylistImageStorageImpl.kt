package com.example.playlistmaker.data.local.files

import android.app.Application
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject

class PlaylistImageStorageImpl @Inject constructor(
    private val application: Application,
    private val filePath: File
) : PlaylistImageStorage {


    override suspend fun saveImage(uri: Uri): String {
        return withContext(Dispatchers.IO) {
            val file = File(
                filePath,
                "${UUID.randomUUID()}.jpg"
            )

            try {
                application.contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input) {
                        "Cannot open image"
                    }

                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                file.absolutePath
            } catch (e: Exception) {
                file.delete()
                throw e
            }
        }
    }




    override suspend fun deleteImage(path: String) {
        withContext(Dispatchers.IO) {
            File(path).delete()
        }
    }
}