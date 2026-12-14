package com.trian0.viary.data.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.trian0.viary.data.database.ViaryDatabase
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.models.PlanActivityCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

@RunWith(AndroidJUnit4::class)
class PlanActivityDaoTest {

    private lateinit var db: ViaryDatabase
    private lateinit var planDao: PlanDao
    private lateinit var dao: PlanActivityDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ViaryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        planDao = db.planDao()
        dao = db.planActivityDao()
        runBlocking {
            planDao.save(plan("p1"))
            planDao.save(plan("p2"))
        }
    }

    @After
    fun teardown() {
        db.close()
    }

    private fun plan(id: String) = PlanEntity(
        id = id, name = id, origin = "A", destination = "B",
        startDate = null, endDate = null, coverImage = null, createdAt = Date(),
    )

    private fun activity(
        id: String,
        planId: String = "p1",
        day: Int = 1,
        start: Int = 480,
        category: PlanActivityCategory = PlanActivityCategory.SIGHTSEEING,
        cost: Double? = null,
    ) = PlanActivityEntity(
        id = id, planId = planId, dayNumber = day, category = category,
        place = id, startMinutes = start, durationMinutes = null, cost = cost, notes = null,
    )

    @Test
    fun getByPlan_ordersByDayThenStart() = runBlocking {
        dao.save(activity("d2", day = 2, start = 60))
        dao.save(activity("d1late", day = 1, start = 900))
        dao.save(activity("d1early", day = 1, start = 420))
        dao.save(activity("other", planId = "p2"))

        assertEquals(listOf("d1early", "d1late", "d2"), dao.getByPlan("p1").first().map { it.id })
    }

    @Test
    fun plannedDays_listEachDayOncePerPlan() = runBlocking {
        dao.save(activity("a"))
        dao.save(activity("b"))
        dao.save(activity("b2", day = 3))
        dao.save(activity("c", planId = "p2"))

        val planned = dao.getPlannedDays().first().map { it.planId to it.dayNumber }.toSet()

        assertEquals(setOf("p1" to 1, "p1" to 3, "p2" to 1), planned)
    }

    @Test
    fun costByCategory_sumsAndIgnoresNullCosts() = runBlocking {
        dao.save(activity("f1", category = PlanActivityCategory.FOOD, cost = 80.0))
        dao.save(activity("f2", category = PlanActivityCategory.FOOD, cost = 120.0))
        dao.save(activity("t1", category = PlanActivityCategory.SIGHTSEEING, cost = 100.0))
        dao.save(activity("free", category = PlanActivityCategory.DRIVE, cost = null))
        dao.save(activity("other", planId = "p2", category = PlanActivityCategory.FOOD, cost = 999.0))

        val totals = dao.getCostByCategory("p1").first().associate { it.category to it.total }

        assertEquals(
            mapOf(PlanActivityCategory.FOOD to 200.0, PlanActivityCategory.SIGHTSEEING to 100.0),
            totals,
        )
    }

    @Test
    fun deletingPlan_cascadesToActivities() = runBlocking {
        dao.save(activity("a"))
        planDao.delete("p1")

        assertEquals(emptyList<PlanActivityEntity>(), dao.getByPlan("p1").first())
    }

    @Test
    fun setManualDays_keepsTheActivities() = runBlocking {
        dao.save(activity("a"))

        planDao.setManualDays("p1", 4)

        assertEquals(4, planDao.getById("p1").first()?.manualDays)
        assertEquals(listOf("a"), dao.getByPlan("p1").first().map { it.id })
    }

    @Test
    fun delete_removesOnlyThatActivity() = runBlocking {
        dao.save(activity("a"))
        dao.save(activity("b"))
        dao.delete("a")

        assertEquals(listOf("b"), dao.getByPlan("p1").first().map { it.id })
    }
}
