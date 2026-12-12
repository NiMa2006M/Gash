package com.example.gash.core.weighing

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReaderDebugLogger @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "reader-debug-log").apply { isDaemon = true }
    }

    private val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    fun appendScale(chunk: String) = append(SCALE_FILE_NAME, chunk)

    fun appendRfid(chunk: String) = append(RFID_FILE_NAME, chunk)

    fun clear() {
        executor.execute {
            runCatching {
                File(getLogsDir(), SCALE_FILE_NAME).writeText("")
                File(getLogsDir(), RFID_FILE_NAME).writeText("")
            }
        }
    }

    fun clearScale() {
        executor.execute {
            runCatching { File(getLogsDir(), SCALE_FILE_NAME).writeText("") }
        }
    }

    fun clearRfid() {
        executor.execute {
            runCatching { File(getLogsDir(), RFID_FILE_NAME).writeText("") }
        }
    }

    fun scaleFile(): File? = ensure(SCALE_FILE_NAME)

    fun rfidFile(): File? = ensure(RFID_FILE_NAME)

    private fun append(fileName: String, chunk: String) {
        executor.execute {
            runCatching {
                val file = ensure(fileName) ?: return@execute
                val timestamp = formatter.format(Date())
                file.appendText("$timestamp\t${sanitize(chunk)}\n", Charsets.UTF_8)
            }
        }
    }

    private fun ensure(fileName: String): File? {
        return runCatching {
            val dir = getLogsDir()
            val file = File(dir, fileName)
            if (!file.exists()) file.createNewFile()
            file
        }.getOrNull()
    }

    private fun getLogsDir(): File {
        return File(context.cacheDir, LOG_DIR).apply { if (!exists()) mkdirs() }
    }

    private fun sanitize(chunk: String): String {
        val sb = StringBuilder(chunk.length + 8)
        for (ch in chunk) {
            when (ch) {
                '\r' -> sb.append("\\r")
                '\n' -> sb.append("\\n")
                '\t' -> sb.append("\\t")
                else -> {
                    val code = ch.code
                    if (code in 32..126) {
                        sb.append(ch)
                    } else {
                        sb.append(String.format("\\x%02X", code))
                    }
                }
            }
        }
        val result = sb.toString()
        return if (result.length > MAX_ENTRY_CHARS) {
            result.substring(0, MAX_ENTRY_CHARS) + "…[+${result.length - MAX_ENTRY_CHARS} chars]"
        } else {
            result
        }
    }

    private companion object {
        const val LOG_DIR = "exports"
        const val SCALE_FILE_NAME = "scale_debug.txt"
        const val RFID_FILE_NAME = "rfid_debug.txt"
        const val MAX_ENTRY_CHARS = 1_000
    }
}
