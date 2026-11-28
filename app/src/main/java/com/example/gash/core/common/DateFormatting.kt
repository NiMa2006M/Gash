package com.example.gash.core.common

import android.icu.text.DateFormat
import android.icu.util.Calendar
import android.icu.util.ULocale
import java.util.Date
import java.util.Locale

private fun uLocaleFor(locale: Locale): ULocale =
    if (locale.language == "fa") ULocale("fa_IR@calendar=persian") else ULocale.forLocale(locale)

fun formatDateTime(millis: Long, locale: Locale): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, uLocaleFor(locale))
        .format(Date(millis))

fun formatTime(millis: Long, locale: Locale): String =
    DateFormat.getTimeInstance(DateFormat.SHORT, uLocaleFor(locale)).format(Date(millis))

fun formatDate(millis: Long, locale: Locale): String =
    DateFormat.getDateInstance(DateFormat.SHORT, uLocaleFor(locale)).format(Date(millis))

data class DateParts(val year: Int, val month: Int, val day: Int)

private fun calendarFor(locale: Locale): Calendar = Calendar.getInstance(uLocaleFor(locale))

fun todayDateParts(locale: Locale, nowMillis: Long = System.currentTimeMillis()): DateParts {
    val calendar = calendarFor(locale).apply { timeInMillis = nowMillis }
    return DateParts(
        year = calendar.get(Calendar.YEAR),
        month = calendar.get(Calendar.MONTH) + 1,
        day = calendar.get(Calendar.DAY_OF_MONTH)
    )
}

fun dateToMillisAtNoon(parts: DateParts, locale: Locale): Long? {
    if (parts.month !in 1..12 || parts.day !in 1..31) return null
    val calendar = calendarFor(locale)
    calendar.isLenient = false
    calendar.clear()
    return try {
        calendar.set(parts.year, parts.month - 1, parts.day, 12, 0, 0)
        calendar.timeInMillis
    } catch (e: IllegalArgumentException) {
        null
    }
}
