package com.example.gash.feature.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gash.R
import com.example.gash.feature.herd.HerdManagementScreen
import com.example.gash.feature.weight.WeightScreen
import com.example.gash.ui.theme.GashDanger_RED
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateToHerdDetail: (Long) -> Unit,
    onOperationClick: (HomeOperation) -> Unit,
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit,
    onWeighingLockChange: (Boolean) -> Unit = {}
) {
    val pagerState = rememberPagerState(initialPage = HomePage.OPERATIONS.ordinal) { HomePage.entries.size }
    val scope = rememberCoroutineScope()
    val currentPage = HomePage.entries[pagerState.currentPage]

    fun scrollTo(page: HomePage) {
        scope.launch { pagerState.animateScrollToPage(page.ordinal) }
    }

    var weighingSessionActive by rememberSaveable { mutableStateOf(false) }
    var showExitConfirm by rememberSaveable { mutableStateOf(false) }

    val locked = weighingSessionActive && currentPage == HomePage.WEIGHT

    LaunchedEffect(locked) { onWeighingLockChange(locked) }

    BackHandler(enabled = currentPage != HomePage.OPERATIONS) {
        if (locked) showExitConfirm = true else scrollTo(HomePage.OPERATIONS)
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(stringResource(R.string.weighing_exit_title)) },
            text = { Text(stringResource(R.string.weighing_exit_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    scrollTo(HomePage.OPERATIONS)
                }) {
                    Text(stringResource(R.string.weighing_exit_confirm), color = GashDanger_RED)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text(stringResource(R.string.weighing_exit_stay))
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        HomeHeader(
            uiState = uiState,
            currentPage = currentPage,
            onPageSelected = { scrollTo(it) },
            onProfileClick = onProfileClick,
            collapsed = locked
        )

        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !locked,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            when (HomePage.entries[pageIndex]) {
                HomePage.WEIGHT -> WeightScreen(
                    isActive = currentPage == HomePage.WEIGHT,
                    onSessionActiveChange = { weighingSessionActive = it }
                )
                HomePage.OPERATIONS -> HomeOperationsPage(onOperationClick = onOperationClick)
                HomePage.HERD_MANAGEMENT -> HerdManagementScreen(onHerdClick = onNavigateToHerdDetail)
            }
        }
    }
}

@Composable
private fun HomeOperationsPage(onOperationClick: (HomeOperation) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HomeOperationsGrid(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            onOperationClick = onOperationClick
        )
    }
}