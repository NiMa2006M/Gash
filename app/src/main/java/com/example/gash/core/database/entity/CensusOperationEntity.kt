package com.example.gash.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "census_operations",
    foreignKeys = [
        ForeignKey(
            entity = HerdEntity::class,
            parentColumns = ["id"],


            childColumns = ["herdId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("herdId"), Index("finishedAt")]
)
data class CensusOperationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val herdId: Long?,
    val herdNameSnapshot: String,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val expectedCount: Int = 0,
    val mode: String = "NEW",
    val deviceStartedAt: Long? = null,
    val deviceStoppedAt: Long? = null
)
