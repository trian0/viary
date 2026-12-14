package com.trian0.viary.data.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.trian0.viary.data.database.ViaryDatabase
import com.trian0.viary.data.database.entities.CheckpointEntity
import com.trian0.viary.data.database.entities.ViaryEntity
import com.trian0.viary.data.models.Viary
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

@RunWith(AndroidJUnit4::class)
class CheckpointDaoTest {

    private lateinit var db: ViaryDatabase
    private lateinit var dao: CheckpointDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ViaryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.checkpointDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    private fun checkpoint(id: String, viaryId: String) = CheckpointEntity(
        id = id,
        viaryId = viaryId,
        placeName = "Local",
        time = Date(0),
        expense = 10.0,
    )

    @Test
    fun insert_and_getByViaryId() = runBlocking {
        dao.insert(checkpoint("cp1", "viary1"))
        val result = dao.getByViaryId("viary1")
        assertEquals(1, result.size)
        assertEquals("cp1", result[0].id)
    }

    @Test
    fun getByViaryId_returnsAllForSameViary() = runBlocking {
        dao.insert(checkpoint("cp1", "viary1"))
        dao.insert(checkpoint("cp2", "viary1"))
        dao.insert(checkpoint("cp3", "viary2"))
        val result = dao.getByViaryId("viary1")
        assertEquals(2, result.size)
    }

    @Test
    fun getByViaryId_returnsEmptyForUnknownId() = runBlocking {
        val result = dao.getByViaryId("nonexistent")
        assertTrue(result.isEmpty())
    }

    private fun viary(id: String, status: Viary.ViaryStatus) = ViaryEntity(
        id = id,
        name = "Viagem",
        origin = "Origem",
        departureTime = Date(0),
        initialBudget = 100.0,
        status = status,
        finalBudget = 100.0,
        kmEnd = 0f,
        selectedImage = null,
        climate = null,
        latitudeOrigin = 0.0,
        longitudeOrigin = 0.0,
        latitudeArrival = 0.0,
        longitudeArrival = 0.0,
    )

    private fun checkpointAt(id: String, viaryId: String, time: Long, expense: Double) =
        checkpoint(id, viaryId).copy(time = Date(time), expense = expense)

    @Test
    fun getExpenseTotalsOfCompleted_sumsPerCompletedViaryOnly() = runBlocking {
        db.viaryDao().save(viary("done", Viary.ViaryStatus.COMPLETED))
        db.viaryDao().save(viary("going", Viary.ViaryStatus.IN_PROGRESS))
        dao.insert(checkpointAt("cp1", "done", 1, 100.5))
        dao.insert(checkpointAt("cp2", "done", 2, 125.0))
        dao.insert(checkpointAt("cp3", "going", 3, 50.0))

        val totals = dao.getExpenseTotalsOfCompleted()

        assertEquals(1, totals.size)
        assertEquals("done", totals[0].viaryId)
        assertEquals(225.5, totals[0].total, 0.001)
    }

    @Test
    fun getLastOfCompleted_returnsLatestCheckpointOfEachCompletedViary() = runBlocking {
        db.viaryDao().save(viary("a", Viary.ViaryStatus.COMPLETED))
        db.viaryDao().save(viary("b", Viary.ViaryStatus.COMPLETED))
        db.viaryDao().save(viary("empty", Viary.ViaryStatus.COMPLETED))
        db.viaryDao().save(viary("going", Viary.ViaryStatus.IN_PROGRESS))
        dao.insert(checkpointAt("a1", "a", 10, 1.0))
        dao.insert(checkpointAt("a2", "a", 20, 1.0))
        dao.insert(checkpointAt("b1", "b", 5, 1.0))
        dao.insert(checkpointAt("g1", "going", 30, 1.0))

        val last = dao.getLastOfCompleted().associateBy { it.viaryId }

        assertEquals(setOf("a", "b"), last.keys)
        assertEquals("a2", last.getValue("a").id)
        assertEquals("b1", last.getValue("b").id)
    }
}
