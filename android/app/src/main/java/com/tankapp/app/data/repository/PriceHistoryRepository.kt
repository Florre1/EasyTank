package com.tankapp.app.data.repository

import com.tankapp.app.data.local.PriceHistoryDao
import com.tankapp.app.data.local.PriceHistoryEntity
import com.tankapp.app.data.model.ChartData
import com.tankapp.app.data.model.FuelType
import com.tankapp.app.data.model.PriceForecast
import com.tankapp.app.data.model.Recommendation
import com.tankapp.app.data.model.Station
import java.util.concurrent.TimeUnit

/**
 * Owns the "Preis-Historie (persistent -> Room)" store from the design doc:
 * basis for the price chart, the forecast and the tank recommendation.
 * Tankerkönig has no history endpoint, so this app logs prices itself over
 * time (see [com.tankapp.app.data.worker.PricePollWorker]).
 */
class PriceHistoryRepository(private val dao: PriceHistoryDao) {

    suspend fun logPrices(stations: List<Station>, now: Long = System.currentTimeMillis()) {
        val entries = stations.flatMap { s ->
            FuelType.entries.map { fuel ->
                PriceHistoryEntity(stationId = s.id, fuel = fuel.apiKey, price = s.price(fuel), timestamp = now)
            }
        }
        dao.insertAll(entries)
    }

    /**
     * Last 7 calendar days for [stationId]/[fuel], one value per day (the most
     * recent sample logged that day). Missing leading days are backfilled
     * with [PriceForecast.seedHistory] so the chart is populated from day
     * one; real polled data displaces the synthetic points as it
     * accumulates, one day at a time.
     */
    suspend fun sevenDayHistory(stationId: Int, fuel: FuelType, livePrice: Double): List<Double> {
        val sevenDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
        val rows = dao.history(stationId, fuel.apiKey, sevenDaysAgo)
        val byDay = rows.groupBy { dayBucket(it.timestamp) }
        val today = dayBucket(System.currentTimeMillis())
        val seed = PriceForecast.seedHistory(stationId, livePrice)
        return (0 until 7).map { i ->
            val day = today - (6 - i)
            val samples = byDay[day]
            when {
                // dao.history is ordered by timestamp ASC, so the last entry per day is the most recent one.
                samples != null -> samples.last().price
                i == 6 -> livePrice
                else -> seed[i]
            }
        }
    }

    suspend fun chartData(station: Station, fuel: FuelType): ChartData {
        val history = sevenDayHistory(station.id, fuel, station.price(fuel))
        return PriceForecast.build(history)
    }

    suspend fun recommendation(station: Station, fuel: FuelType): Recommendation {
        val history = sevenDayHistory(station.id, fuel, station.price(fuel))
        return PriceForecast.recommendationFrom(station.price(fuel), history)
    }

    private fun dayBucket(epochMillis: Long): Long = TimeUnit.MILLISECONDS.toDays(epochMillis)
}
