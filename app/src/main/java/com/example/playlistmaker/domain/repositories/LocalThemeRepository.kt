package com.example.playlistmaker.domain.repositories

interface LocalThemeRepository {
    fun getThemeValue() : Boolean
    fun setThemeValue(isNight: Boolean)
}