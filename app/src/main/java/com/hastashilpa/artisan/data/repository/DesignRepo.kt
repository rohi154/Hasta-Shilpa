package com.hastashilpa.artisan.data.repository

import com.hastashilpa.artisan.data.local.DesignEntity
import com.hastashilpa.artisan.data.local.HastaShilpaDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DesignRepo @Inject constructor(
    private val dao: HastaShilpaDao
) {
    fun getAllDesigns(): Flow<List<DesignEntity>> = dao.getAllDesigns()
}
