package com.serhiy.warrantykeeper

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.serhiy.warrantykeeper.data.AppDatabase
import com.serhiy.warrantykeeper.data.Warranty
import com.serhiy.warrantykeeper.data.WarrantyCsv
import com.serhiy.warrantykeeper.reminder.ReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream

private const val MAX_IMPORT_BYTES = 5 * 1024 * 1024

class WarrantyViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    private val scheduler = ReminderScheduler(app)

    val items: StateFlow<List<Warranty>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        // Alarms vanish after force-stop, restore from backup or update: re-create them at every start.
        viewModelScope.launch(Dispatchers.IO) { scheduler.scheduleAll(dao.getAll()) }
    }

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
            val out = getApplication<Application>().contentResolver.openOutputStream(uri, "wt")
                ?: error("Cannot open the file for writing")
            out.use { it.write(WarrantyCsv.toCsv(list).toByteArray(Charsets.UTF_8)) }
            "Exported ${list.size} items"
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            "Export failed: ${e.message}"
        }
    }

    suspend fun importCsv(uri: Uri): String = withContext(Dispatchers.IO) {
        try {
            val input = getApplication<Application>().contentResolver.openInputStream(uri)
                ?: error("Cannot open the file for reading")
            val text = input.use { it.readLimited(MAX_IMPORT_BYTES).toString(Charsets.UTF_8) }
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            "Import failed: ${e.message}"
        }
    }
}

private fun InputStream.readLimited(limit: Int): ByteArray {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    var total = 0
    while (true) {
        val n = read(buffer)
        if (n < 0) break
        total += n
        if (total > limit) error("File is too large")
        out.write(buffer, 0, n)
    }
    return out.toByteArray()
}
