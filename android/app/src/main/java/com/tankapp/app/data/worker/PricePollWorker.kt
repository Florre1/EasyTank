package com.tankapp.app.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.tankapp.app.data.model.FuelType
import com.tankapp.app.di.AppContainer
import java.util.concurrent.TimeUnit

/**
 * Periodically re-fetches all known stations and logs their current prices
 * to Room, building the real price history that [com.tankapp.app.data.repository.PriceHistoryRepository]
 * reads for the price chart / forecast / tank recommendation.
 *
 * WorkManager's shortest allowed periodic interval is 15 minutes; the design
 * doc's "not more than every ~5 min" Tankerkönig rate limit is a *minimum*
 * spacing, so 15 min comfortably respects it once the real API client is
 * wired into [com.tankapp.app.data.repository.StationRepository].
 */
class PricePollWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = AppContainer.get(applicationContext)
        return try {
            val stations = FuelType.entries
                .flatMap { fuel -> container.stationRepository.listStations(radiusKm = 25, fuel = fuel) }
                .distinctBy { it.id }
            container.priceHistoryRepository.logPrices(stations)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "price_poll"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<PricePollWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
