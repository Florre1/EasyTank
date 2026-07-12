package com.tankapp.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fillups")
data class FillupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // ISO yyyy-MM-dd
    val stationId: Int?,
    val brand: String,
    val fuel: String, // FuelType.apiKey
    val liters: Double,
    val pricePerLiter: Double,
    val odometer: Int,
    val isFull: Boolean,
)
