package com.trian0.viary.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trian0.viary.data.database.entities.PlanStayEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanStayDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(stay: PlanStayEntity)

    @Query("DELETE FROM PlanStayEntity WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM PlanStayEntity WHERE planId = :planId ORDER BY rowid")
    fun getByPlan(planId: String): Flow<List<PlanStayEntity>>
}
