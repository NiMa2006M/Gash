package com.example.gash.core.sms

data class ActivationSmsMessage(
    val deviceId: String,
    val nonce: String,
    val phoneNumber: String,
    val farmId: String,
    val farmName: String
)

object ActivationSmsFormat {

    private const val SEPARATOR = '|'
    private const val PREFIX = "GASH"
    private const val VERSION = "v2"
    private const val TYPE = "ACT"

    private const val KEY_DEVICE = "dev"
    private const val KEY_NONCE = "nc"
    private const val KEY_PHONE = "ph"
    private const val KEY_FARM_ID = "fid"
    private const val KEY_NAME = "nm"

    fun encode(message: ActivationSmsMessage): String = listOf(
        PREFIX,
        VERSION,
        TYPE,
        "$KEY_DEVICE=${sanitize(message.deviceId)}",
        "$KEY_NONCE=${sanitize(message.nonce)}",
        "$KEY_PHONE=${sanitize(message.phoneNumber)}",
        "$KEY_FARM_ID=${sanitize(message.farmId)}",
        "$KEY_NAME=${sanitize(message.farmName)}"
    ).joinToString(SEPARATOR.toString())

    fun decode(text: String): ActivationSmsMessage? {
        val parts = text.trim().split(SEPARATOR)
        if (parts.size != 8) return null
        if (parts[0] != PREFIX || parts[1] != VERSION || parts[2] != TYPE) return null

        val device = parts[3].valueOf(KEY_DEVICE) ?: return null
        val nonce = parts[4].valueOf(KEY_NONCE) ?: return null
        val phone = parts[5].valueOf(KEY_PHONE) ?: return null
        val farmId = parts[6].valueOf(KEY_FARM_ID) ?: return null
        val name = parts[7].valueOf(KEY_NAME) ?: return null
        return ActivationSmsMessage(device, nonce, phone, farmId, name)
    }

    fun sanitize(value: String): String =
        value.replace(SEPARATOR, ' ')
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun String.valueOf(key: String): String? =
        if (startsWith("$key=")) substring(key.length + 1) else null
}