package com.example.playlistmaker.data.local.database.converters

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject

@ProvidedTypeConverter
class PlaylistConverter @Inject constructor(
    private val gson: Gson
) {

    @TypeConverter
    fun fromIdList(value: List<Int>?): String? {
        return value?.let(gson::toJson)
    }

    @TypeConverter
    fun toIdList(value: String?): List<Int>? {
        val type = object : TypeToken<List<Int>>() {}.type
        return value?.let { gson.fromJson(it, type) }
    }
}