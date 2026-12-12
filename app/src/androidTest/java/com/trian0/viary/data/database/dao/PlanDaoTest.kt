package com.trian0.viary.data.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.trian0.viary.data.database.ViaryDatabase
import com.trian0.viary.data.database.entities.PlanEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar
import java.util.Date

@RunWith(AndroidJUnit4::class)
class PlanDaoTest {

    private lateinit var db: ViaryDatabase
    private lateinit var dao: PlanDao

    private val day = 24 * 60 * 60 * 1000L
    private val now = Date()
    private val startOfToday = Calendar.getInstance().apply {
        time = now
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ViaryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.planDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    private fun plan(id: String, start: Date?, end: Date? = null) = PlanEntity(
        id = id, name = id, origin = "A", destination = "B",
        startDate = start, endDate = end, coverImage = null, createdAt = now,
    )

    @Test
    fun upcoming_ordersByStartAndSkipsPastAndDrafts() = runBlocking {
        dao.save(plan("later", Date(now.time + 10 * day)))
        dao.save(plan("sooner", Date(now.time + 2 * day), Date(now.time + 4 * day)))
        dao.save(plan("past", Date(now.time - 10 * day), Date(now.time - 8 * day)))
        dao.save(plan("draft", null))

        assertEquals(listOf("sooner", "later"), dao.getUpcoming(startOfToday).first().map { it.id })
    }

    @Test
    fun upcoming_keepsTripInProgressUntilEndDate() = runBlocking {
        dao.save(plan("ongoing", Date(now.time - day), Date(now.time + day)))

        assertEquals(listOf("ongoing"), dao.getUpcoming(startOfToday).first().map { it.id })
    }

    @Test
    fun upcoming_keepsTripOnItsLastDay() = runBlocking {
        dao.save(plan("lastDay", Date(startOfToday.time - 2 * day), startOfToday))

        assertEquals(listOf("lastDay"), dao.getUpcoming(startOfToday).first().map { it.id })
    }

    @Test
    fun upcoming_dropsPastPlanWithoutEndDate() = runBlocking {
        dao.save(plan("pastSingleDay", Date(now.time - 30 * day)))
        dao.save(plan("todaySingleDay", startOfToday))

        assertEquals(listOf("todaySingleDay"), dao.getUpcoming(startOfToday).first().map { it.id })
    }

    @Test
    fun drafts_onlyPlansWithoutStartDate() = runBlocking {
        dao.save(plan("draft", null))
        dao.save(plan("dated", Date(now.time + day)))

        assertEquals(listOf("draft"), dao.getDrafts().first().map { it.id })
    }

    @Test
    fun delete_removesPlan() = runBlocking {
        dao.save(plan("p", null))
        dao.delete("p")

        assertNull(dao.getById("p").first())
    }
}
