package com.example.data.repository

import android.content.Context
import com.example.data.database.SparepartDao
import com.example.data.database.SparepartEntity
import com.example.data.network.RetrofitClient
import com.example.data.network.SparepartPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SparepartRepository(
    private val dao: SparepartDao,
    private val context: Context
) {
    val allParts: Flow<List<SparepartEntity>> = dao.getAllSpareparts()
    val lowStockParts: Flow<List<SparepartEntity>> = dao.getLowStockSpareparts()

    private val sharedPrefs = context.getSharedPreferences("GudangPreferences", Context.MODE_PRIVATE)

    // Sheets configuration getters / setters
    fun getSheetsUrl(): String {
        return sharedPrefs.getString("sheets_url", "") ?: ""
    }

    fun saveSheetsUrl(url: String) {
        sharedPrefs.edit().putString("sheets_url", url).apply()
    }

    suspend fun getByCode(code: String): SparepartEntity? {
        return dao.getByCode(code)
    }

    suspend fun getById(id: Int): SparepartEntity? {
        return dao.getById(id)
    }

    // Insert or update local part and trigger remote sync if possible
    suspend fun savePart(part: SparepartEntity): Long {
        return withContext(Dispatchers.IO) {
            val id = dao.insertSparepart(part)
            val savedPart = part.copy(id = id.toInt())
            
            // Sync with Google spreadsheet automatically
            syncSinglePart(savedPart)
            id
        }
    }

    // Update stock and sync
    suspend fun updateStock(id: Int, newStock: Int) {
        withContext(Dispatchers.IO) {
            dao.updateStock(id, newStock)
            dao.getById(id)?.let { updatedPart ->
                syncSinglePart(updatedPart)
            }
        }
    }

    suspend fun deletePart(part: SparepartEntity) {
        withContext(Dispatchers.IO) {
            dao.deleteSparepart(part)
            // Send delete request to sheets if configured
            syncDeletePart(part)
        }
    }

    // Sync a single added or updated part
    suspend fun syncSinglePart(part: SparepartEntity) {
        val url = getSheetsUrl()
        if (url.isBlank()) {
            dao.updateSyncStatus(part.id, "PENDING_SYNC")
            return
        }

        withContext(Dispatchers.IO) {
            try {
                val payload = SparepartPayload(
                    action = "upsert",
                    code = part.code,
                    name = part.name,
                    category = part.category,
                    stock = part.stock,
                    minStock = part.minStock,
                    lastUpdated = part.lastUpdated
                )
                val response = RetrofitClient.apiService.uploadPartToSheets(url, payload)
                if (response.isSuccessful) {
                    dao.updateSyncStatus(part.id, "SYNCED")
                } else {
                    dao.updateSyncStatus(part.id, "FAILED")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                dao.updateSyncStatus(part.id, "FAILED")
            }
        }
    }

    // Send a delete signal to Sheets
    private suspend fun syncDeletePart(part: SparepartEntity) {
        val url = getSheetsUrl()
        if (url.isBlank()) return

        withContext(Dispatchers.IO) {
            try {
                val payload = SparepartPayload(
                    action = "delete",
                    code = part.code,
                    name = part.name,
                    category = part.category,
                    stock = part.stock,
                    minStock = part.minStock,
                    lastUpdated = System.currentTimeMillis()
                )
                RetrofitClient.apiService.uploadPartToSheets(url, payload)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Bulk sync all pending spareparts
    suspend fun syncAllPending(): Boolean {
        return withContext(Dispatchers.IO) {
            val pending = dao.getPendingSyncSpareparts()
            if (pending.isEmpty()) return@withContext true

            val url = getSheetsUrl()
            if (url.isBlank()) return@withContext false

            var allSuccess = true
            for (part in pending) {
                try {
                    val payload = SparepartPayload(
                        action = "upsert",
                        code = part.code,
                        name = part.name,
                        category = part.category,
                        stock = part.stock,
                        minStock = part.minStock,
                        lastUpdated = part.lastUpdated
                    )
                    val response = RetrofitClient.apiService.uploadPartToSheets(url, payload)
                    if (response.isSuccessful) {
                        dao.updateSyncStatus(part.id, "SYNCED")
                    } else {
                        dao.updateSyncStatus(part.id, "FAILED")
                        allSuccess = false
                    }
                } catch (e: Exception) {
                    dao.updateSyncStatus(part.id, "FAILED")
                    allSuccess = false
                }
            }
            allSuccess
        }
    }
}
