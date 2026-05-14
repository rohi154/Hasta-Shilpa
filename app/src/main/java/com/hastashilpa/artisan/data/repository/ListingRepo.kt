package com.hastashilpa.artisan.data.repository

import com.hastashilpa.artisan.data.local.ListingEntity
import com.hastashilpa.artisan.data.local.HastaShilpaDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ListingRepo @Inject constructor(
    private val dao: HastaShilpaDao
) {
    fun getAllListings(): Flow<List<ListingEntity>> = dao.getAllListings()

    suspend fun insertListing(listing: ListingEntity) {
        dao.insertListing(listing)
    }
}
