package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [CreatorProfileEntity::class, ReelInsightEntity::class],
  version = 8,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun reelMetricsDao(): ReelMetricsDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    private val MIGRATION_4_5 =
      object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE reel_insights ADD COLUMN likeTimingCurveCsv TEXT NOT NULL DEFAULT '1.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0,0.0'"
          )
        }
      }

    private val MIGRATION_5_6 =
      object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE reel_insights ADD COLUMN viewsXAxisLabelsCsv TEXT NOT NULL DEFAULT '0,3h,6h'"
          )
        }
      }

    private val MIGRATION_6_7 =
      object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE reel_insights ADD COLUMN viewsProgressFraction REAL NOT NULL DEFAULT 1.0"
          )
          db.execSQL(
            "ALTER TABLE reel_insights ADD COLUMN viewsChartMaxOverride INTEGER NOT NULL DEFAULT 0"
          )
        }
      }

    private val MIGRATION_7_8 =
      object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE reel_insights ADD COLUMN videoPath TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "reel_metrics_db",
              )
              .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
