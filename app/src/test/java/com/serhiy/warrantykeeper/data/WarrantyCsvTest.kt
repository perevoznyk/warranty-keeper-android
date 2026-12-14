package com.serhiy.warrantykeeper.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WarrantyCsvTest {
    private val day = LocalDate.of(2025, 11, 8).toEpochDay()

    @Test
    fun roundTrip_keepsQuotesCommasSemicolonsAndNewlines() {
        val items = listOf(
            Warranty(
                name = "Vacuum \"X50\", ultra\nsecond line",
                shop = "Shop; A",
                purchaseEpochDay = day,
                warrantyMonths = 36,
                reminderDays = 15,
                iconType = "CLEANING",
            )
        )
        val result = WarrantyCsv.fromCsv(WarrantyCsv.toCsv(items))
        assertEquals(0, result.skipped)
        assertEquals(items, result.items)
    }

    @Test
    fun import_acceptsSemicolonFilesLocalDatesAndMissingOptionalColumns() {
        val csv = "name;shop;purchase_date;warranty_months\r\nTV;Store;08.11.2025;36\r\n"
        val item = WarrantyCsv.fromCsv(csv).items.single()
        assertEquals("TV", item.name)
        assertEquals(day, item.purchaseEpochDay)
        assertEquals(36, item.warrantyMonths)
        assertEquals(DEFAULT_REMINDER_DAYS, item.reminderDays)
        assertEquals(WarrantyIcon.DEFAULT.key, item.iconType)
    }

    @Test
    fun import_skipsInvalidRowsAndClampsOutOfRangeValues() {
        val csv = """
            name,shop,purchase_date,warranty_months,reminder_days,icon
            ,Shop,2025-11-08,24,30,PHONE
            Phone,Shop,not-a-date,24,30,PHONE
            Laptop,Shop,2025-11-08,999999,99999,UNKNOWN_ICON
        """.trimIndent()
        val result = WarrantyCsv.fromCsv(csv)
        assertEquals(2, result.skipped)
        val laptop = result.items.single()
        assertEquals(DEFAULT_MONTHS, laptop.warrantyMonths)
        assertEquals(MAX_REMINDER_DAYS, laptop.reminderDays)
        assertEquals(WarrantyIcon.DEFAULT.key, laptop.iconType)
    }

    @Test
    fun formulaLikeNamesAreEscapedOnExportAndRestoredOnImport() {
        val items = listOf(Warranty(name = "=SUM(A1)", shop = "-shop", purchaseEpochDay = day))
        val csv = WarrantyCsv.toCsv(items)
        assertTrue(csv.contains("'=SUM(A1)"))
        assertEquals(items, WarrantyCsv.fromCsv(csv).items)
    }

    @Test
    fun expiryDate_isPurchasePlusMonths() {
        val w = Warranty(name = "x", purchaseEpochDay = day, warrantyMonths = 24)
        assertEquals(LocalDate.of(2027, 11, 8), w.expiryDate())
        assertEquals(false, w.isExpired(LocalDate.of(2027, 11, 8)))
        assertEquals(true, w.isExpired(LocalDate.of(2027, 11, 9)))
    }
}
