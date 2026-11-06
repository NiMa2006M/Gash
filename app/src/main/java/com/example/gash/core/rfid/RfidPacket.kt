package com.example.gash.core.rfid

data class RfidPacket(
    val header: String,
    val tagCode: String,
    val extra: String,
    val va: Int?,
    val vi: Int?
) {
    val batteryVoltage: Float? get() = vi?.let { it / 100f }

    val batteryPercent: Int? get() = batteryVoltage?.let { RfidBattery.percentFor(it) }
}

object RfidBattery {
    const val EMPTY_VOLT = 9.8f
    const val FULL_VOLT = 12.4f

    fun percentFor(voltage: Float): Int {
        val fraction = (voltage - EMPTY_VOLT) / (FULL_VOLT - EMPTY_VOLT)
        return (fraction * 100f).coerceIn(0f, 100f).toInt()
    }
}
