package com.hastashilpa.artisan.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HastaShilpaDao {

    // Design
    @Query("SELECT * FROM designs")
    fun getAllDesigns(): Flow<List<DesignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesigns(designs: List<DesignEntity>)

    // Batch
    @Query("SELECT * FROM batches ORDER BY date DESC")
    fun getAllBatches(): Flow<List<BatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: BatchEntity)

    // Listing
    @Query("SELECT * FROM listings ORDER BY dateAdded DESC")
    fun getAllListings(): Flow<List<ListingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: ListingEntity)
}
