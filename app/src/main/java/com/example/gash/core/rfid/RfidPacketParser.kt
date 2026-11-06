package com.example.gash.core.rfid

object RfidPacketParser {

    private val vaRegex = Regex("""Va:(\d+)""")
    private val viRegex = Regex("""Vi:(\d+)""")

    private const val STATUS_START = 5
    private const val STATUS_END = 7
    private const val TAG_START = 8
    private const val TAG_END = 23

    fun parse(raw: String): RfidPacket? {
        val body = raw.trim().removePrefix("$")
        if (body.length <= TAG_END) return null
        if (body.substring(STATUS_START, STATUS_END) != "OK") return null

        val hashIndex = body.indexOf('#')
        if (hashIndex < TAG_END) return null

        val tag = body.substring(TAG_START, TAG_END)
        if (tag.any { it.isWhitespace() }) return null

        val tail = body.substring(hashIndex + 1)
        return RfidPacket(
            header = body.substring(0, STATUS_START),
            tagCode = tag,
            extra = body.substring(TAG_END, hashIndex),
            va = vaRegex.find(tail)?.groupValues?.get(1)?.toIntOrNull(),
            vi = viRegex.find(tail)?.groupValues?.get(1)?.toIntOrNull()
        )
    }
}
