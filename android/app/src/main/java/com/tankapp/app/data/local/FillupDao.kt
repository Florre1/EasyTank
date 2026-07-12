package com.tankapp.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FillupDao {
    @Query("SELECT * FROM fillups ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<FillupEntity>>

    @Insert
    suspend fun insert(entity: FillupEntity): Long
}
