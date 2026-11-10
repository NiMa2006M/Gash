package com.example.gash.feature.weight

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.example.gash.domain.model.AnimalTags
import java.text.NumberFormat
import java.util.Locale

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
