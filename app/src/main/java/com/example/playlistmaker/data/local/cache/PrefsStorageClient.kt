package com.example.playlistmaker.data.local.cache

import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson
import java.lang.reflect.Type

class PrefsStorageClient<T>(
    private val sharedPreferences: SharedPreferences,
    private val dataKey: String,
    private val type: Type,
    private val gson: Gson
) : StorageClient<T> {


    override fun saveData(data: T) {
        sharedPreferences.edit { putString(dataKey, gson.toJson(data, type)) }
    }

    override fun getData(): T? {
        val data = sharedPreferences.getString(dataKey, null)
        return if (data == null) {
            null
        } else {
            gson.fromJson(data, type)
        }
    }
}