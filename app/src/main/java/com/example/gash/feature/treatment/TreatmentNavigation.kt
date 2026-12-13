package com.example.gash.feature.treatment

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.gash.core.navigation.GashRoute

fun NavGraphBuilder.treatmentScreens(
    onBack: () -> Unit,
    onNavigateToForm: (isGroup: Boolean) -> Unit,
    onNavigateToHistory: () -> Unit,
    onAnimalClick: (Long) -> Unit
) {
    composable<GashRoute.Treatment> {
        TreatmentHubRoute(
            onBack = onBack,
            onGroupClick = { onNavigateToForm(true) },
            onIndividualClick = { onNavigateToForm(false) },
            onHistoryClick = onNavigateToHistory
        )
    }
    composable<GashRoute.TreatmentForm> {
        TreatmentFormRoute(onBack = onBack)
    }
    composable<GashRoute.TreatmentHistory> {
        TreatmentHistoryRoute(onBack = onBack, onAnimalClick = onAnimalClick)
    }
}
