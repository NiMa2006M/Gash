package com.example.gash.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "census_records",
    foreignKeys = [
        ForeignKey(
            entity = CensusOperationEntity::class,
            parentColumns = ["id"],
            childColumns = ["operationId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["id"],
            childColumns = ["animalId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["operationId", "rfidCode"], unique = true),
        Index("animalId")
    ]
)
data class CensusRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val operationId: Long,
    val rfidCode: String,
    val animalId: Long?,
    val status: String,
    val surplusReason: String?,
    val recordedAt: Long
)
