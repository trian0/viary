package com.trian0.viary.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.trian0.viary.data.database.dao.CheckpointDao
import com.trian0.viary.data.database.dao.PlanActivityDao
import com.trian0.viary.data.database.dao.PlanDao
import com.trian0.viary.data.database.dao.PlanStayDao
import com.trian0.viary.data.database.dao.ViaryDao
import com.trian0.viary.data.database.entities.CheckpointEntity
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.database.entities.PlanStayEntity
import com.trian0.viary.data.database.entities.ViaryEntity
import com.trian0.viary.data.utils.Converters

@Database(
    entities = [
        ViaryEntity::class,
        CheckpointEntity::class,
        PlanEntity::class,
        PlanActivityEntity::class,
        PlanStayEntity::class,
    ],
    version = 5,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ViaryDatabase : RoomDatabase() {
    abstract fun viaryDao(): ViaryDao
    abstract fun checkpointDao(): CheckpointDao
    abstract fun planDao(): PlanDao
    abstract fun planActivityDao(): PlanActivityDao
    abstract fun planStayDao(): PlanStayDao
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

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE PlanEntity ADD COLUMN manualDays INTEGER NOT NULL DEFAULT 1")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `PlanActivityEntity` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, " +
                "`dayNumber` INTEGER NOT NULL, `category` TEXT NOT NULL, `place` TEXT NOT NULL, " +
                "`startMinutes` INTEGER NOT NULL, `durationMinutes` INTEGER, `cost` REAL, `notes` TEXT, " +
                "PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `PlanEntity`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_PlanActivityEntity_planId` ON `PlanActivityEntity` (`planId`)")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `PlanStayEntity` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, " +
                "`name` TEXT NOT NULL, `address` TEXT, `checkInMinutes` INTEGER, `confirmation` TEXT, " +
                "PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `PlanEntity`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_PlanStayEntity_planId` ON `PlanStayEntity` (`planId`)")
    }
}
