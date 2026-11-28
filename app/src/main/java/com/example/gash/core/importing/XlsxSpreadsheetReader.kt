package com.example.gash.core.importing

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.math.BigDecimal
import java.util.zip.ZipInputStream
import javax.inject.Inject

class XlsxSpreadsheetReader @Inject constructor() {

    fun readFirstSheet(input: InputStream): List<SheetRow> {
        val parts = readParts(input)
        val sheetPath = firstSheetPath(parts)
        val sheetBytes = parts[sheetPath] ?: throw IOException("Worksheet not found")
        val shared = parts[SHARED_STRINGS]?.let(::parseSharedStrings).orEmpty()
        return parseSheet(sheetBytes, shared)
    }

    private fun readParts(input: InputStream): Map<String, ByteArray> {
        val parts = HashMap<String, ByteArray>()
        ZipInputStream(input).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                val wanted = !entry.isDirectory && name.startsWith("xl/") &&
                        (name.endsWith(".xml") || name.endsWith(".rels"))
                if (wanted) parts[name] = zip.readBounded()
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        if (WORKBOOK !in parts) throw IOException("Not an xlsx file")
        return parts
    }

    private fun InputStream.readBounded(): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val n = read(buffer)
            if (n < 0) break
            total += n
            if (total > MAX_PART_BYTES) throw IOException("Spreadsheet part too large")
            out.write(buffer, 0, n)
        }
        return out.toByteArray()
    }

    private fun firstSheetPath(parts: Map<String, ByteArray>): String {
        val relId = firstSheetRelationId(parts.getValue(WORKBOOK))
        val target = relId?.let { relationshipTargets(parts[WORKBOOK_RELS])[it] }
        val resolved = target?.let { if (it.startsWith("/")) it.removePrefix("/") else "xl/$it" }
        if (resolved != null && resolved in parts) return resolved
        return parts.keys.filter { it.startsWith("xl/worksheets/sheet") }.minOrNull()
            ?: throw IOException("No worksheet in file")
    }

    private fun firstSheetRelationId(bytes: ByteArray): String? {
        val p = newParser(bytes)
        var event = p.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && p.localName() == "sheet") {
                for (i in 0 until p.attributeCount) {
                    val name = p.getAttributeName(i)
                    if (name == "id" || name.endsWith(":id")) return p.getAttributeValue(i)
                }
                return null
            }
            event = p.next()
        }
        return null
    }

    private fun relationshipTargets(bytes: ByteArray?): Map<String, String> {
        if (bytes == null) return emptyMap()
        val p = newParser(bytes)
        val map = HashMap<String, String>()
        var event = p.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && p.localName() == "Relationship") {
                val id = p.getAttributeValue(null, "Id")
                val target = p.getAttributeValue(null, "Target")
                if (id != null && target != null) map[id] = target
            }
            event = p.next()
        }
        return map
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val p = newParser(bytes)
        val result = ArrayList<String>()
        var current: StringBuilder? = null
        var inPhonetic = false
        var inText = false
        var event = p.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (p.localName()) {
                    "si" -> current = StringBuilder()
                    "rPh" -> inPhonetic = true
                    "t" -> inText = current != null && !inPhonetic
                }

                XmlPullParser.TEXT -> if (inText) current?.append(p.text)

                XmlPullParser.END_TAG -> when (p.localName()) {
                    "t" -> inText = false
                    "rPh" -> inPhonetic = false
                    "si" -> {
                        result += current?.toString().orEmpty()
                        current = null
                    }
                }
            }
            event = p.next()
        }
        return result
    }

    private fun parseSheet(bytes: ByteArray, shared: List<String>): List<SheetRow> {
        val p = newParser(bytes)
        val rows = ArrayList<SheetRow>()
        var rowNumber = 0
        var cells: ArrayList<SheetCell?>? = null
        var column = -1
        var type: String? = null
        var inCell = false
        var inValue = false
        var inInlineText = false
        val value = StringBuilder()
        val inline = StringBuilder()

        var event = p.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (p.localName()) {
                    "row" -> {
                        rowNumber = p.getAttributeValue(null, "r")?.toIntOrNull() ?: (rowNumber + 1)
                        cells = ArrayList()
                        column = -1
                    }

                    "c" -> if (cells != null) {
                        inCell = true
                        type = p.getAttributeValue(null, "t")
                        column = columnIndex(p.getAttributeValue(null, "r")) ?: (column + 1)
                        value.setLength(0)
                        inline.setLength(0)
                    }

                    "v" -> if (inCell) inValue = true
                    "t" -> if (inCell && type == "inlineStr") inInlineText = true
                }

                XmlPullParser.TEXT -> when {
                    inValue -> value.append(p.text)
                    inInlineText -> inline.append(p.text)
                }

                XmlPullParser.END_TAG -> when (p.localName()) {
                    "v" -> inValue = false
                    "t" -> inInlineText = false
                    "c" -> if (inCell) {
                        inCell = false
                        val cell = buildCell(type, value.toString(), inline.toString(), shared)
                        val list = cells
                        if (list != null && column in 0 until MAX_COLUMNS) {
                            while (list.size <= column) list.add(null)
                            list[column] = cell
                        }
                    }

                    "row" -> {
                        val list = cells
                        if (list != null && list.any { it != null }) {
                            rows.add(SheetRow(rowNumber, list.toList()))
                        }
                        cells = null
                        if (rows.size > MAX_ROWS) throw IOException("Too many rows")
                    }
                }
            }
            event = p.next()
        }
        return rows
    }

    private fun buildCell(type: String?, raw: String, inline: String, shared: List<String>): SheetCell? =
        when (type) {
            "s" -> raw.trim().toIntOrNull()?.let { shared.getOrNull(it) }?.let { SheetCell(it, false) }
            "inlineStr" -> SheetCell(inline, false)
            "str", "b", "d" -> if (raw.isBlank()) null else SheetCell(raw, false)
            "e" -> null
            else -> numberCell(raw)
        }

    private fun numberCell(raw: String): SheetCell? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        val plain = try {
            BigDecimal(text).stripTrailingZeros().toPlainString()
        } catch (e: NumberFormatException) {
            return SheetCell(text, false)
        }
        return SheetCell(plain, true)
    }

    private fun columnIndex(ref: String?): Int? {
        if (ref.isNullOrEmpty()) return null
        var result = 0
        var letters = 0
        for (ch in ref) {
            val upper = ch.uppercaseChar()
            if (upper in 'A'..'Z') {
                result = result * 26 + (upper - 'A' + 1)
                letters++
            } else {
                break
            }
        }
        return if (letters == 0) null else result - 1
    }

    private fun newParser(bytes: ByteArray): XmlPullParser =
        Xml.newPullParser().apply { setInput(ByteArrayInputStream(bytes), null) }

    private fun XmlPullParser.localName(): String = name.substringAfter(':')

    private companion object {
        const val WORKBOOK = "xl/workbook.xml"
        const val WORKBOOK_RELS = "xl/_rels/workbook.xml.rels"
        const val SHARED_STRINGS = "xl/sharedStrings.xml"
        const val MAX_PART_BYTES = 32 * 1024 * 1024
        const val MAX_ROWS = 50_000
        const val MAX_COLUMNS = 50
    }
}
