package com.example.gash.feature.census

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.domain.model.CensusMode
import com.example.gash.ui.theme.GashBackground_WHITE
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

private enum class StepStatus { DONE, ACTIVE, PENDING }

@Composable
fun CensusFetchPanel(state: CensusUiState) {
    val locale = rememberCensusLocale()
    val stages = buildList {
        if (state.mode == CensusMode.NEW) add(FetchStage.STOPPING)
        add(FetchStage.DOWNLOADING)
        add(FetchStage.ANALYZING)
        add(FetchStage.SAVING)
    }
    val activeIndex = stages.indexOf(state.fetchStage).coerceAtLeast(0)

    Column(modifier = Modifier.fillMaxSize()) {
        CensusHeader(
            title = stringResource(R.string.census_fetch_title),
            subtitle = stringResource(R.string.census_header_subtitle, state.herdName),
            onBack = {},
            showBack = false
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = GashGreen,
                trackColor = GashGreen.copy(alpha = 0.15f)
            )

            val shape = RoundedCornerShape(22.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, shape)
                    .clip(shape)
                    .background(GashBackground_WHITE)
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                stages.forEachIndexed { index, stage ->
                    val status = when {
                        index < activeIndex -> StepStatus.DONE
                        index == activeIndex -> StepStatus.ACTIVE
                        else -> StepStatus.PENDING
                    }
                    val subtitle = when {
                        status != StepStatus.ACTIVE -> null
                        stage == FetchStage.DOWNLOADING && state.receivedChars > 0 ->
                            stringResource(R.string.census_step_download_progress, formatCount(state.receivedChars, locale))
                        stage == FetchStage.SAVING && state.saveTotal > 0 ->
                            stringResource(
                                R.string.census_step_save_progress,
                                formatCount(state.saveDone, locale),
                                formatCount(state.saveTotal, locale)
                            )
                        else -> null
                    }
                    StepRow(
                        number = formatCount(index + 1, locale),
                        title = stringResource(stage.titleRes()),
                        subtitle = subtitle,
                        status = status,
                        isLast = index == stages.lastIndex
                    )
                }
            }

            Text(
                text = stringResource(R.string.census_fetch_hint),
                fontSize = 13.sp,
                color = GashTextSecondary,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun FetchStage.titleRes(): Int = when (this) {
    FetchStage.STOPPING -> R.string.census_step_stop
    FetchStage.DOWNLOADING -> R.string.census_step_download
    FetchStage.ANALYZING -> R.string.census_step_analyze
    FetchStage.SAVING -> R.string.census_step_save
}

@Composable
private fun StepRow(
    number: String,
    title: String,
    subtitle: String?,
    status: StepStatus,
    isLast: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                when (status) {
                    StepStatus.DONE -> Box(
                        modifier = Modifier.size(34.dp).background(GashGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    StepStatus.ACTIVE -> CircularProgressIndicator(
                        modifier = Modifier.size(34.dp),
                        color = GashGreen,
                        strokeWidth = 3.dp
                    )
                    StepStatus.PENDING -> Box(
                        modifier = Modifier.size(34.dp).border(1.5.dp, GashBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = number, fontSize = 13.sp, color = GashTextSecondary)
                    }
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(26.dp)
                        .background(if (status == StepStatus.DONE) GashGreen else GashBorder)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.padding(top = 6.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = if (status == StepStatus.ACTIVE) FontWeight.Bold else FontWeight.Medium,
                color = if (status == StepStatus.PENDING) GashTextSecondary else GashTextPrimary
            )
            if (subtitle != null) {
                Text(text = subtitle, fontSize = 12.sp, color = GashGreen)
            }
        }
    }
}
