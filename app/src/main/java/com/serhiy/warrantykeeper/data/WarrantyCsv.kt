package com.serhiy.warrantykeeper.data

import com.serhiy.warrantykeeper.ui.WarrantyIcon
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * CSV format (RFC 4180 style, UTF-8 with BOM so Excel opens it correctly):
 * name,shop,purchase_date,warranty_months,reminder_days,icon
 * (the icon column is optional on import)
 * Dates are ISO (yyyy-MM-dd); dd.MM.yyyy and dd/MM/yyyy are also accepted on import.
 */
object WarrantyCsv {
    private val HEADER = listOf("name", "shop", "purchase_date", "warranty_months", "reminder_days", "icon")
    private val DATE_FORMATS = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("d.M.yyyy"),
        DateTimeFormatter.ofPattern("d/M/yyyy"),
    )

    data class ImportResult(val items: List<Warranty>, val skipped: Int)

    fun toCsv(items: List<Warranty>): String = buildString {
        append('\uFEFF')
        append(HEADER.joinToString(",")).append("\r\n")
        for (w in items) {
            append(
                listOf(
                    w.name,
                    w.shop,
                    w.purchaseDate().toString(),
                    w.warrantyMonths.toString(),
                    w.reminderDays.toString(),
                    w.iconType,
                ).joinToString(",") { escape(it) }
            ).append("\r\n")
        }
    }

    fun fromCsv(text: String): ImportResult {
        val rows = parseRows(text)
        if (rows.isEmpty()) return ImportResult(emptyList(), 0)

        val header = rows.first().map { it.trim().lowercase() }
        val hasHeader = "name" in header
        fun idx(col: String, default: Int) = if (hasHeader) header.indexOf(col) else default

        val iName = idx("name", 0)
        val iShop = idx("shop", 1)
        val iDate = idx("purchase_date", 2)
        val iMonths = idx("warranty_months", 3)
        val iReminder = idx("reminder_days", 4)
        val iIcon = idx("icon", 5)

        val items = mutableListOf<Warranty>()
        var skipped = 0
        for (row in if (hasHeader) rows.drop(1) else rows) {
            fun cell(i: Int) = if (i >= 0 && i < row.size) row[i].trim() else ""
            val name = cell(iName)
            val date = parseDate(cell(iDate))
            if (name.isBlank() || date == null) {
                skipped++
                continue
            }
            val months = cell(iMonths).toIntOrNull()?.takeIf { it > 0 } ?: DEFAULT_MONTHS
            val reminder = cell(iReminder).toIntOrNull()?.coerceAtLeast(0) ?: DEFAULT_REMINDER_DAYS
            items += Warranty(
                name = name,
                shop = cell(iShop),
                purchaseEpochDay = date.toEpochDay(),
                warrantyMonths = months,
                reminderDays = reminder,
                iconType = WarrantyIcon.fromKey(cell(iIcon)).key,
            )
        }
        return ImportResult(items, skipped)
    }

    private fun parseDate(s: String): LocalDate? {
        for (f in DATE_FORMATS) {
            try {
                return LocalDate.parse(s, f)
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun escape(s: String): String =
        if (s.any { it == ',' || it == '"' || it == '\n' || it == '\r' || it == ';' })
            "\"" + s.replace("\"", "\"\"") + "\""
        else s

    private fun parseRows(raw: String): List<List<String>> {
        val s = raw.removePrefix("\uFEFF")
        val firstLine = s.lineSequence().firstOrNull().orEmpty()
        val delimiter = if (firstLine.count { it == ';' } > firstLine.count { it == ',' }) ';' else ','

        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < s.length && s[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else inQuotes = false
                } else sb.append(c)
            } else when (c) {
                '"' -> inQuotes = true
                delimiter -> {
                    row.add(sb.toString()); sb.clear()
                }
                '\r', '\n' -> {
                    if (c == '\r' && i + 1 < s.length && s[i + 1] == '\n') i++
                    row.add(sb.toString()); sb.clear()
                    rows.add(row); row = mutableListOf()
                }
                else -> sb.append(c)
            }
            i++
        }
        if (sb.isNotEmpty() || row.isNotEmpty()) {
            row.add(sb.toString())
            rows.add(row)
        }
        return rows.filter { r -> r.any { it.isNotBlank() } }
    }
}
