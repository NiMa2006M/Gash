package com.example.gash.core.sms

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.example.gash.domain.error.DomainError
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

class AndroidSmsSender @Inject constructor(
    @ApplicationContext private val context: Context
) : SmsSender {

    override suspend fun send(to: String, body: String): Result<Unit> {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.failure(DomainError.SmsPermissionDenied)
        }
        return try {
            withTimeout(SEND_TIMEOUT_MS.milliseconds) { dispatch(to, body) }
        } catch (e: TimeoutCancellationException) {
            Result.failure(DomainError.SmsSendFailed(e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(DomainError.SmsSendFailed(e))
        }
    }

    private suspend fun dispatch(to: String, body: String): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            val manager = smsManager()
            if (manager == null) {
                cont.resume(Result.failure(DomainError.SmsUnavailable))
                return@suspendCancellableCoroutine
            }

            val parts = manager.divideMessage(body)
            val action = "${context.packageName}.SMS_SENT.${UUID.randomUUID()}"
            var remaining = parts.size

            val receiver = object : BroadcastReceiver() {
                override fun onReceive(c: Context, intent: Intent) {
                    if (!cont.isActive) return
                    if (resultCode != Activity.RESULT_OK) {
                        runCatching { context.unregisterReceiver(this) }
                        cont.resume(
                            Result.failure(DomainError.SmsSendFailed(IllegalStateException("SMS result code $resultCode")))
                        )
                        return
                    }
                    remaining--
                    if (remaining == 0) {
                        runCatching { context.unregisterReceiver(this) }
                        cont.resume(Result.success(Unit))
                    }
                }
            }

            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(action),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            cont.invokeOnCancellation { runCatching { context.unregisterReceiver(receiver) } }

            try {
                val sentIntents = ArrayList<PendingIntent>(
                    parts.indices.map { index ->
                        PendingIntent.getBroadcast(
                            context,
                            index,
                            Intent(action).setPackage(context.packageName),
                            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT
                        )
                    }
                )
                manager.sendMultipartTextMessage(to, null, parts, sentIntents, null)
            } catch (e: Exception) {
                runCatching { context.unregisterReceiver(receiver) }
                if (cont.isActive) cont.resume(Result.failure(DomainError.SmsSendFailed(e)))
            }
        }

    private fun smsManager(): SmsManager? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }

    private companion object {
        const val SEND_TIMEOUT_MS = 30_000L
    }
}