package com.example.gash.feature.animal

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.roundToInt


fun formatSignedKg(value: Double, locale: Locale): String {
    val rounded = (value * 10).roundToInt() / 10.0
    val format = DecimalFormat("+0.0;-0.0", DecimalFormatSymbols.getInstance(locale))
    if (rounded == 0.0) return "\u200E" + DecimalFormat("0.0", DecimalFormatSymbols.getInstance(locale)).format(0.0)
    return "\u200E" + format.format(rounded)
}

fun formatDoseMl(value: Double, locale: Locale): String =
    DecimalFormat("0.##", DecimalFormatSymbols.getInstance(locale)).format(value)
