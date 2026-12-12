package com.trian0.viary.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.trian0.viary.data.database.dao.CheckpointDao
import com.trian0.viary.data.database.dao.PlanDao
import com.trian0.viary.data.database.dao.ViaryDao
import com.trian0.viary.data.database.entities.CheckpointEntity
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.database.entities.ViaryEntity
import com.trian0.viary.data.utils.Converters

@Database(
    entities = [
        ViaryEntity::class,
        CheckpointEntity::class,
        PlanEntity::class,
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ViaryDatabase : RoomDatabase() {
    abstract fun viaryDao(): ViaryDao
    abstract fun checkpointDao(): CheckpointDao
    abstract fun planDao(): PlanDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE ViaryEntity ADD COLUMN arrivalTime INTEGER")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `PlanEntity` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
                "`origin` TEXT NOT NULL, `destination` TEXT NOT NULL, `startDate` INTEGER, " +
                "`endDate` INTEGER, `coverImage` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
        )
    }
}
