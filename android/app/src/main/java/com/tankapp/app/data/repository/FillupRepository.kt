package com.tankapp.app.data.repository

import com.tankapp.app.data.local.FillupDao
import com.tankapp.app.data.local.FillupEntity
import kotlinx.coroutines.flow.Flow

class FillupRepository(private val dao: FillupDao) {
    fun observeAll(): Flow<List<FillupEntity>> = dao.observeAll()
    suspend fun add(entity: FillupEntity) {
        dao.insert(entity)
    }
}
