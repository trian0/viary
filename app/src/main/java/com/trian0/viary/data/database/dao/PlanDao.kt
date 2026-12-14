package com.trian0.viary.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trian0.viary.data.database.entities.PlanEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface PlanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(plan: PlanEntity)

    @Query("SELECT * FROM PlanEntity WHERE id = :id")
    fun getById(id: String): Flow<PlanEntity?>

    @Query(
        "SELECT * FROM PlanEntity WHERE startDate IS NOT NULL AND " +
            "((endDate IS NOT NULL AND endDate >= :startOfToday) OR (endDate IS NULL AND startDate >= :startOfToday)) " +
            "ORDER BY startDate ASC"
    )
    fun getUpcoming(startOfToday: Date): Flow<List<PlanEntity>>

    @Query("SELECT * FROM PlanEntity WHERE startDate IS NULL ORDER BY createdAt DESC")
    fun getDrafts(): Flow<List<PlanEntity>>

    @Query("UPDATE PlanEntity SET manualDays = :days WHERE id = :id")
    suspend fun setManualDays(id: String, days: Int)

    @Query("DELETE FROM PlanEntity WHERE id = :id")
    suspend fun delete(id: String)
}
