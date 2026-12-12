package com.trian0.viary.data.repositories

import com.trian0.viary.data.database.dao.PlanDao
import com.trian0.viary.data.database.entities.PlanEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

class PlanRepository(private val dao: PlanDao) {

    fun upcoming(startOfToday: Date): Flow<List<PlanEntity>> = dao.getUpcoming(startOfToday)

    val drafts: Flow<List<PlanEntity>> get() = dao.getDrafts()

    fun plan(id: String): Flow<PlanEntity?> = dao.getById(id)

    suspend fun save(plan: PlanEntity) = dao.save(plan)

    suspend fun delete(id: String) = dao.delete(id)
}
