package com.trian0.viary.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.util.UUID

@Entity
data class PlanEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val origin: String,
    val destination: String,
    val startDate: Date?,
    val endDate: Date?,
    val coverImage: String?,
    val createdAt: Date,
    @ColumnInfo(defaultValue = "1") val manualDays: Int = 1,
)
