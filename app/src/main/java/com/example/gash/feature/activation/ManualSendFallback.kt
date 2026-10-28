package com.example.gash.feature.activation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextSecondary
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * Shown when the SMS could not be sent. Lets the user copy the exact message text
 * and deliver it to us another way. [onContinue] (optional) moves on to code entry.
 */
@Composable
fun ManualSendFallback(
    messageText: String,
    modifier: Modifier = Modifier,
    onContinue: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var copied by remember(messageText) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000.milliseconds)
            copied = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(GashOrange.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = stringResource(R.string.activation_manual_hint),
            fontSize = 13.sp
        )

        Spacer(Modifier.height(8.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = messageText,
                modifier = Modifier.fillMaxWidth(),
                color = GashTextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Start
            )
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                copyToClipboard(context, messageText)
                copied = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    if (copied) R.string.activation_manual_copied else R.string.activation_manual_copy
                )
            )
        }

        if (onContinue != null) {
            TextButton(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.activation_manual_continue))
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("activation_request", text))
}