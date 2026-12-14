package com.trian0.viary.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trian0.viary.data.database.entities.CheckpointEntity

data class ViaryExpenseTotal(val viaryId: String, val total: Double)

@Dao
interface CheckpointDao {

    @Query("SELECT * FROM checkpoints WHERE viaryId = :viaryId")
    suspend fun getByViaryId(viaryId: String): List<CheckpointEntity>

    @Query(
        """
        SELECT viaryId, SUM(expense) AS total FROM checkpoints
        WHERE viaryId IN (SELECT id FROM viaryentity WHERE status = 'COMPLETED')
        GROUP BY viaryId
        """
    )
    suspend fun getExpenseTotalsOfCompleted(): List<ViaryExpenseTotal>

    @Query(
        """
        SELECT * FROM checkpoints WHERE rowid IN (
            SELECT (
                SELECT c.rowid FROM checkpoints c
                WHERE c.viaryId = v.id
                ORDER BY c.time DESC, c.rowid DESC
                LIMIT 1
            )
            FROM viaryentity v WHERE v.status = 'COMPLETED'
        )
        """
    )
    suspend fun getLastOfCompleted(): List<CheckpointEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(checkpoint: CheckpointEntity)
}