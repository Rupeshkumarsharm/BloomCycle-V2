package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    UserProfileEntity::class,
    DailyEntryEntity::class,
    CycleEntity::class,
    CustomOptionEntity::class
  ],
  version = 4,
  exportSchema = true
)
@TypeConverters(Converters::class)
abstract class BloomDatabase : RoomDatabase() {
  abstract fun userProfileDao(): UserProfileDao
  abstract fun dailyEntryDao(): DailyEntryDao
  abstract fun cycleDao(): CycleDao
  abstract fun customOptionDao(): CustomOptionDao

  companion object {
    @Volatile
    private var INSTANCE: BloomDatabase? = null

    /**
     * Migrates v2 -> v3: rebuilds custom_options with COLLATE NOCASE on label,
     * deduplicates any pre-existing case-insensitive duplicates, and adds the
     * unique index on (type, label) while preserving all user data.
     */
    val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `custom_options_new` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `type` TEXT NOT NULL,
            `label` TEXT NOT NULL COLLATE NOCASE,
            `createdAtMillis` INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          INSERT INTO `custom_options_new` (`id`, `type`, `label`, `createdAtMillis`)
          SELECT MIN(`id`), `type`, TRIM(`label`), MIN(`createdAtMillis`)
          FROM `custom_options`
          WHERE TRIM(`label`) != ''
          GROUP BY `type`, LOWER(TRIM(`label`))
          """.trimIndent()
        )
        db.execSQL("DROP TABLE `custom_options`")
        db.execSQL("ALTER TABLE `custom_options_new` RENAME TO `custom_options`")
        db.execSQL(
          "CREATE UNIQUE INDEX IF NOT EXISTS `index_custom_options_type_label` ON `custom_options` (`type`, `label`)"
        )
      }
    }

    /**
     * Migrates v3 -> v4: makes user_profile.dob and cycles.userAgeAtStart nullable so missing
     * or invalid dates of birth are represented cleanly without fabricated defaults, while
     * preserving all existing profile, daily entry, cycle, and custom option records.
     */
    val MIGRATION_3_4 = object : Migration(3, 4) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `user_profile_new` (
            `id` TEXT NOT NULL,
            `name` TEXT NOT NULL,
            `dob` TEXT,
            `relationshipStatus` TEXT NOT NULL,
            `customRelationshipLabel` TEXT NOT NULL,
            `defaultCycleLength` INTEGER NOT NULL,
            `createdAtMillis` INTEGER NOT NULL,
            PRIMARY KEY(`id`)
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          INSERT INTO `user_profile_new` (
            `id`, `name`, `dob`, `relationshipStatus`, `customRelationshipLabel`,
            `defaultCycleLength`, `createdAtMillis`
          )
          SELECT `id`, `name`, `dob`, `relationshipStatus`, `customRelationshipLabel`,
            `defaultCycleLength`, `createdAtMillis`
          FROM `user_profile`
          """.trimIndent()
        )
        db.execSQL("DROP TABLE `user_profile`")
        db.execSQL("ALTER TABLE `user_profile_new` RENAME TO `user_profile`")

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `cycles_new` (
            `cycleIndex` INTEGER NOT NULL,
            `startDate` TEXT NOT NULL,
            `endDate` TEXT NOT NULL,
            `periodDurationDays` INTEGER NOT NULL,
            `cycleLengthDays` INTEGER,
            `averageCrampScore` REAL NOT NULL,
            `maxCrampScore` INTEGER NOT NULL,
            `totalSymptomLogs` INTEGER NOT NULL,
            `associatedSymptoms` TEXT NOT NULL,
            `symptomCounts` TEXT NOT NULL,
            `moodCounts` TEXT NOT NULL,
            `dominantMood` TEXT,
            `userAgeAtStart` INTEGER,
            `updatedAtMillis` INTEGER NOT NULL,
            PRIMARY KEY(`cycleIndex`)
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          INSERT INTO `cycles_new` (
            `cycleIndex`, `startDate`, `endDate`, `periodDurationDays`, `cycleLengthDays`,
            `averageCrampScore`, `maxCrampScore`, `totalSymptomLogs`, `associatedSymptoms`,
            `symptomCounts`, `moodCounts`, `dominantMood`, `userAgeAtStart`, `updatedAtMillis`
          )
          SELECT `cycleIndex`, `startDate`, `endDate`, `periodDurationDays`, `cycleLengthDays`,
            `averageCrampScore`, `maxCrampScore`, `totalSymptomLogs`, `associatedSymptoms`,
            `symptomCounts`, `moodCounts`, `dominantMood`, `userAgeAtStart`, `updatedAtMillis`
          FROM `cycles`
          """.trimIndent()
        )
        db.execSQL("DROP TABLE `cycles`")
        db.execSQL("ALTER TABLE `cycles_new` RENAME TO `cycles`")
        db.execSQL(
          "CREATE UNIQUE INDEX IF NOT EXISTS `index_cycles_startDate` ON `cycles` (`startDate`)"
        )
      }
    }

    fun getInstance(context: Context): BloomDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          BloomDatabase::class.java,
          "bloomcycle_local.db"
        )
          .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
