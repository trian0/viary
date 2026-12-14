package com.trian0.viary.data.repositories

import com.trian0.viary.data.database.dao.CategoryCost
import com.trian0.viary.data.database.dao.PlanActivityDao
import com.trian0.viary.data.database.dao.PlanDao
import com.trian0.viary.data.database.dao.PlanStayDao
import com.trian0.viary.data.database.dao.PlannedDay
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.database.entities.PlanStayEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

class PlanRepository(
    private val dao: PlanDao,
    private val activityDao: PlanActivityDao,
    private val stayDao: PlanStayDao,
) {

    fun upcoming(startOfToday: Date): Flow<List<PlanEntity>> = dao.getUpcoming(startOfToday)

    val drafts: Flow<List<PlanEntity>> get() = dao.getDrafts()

    fun plan(id: String): Flow<PlanEntity?> = dao.getById(id)

    suspend fun save(plan: PlanEntity) = dao.save(plan)

    suspend fun setManualDays(id: String, days: Int) = dao.setManualDays(id, days)

    suspend fun delete(id: String) = dao.delete(id)

    fun activities(planId: String): Flow<List<PlanActivityEntity>> = activityDao.getByPlan(planId)

    val plannedDays: Flow<List<PlannedDay>> get() = activityDao.getPlannedDays()

    fun costByCategory(planId: String): Flow<List<CategoryCost>> = activityDao.getCostByCategory(planId)

    suspend fun saveActivity(activity: PlanActivityEntity) = activityDao.save(activity)

    suspend fun deleteActivity(id: String) = activityDao.delete(id)

    fun stays(planId: String): Flow<List<PlanStayEntity>> = stayDao.getByPlan(planId)

    suspend fun saveStay(stay: PlanStayEntity) = stayDao.save(stay)

    suspend fun deleteStay(id: String) = stayDao.delete(id)
}
