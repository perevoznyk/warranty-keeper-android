package com.serhiy.warrantykeeper.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit

const val DEFAULT_MONTHS = 24          // 2 years by default
const val MAX_MONTHS = 1200            // 100 years; keeps date arithmetic safe
const val DEFAULT_REMINDER_DAYS = 30   // 0 = no reminder
const val MAX_REMINDER_DAYS = 365

@Entity(tableName = "warranties")
data class Warranty(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val shop: String = "",
    val purchaseEpochDay: Long,
    val warrantyMonths: Int = DEFAULT_MONTHS,
    val reminderDays: Int = DEFAULT_REMINDER_DAYS,
    // The default must be a quoted SQL literal, otherwise Room cannot create/validate the column.
    @ColumnInfo(defaultValue = "'DEFAULT'") val iconType: String = WarrantyIcon.DEFAULT.key,
)

fun Warranty.purchaseDate(): LocalDate = LocalDate.ofEpochDay(purchaseEpochDay)

/** Last day the warranty is valid. */
fun Warranty.expiryDate(): LocalDate =
    purchaseDate().plusMonths(warrantyMonths.coerceIn(1, MAX_MONTHS).toLong())

fun Warranty.daysLeft(today: LocalDate = LocalDate.now()): Long =
    ChronoUnit.DAYS.between(today, expiryDate())

fun Warranty.isExpired(today: LocalDate = LocalDate.now()): Boolean = daysLeft(today) < 0

fun timeLeftText(expiry: LocalDate, today: LocalDate = LocalDate.now()): String {
    if (expiry.isBefore(today)) {
        val d = ChronoUnit.DAYS.between(expiry, today)
        return "Expired $d ${if (d == 1L) "day" else "days"} ago"
    }
    val p = Period.between(today, expiry)
    val parts = buildList {
        if (p.years > 0) add("${p.years} y")
        if (p.months > 0) add("${p.months} mo")
        if (p.days > 0) add("${p.days} d")
    }
    return if (parts.isEmpty()) "Ends today" else parts.joinToString(" ") + " left"
}
