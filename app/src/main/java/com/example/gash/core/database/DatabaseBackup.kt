package com.example.gash.core.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

object DatabaseBackup {

    private const val BACKUP_DIR = "backups"
    private const val MAX_BACKUPS = 3

    fun backupBeforeMigration(context: Context, databaseName: String, targetVersion: Int) {
        val dbFile = context.getDatabasePath(databaseName)
        if (!dbFile.exists()) return

        val currentVersion = runCatching {
            SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY).use { it.version }
        }.getOrNull() ?: return

        if (currentVersion <= 0 || currentVersion >= targetVersion) return

        runCatching {
            val backupDir = File(dbFile.parentFile, BACKUP_DIR).apply { mkdirs() }
            listOf("", "-wal", "-shm").forEach { suffix ->
                val source = File(dbFile.path + suffix)
                if (source.exists()) {
                    source.copyTo(File(backupDir, "$databaseName.v$currentVersion.bak$suffix"), overwrite = true)
                }
            }
            pruneOldBackups(backupDir)
        }
    }

    private fun pruneOldBackups(backupDir: File) {
        backupDir.listFiles { file -> file.name.endsWith(".bak") }
            ?.sortedByDescending { it.lastModified() }
            ?.drop(MAX_BACKUPS)
            ?.forEach { main ->
                main.delete()
                File(main.path + "-wal").delete()
                File(main.path + "-shm").delete()
            }
    }
}