package com.trian0.viary.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.trian0.viary.data.models.PlanActivityCategory
import java.util.UUID

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = PlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("planId")],
)
data class PlanActivityEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val planId: String,
    val dayNumber: Int,
    val category: PlanActivityCategory,
    val place: String,
    val startMinutes: Int,
    val durationMinutes: Int?,
    val cost: Double?,
    val notes: String?,
)
