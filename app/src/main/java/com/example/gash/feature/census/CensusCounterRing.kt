package com.example.gash.feature.census

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary


@Composable
fun CensusCounterRing(
    scanned: Int,
    present: Int,
    surplus: Int,
    absent: Int,
    modifier: Modifier = Modifier
) {
    val locale = rememberCensusLocale()
    val total = (present + surplus + absent).coerceAtLeast(1)

    val presentFraction by animateFloatAsState(present.toFloat() / total, label = "present")
    val surplusFraction by animateFloatAsState(surplus.toFloat() / total, label = "surplus")
    val absentFraction by animateFloatAsState(absent.toFloat() / total, label = "absent")

    val pulse = remember { Animatable(1f) }
    LaunchedEffect(scanned) {
        if (scanned > 0) {
            pulse.snapTo(1.14f)
            pulse.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 380f))
        }
    }

    Box(modifier = modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = size.minDimension * 0.07f
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            val style = Stroke(width = strokeWidth)

            drawArc(
                color = GashBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = style
            )

            val presentSweep = presentFraction * 360f
            val surplusSweep = surplusFraction * 360f
            val absentSweep = absentFraction * 360f

            if (absentSweep > 0f) {
                drawArc(
                    color = CensusAbsentColor.copy(alpha = 0.35f),
                    startAngle = -90f + presentSweep + surplusSweep,
                    sweepAngle = absentSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = style
                )
            }
            if (presentSweep > 0f) {
                drawArc(
                    color = CensusPresentColor,
                    startAngle = -90f,
                    sweepAngle = presentSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = style
                )
            }
            if (surplusSweep > 0f) {
                drawArc(
                    color = CensusSurplusColor,
                    startAngle = -90f + presentSweep,
                    sweepAngle = surplusSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = style
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatCount(scanned, locale),
                fontSize = 78.sp,
                fontWeight = FontWeight.Bold,
                color = GashTextPrimary,
                modifier = Modifier.graphicsLayer {
                    scaleX = pulse.value
                    scaleY = pulse.value
                }
            )
            Text(
                text = stringResource(R.string.census_scanned_label),
                fontSize = 14.sp,
                color = GashTextSecondary
            )
        }
    }
}
