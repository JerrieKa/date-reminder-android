package com.datereminder.util

import java.util.Calendar
import java.util.concurrent.TimeUnit

object DateUtils {

    fun getDaysUntil(dateStr: String): Int {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val parts = dateStr.split("-")
        if (parts.size != 3) return 0
        val target = Calendar.getInstance().apply {
            set(Calendar.YEAR, parts[0].toIntOrNull() ?: return 0)
            set(Calendar.MONTH, (parts[1].toIntOrNull() ?: return 1) - 1)
            set(Calendar.DAY_OF_MONTH, parts[2].toIntOrNull() ?: return 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diff = target.timeInMillis - today.timeInMillis
        return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS).toInt()
    }

    fun formatDisplayDate(dateStr: String): String {
        val parts = dateStr.split("-")
        if (parts.size != 3) return dateStr
        val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val monthIdx = (parts[1].toIntOrNull() ?: return dateStr) - 1
        if (monthIdx !in months.indices) return dateStr
        return "${months[monthIdx]} ${parts[2].toIntOrNull() ?: dateStr}, ${parts[0]}"
    }

    fun getDaysText(daysUntil: Int): String = when {
        daysUntil < 0 -> "${-daysUntil}d ago"
        daysUntil == 0 -> "Today"
        daysUntil == 1 -> "Tomorrow"
        else -> "${daysUntil}d"
    }

    fun getDaysClass(daysUntil: Int): String = when {
        daysUntil < 0 -> "past"
        daysUntil == 0 -> "today"
        daysUntil <= 3 -> "soon"
        else -> "upcoming"
    }
}
