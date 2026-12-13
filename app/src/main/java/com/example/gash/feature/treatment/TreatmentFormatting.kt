package com.example.gash.feature.treatment

import androidx.annotation.StringRes
import com.example.gash.R
import com.example.gash.domain.model.TreatmentKind

@StringRes
fun TreatmentKind.labelRes(): Int = when (this) {
    TreatmentKind.INDIVIDUAL -> R.string.treatment_kind_individual
    TreatmentKind.GROUP -> R.string.treatment_kind_group
}
