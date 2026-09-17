package com.happiguest.core.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.FRENCH)
    private val shortTimeFormat = SimpleDateFormat("HH:mm", Locale.FRENCH)
    private val dateTimeFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRENCH)
    private val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH)

    fun formatTime(timestamp: Long): String {
        return timeFormat.format(Date(timestamp))
    }

    fun formatShortTime(timestamp: Long): String {
        return shortTimeFormat.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        return dateTimeFormat.format(Date(timestamp))
    }

    fun formatDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    fun formatRelativeOrTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        return when {
            diff < 60000 -> "À l'instant"
            diff < 3600000 -> "Il y a ${diff / 60000} min"
            diff < 86400000 -> "Aujourd'hui à ${formatShortTime(timestamp)}"
            else -> formatDateTime(timestamp)
        }
    }
}
