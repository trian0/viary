package com.trian0.viary.data.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.trian0.viary.data.database.ViaryDatabase
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.database.entities.PlanStayEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

@RunWith(AndroidJUnit4::class)
class PlanStayDaoTest {

    private lateinit var db: ViaryDatabase
    private lateinit var dao: PlanStayDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ViaryDatabase::class.java).allowMainThreadQueries().build()
        dao = db.planStayDao()
        runBlocking {
            listOf("p1", "p2").forEach {
                db.planDao().save(
                    PlanEntity(id = it, name = it, origin = "A", destination = "B", startDate = null, endDate = null, coverImage = null, createdAt = Date())
                )
            }
        }
    }

    @After
    fun teardown() {
        db.close()
    }

    private fun stay(id: String, planId: String = "p1") =
        PlanStayEntity(id = id, planId = planId, name = id, address = null, checkInMinutes = null, confirmation = null)

    @Test
    fun getByPlan_returnsOnlyThatPlanInInsertionOrder() = runBlocking {
        dao.save(stay("first"))
        dao.save(stay("other", planId = "p2"))
        dao.save(stay("second"))

        assertEquals(listOf("first", "second"), dao.getByPlan("p1").first().map { it.id })
    }

    @Test
    fun deletingPlan_cascadesToStays() = runBlocking {
        dao.save(stay("a"))
        db.planDao().delete("p1")

        assertEquals(emptyList<PlanStayEntity>(), dao.getByPlan("p1").first())
    }

    @Test
    fun delete_removesOnlyThatStay() = runBlocking {
        dao.save(stay("a"))
        dao.save(stay("b"))
        dao.delete("a")

        assertEquals(listOf("b"), dao.getByPlan("p1").first().map { it.id })
    }
}
