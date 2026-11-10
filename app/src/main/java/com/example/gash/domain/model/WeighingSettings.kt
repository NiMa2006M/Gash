package com.example.gash.domain.model

import kotlin.math.roundToInt


data class WeighingSettings(
    val minAnimalWeightKg: Float = 3f,
    val toleranceKg: Float = 4f,
    val averageSeconds: Float = 2f,
    val samplesPerSecond: Float = 10f,
    val tagWaitSeconds: Int = 5,
    val recentRecordsCount: Int = 4,
    val rfidEnabled: Boolean = true,
    val rfidReader: RfidReaderType = RfidReaderType.GAASH,
    val scaleLastOctet: Int = 100,
    val rfidLastOctet: Int = 110,
    val scalePort: Int = 3313,
    val rfidPort: Int = 3313
) {
    val windowSize: Int
        get() = (averageSeconds * samplesPerSecond).roundToInt().coerceIn(MIN_WINDOW, MAX_WINDOW)

    fun sanitized(): WeighingSettings = copy(
        minAnimalWeightKg = minAnimalWeightKg.coerceIn(0.5f, 500f),
        toleranceKg = toleranceKg.coerceIn(0.1f, 100f),
        averageSeconds = averageSeconds.coerceIn(0.5f, 10f),
        samplesPerSecond = samplesPerSecond.coerceIn(1f, 100f),
        tagWaitSeconds = tagWaitSeconds.coerceIn(0, 60),
        recentRecordsCount = recentRecordsCount.coerceIn(1, 20),
        scaleLastOctet = scaleLastOctet.coerceIn(1, 254),
        rfidLastOctet = rfidLastOctet.coerceIn(1, 254),
        scalePort = scalePort.coerceIn(1, 65535),
        rfidPort = rfidPort.coerceIn(1, 65535)
    )

    companion object {
        const val MIN_WINDOW = 2
        const val MAX_WINDOW = 500
        val DEFAULT = WeighingSettings()
    }
}
