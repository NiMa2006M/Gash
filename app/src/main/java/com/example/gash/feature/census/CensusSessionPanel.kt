package com.example.gash.feature.census

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CensusSessionPanel(state: CensusUiState, actions: CensusActions) {
    val locale = rememberCensusLocale()
    val counting = state.phase == CensusPhase.COUNTING
    val starting = state.phase == CensusPhase.STARTING

    Column(modifier = Modifier.fillMaxSize()) {
        CensusHeader(
            title = stringResource(R.string.census_title),
            subtitle = stringResource(R.string.census_header_subtitle, state.herdName),
            onBack = actions.onBack
        ) {
            CensusConnectionChip(connection = state.connection, onClick = actions.onConnectionClick)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PulseOrb(
                active = counting,
                startedAt = state.operation?.deviceStartedAt,
                locale = locale
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = stringResource(
                    when {
                        starting -> R.string.census_starting
                        counting -> R.string.census_counting_title
                        else -> R.string.census_ready_title
                    }
                ),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GashTextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    if (counting) R.string.census_counting_desc else R.string.census_ready_desc
                ),
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = GashTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoChip(text = state.herdName)
                InfoChip(
                    text = stringResource(
                        R.string.census_chip_expected,
                        formatCount(state.expectedCount, locale)
                    )
                )
            }

            Spacer(Modifier.height(26.dp))

            TipCard(text = stringResource(R.string.census_tip_result_after_finish))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val enabled = when (state.phase) {
                CensusPhase.READY -> state.isConnected && !state.isBusy
                CensusPhase.COUNTING -> true
                else -> false
            }
            Button(
                onClick = if (counting) actions.onStopClick else actions.onStartClick,
                enabled = enabled,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (counting) GashDanger_RED else GashGreen,
                    contentColor = Color.White,
                    disabledContainerColor = GashGreen.copy(alpha = 0.35f),
                    disabledContentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                if (starting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = stringResource(
                            if (counting) R.string.census_btn_stop else R.string.census_btn_start
                        ),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            TextButton(onClick = actions.onCancelClick, enabled = !starting) {
                Text(
                    text = stringResource(R.string.census_btn_cancel),
                    color = GashTextSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun PulseOrb(active: Boolean, startedAt: Long?, locale: Locale) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "pulsePhase"
    )

    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(active, startedAt) {
        while (active && startedAt != null) {
            now = System.currentTimeMillis()
            delay(1_000.milliseconds)
        }
    }

    Box(modifier = Modifier.size(240.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxRadius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            if (active) {
                for (i in 0..2) {
                    val p = (phase + i / 3f) % 1f
                    drawCircle(
                        color = GashGreen.copy(alpha = (1f - p) * 0.30f),
                        radius = maxRadius * (0.55f + 0.45f * p),
                        center = center
                    )
                }
            } else {
                drawCircle(GashGreen.copy(alpha = 0.10f), radius = maxRadius * 0.95f, center = center)
                drawCircle(GashGreen.copy(alpha = 0.14f), radius = maxRadius * 0.78f, center = center)
            }
        }

        Box(
            modifier = Modifier
                .size(132.dp)
                .background(
                    Brush.linearGradient(listOf(GashGreen, GashGreen.copy(alpha = 0.78f))),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (active && startedAt != null) {
                val seconds = ((now - startedAt) / 1_000L).coerceAtLeast(0L)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(
                            locale, "%02d:%02d:%02d",
                            seconds / 3600, (seconds % 3600) / 60, seconds % 60
                        ),
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.census_elapsed_label),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        color = GashTextPrimary,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(GashBackground_GRAY)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    )
}

@Composable
private fun TipCard(text: String) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GashGreen.copy(alpha = 0.09f))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = GashGreen,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(text = text, fontSize = 13.sp, lineHeight = 21.sp, color = GashTextPrimary)
    }
}
