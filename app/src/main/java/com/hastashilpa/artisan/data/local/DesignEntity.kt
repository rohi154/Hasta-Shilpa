package com.hastashilpa.artisan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "designs")
data class DesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val material: String,
    val dimensions: String,
    val steps: String,
    val imageRes: Int,
    val pdfPath: String? = null
)
