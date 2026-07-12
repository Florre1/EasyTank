package com.tankapp.app.di

import android.content.Context
import com.tankapp.app.data.datastore.SettingsRepository
import com.tankapp.app.data.local.AppDatabase
import com.tankapp.app.data.repository.FillupRepository
import com.tankapp.app.data.repository.MockStationRepository
import com.tankapp.app.data.repository.PriceHistoryRepository
import com.tankapp.app.data.repository.StationRepository

/**
 * Minimal manual DI container - the app is small enough that a framework
 * (Hilt/Koin) would be pure ceremony. [stationRepository] is the one seam
 * meant to be swapped: replace `MockStationRepository()` with the real
 * Tankerkönig client once it's ready (see [StationRepository]'s kdoc).
 */
class AppContainer private constructor(context: Context) {
    private val db = AppDatabase.get(context)

    val stationRepository: StationRepository = MockStationRepository()
    val fillupRepository = FillupRepository(db.fillupDao())
    val priceHistoryRepository = PriceHistoryRepository(db.priceHistoryDao())
    val settingsRepository = SettingsRepository(context)

    companion object {
        @Volatile private var instance: AppContainer? = null

        fun get(context: Context): AppContainer =
            instance ?: synchronized(this) {
                instance ?: AppContainer(context.applicationContext).also { instance = it }
            }
    }
}
