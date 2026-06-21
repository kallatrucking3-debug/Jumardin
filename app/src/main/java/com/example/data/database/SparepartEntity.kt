package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "spareparts")
data class SparepartEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String, // Barcode / QR Code value
    val name: String,
    val category: String,
    val stock: Int,
    val minStock: Int,
    val lastUpdated: Long = System.currentTimeMillis(),
    val syncStatus: String = "PENDING_SYNC" // "PENDING_SYNC", "SYNCED", "FAILED"
)
