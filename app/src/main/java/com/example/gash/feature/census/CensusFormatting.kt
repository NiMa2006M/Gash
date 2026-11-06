package com.example.gash.feature.census

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import com.example.gash.R
import com.example.gash.domain.model.SurplusReason
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import java.text.NumberFormat
import java.util.Locale

val CensusPresentColor: Color = GashGreen
val CensusAbsentColor: Color = GashDanger_RED
val CensusSurplusColor: Color = GashOrange

fun CensusCategory.color(): Color = when (this) {
    CensusCategory.PRESENT -> CensusPresentColor
    CensusCategory.ABSENT -> CensusAbsentColor
    CensusCategory.SURPLUS -> CensusSurplusColor
}

@StringRes
fun CensusCategory.labelRes(): Int = when (this) {
    CensusCategory.PRESENT -> R.string.census_stat_present
    CensusCategory.ABSENT -> R.string.census_stat_absent
    CensusCategory.SURPLUS -> R.string.census_stat_surplus
}

@StringRes
fun SurplusReason.labelRes(): Int = when (this) {
    SurplusReason.OTHER_HERD -> R.string.census_reason_other_herd
    SurplusReason.NO_HERD -> R.string.census_reason_no_herd
    SurplusReason.UNREGISTERED_TAG -> R.string.census_reason_unregistered
    SurplusReason.EXPIRED -> R.string.census_reason_expired
}

@StringRes
fun CensusListFilter.labelRes(): Int = when (this) {
    CensusListFilter.SCANNED -> R.string.census_filter_scanned
    CensusListFilter.PRESENT -> R.string.census_stat_present
    CensusListFilter.ABSENT -> R.string.census_stat_absent
    CensusListFilter.SURPLUS -> R.string.census_stat_surplus
}

fun formatCount(value: Int, locale: Locale): String =
    NumberFormat.getIntegerInstance(locale).format(value)

@Composable
fun rememberCensusLocale(): Locale = LocalConfiguration.current.locales[0]
