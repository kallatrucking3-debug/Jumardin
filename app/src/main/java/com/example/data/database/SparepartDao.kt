package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SparepartDao {
    @Query("SELECT * FROM spareparts ORDER BY lastUpdated DESC")
    fun getAllSpareparts(): Flow<List<SparepartEntity>>

    @Query("SELECT * FROM spareparts WHERE code = :code LIMIT 1")
    suspend fun getByCode(code: String): SparepartEntity?

    @Query("SELECT * FROM spareparts WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): SparepartEntity?

    @Query("SELECT * FROM spareparts WHERE stock <= minStock ORDER BY (minStock - stock) DESC")
    fun getLowStockSpareparts(): Flow<List<SparepartEntity>>

    @Query("SELECT * FROM spareparts WHERE syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncSpareparts(): List<SparepartEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSparepart(part: SparepartEntity): Long

    @Update
    suspend fun updateSparepart(part: SparepartEntity)

    @Delete
    suspend fun deleteSparepart(part: SparepartEntity)

    @Query("UPDATE spareparts SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: Int, status: String)

    @Query("UPDATE spareparts SET stock = :newStock, lastUpdated = :timestamp, syncStatus = 'PENDING_SYNC' WHERE id = :id")
    suspend fun updateStock(id: Int, newStock: Int, timestamp: Long = System.currentTimeMillis())
}
