package com.example.gash.core.rfid

import java.util.Calendar

data class StoredTag(val code: String, val readAtMillis: Long?)

data class StoredCensus(val tags: List<StoredTag>, val roundCount: Int)


object GaashStoredFileParser {

    private val tagRegex = Regex("""(?<!\d)\d{15}(?!\d)""")
    private val timeRegex = Regex("""(\d{4})[-/](\d{2})[-/](\d{2})[ T]+(\d{2}):(\d{2}):(\d{2})""")
    private val splitChars = charArrayOf('\n', ';')

    fun parseLastCensus(rawText: String): StoredCensus? {
        val text = rawText.replace("\r", "\n")

        val rounds = mutableListOf<MutableList<StoredTag>>()
        var current = mutableListOf<StoredTag>()
        var markerCount = 0
        val hashGroups = mutableListOf<List<StoredTag>>()

        fun closeRound() {
            if (current.isNotEmpty()) {
                rounds.add(current)
                current = mutableListOf()
            }
        }

        text.split(*splitChars).forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@forEach

            if (trimmed.startsWith("$")) {
                RfidPacketParser.parse(trimmed)?.let { current.add(StoredTag(it.tagCode, null)) }
                return@forEach
            }

            trimmed.split('#').forEach { segment ->
                val part = segment.trim()
                if (part.isEmpty()) return@forEach

                val tags = tagRegex.findAll(part).map { it.value }.toList()
                val times = timeRegex.findAll(part).map { toMillis(it) }.toList()

                if (tags.isNotEmpty()) {
                    val parsed = tags.mapIndexed { index, code ->
                        val time = when {
                            times.size == tags.size -> times[index]
                            tags.size == 1 -> times.firstOrNull()
                            else -> null
                        }
                        StoredTag(code, time)
                    }
                    current.addAll(parsed)
                    hashGroups.add(parsed)
                    return@forEach
                }

                val remainder = part.replace(timeRegex, "").trim(' ', ',', '-', '/', ':', '\t')
                if (remainder.isEmpty()) {
                    val time = times.firstOrNull()
                    val last = current.lastOrNull()
                    if (time != null && last != null && last.readAtMillis == null) {
                        current[current.lastIndex] = last.copy(readAtMillis = time)
                    }
                } else if (remainder.any { it.isLetterOrDigit() }) {
                    markerCount++
                    closeRound()
                }
            }
        }
        closeRound()

        val finalRounds: List<List<StoredTag>> =
            if (markerCount == 0 && hashGroups.size >= 2 && hashGroups.all { it.size >= 2 }) {
                hashGroups
            } else {
                rounds
            }

        val last = finalRounds.lastOrNull() ?: return null
        val unique = LinkedHashMap<String, StoredTag>()
        last.forEach { unique.putIfAbsent(it.code, it) }
        if (unique.isEmpty()) return null

        return StoredCensus(tags = unique.values.toList(), roundCount = finalRounds.size)
    }

    private fun toMillis(match: MatchResult): Long? {
        val (y, mo, d, h, mi, s) = match.destructured
        val year = y.toInt()
        if (year !in 2000..2100) return null
        return try {
            Calendar.getInstance().apply {
                clear()
                isLenient = false
                set(year, mo.toInt() - 1, d.toInt(), h.toInt(), mi.toInt(), s.toInt())
            }.timeInMillis
        } catch (_: Exception) {
            null
        }
    }
}
