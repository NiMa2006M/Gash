package com.example.gash.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "treatments",
    foreignKeys = [
        ForeignKey(
            entity = DiseaseTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["diseaseTypeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("diseaseTypeId"),
        Index(value = ["diseaseTypeId", "normalizedName"], unique = true)
    ]
)
data class TreatmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val diseaseTypeId: Long,
    val name: String,
    val normalizedName: String,
    val dosageText: String?,
    val durationDays: Int?,
    val notes: String?,
    val isArchived: Boolean = false,
    val createdAt: Long
)