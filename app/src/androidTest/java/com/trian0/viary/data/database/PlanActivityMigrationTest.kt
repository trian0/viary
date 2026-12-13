package com.trian0.viary.data.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.models.PlanActivityCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Banco v3 criado na mão (com um plano), aberto pelo Room com a MIGRATION_3_4. */
@RunWith(AndroidJUnit4::class)
class PlanActivityMigrationTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun createVersion3Database() {
        context.deleteDatabase(DB_NAME)
        val helper = object : SQLiteOpenHelper(context, DB_NAME, null, 3) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL(VIARY_V3)
                db.execSQL(CHECKPOINT_V3)
                db.execSQL(PLAN_V3)
                db.execSQL("INSERT INTO PlanEntity VALUES ('p1', 'Paraty', 'SP', 'Paraty', NULL, NULL, NULL, 1)")
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        helper.writableDatabase.close()
        helper.close()
    }

    @After
    fun cleanUp() {
        context.deleteDatabase(DB_NAME)
    }

    @Test
    fun migrate3To4_keepsPlansAndStoresActivities() = runBlocking {
        val db = Room.databaseBuilder(context, ViaryDatabase::class.java, DB_NAME)
            .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
            .build()

        val plan = db.planDao().getById("p1").first()
        assertEquals(1, plan?.manualDays)

        db.planActivityDao().save(
            PlanActivityEntity(
                id = "a1", planId = "p1", dayNumber = 1, category = PlanActivityCategory.FOOD,
                place = "Porto", startMinutes = 750, durationMinutes = 60, cost = 80.0, notes = null,
            )
        )
        assertEquals(listOf("a1"), db.planActivityDao().getByPlan("p1").first().map { it.id })
        db.close()
    }

    private companion object {
        const val DB_NAME = "activity-migration-test.db"

        const val VIARY_V3 = "CREATE TABLE IF NOT EXISTS `ViaryEntity` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
            "`origin` TEXT NOT NULL, `departureTime` INTEGER, `initialBudget` REAL NOT NULL, " +
            "`status` TEXT NOT NULL, `finalBudget` REAL NOT NULL, `kmEnd` REAL NOT NULL, " +
            "`selectedImage` TEXT, `climate` TEXT, `latitudeOrigin` REAL NOT NULL, " +
            "`longitudeOrigin` REAL NOT NULL, `latitudeArrival` REAL NOT NULL, " +
            "`longitudeArrival` REAL NOT NULL, `arrivalTime` INTEGER, PRIMARY KEY(`id`))"

        const val CHECKPOINT_V3 = "CREATE TABLE IF NOT EXISTS `checkpoints` (`id` TEXT NOT NULL, " +
            "`viaryId` TEXT NOT NULL, `placeName` TEXT NOT NULL, `time` INTEGER NOT NULL, " +
            "`expense` REAL NOT NULL, `imageUri` TEXT, `latitude` REAL NOT NULL, " +
            "`longitude` REAL NOT NULL, `images` TEXT NOT NULL, PRIMARY KEY(`id`))"

        const val PLAN_V3 = "CREATE TABLE IF NOT EXISTS `PlanEntity` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
            "`origin` TEXT NOT NULL, `destination` TEXT NOT NULL, `startDate` INTEGER, `endDate` INTEGER, " +
            "`coverImage` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
    }
}
