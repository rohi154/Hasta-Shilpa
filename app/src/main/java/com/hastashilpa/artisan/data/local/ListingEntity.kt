package com.hastashilpa.artisan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productName: String,
    val description: String,
    val price: Double,
    val photoUri: String?,
    val status: String,
    val viewCount: Int,
    val dateAdded: Long = System.currentTimeMillis()
)
