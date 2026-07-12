package com.tankapp.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PriceHistoryDao {
    @Insert
    suspend fun insert(entity: PriceHistoryEntity)

    @Insert
    suspend fun insertAll(entities: List<PriceHistoryEntity>)

    @Query(
        "SELECT * FROM price_history WHERE stationId = :stationId AND fuel = :fuel " +
            "AND timestamp >= :sinceMillis ORDER BY timestamp ASC"
    )
    suspend fun history(stationId: Int, fuel: String, sinceMillis: Long): List<PriceHistoryEntity>

    @Query("SELECT COUNT(*) FROM price_history WHERE stationId = :stationId AND fuel = :fuel")
    suspend fun countFor(stationId: Int, fuel: String): Int
}
