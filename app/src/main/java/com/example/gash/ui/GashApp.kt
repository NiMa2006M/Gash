package com.example.gash.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gash.core.navigation.GashRoute
import com.example.gash.core.navigation.rootEnterTransition
import com.example.gash.core.navigation.rootExitTransition
import com.example.gash.core.navigation.rootPopEnterTransition
import com.example.gash.core.navigation.rootPopExitTransition
import com.example.gash.feature.account.accountAboutScreen
import com.example.gash.feature.account.accountGeneralInfoScreen
import com.example.gash.feature.account.accountSettingsScreen
import com.example.gash.feature.activation.activationScreen
import com.example.gash.feature.animal.animalDetailScreen
import com.example.gash.feature.census.censusScreen
import com.example.gash.feature.herd.herdDetailScreen
import com.example.gash.feature.home.HomeOperation
import com.example.gash.feature.welcome.welcomeScreen
import com.example.gash.feature.treatment.treatmentScreens
import com.example.gash.feature.vaccination.vaccinationScreen

@Composable
fun GashApp(viewModel: GashAppViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val isActivated by viewModel.isActivated.collectAsStateWithLifecycle()
    var welcomeFinished by rememberSaveable { mutableStateOf(false) }
    var initialNavigationDone by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(
        welcomeFinished,
        isActivated,
        initialNavigationDone
    ) {
        if (
            !initialNavigationDone &&
            welcomeFinished &&
            isActivated != null
        ) {
            val destination = if (isActivated == true) {
                GashRoute.Main
            } else {
                GashRoute.Activation
            }

            navController.navigate(destination) {
                popUpTo<GashRoute.Welcome> {
                    inclusive = true
                }
                launchSingleTop = true
            }

            initialNavigationDone = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = GashRoute.Welcome,
        enterTransition = { rootEnterTransition() },
        exitTransition = { rootExitTransition() },
        popEnterTransition = { rootPopEnterTransition() },
        popExitTransition = { rootPopExitTransition() }
    ) {
        welcomeScreen(onFinished = { welcomeFinished = true })

        activationScreen(
            onActivated = {
                navController.navigate(GashRoute.Main) {
                    popUpTo(GashRoute.Activation) { inclusive = true }
                }
            }
        )

        composable<GashRoute.Main> {
            MainScaffold(
                onNavigateToHerdDetail = { herdId -> navController.navigate(GashRoute.HerdDetail(herdId)) },
                onNavigateToGeneralInfo = { navController.navigate(GashRoute.AccountGeneralInfo) },
                onNavigateToSettings = { navController.navigate(GashRoute.AccountSettings) },
                onNavigateToAbout = { navController.navigate(GashRoute.AccountAbout) },
                onOperationClick = { operation ->
                    when (operation) {
                        HomeOperation.VACCINATION -> navController.navigate(GashRoute.Vaccination)
                        HomeOperation.CENSUS -> navController.navigate(GashRoute.Census)
                        HomeOperation.TREATMENT -> navController.navigate(GashRoute.Treatment)
                        else -> Unit
                    }
                }
            )
        }

        herdDetailScreen(
            onBack = { navController.popBackStack() },
            onAnimalClick = { animalId -> navController.navigate(GashRoute.AnimalDetail(animalId)) }
        )

        animalDetailScreen(onBack = { navController.popBackStack() })

        accountGeneralInfoScreen(onBack = { navController.popBackStack() })
        accountSettingsScreen(onBack = { navController.popBackStack() })
        accountAboutScreen(onBack = { navController.popBackStack() })
        censusScreen(onBack = { navController.popBackStack() })
        vaccinationScreen(
            onBack = { navController.popBackStack() },
            onAnimalClick = { animalId -> navController.navigate(GashRoute.AnimalDetail(animalId)) },
            onNavigateToVaccineSettings = { navController.navigate(GashRoute.AccountSettings) }
        )
        treatmentScreens(
            onBack = { navController.popBackStack() },
            onNavigateToForm = { isGroup -> navController.navigate(GashRoute.TreatmentForm(isGroup)) },
            onNavigateToHistory = { navController.navigate(GashRoute.TreatmentHistory) },
            onAnimalClick = { animalId -> navController.navigate(GashRoute.AnimalDetail(animalId)) }
        )
    }
}