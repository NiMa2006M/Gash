package com.example.gash.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.gash.core.database.dao.AnimalDao
import com.example.gash.core.database.dao.CensusDao
import com.example.gash.core.database.dao.ExportDao
import com.example.gash.core.database.dao.HerdDao
import com.example.gash.core.database.dao.RfidTagDao
import com.example.gash.core.database.dao.TreatmentCatalogDao
import com.example.gash.core.database.dao.TreatmentDao
import com.example.gash.core.database.dao.VaccinationDao
import com.example.gash.core.database.dao.VaccineTypeDao
import com.example.gash.core.database.dao.WeighingDao
import com.example.gash.core.database.dao.WeightRecordDao
import com.example.gash.core.database.entity.AnimalEntity
import com.example.gash.core.database.entity.CensusOperationEntity
import com.example.gash.core.database.entity.CensusRecordEntity
import com.example.gash.core.database.entity.DiseaseTypeEntity
import com.example.gash.core.database.entity.HerdEntity
import com.example.gash.core.database.entity.RfidTagEntity
import com.example.gash.core.database.entity.TreatmentOperationEntity
import com.example.gash.core.database.entity.TreatmentProtocolEntity
import com.example.gash.core.database.entity.TreatmentRecordEntity
import com.example.gash.core.database.entity.VaccinationOperationEntity
import com.example.gash.core.database.entity.VaccinationRecordEntity
import com.example.gash.core.database.entity.VaccineTypeEntity
import com.example.gash.core.database.entity.WeighingSessionEntity
import com.example.gash.core.database.entity.WeightRecordEntity

@Database(
    entities = [
        HerdEntity::class,
        AnimalEntity::class,
        RfidTagEntity::class,
        WeightRecordEntity::class,
        VaccineTypeEntity::class,
        VaccinationOperationEntity::class,
        VaccinationRecordEntity::class,
        CensusOperationEntity::class,
        CensusRecordEntity::class,
        WeighingSessionEntity::class,
        DiseaseTypeEntity::class,
        TreatmentProtocolEntity::class,
        TreatmentOperationEntity::class,
        TreatmentRecordEntity::class
    ],
    version = DATABASE_VERSION,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun herdDao(): HerdDao
    abstract fun animalDao(): AnimalDao
    abstract fun rfidTagDao(): RfidTagDao
    abstract fun weightRecordDao(): WeightRecordDao
    abstract fun vaccineTypeDao(): VaccineTypeDao
    abstract fun vaccinationDao(): VaccinationDao
    abstract fun exportDao(): ExportDao
    abstract fun censusDao(): CensusDao
    abstract fun weighingDao(): WeighingDao
    abstract fun treatmentCatalogDao(): TreatmentCatalogDao
    abstract fun treatmentDao(): TreatmentDao
}