package com.trian0.viary.data.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.trian0.viary.data.database.entities.PlanStayEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Banco v4 criado na mão (plano com atividade), aberto pelo Room com a MIGRATION_4_5. */
@RunWith(AndroidJUnit4::class)
class PlanStayMigrationTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun createVersion4Database() {
        context.deleteDatabase(DB_NAME)
        val helper = object : SQLiteOpenHelper(context, DB_NAME, null, 4) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL(VIARY_V4)
                db.execSQL(CHECKPOINT_V4)
                db.execSQL(PLAN_V4)
                db.execSQL(ACTIVITY_V4)
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_PlanActivityEntity_planId` ON `PlanActivityEntity` (`planId`)")
                db.execSQL("INSERT INTO PlanEntity VALUES ('p1', 'Paraty', 'SP', 'Paraty', NULL, NULL, NULL, 1, 1)")
                db.execSQL("INSERT INTO PlanActivityEntity VALUES ('a1', 'p1', 1, 'FOOD', 'Porto', 720, NULL, 80.0, NULL)")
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
    fun migrate4To5_keepsActivitiesAndStoresStays() = runBlocking {
        val db = Room.databaseBuilder(context, ViaryDatabase::class.java, DB_NAME)
            .addMigrations(MIGRATION_4_5)
            .build()

        assertEquals(listOf("a1"), db.planActivityDao().getByPlan("p1").first().map { it.id })

        db.planStayDao().save(
            PlanStayEntity(id = "s1", planId = "p1", name = "Pousada", address = null, checkInMinutes = 840, confirmation = "X1")
        )
        assertEquals(listOf("s1"), db.planStayDao().getByPlan("p1").first().map { it.id })
        db.close()
    }

    private companion object {
        const val DB_NAME = "stay-migration-test.db"

        const val VIARY_V4 = "CREATE TABLE IF NOT EXISTS `ViaryEntity` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
            "`origin` TEXT NOT NULL, `departureTime` INTEGER, `initialBudget` REAL NOT NULL, " +
            "`status` TEXT NOT NULL, `finalBudget` REAL NOT NULL, `kmEnd` REAL NOT NULL, " +
            "`selectedImage` TEXT, `climate` TEXT, `latitudeOrigin` REAL NOT NULL, " +
            "`longitudeOrigin` REAL NOT NULL, `latitudeArrival` REAL NOT NULL, " +
            "`longitudeArrival` REAL NOT NULL, `arrivalTime` INTEGER, PRIMARY KEY(`id`))"

        const val CHECKPOINT_V4 = "CREATE TABLE IF NOT EXISTS `checkpoints` (`id` TEXT NOT NULL, " +
            "`viaryId` TEXT NOT NULL, `placeName` TEXT NOT NULL, `time` INTEGER NOT NULL, " +
            "`expense` REAL NOT NULL, `imageUri` TEXT, `latitude` REAL NOT NULL, " +
            "`longitude` REAL NOT NULL, `images` TEXT NOT NULL, PRIMARY KEY(`id`))"

        const val PLAN_V4 = "CREATE TABLE IF NOT EXISTS `PlanEntity` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
            "`origin` TEXT NOT NULL, `destination` TEXT NOT NULL, `startDate` INTEGER, `endDate` INTEGER, " +
            "`coverImage` TEXT, `createdAt` INTEGER NOT NULL, `manualDays` INTEGER NOT NULL DEFAULT 1, " +
            "PRIMARY KEY(`id`))"

        const val ACTIVITY_V4 = "CREATE TABLE IF NOT EXISTS `PlanActivityEntity` (`id` TEXT NOT NULL, " +
            "`planId` TEXT NOT NULL, `dayNumber` INTEGER NOT NULL, `category` TEXT NOT NULL, " +
            "`place` TEXT NOT NULL, `startMinutes` INTEGER NOT NULL, `durationMinutes` INTEGER, " +
            "`cost` REAL, `notes` TEXT, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES " +
            "`PlanEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
    }
}
