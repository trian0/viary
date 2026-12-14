package com.trian0.viary.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.models.PlanActivityCategory
import kotlinx.coroutines.flow.Flow

data class PlannedDay(val planId: String, val dayNumber: Int)

data class CategoryCost(val category: PlanActivityCategory, val total: Double)

@Dao
interface PlanActivityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(activity: PlanActivityEntity)

    @Query("DELETE FROM PlanActivityEntity WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM PlanActivityEntity WHERE planId = :planId ORDER BY dayNumber ASC, startMinutes ASC")
    fun getByPlan(planId: String): Flow<List<PlanActivityEntity>>

    @Query("SELECT DISTINCT planId, dayNumber FROM PlanActivityEntity")
    fun getPlannedDays(): Flow<List<PlannedDay>>

    @Query(
        "SELECT category, SUM(cost) AS total FROM PlanActivityEntity " +
            "WHERE planId = :planId AND cost IS NOT NULL GROUP BY category"
    )
    fun getCostByCategory(planId: String): Flow<List<CategoryCost>>
}
