package com.example.gash.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gash.R
import com.example.gash.core.navigation.GashRoute
import com.example.gash.core.navigation.TabEnterTransition
import com.example.gash.core.navigation.TabExitTransition
import com.example.gash.feature.account.accountScreen
import com.example.gash.feature.filetransfer.fileTransferScreen
import com.example.gash.feature.home.HomeOperation
import com.example.gash.feature.home.homeScreen
import com.example.gash.ui.theme.GashOrange

@Composable
fun MainScaffold(
    onNavigateToHerdDetail: (Long) -> Unit,
    onNavigateToGeneralInfo: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onOperationClick: (HomeOperation) -> Unit
) {
    val navController = rememberNavController()
    var bottomBarHidden by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedVisibility(
                visible = !bottomBarHidden,
                enter = expandVertically(tween(350, easing = FastOutSlowInEasing), expandFrom = Alignment.Top) + fadeIn(tween(350)),
                exit = shrinkVertically(tween(350, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(150))
            ) {
                MainBottomBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,

            startDestination = GashRoute.Home,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
            enterTransition = { TabEnterTransition },
            exitTransition = { TabExitTransition },
            popEnterTransition = { TabEnterTransition },
            popExitTransition = { TabExitTransition }
        ) {
            homeScreen(
                onNavigateToHerdDetail = onNavigateToHerdDetail,
                onOperationClick = onOperationClick,
                onProfileClick = onNavigateToGeneralInfo,
                onWeighingLockChange = { bottomBarHidden = it }
            )
            accountScreen(
                onNavigateToGeneralInfo = onNavigateToGeneralInfo,
                onNavigateToSettings = onNavigateToSettings,
                onNavigateToAbout = onNavigateToAbout,
                onNavigateHome = {
                    navController.navigateToMainDestination(GashRoute.Home)
                }
            )
            fileTransferScreen()
        }
    }
}
@Composable
private fun MainBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = GashOrange,
        selectedTextColor = GashOrange,
        indicatorColor = Color.Transparent
    )

    NavigationBar {
        NavigationBarItem(
            selected = currentDestination.isRoute<GashRoute.Home>(),
            onClick = { navController.navigateToMainDestination(GashRoute.Home) },
            icon = { Icon(painter = painterResource(R.drawable.icon_home), contentDescription = null) },
            label = { Text(stringResource(R.string.bottom_nav_operations)) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = currentDestination.isRoute<GashRoute.Account>(),
            onClick = { navController.navigateToMainDestination(GashRoute.Account) },
            icon = { Icon(painter = painterResource(R.drawable.icon_account_circle), contentDescription = null) },
            label = { Text(stringResource(R.string.bottom_nav_account)) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = currentDestination.isRoute<GashRoute.FileTransfer>(),
            onClick = { navController.navigateToMainDestination(GashRoute.FileTransfer) },
            icon = { Icon(painter = painterResource(R.drawable.icon_share), contentDescription = null) },
            label = { Text(stringResource(R.string.bottom_nav_file_transfer)) },
            colors = itemColors
        )
    }
}

private inline fun <reified T : Any> NavDestination?.isRoute(): Boolean =
    this?.hierarchy?.any { it.hasRoute(T::class) } == true


private fun NavHostController.navigateToMainDestination(route: GashRoute) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}