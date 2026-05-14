package com.hastashilpa.artisan.data.repository

import com.hastashilpa.artisan.data.local.BatchEntity
import com.hastashilpa.artisan.data.local.HastaShilpaDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BatchRepo @Inject constructor(
    private val dao: HastaShilpaDao
) {
    fun getAllBatches(): Flow<List<BatchEntity>> = dao.getAllBatches()

    suspend fun insertBatch(batch: BatchEntity) {
        dao.insertBatch(batch)
    }
}
