package kh.edu.rupp.studyspark.core.util

import android.text.format.DateUtils
import java.time.OffsetDateTime
import java.util.Locale

fun formatFileSize(bytes: Long?): String{
    if (bytes == null || bytes < 0) return ""
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
        else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }
}

/** Turns the backend's ISO timestamp into text like "2 hours ago". */
fun relativeTime(iso: String): String =
    try {
        val millis = OffsetDateTime.parse(iso).toInstant().toEpochMilli()
        DateUtils.getRelativeTimeSpanString(
            millis,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
    } catch (e: Exception) {
        ""
    }