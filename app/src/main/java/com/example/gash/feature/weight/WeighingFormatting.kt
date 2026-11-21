package com.example.gash.feature.weight

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.example.gash.domain.model.AnimalTags
import java.text.NumberFormat
import java.text.DateFormat
import java.util.Locale
import java.util.Date

@Composable
fun rememberWeighingLocale(): Locale = LocalConfiguration.current.locales[0]

fun formatWeight(kg: Double, locale: Locale, decimals: Int = 1): String =
    NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = decimals
        maximumFractionDigits = decimals
    }.format(kg)

fun formatWeightCount(value: Int, locale: Locale): String =
    NumberFormat.getIntegerInstance(locale).format(value)

fun animalLabel(tags: AnimalTags, rfidCode: String?): String =
    listOfNotNull(tags.tag1, tags.tag2, tags.tag3).firstOrNull { it.isNotBlank() }
        ?: rfidCode?.takeIf { it.isNotBlank() }
        ?: "—"

fun normalizeDigits(text: String): String = buildString {
    for (ch in text) {
        append(
            when (ch) {
                in '۰'..'۹' -> '0' + (ch - '۰')
                in '٠'..'٩' -> '0' + (ch - '٠')
                '٫', '،' -> '.'
                else -> ch
            }
        )
    }
}

fun calculateDailyWeightChange(
    currentWeight: Double,
    previousWeight: Double,
    previousRecordedAt: Long,
    now: Long = System.currentTimeMillis()
): Double? {
    val elapsedMillis = now - previousRecordedAt

    if (elapsedMillis < 86_400_000L) return null

    val elapsedDays = elapsedMillis / 86_400_000.0

    return (currentWeight - previousWeight) / elapsedDays
}

fun formatWeightDateTime(
    timestamp: Long,
    locale: Locale
): String {
    val date = Date(timestamp)

    val dateText = DateFormat.getDateInstance(
        DateFormat.MEDIUM,
        locale
    ).format(date)

    val timeText = DateFormat.getTimeInstance(
        DateFormat.SHORT,
        locale
    ).format(date)

    return "$dateText - $timeText"
}

fun formatWeightDate(timestamp: Long, locale: Locale): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM, locale).format(Date(timestamp))
