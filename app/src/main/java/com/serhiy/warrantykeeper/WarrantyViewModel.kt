package com.serhiy.warrantykeeper

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.serhiy.warrantykeeper.data.AppDatabase
import com.serhiy.warrantykeeper.data.Warranty
import com.serhiy.warrantykeeper.data.WarrantyCsv
import com.serhiy.warrantykeeper.reminder.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WarrantyViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    private val scheduler = ReminderScheduler(app)

    val items: StateFlow<List<Warranty>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(w: Warranty) {
        viewModelScope.launch {
            val id = if (w.id == 0L) dao.insert(w) else { dao.update(w); w.id }
            scheduler.schedule(w.copy(id = id))
        }
    }

    fun delete(w: Warranty) {
        viewModelScope.launch {
            dao.delete(w)
            scheduler.cancel(w.id)
        }
    }

    suspend fun exportCsv(uri: Uri): String = withContext(Dispatchers.IO) {
        try {
            val list = dao.getAll().sortedBy { it.purchaseEpochDay }
            getApplication<Application>().contentResolver.openOutputStream(uri, "wt")!!.use {
                it.write(WarrantyCsv.toCsv(list).toByteArray(Charsets.UTF_8))
            }
            "Exported ${list.size} items"
        } catch (e: Exception) {
            "Export failed: ${e.message}"
        }
    }

    suspend fun importCsv(uri: Uri): String = withContext(Dispatchers.IO) {
        try {
            val text = getApplication<Application>().contentResolver.openInputStream(uri)!!.use {
                it.readBytes().toString(Charsets.UTF_8)
            }
            val parsed = WarrantyCsv.fromCsv(text)
            fun key(w: Warranty) = "${w.name.lowercase()}|${w.shop.lowercase()}|${w.purchaseEpochDay}"
            val known = dao.getAll().map(::key).toMutableSet()
            val fresh = parsed.items.filter { known.add(key(it)) }
            val ids = dao.insertAll(fresh)
            fresh.zip(ids).forEach { (w, id) -> scheduler.schedule(w.copy(id = id)) }

            val duplicates = parsed.items.size - fresh.size
            buildString {
                append("Imported ${fresh.size} items")
                if (duplicates > 0) append(", $duplicates duplicates skipped")
                if (parsed.skipped > 0) append(", ${parsed.skipped} invalid rows skipped")
            }
        } catch (e: Exception) {
            "Import failed: ${e.message}"
        }
    }
}
