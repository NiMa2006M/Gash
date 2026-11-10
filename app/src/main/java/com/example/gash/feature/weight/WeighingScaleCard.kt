package com.example.gash.feature.weight

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.weighing.WeighingEngine
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange

@Composable
fun WeighingScaleCard(state: WeighingUiState, modifier: Modifier = Modifier) {
    val locale = rememberWeighingLocale()
    val shape = RoundedCornerShape(28.dp)
    val dark = remember { lerp(GashGreen, Color.Black, 0.32f) }

    val done = state.stage == WeighingEngine.Stage.DONE && state.finalWeightKg != null
    val shownWeight: Double? = when {
        done -> state.finalWeightKg
        state.isScaleConnected -> state.liveWeightKg?.toDouble()
        else -> null
    }

    // وقتی وزن نهایی ثبت شد، عدد با یک جهش کوتاه نشان داده می‌شود.
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(state.finalWeightKg) {
        if (state.finalWeightKg != null) {
            pulse.snapTo(1.12f)
            pulse.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 380f))
        }
    }
    val progress by animateFloatAsState(state.collectProgress, label = "collect")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(listOf(GashGreen, dark)))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = 0.07f), size.minDimension * 0.7f, Offset(size.width * 0.05f, -size.height * 0.1f))
            drawCircle(Color.White.copy(alpha = 0.05f), size.minDimension * 0.5f, Offset(size.width * 0.95f, size.height * 1.0f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StageBadge(state)

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center) {
                Text(
                    text = shownWeight?.let { formatWeight(it, locale, decimals = if (done) 2 else 1) } ?: "— — —",
                    color = Color.White,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.graphicsLayer {
                        scaleX = pulse.value
                        scaleY = pulse.value
                    }
                )
                if (shownWeight != null) {
                    Text(
                        text = stringResource(R.string.weighing_unit_kg),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 15.sp,
                        modifier = Modifier.padding(start = 8.dp, bottom = 14.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (state.stage == WeighingEngine.Stage.COLLECTING) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.22f)
                )
            } else {
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun StageBadge(state: WeighingUiState) {
    val locale = rememberWeighingLocale()
    val text = when {
        !state.isScaleConnected -> stringResource(R.string.weighing_stage_scale_offline)
        state.isRemeasuring && state.stage == WeighingEngine.Stage.IDLE ->
            stringResource(R.string.weighing_stage_remeasure_wait)
        else -> when (state.stage) {
            WeighingEngine.Stage.IDLE -> stringResource(R.string.weighing_stage_idle)
            WeighingEngine.Stage.WAITING_ID -> state.tagCountdown?.let {
                stringResource(R.string.weighing_stage_waiting_id_countdown, formatWeightCount(it, locale))
            } ?: stringResource(R.string.weighing_stage_waiting_id)
            WeighingEngine.Stage.COLLECTING -> stringResource(R.string.weighing_stage_collecting)
            WeighingEngine.Stage.DONE -> stringResource(R.string.weighing_stage_done)
        }
    }
    val accent = when {
        !state.isScaleConnected -> GashOrange
        state.stage == WeighingEngine.Stage.DONE -> Color.White
        else -> Color.White.copy(alpha = 0.9f)
    }

    Text(
        text = text,
        color = if (state.stage == WeighingEngine.Stage.DONE && state.isScaleConnected) GashGreen else accent,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (state.stage == WeighingEngine.Stage.DONE && state.isScaleConnected) Color.White
                else Color.White.copy(alpha = 0.16f)
            )
            .padding(horizontal = 16.dp, vertical = 6.dp)
    )
}
