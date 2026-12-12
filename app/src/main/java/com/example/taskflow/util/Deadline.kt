package com.example.taskflow.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Formatage et calcul des échéances, en français. */
object Deadline {

    private val weekdayFmt = SimpleDateFormat("EEE d MMM", Locale.FRENCH)
    private val fullFmt = SimpleDateFormat("EEEE d MMMM", Locale.FRENCH)
    private val clockFmt = SimpleDateFormat("HH:mm", Locale.FRENCH)
    private val DAY = 86_400_000L

    fun time(millis: Long): String = clockFmt.format(Date(millis))

    fun shortDay(millis: Long): String {
        val raw = weekdayFmt.format(Date(millis)).replace(".", "")
        return raw.replaceFirstChar { it.titlecase(Locale.FRENCH) }
    }

    fun fullDay(millis: Long): String {
        val raw = fullFmt.format(Date(millis))
        return raw.replaceFirstChar { it.titlecase(Locale.FRENCH) }
    }

    fun relativeDay(millis: Long): String {
        return when (dayDelta(millis)) {
            0 -> "Aujourd’hui"
            1 -> "Demain"
            -1 -> "Hier"
            else -> shortDay(millis)
        }
    }

    fun dueLabel(millis: Long): String = relativeDay(millis) + " · " + time(millis)

    fun isPast(millis: Long): Boolean = millis < System.currentTimeMillis()

    fun startOfToday(): Long {
        val now = Calendar.getInstance()
        now.set(Calendar.HOUR_OF_DAY, 0)
        now.set(Calendar.MINUTE, 0)
        now.set(Calendar.SECOND, 0)
        now.set(Calendar.MILLISECOND, 0)
        return now.timeInMillis
    }

    fun todayAt(hour: Int, minute: Int): Long = atDay(0, hour, minute)

    fun tomorrowAt(hour: Int, minute: Int): Long = atDay(1, hour, minute)

    fun inDaysAt(days: Int, hour: Int, minute: Int): Long = atDay(days, hour, minute)

    /** Minuit UTC de la date locale de [millis], pour le DatePicker. */
    fun toUtcDate(millis: Long): Long {
        val local = Calendar.getInstance().apply { timeInMillis = millis }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    fun withDate(baseMillis: Long, utcDateMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcDateMillis
        }
        val local = Calendar.getInstance().apply { timeInMillis = baseMillis }
        local.set(Calendar.YEAR, utc.get(Calendar.YEAR))
        local.set(Calendar.MONTH, utc.get(Calendar.MONTH))
        local.set(Calendar.DAY_OF_MONTH, utc.get(Calendar.DAY_OF_MONTH))
        return local.timeInMillis
    }

    fun withTime(baseMillis: Long, hour: Int, minute: Int): Long {
        val local = Calendar.getInstance().apply { timeInMillis = baseMillis }
        local.set(Calendar.HOUR_OF_DAY, hour)
        local.set(Calendar.MINUTE, minute)
        local.set(Calendar.SECOND, 0)
        local.set(Calendar.MILLISECOND, 0)
        return local.timeInMillis
    }

    private fun atDay(offset: Int, hour: Int, minute: Int): Long {
        val local = Calendar.getInstance()
        local.add(Calendar.DAY_OF_YEAR, offset)
        local.set(Calendar.HOUR_OF_DAY, hour)
        local.set(Calendar.MINUTE, minute)
        local.set(Calendar.SECOND, 0)
        local.set(Calendar.MILLISECOND, 0)
        return local.timeInMillis
    }

    private fun dayDelta(millis: Long): Int {
        return ((dateOrdinal(millis) - dateOrdinal(System.currentTimeMillis())) / DAY).toInt()
    }

    private fun dateOrdinal(millis: Long): Long {
        val local = Calendar.getInstance().apply { timeInMillis = millis }
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH)
            )
        }
        return utc.timeInMillis
    }
}
