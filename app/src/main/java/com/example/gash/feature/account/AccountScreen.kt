package com.example.gash.feature.account

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.R
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashError_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextSecondary
import com.example.gash.ui.theme.GashText_DARKGREEN

@Composable
fun AccountScreen(
    onNavigateToGeneralInfo: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateHome: () -> Unit,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val farmName by viewModel.farmName.collectAsStateWithLifecycle()
    val profileImagePath by viewModel.profileImagePath.collectAsStateWithLifecycle()

    var isMenuExpanded by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GashGreen)
    ) {
        AccountHeader(
            farmName = farmName.orEmpty(),
            profileImagePath = profileImagePath,
            deviceReferenceCode = viewModel.deviceReferenceCode,
            onAvatarClick = onNavigateToGeneralInfo,
            isMenuExpanded = isMenuExpanded,
            onMenuClick = { isMenuExpanded = true },
            onDismissMenu = { isMenuExpanded = false },
            onLogout = {
                isMenuExpanded = false
                showLogoutConfirmation = true
            },
            onBackgroundClick = {
                showLogoutConfirmation = false
            },
            showMenu = !showLogoutConfirmation
        )

        Surface(
            modifier = Modifier
                .fillMaxSize(),
            shape = RoundedCornerShape(
                topStart = 32.dp,
                topEnd = 32.dp
            ),
            color = Color.White
        ) {
            AnimatedContent(
                targetState = showLogoutConfirmation,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (targetState) {
                        (
                            slideInVertically(
                                initialOffsetY = { fullHeight -> fullHeight },
                                animationSpec = tween(400)
                            ) + fadeIn(
                                animationSpec = tween(350)
                            )
                        ) togetherWith (
                            slideOutVertically(
                                targetOffsetY = { fullHeight -> -fullHeight / 5 },
                                animationSpec = tween(250)
                            ) + fadeOut(
                                animationSpec = tween(200)
                            )
                        )
                    } else {
                        (
                            slideInVertically(
                                initialOffsetY = { fullHeight -> -fullHeight / 5 },
                                animationSpec = tween(250)
                            ) + fadeIn(
                                animationSpec = tween(250)
                            )
                        ) togetherWith (
                            slideOutVertically(
                                targetOffsetY = { fullHeight -> fullHeight },
                                animationSpec = tween(300)
                            ) + fadeOut(
                                animationSpec = tween(250)
                            )
                        )
                    }
                },
                label = "account_logout_transition"
            ) { showLogout ->

                if (showLogout) {

                    LogoutConfirmationContent(
                        onLogout = {
                            viewModel.onLogout()
                        },
                        onBackHome = {
                            showLogoutConfirmation = false
                            onNavigateHome()
                        },
                        onBackgroundClick = {
                            showLogoutConfirmation = false
                        }
                    )

                } else {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            bottom = 24.dp,
                            top = 16.dp
                        )
                    ) {
                        item {
                            AccountSectionTitle(
                                title = stringResource(R.string.account_general_info)
                            )
                        }

                        item {
                            AccountSectionCard {
                                AccountMenuItem(
                                    icon = Icons.Default.Person,
                                    painter = painterResource(R.drawable.icon_general_info),
                                    title = stringResource(R.string.account_general_info),
                                    subtitle = stringResource(R.string.account_general_info_dec),
                                    onClick = onNavigateToGeneralInfo
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        item {
                            AccountSectionTitle(
                                title = stringResource(R.string.account_settings)
                            )
                        }

                        item {
                            AccountSectionCard {
                                AccountMenuItem(
                                    icon = Icons.Default.Settings,
                                    painter = painterResource(R.drawable.icon_setting),
                                    title = stringResource(R.string.account_settings),
                                    subtitle = stringResource(R.string.account_settings_dec),
                                    onClick = onNavigateToSettings
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        item {
                            AccountSectionTitle(
                                title = stringResource(R.string.account_about)
                            )
                        }

                        item {
                            AccountSectionCard {
                                AccountMenuItem(
                                    icon = Icons.Default.Info,
                                    painter = null,
                                    title = stringResource(R.string.account_about),
                                    subtitle = stringResource(R.string.account_about_dec),
                                    onClick = onNavigateToAbout
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



@Composable
private fun LogoutConfirmationContent(
    onLogout: () -> Unit,
    onBackHome: () -> Unit,
    onBackgroundClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .clickable(
                interactionSource = remember {
                    androidx.compose.foundation.interaction.MutableInteractionSource()
                },
                indication = null
            ) {
                onBackgroundClick()
            }
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Image(
            painter = painterResource(R.drawable.gash_activation_lamb_crying),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.account_logout_confirm_title),
            color = GashText_DARKGREEN,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.account_logout_confirm_message),
            color = GashTextSecondary,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(56.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.5.dp,
                color = GashError_RED
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = GashError_RED
            )
        ) {
            Text(
                text = stringResource(R.string.account_logout_confirm_button),
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBackHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GashOrange,
                contentColor = Color.White
            )
        ) {
            Text(
                text = stringResource(R.string.account_logout_back_home),
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}