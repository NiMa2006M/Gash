package com.example.gash.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute


private const val SLIDE_MILLIS = 300
private const val PARALLAX_DIVISOR = 4

private const val FADE_OUT_MILLIS = 90
private const val FADE_IN_MILLIS = 210

private const val TAB_FADE_OUT_MILLIS = 70
private const val TAB_FADE_IN_MILLIS = 130

private val slideSpec = tween<IntOffset>(durationMillis = SLIDE_MILLIS, easing = FastOutSlowInEasing)

private fun fadeThroughIn(delayMillis: Int = FADE_OUT_MILLIS, durationMillis: Int = FADE_IN_MILLIS): EnterTransition =
    fadeIn(tween(durationMillis, delayMillis = delayMillis, easing = LinearOutSlowInEasing))

private fun fadeThroughOut(durationMillis: Int = FADE_OUT_MILLIS): ExitTransition =
    fadeOut(tween(durationMillis, easing = FastOutLinearInEasing))


val TabEnterTransition: EnterTransition =
    fadeThroughIn(delayMillis = TAB_FADE_OUT_MILLIS, durationMillis = TAB_FADE_IN_MILLIS)

val TabExitTransition: ExitTransition = fadeThroughOut(durationMillis = TAB_FADE_OUT_MILLIS)

private fun NavBackStackEntry.isFadeOnlyDestination(): Boolean =
    destination.hasRoute<GashRoute.Welcome>() || destination.hasRoute<GashRoute.Activation>()

private fun AnimatedContentTransitionScope<NavBackStackEntry>.usesFade(): Boolean =
    initialState.isFadeOnlyDestination() || targetState.isFadeOnlyDestination()

fun AnimatedContentTransitionScope<NavBackStackEntry>.rootEnterTransition(): EnterTransition =
    if (usesFade()) fadeThroughIn()
    else slideIntoContainer(towards = SlideDirection.Start, animationSpec = slideSpec)

fun AnimatedContentTransitionScope<NavBackStackEntry>.rootExitTransition(): ExitTransition =
    if (usesFade()) fadeThroughOut()
    else slideOutOfContainer(
        towards = SlideDirection.Start,
        animationSpec = slideSpec,
        targetOffset = { it / PARALLAX_DIVISOR }
    )

fun AnimatedContentTransitionScope<NavBackStackEntry>.rootPopEnterTransition(): EnterTransition =
    if (usesFade()) fadeThroughIn()
    else slideIntoContainer(
        towards = SlideDirection.End,
        animationSpec = slideSpec,
        initialOffset = { it / PARALLAX_DIVISOR }
    )

fun AnimatedContentTransitionScope<NavBackStackEntry>.rootPopExitTransition(): ExitTransition =
    if (usesFade()) fadeThroughOut()
    else slideOutOfContainer(towards = SlideDirection.End, animationSpec = slideSpec)