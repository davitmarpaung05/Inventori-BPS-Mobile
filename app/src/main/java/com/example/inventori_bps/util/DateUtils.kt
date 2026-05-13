package com.example.inventori_bps.util

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Shared date formatting utilities used across screens.
 */
object DateUtils {
    /**
     * Format ISO 8601 date string to Indonesian locale format.
     * Example: "2026-04-23T09:28:40+07:00" → "23 Apr 2026, 09:28"
     */
    fun formatIsoDate(iso: String): String {
        return try {
            val zdt = ZonedDateTime.parse(iso)
            zdt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale("id")))
        } catch (_: Exception) {
            iso
        }
    }

    /**
     * Format ISO 8601 date string to short date only.
     * Example: "2026-04-23T09:28:40+07:00" → "23 Apr 2026"
     */
    fun formatIsoDateShort(iso: String): String {
        return try {
            val zdt = ZonedDateTime.parse(iso)
            zdt.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id")))
        } catch (_: Exception) {
            iso
        }
    }
}
