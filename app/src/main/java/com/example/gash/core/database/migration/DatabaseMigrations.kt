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


    val MIGRATION_10_11: Migration = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            val dash = "' \u2013 '"

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `treatments` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`normalizedName` TEXT NOT NULL, " +
                        "`dosageText` TEXT, " +
                        "`durationDays` INTEGER, " +
                        "`notes` TEXT, " +
                        "`isArchived` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_treatments_normalizedName` " +
                        "ON `treatments` (`normalizedName`)"
            )

            db.execSQL(
                "INSERT OR IGNORE INTO `treatments` " +
                        "(`name`, `normalizedName`, `dosageText`, `durationDays`, `notes`, `isArchived`, `createdAt`) " +
                        "SELECT d.`name` || $dash || p.`name`, lower(d.`name` || $dash || p.`name`), " +
                        "p.`dosageText`, p.`durationDays`, p.`notes`, " +
                        "CASE WHEN d.`isArchived` = 1 OR p.`isArchived` = 1 THEN 1 ELSE 0 END, p.`createdAt` " +
                        "FROM `treatment_protocols` p INNER JOIN `disease_types` d ON d.`id` = p.`diseaseTypeId`"
            )
            db.execSQL(
                "INSERT OR IGNORE INTO `treatments` " +
                        "(`name`, `normalizedName`, `dosageText`, `durationDays`, `notes`, `isArchived`, `createdAt`) " +
                        "SELECT d.`name`, d.`normalizedName`, NULL, NULL, NULL, d.`isArchived`, d.`createdAt` " +
                        "FROM `disease_types` d " +
                        "WHERE NOT EXISTS (SELECT 1 FROM `treatment_protocols` p WHERE p.`diseaseTypeId` = d.`id`)"
            )

            // Park the history in plain tables first: dropping a parent table would cascade-delete
            // the child rows while foreign keys are on.
            db.execSQL("CREATE TABLE `tmp_treatment_operations` AS SELECT * FROM `treatment_operations`")
            db.execSQL("CREATE TABLE `tmp_treatment_records` AS SELECT * FROM `treatment_records`")
            db.execSQL("DROP TABLE `treatment_records`")
            db.execSQL("DROP TABLE `treatment_operations`")
            db.execSQL("DROP TABLE `treatment_protocols`")
            db.execSQL("DROP TABLE `disease_types`")

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `treatment_operations` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`kind` TEXT NOT NULL, " +
                        "`treatmentId` INTEGER, " +
                        "`treatmentName` TEXT NOT NULL, " +
                        "`dosageText` TEXT, " +
                        "`durationDays` INTEGER, " +
                        "`notes` TEXT, " +
                        "`herdId` INTEGER, " +
                        "`herdNameSnapshot` TEXT, " +
                        "`treatedAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`treatmentId`) REFERENCES `treatments`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE SET NULL, " +
                        "FOREIGN KEY(`herdId`) REFERENCES `herds`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE SET NULL)"
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_operations_treatmentId` ON `treatment_operations` (`treatmentId`)")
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

            db.execSQL(
                "INSERT INTO `treatment_operations` " +
                        "(`id`, `kind`, `treatmentId`, `treatmentName`, `dosageText`, `durationDays`, `notes`, " +
                        "`herdId`, `herdNameSnapshot`, `treatedAt`) " +
                        "SELECT o.`id`, o.`kind`, " +
                        "(SELECT t.`id` FROM `treatments` t WHERE t.`name` = o.`diseaseName` || $dash || o.`treatmentName` LIMIT 1), " +
                        "o.`diseaseName` || $dash || o.`treatmentName`, " +
                        "o.`dosageText`, o.`durationDays`, o.`notes`, o.`herdId`, o.`herdNameSnapshot`, o.`treatedAt` " +
                        "FROM `tmp_treatment_operations` o"
            )
            db.execSQL(
                "INSERT INTO `treatment_records` (`id`, `operationId`, `animalId`, `plaque`, `recordedAt`) " +
                        "SELECT `id`, `operationId`, `animalId`, `plaque`, `recordedAt` FROM `tmp_treatment_records`"
            )
            db.execSQL("DROP TABLE `tmp_treatment_records`")
            db.execSQL("DROP TABLE `tmp_treatment_operations`")
        }
    }

    val MIGRATION_11_12: Migration = object : Migration(11, 12) {
        private val dash = " \u2013 "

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
                "INSERT OR IGNORE INTO `disease_types` (`name`, `normalizedName`, `isArchived`, `createdAt`) " +
                        "SELECT DISTINCT " +
                        "  CASE WHEN instr(t.`name`, '$dash') > 0 " +
                        "       THEN substr(t.`name`, 1, instr(t.`name`, '$dash') - 1) " +
                        "       ELSE t.`name` END, " +
                        "  lower(CASE WHEN instr(t.`name`, '$dash') > 0 " +
                        "       THEN substr(t.`name`, 1, instr(t.`name`, '$dash') - 1) " +
                        "       ELSE t.`name` END), " +
                        "  0, t.`createdAt` " +
                        "FROM `treatments` t"
            )
            db.execSQL(
                "INSERT OR IGNORE INTO `disease_types` (`name`, `normalizedName`, `isArchived`, `createdAt`) " +
                        "SELECT DISTINCT " +
                        "  CASE WHEN instr(o.`treatmentName`, '$dash') > 0 " +
                        "       THEN substr(o.`treatmentName`, 1, instr(o.`treatmentName`, '$dash') - 1) " +
                        "       ELSE o.`treatmentName` END, " +
                        "  lower(CASE WHEN instr(o.`treatmentName`, '$dash') > 0 " +
                        "       THEN substr(o.`treatmentName`, 1, instr(o.`treatmentName`, '$dash') - 1) " +
                        "       ELSE o.`treatmentName` END), " +
                        "  0, o.`treatedAt` " +
                        "FROM `treatment_operations` o " +
                        "WHERE o.`treatmentName` IS NOT NULL"
            )

            // 1) Park every affected table in a plain copy first.
            db.execSQL("CREATE TABLE `tmp_treatments` AS SELECT * FROM `treatments`")
            db.execSQL("CREATE TABLE `tmp_treatment_operations` AS SELECT * FROM `treatment_operations`")
            db.execSQL("CREATE TABLE `tmp_treatment_records` AS SELECT * FROM `treatment_records`")

            // 2) Drop children before parents so no cascade / set-null touches live data.
            db.execSQL("DROP TABLE `treatment_records`")
            db.execSQL("DROP TABLE `treatment_operations`")
            db.execSQL("DROP TABLE `treatments`")

            // 3) Recreate parents before children.
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `treatments` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`diseaseTypeId` INTEGER NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`normalizedName` TEXT NOT NULL, " +
                        "`dosageText` TEXT, " +
                        "`durationDays` INTEGER, " +
                        "`notes` TEXT, " +
                        "`isArchived` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`diseaseTypeId`) REFERENCES `disease_types`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatments_diseaseTypeId` ON `treatments` (`diseaseTypeId`)")
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_treatments_diseaseTypeId_normalizedName` " +
                        "ON `treatments` (`diseaseTypeId`, `normalizedName`)"
            )
            db.execSQL(
                "INSERT OR IGNORE INTO `treatments` " +
                        "(`id`, `diseaseTypeId`, `name`, `normalizedName`, `dosageText`, `durationDays`, `notes`, `isArchived`, `createdAt`) " +
                        "SELECT t.`id`, " +
                        "  (SELECT d.`id` FROM `disease_types` d WHERE d.`normalizedName` = lower(" +
                        "    CASE WHEN instr(t.`name`, '$dash') > 0 " +
                        "         THEN substr(t.`name`, 1, instr(t.`name`, '$dash') - 1) " +
                        "         ELSE t.`name` END) LIMIT 1), " +
                        "  CASE WHEN instr(t.`name`, '$dash') > 0 " +
                        "       THEN substr(t.`name`, instr(t.`name`, '$dash') + ${dash.length}) " +
                        "       ELSE t.`name` END, " +
                        "  lower(CASE WHEN instr(t.`name`, '$dash') > 0 " +
                        "       THEN substr(t.`name`, instr(t.`name`, '$dash') + ${dash.length}) " +
                        "       ELSE t.`name` END), " +
                        "  t.`dosageText`, t.`durationDays`, t.`notes`, t.`isArchived`, t.`createdAt` " +
                        "FROM `tmp_treatments` t"
            )

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `treatment_operations` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`kind` TEXT NOT NULL, " +
                        "`diseaseTypeId` INTEGER NOT NULL, " +
                        "`diseaseName` TEXT NOT NULL, " +
                        "`treatmentId` INTEGER, " +
                        "`treatmentName` TEXT NOT NULL, " +
                        "`dosageText` TEXT, " +
                        "`durationDays` INTEGER, " +
                        "`notes` TEXT, " +
                        "`herdId` INTEGER, " +
                        "`herdNameSnapshot` TEXT, " +
                        "`treatedAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`diseaseTypeId`) REFERENCES `disease_types`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE RESTRICT, " +
                        "FOREIGN KEY(`treatmentId`) REFERENCES `treatments`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE SET NULL, " +
                        "FOREIGN KEY(`herdId`) REFERENCES `herds`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE SET NULL)"
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_operations_diseaseTypeId` ON `treatment_operations` (`diseaseTypeId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_operations_treatmentId` ON `treatment_operations` (`treatmentId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_operations_herdId` ON `treatment_operations` (`herdId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_operations_treatedAt` ON `treatment_operations` (`treatedAt`)")

            db.execSQL(
                "INSERT INTO `treatment_operations` " +
                        "(`id`, `kind`, `diseaseTypeId`, `diseaseName`, `treatmentId`, `treatmentName`, " +
                        "`dosageText`, `durationDays`, `notes`, `herdId`, `herdNameSnapshot`, `treatedAt`) " +
                        "SELECT o.`id`, o.`kind`, " +
                        "  (SELECT d.`id` FROM `disease_types` d WHERE d.`normalizedName` = lower(" +
                        "    CASE WHEN instr(o.`treatmentName`, '$dash') > 0 " +
                        "         THEN substr(o.`treatmentName`, 1, instr(o.`treatmentName`, '$dash') - 1) " +
                        "         ELSE o.`treatmentName` END) LIMIT 1), " +
                        "  CASE WHEN instr(o.`treatmentName`, '$dash') > 0 " +
                        "       THEN substr(o.`treatmentName`, 1, instr(o.`treatmentName`, '$dash') - 1) " +
                        "       ELSE o.`treatmentName` END, " +
                        "  o.`treatmentId`, " +
                        "  CASE WHEN instr(o.`treatmentName`, '$dash') > 0 " +
                        "       THEN substr(o.`treatmentName`, instr(o.`treatmentName`, '$dash') + ${dash.length}) " +
                        "       ELSE o.`treatmentName` END, " +
                        "  o.`dosageText`, o.`durationDays`, o.`notes`, o.`herdId`, o.`herdNameSnapshot`, o.`treatedAt` " +
                        "FROM `tmp_treatment_operations` o"
            )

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
                "CREATE UNIQUE INDEX IF " +
                        "NOT EXISTS `index_treatment_records_operationId_animalId` " +
                        "ON `treatment_records` (`operationId`, `animalId`)"
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_treatment_records_animalId` ON `treatment_records` (`animalId`)")
            db.execSQL(
                "INSERT INTO `treatment_records` (`id`, `operationId`, `animalId`, `plaque`, `recordedAt`) " +
                        "SELECT `id`, `operationId`, `animalId`, `plaque`, `recordedAt` FROM `tmp_treatment_records`"
            )

            db.execSQL("DROP TABLE `tmp_treatment_records`")
            db.execSQL("DROP TABLE `tmp_treatment_operations`")
            db.execSQL("DROP TABLE `tmp_treatments`")
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12)}
