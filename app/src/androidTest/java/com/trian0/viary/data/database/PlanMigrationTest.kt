package com.trian0.viary.data.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.trian0.viary.data.database.entities.PlanEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

/**
 * Cria um banco na versão 2 na mão e abre com o Room aplicando a MIGRATION_2_3.
 * O Room valida o schema resultante ao abrir, então um SQL de migração fora do esperado quebra o teste.
 */
@RunWith(AndroidJUnit4::class)
class PlanMigrationTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun createVersion2Database() {
        context.deleteDatabase(DB_NAME)
        val helper = object : SQLiteOpenHelper(context, DB_NAME, null, 2) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL(VIARY_V2)
                db.execSQL(CHECKPOINT_V2)
                db.execSQL(
                    "INSERT INTO ViaryEntity VALUES ('v1', 'Rota', 'SP', 1, 0, 'COMPLETED', 0, 10, " +
                        "NULL, NULL, 0, 0, 0, 0, NULL)"
                )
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
    fun migrate2To3_keepsViariesAndAcceptsPlans() = runBlocking {
        val db = Room.databaseBuilder(context, ViaryDatabase::class.java, DB_NAME)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
            .build()

        assertEquals(listOf("v1"), db.viaryDao().getAll().first().map { it.id })

        db.planDao().save(
            PlanEntity(
                id = "p1", name = "Paraty", origin = "SP", destination = "Paraty",
                startDate = null, endDate = null, coverImage = null, createdAt = Date(),
            )
        )
        assertEquals(listOf("p1"), db.planDao().getDrafts().first().map { it.id })
        db.close()
    }

    private companion object {
        const val DB_NAME = "migration-test.db"

        const val VIARY_V2 = "CREATE TABLE IF NOT EXISTS `ViaryEntity` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
            "`origin` TEXT NOT NULL, `departureTime` INTEGER, `initialBudget` REAL NOT NULL, " +
            "`status` TEXT NOT NULL, `finalBudget` REAL NOT NULL, `kmEnd` REAL NOT NULL, " +
            "`selectedImage` TEXT, `climate` TEXT, `latitudeOrigin` REAL NOT NULL, " +
            "`longitudeOrigin` REAL NOT NULL, `latitudeArrival` REAL NOT NULL, " +
            "`longitudeArrival` REAL NOT NULL, `arrivalTime` INTEGER, PRIMARY KEY(`id`))"

        const val CHECKPOINT_V2 = "CREATE TABLE IF NOT EXISTS `checkpoints` (`id` TEXT NOT NULL, " +
            "`viaryId` TEXT NOT NULL, `placeName` TEXT NOT NULL, `time` INTEGER NOT NULL, " +
            "`expense` REAL NOT NULL, `imageUri` TEXT, `latitude` REAL NOT NULL, " +
            "`longitude` REAL NOT NULL, `images` TEXT NOT NULL, PRIMARY KEY(`id`))"
    }
}
