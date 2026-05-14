package com.hastashilpa.artisan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "batches")
data class BatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productName: String,
    val poles: Int,
    val strips: Int,
    val hours: Int,
    val poleCost: Double,
    val stripCost: Double,
    val totalCost: Double,
    val sellingPrice: Double,
    val date: Long = System.currentTimeMillis()
)
