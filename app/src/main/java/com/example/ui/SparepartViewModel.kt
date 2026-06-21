package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.SparepartDatabase
import com.example.data.database.SparepartEntity
import com.example.data.repository.SparepartRepository
import com.example.utils.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SparepartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SparepartRepository
    
    val allParts: StateFlow<List<SparepartEntity>>
    val lowStockParts: StateFlow<List<SparepartEntity>>

    // Configurations
    private val _sheetsUrl = MutableStateFlow("")
    val sheetsUrl: StateFlow<String> = _sheetsUrl.asStateFlow()

    // Screen Statuses
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    // Scanning States
    private val _activeScannedCode = MutableStateFlow<String?>(null)
    val activeScannedCode: StateFlow<String?> = _activeScannedCode.asStateFlow()

    init {
        val database = SparepartDatabase.getDatabase(application)
        repository = SparepartRepository(database.sparepartDao(), application)
        
        allParts = repository.allParts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        lowStockParts = repository.lowStockParts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        _sheetsUrl.value = repository.getSheetsUrl()
    }

    fun setScannedCode(code: String?) {
        _activeScannedCode.value = code
    }

    fun clearScannedCode() {
        _activeScannedCode.value = null
    }

    fun updateSheetsUrl(url: String) {
        repository.saveSheetsUrl(url)
        _sheetsUrl.value = url
    }

    fun saveSparepart(
        id: Int = 0,
        code: String,
        name: String,
        category: String,
        stock: Int,
        minStock: Int,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            // Check if there is an existing spare part with the same barcode (for new insertions)
            val existing = if (id == 0) repository.getByCode(code) else null
            
            val recordToSave = if (existing != null) {
                // If exists under same code, we update its stock with new values
                existing.copy(
                    name = name,
                    category = category,
                    stock = stock,
                    minStock = minStock,
                    lastUpdated = System.currentTimeMillis(),
                    syncStatus = "PENDING_SYNC"
                )
            } else {
                SparepartEntity(
                    id = id,
                    code = code,
                    name = name,
                    category = category,
                    stock = stock,
                    minStock = minStock,
                    lastUpdated = System.currentTimeMillis(),
                    syncStatus = "PENDING_SYNC"
                )
            }

            repository.savePart(recordToSave)
            
            // Check for notifications
            if (stock <= minStock) {
                NotificationHelper.showLowStockNotification(
                    getApplication(),
                    name,
                    stock,
                    minStock
                )
            }

            onComplete()
        }
    }

    fun quickAdjustStock(id: Int, increment: Int) {
        viewModelScope.launch {
            repository.getById(id)?.let { currentPart ->
                val newStock = (currentPart.stock + increment).coerceAtLeast(0)
                repository.updateStock(id, newStock)
                
                // Show notification if it transitions to low stock
                if (newStock <= currentPart.minStock) {
                    NotificationHelper.showLowStockNotification(
                        getApplication(),
                        currentPart.name,
                        newStock,
                        currentPart.minStock
                    )
                }
            }
        }
    }

    fun deleteSparepart(part: SparepartEntity) {
        viewModelScope.launch {
            repository.deletePart(part)
        }
    }

    fun syncWithSpreadsheet() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = "Menyinkronkan data ke Google Spreadsheet..."
            val success = repository.syncAllPending()
            _isSyncing.value = false
            if (success) {
                _syncMessage.value = "Sinkronisasi berhasil!"
            } else {
                _syncMessage.value = "Sinkronisasi gagal. Periksa koneksi internet dan URL Spreadsheet Anda."
            }
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    // Helper to find existing part by scanned barcode
    suspend fun getPartByCode(code: String): SparepartEntity? {
        return repository.getByCode(code)
    }
}
