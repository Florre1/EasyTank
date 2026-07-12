package com.tankapp.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "price_history",
    indices = [Index(value = ["stationId", "fuel", "timestamp"])],
)
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stationId: Int,
    val fuel: String, // FuelType.apiKey
    val price: Double,
    val timestamp: Long, // epoch millis
)
