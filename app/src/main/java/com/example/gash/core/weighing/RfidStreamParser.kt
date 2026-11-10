package com.example.gash.core.weighing

import com.example.gash.core.rfid.RfidPacketParser
import com.example.gash.domain.model.RfidReaderType

data class TagScan(val code: String, val batteryPercent: Int?)


class RfidStreamParser(private val type: RfidReaderType) {

    private val buffer = StringBuilder()

    fun feed(chunk: String): List<TagScan> {
        buffer.append(chunk)
        val scans = ArrayList<TagScan>()
        when (type) {
            RfidReaderType.GAASH -> drainGaash(scans)
            RfidReaderType.WSL1 -> drainWsl1(scans)
            RfidReaderType.WSL2 -> drainWsl2(scans)
        }
        if (buffer.length > MAX_BUFFER_CHARS) buffer.setLength(0)
        return scans
    }

    fun reset() {
        buffer.setLength(0)
    }

    private fun drainGaash(out: MutableList<TagScan>) {
        var end = buffer.indexOf(";")
        while (end >= 0) {
            val packet = buffer.substring(0, end).replace("\r", "").replace("\n", "")
            buffer.delete(0, end + 1)
            RfidPacketParser.parse(packet)?.let { out.add(TagScan(it.tagCode, it.batteryPercent)) }
            end = buffer.indexOf(";")
        }
    }

    private fun drainWsl1(out: MutableList<TagScan>) {
        while (true) {
            val start = buffer.indexOf("OKD")
            if (start < 0) {
                if (buffer.length > 2) buffer.delete(0, buffer.length - 2)
                return
            }
            val tagEnd = start + 3 + WSL1_TAG_LENGTH
            if (buffer.length < tagEnd) {
                buffer.delete(0, start)
                return
            }
            val code = buffer.substring(start + 3, tagEnd)
            buffer.delete(0, tagEnd)
            if (code.all { it.isLetterOrDigit() }) out.add(TagScan(code, null))
        }
    }

    private fun drainWsl2(out: MutableList<TagScan>) {
        var end = buffer.indexOf(WSL2_SEPARATOR)
        while (end >= 0) {
            val segment = buffer.substring(0, end).trim()
            buffer.delete(0, end + WSL2_SEPARATOR.length)
            if (segment.contains("charge") && segment.length >= 15) {
                val code = digits15.find(segment)?.value ?: segment
                out.add(TagScan(code, null))
            }
            end = buffer.indexOf(WSL2_SEPARATOR)
        }
    }

    private companion object {
        const val WSL1_TAG_LENGTH = 15
        const val WSL2_SEPARATOR = "!!!!!!"
        const val MAX_BUFFER_CHARS = 4_096
        val digits15 = Regex("""(?<!\d)\d{15}(?!\d)""")
    }
}
