package com.example.gash.core.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {

    val MIGRATION_9_10: Migration = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `disease_types` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`normalizedName` TEXT NOT NULL, " +
                        "`isArchived` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_disease_types_normalizedName` " +
                        "ON `disease_types` (`normalizedName`)"
            )

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `treatment_protocols` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`diseaseTypeId` INTEGER NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`dosageText` TEXT, " +
                        "`durationDays` INTEGER, " +
                        "`notes` TEXT, " +
                        "`isArchived` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`diseaseTypeId`) REFERENCES `disease_types`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_treatment_protocols_diseaseTypeId` " +
                        "ON `treatment_protocols` (`diseaseTypeId`)"
            )

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `treatment_operations` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`kind` TEXT NOT NULL, " +
                        "`diseaseTypeId` INTEGER NOT NULL, " +
                        "`diseaseName` TEXT NOT NULL, " +
                        "`protocolId` INTEGER, " +
                        "`treatmentName` TEXT NOT NULL, " +
                        "`dosageText` TEXT, " +
                        "`durationDays` INTEGER, " +
                        "`notes` TEXT, " +
                        "`herdId` INTEGER, " +
                        "`herdNameSnapshot` TEXT, " +
                        "`treatedAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`diseaseTypeId`) REFERENCES `disease_types`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE RESTRICT, " +
                        "FOREIGN KEY(`protocolId`) REFERENCES `treatment_protocols`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE SET NULL, " +
                        "FOREIGN KEY(`herdId`) REFERENCES `herds`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE SET NULL)"
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_operations_diseaseTypeId` ON `treatment_operations` (`diseaseTypeId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_operations_protocolId` ON `treatment_operations` (`protocolId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_operations_herdId` ON `treatment_operations` (`herdId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_operations_treatedAt` ON `treatment_operations` (`treatedAt`)")

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `treatment_records` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`operationId` INTEGER NOT NULL, " +
                        "`animalId` INTEGER NOT NULL, " +
                        "`plaque` TEXT, " +
                        "`recordedAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`operationId`) REFERENCES `treatment_operations`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE, " +
                        "FOREIGN KEY(`animalId`) REFERENCES `animals`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_treatment_records_operationId_animalId` " +
                        "ON `treatment_records` (`operationId`, `animalId`)"
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_records_animalId` ON `treatment_records` (`animalId`)")
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_9_10)
}
