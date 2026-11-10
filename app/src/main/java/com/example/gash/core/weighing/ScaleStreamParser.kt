package com.example.gash.core.weighing


class ScaleStreamParser {

    private val pending = StringBuilder()

    fun feed(chunk: String): List<Float> {
        val weights = ArrayList<Float>()
        for (ch in chunk) {
            when (ch) {
                '=' -> {
                    parsePacket(pending.toString())?.let { weights.add(it) }
                    pending.setLength(0)
                }
                '\r', '\n', '\u0000' -> Unit
                else -> {
                    pending.append(ch)
                    if (pending.length > MAX_PACKET_CHARS) pending.setLength(0)
                }
            }
        }
        return weights
    }

    fun reset() {
        pending.setLength(0)
    }

    private fun parsePacket(raw: String): Float? {
        val reversed = raw.trim().reversed()
        if (!numberRegex.matches(reversed)) return null
        return reversed.toFloatOrNull()
    }

    private companion object {
        val numberRegex = Regex("""[-+]?\d+(\.\d+)?""")
        const val MAX_PACKET_CHARS = 16
    }
}
