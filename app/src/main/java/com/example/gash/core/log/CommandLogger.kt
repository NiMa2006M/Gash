package com.example.gash.core.log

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
class CommandLogger @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private enum class Kind(val label: String) { TX("TX"), RX("RX"), INFO("INFO"), ERROR("ERR") }

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "device-log").apply { isDaemon = true }
    }

    private val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    fun tx(command: String) = write(Kind.TX, command)

    fun rx(text: String) = write(Kind.RX, "${text.length} chars | $text")

    fun info(message: String) = write(Kind.INFO, message)

    fun error(message: String, cause: Throwable? = null) {
        val detail = cause?.let { " | ${it.javaClass.simpleName}: ${it.message}" }.orEmpty()
        write(Kind.ERROR, message + detail)
    }

    private fun write(kind: Kind, text: String) {
        val timestamp = System.currentTimeMillis()
        executor.execute {
            try {
                val file = logFile()
                rotateIfNeeded(file)
                val line = "${formatter.format(Date(timestamp))} [${kind.label}] ${sanitize(text)}\n"
                file.appendText(line, Charsets.UTF_8)
            } catch (_: Exception) {
            }
        }
    }

    fun exportSnapshot(): File? {
        return try {
            executor.submit<File?> {
                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                val target = File(dir, "device-log.txt")
                target.delete()
                val current = logFile()
                val previous = File(current.parentFile, "$LOG_FILE.1")
                listOf(previous, current).filter { it.exists() }.forEach { source ->
                    target.appendBytes(source.readBytes())
                }
                target.takeIf { it.exists() }
            }.get()
        } catch (_: Exception) {
            null
        }
    }

    private fun logFile(): File {
        val dir = File(context.filesDir, LOG_DIR)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, LOG_FILE)
    }

    private fun rotateIfNeeded(file: File) {
        if (file.exists() && file.length() > MAX_FILE_BYTES) {
            val backup = File(file.parentFile, "$LOG_FILE.1")
            if (backup.exists()) backup.delete()
            file.renameTo(backup)
        }
    }

    private fun sanitize(text: String): String {
        val oneLine = text.replace("\r", "").replace("\n", "\\n")
        return if (oneLine.length > MAX_ENTRY_CHARS) {
            oneLine.substring(0, MAX_ENTRY_CHARS) + "…[+${oneLine.length - MAX_ENTRY_CHARS} chars]"
        } else {
            oneLine
        }
    }

    private companion object {
        const val LOG_DIR = "logs"
        const val LOG_FILE = "device.log"
        const val MAX_FILE_BYTES = 2L * 1024 * 1024
        const val MAX_ENTRY_CHARS = 40_000
    }
}
