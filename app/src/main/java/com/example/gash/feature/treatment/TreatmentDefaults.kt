package com.example.gash.feature.treatment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.example.gash.R
import com.example.gash.domain.model.DiseaseSeed
import com.example.gash.domain.model.TreatmentSeed

@Composable
fun rememberTreatmentSeeds(): List<DiseaseSeed> {
    val pneumonia = stringResource(R.string.treatment_seed_disease_pneumonia)
    val mastitis = stringResource(R.string.treatment_seed_disease_mastitis)
    val footRot = stringResource(R.string.treatment_seed_disease_foot_rot)
    val diarrhea = stringResource(R.string.treatment_seed_disease_diarrhea)
    val bloat = stringResource(R.string.treatment_seed_disease_bloat)
    val internalParasites = stringResource(R.string.treatment_seed_disease_internal_parasites)
    val externalParasites = stringResource(R.string.treatment_seed_disease_external_parasites)
    val pinkEye = stringResource(R.string.treatment_seed_disease_pink_eye)
    val enterotoxemia = stringResource(R.string.treatment_seed_disease_enterotoxemia)

    val oxytetracycline = stringResource(R.string.treatment_seed_drug_oxytetracycline)
    val penStrep = stringResource(R.string.treatment_seed_drug_pen_strep)
    val intramammary = stringResource(R.string.treatment_seed_drug_intramammary)
    val zincFootbath = stringResource(R.string.treatment_seed_drug_zinc_footbath)
    val ors = stringResource(R.string.treatment_seed_drug_ors)
    val simethicone = stringResource(R.string.treatment_seed_drug_simethicone)
    val albendazole = stringResource(R.string.treatment_seed_drug_albendazole)
    val ivermectin = stringResource(R.string.treatment_seed_drug_ivermectin)
    val eyeOintment = stringResource(R.string.treatment_seed_drug_eye_ointment)
    val antitoxin = stringResource(R.string.treatment_seed_drug_antitoxin)

    return remember(
        pneumonia, mastitis, footRot, diarrhea, bloat, internalParasites, externalParasites, pinkEye,
        enterotoxemia, oxytetracycline, penStrep, intramammary, zincFootbath, ors, simethicone,
        albendazole, ivermectin, eyeOintment, antitoxin
    ) {
        listOf(
            DiseaseSeed(pneumonia, listOf(TreatmentSeed(oxytetracycline), TreatmentSeed(penStrep))),
            DiseaseSeed(mastitis, listOf(TreatmentSeed(intramammary), TreatmentSeed(oxytetracycline))),
            DiseaseSeed(footRot, listOf(TreatmentSeed(zincFootbath), TreatmentSeed(oxytetracycline))),
            DiseaseSeed(diarrhea, listOf(TreatmentSeed(ors), TreatmentSeed(oxytetracycline))),
            DiseaseSeed(bloat, listOf(TreatmentSeed(simethicone))),
            DiseaseSeed(internalParasites, listOf(TreatmentSeed(albendazole), TreatmentSeed(ivermectin))),
            DiseaseSeed(externalParasites, listOf(TreatmentSeed(ivermectin))),
            DiseaseSeed(pinkEye, listOf(TreatmentSeed(eyeOintment))),
            DiseaseSeed(enterotoxemia, listOf(TreatmentSeed(antitoxin)))
        )
    }
}