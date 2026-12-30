package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferences
import com.example.data.remote.NetworkClient
import com.example.data.repo.QuranRepository
import com.example.data.repo.TasbeehRepository
import com.example.notifications.IslamicNotificationHelper

class AlQuranApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var preferences: UserPreferences
        private set
    lateinit var quranRepository: QuranRepository
        private set
    lateinit var tasbeehRepository: TasbeehRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferences = UserPreferences(this)
        quranRepository = QuranRepository(database.quranDao(), NetworkClient.alQuranApi)
        tasbeehRepository = TasbeehRepository(database.tasbeehDao(), database.islamicFavoritesDao())
        IslamicNotificationHelper.createChannels(this)
    }
}
