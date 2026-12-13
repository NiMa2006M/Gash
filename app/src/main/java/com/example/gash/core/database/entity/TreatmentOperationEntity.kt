package com.example.gash.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "treatment_operations",
    foreignKeys = [
        ForeignKey(
            entity = DiseaseTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["diseaseTypeId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = TreatmentProtocolEntity::class,
            parentColumns = ["id"],
            childColumns = ["protocolId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = HerdEntity::class,
            parentColumns = ["id"],
            childColumns = ["herdId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("diseaseTypeId"),
        Index("protocolId"),
        Index("herdId"),
        Index("treatedAt")
    ]
)
data class TreatmentOperationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val kind: String,
    val diseaseTypeId: Long,
    val diseaseName: String,
    val protocolId: Long?,
    val treatmentName: String,
    val dosageText: String?,
    val durationDays: Int?,
    val notes: String?,
    val herdId: Long?,
    val herdNameSnapshot: String?,
    val treatedAt: Long
)
