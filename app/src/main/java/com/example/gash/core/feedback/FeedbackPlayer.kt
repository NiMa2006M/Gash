package com.example.gash.core.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.gash.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedbackPlayer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    @Volatile var soundEnabled = true
    @Volatile var hapticEnabled = true

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundIds = mutableMapOf<FeedbackType, Int>()
    private val loaded = ConcurrentHashMap.newKeySet<Int>()

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) loaded.add(sampleId)
        }
        soundIds[FeedbackType.Success] = soundPool.load(context, R.raw.fb_success, 1)
        soundIds[FeedbackType.Error] = soundPool.load(context, R.raw.fb_error, 1)
        soundIds[FeedbackType.Warning] = soundPool.load(context, R.raw.fb_warning, 1)
        soundIds[FeedbackType.Complete] = soundPool.load(context, R.raw.fb_complete, 1)
    }

    fun play(type: FeedbackType) {
        if (hapticEnabled) vibrate(type)
        if (soundEnabled) playSound(type)
    }

    private fun playSound(type: FeedbackType) {
        val id = soundIds[type] ?: return
        if (id in loaded) soundPool.play(id, 1f, 1f, 1, 0, 1f)
    }

    private fun vibrate(type: FeedbackType) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val effect = when (type) {
                FeedbackType.Tick -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                FeedbackType.Success -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                FeedbackType.Warning -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                FeedbackType.Error -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK)
                FeedbackType.Complete -> VibrationEffect.createWaveform(PATTERN_COMPLETE, -1)
            }
            v.vibrate(effect)
        } else {
            val pattern = when (type) {
                FeedbackType.Tick -> longArrayOf(0, 15)
                FeedbackType.Success -> longArrayOf(0, 30)
                FeedbackType.Warning -> longArrayOf(0, 80)
                FeedbackType.Error -> longArrayOf(0, 60, 70, 60)
                FeedbackType.Complete -> PATTERN_COMPLETE
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(pattern, -1)
            }
        }
    }

    private companion object {
        val PATTERN_COMPLETE = longArrayOf(0, 40, 60, 40, 60, 120)
    }
}