package com.example.gash.feature.census

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.gash.core.navigation.GashRoute

fun NavGraphBuilder.censusScreen(onBack: () -> Unit) {
    composable<GashRoute.Census> {
        CensusRoute(onBack = onBack)
    }
}
