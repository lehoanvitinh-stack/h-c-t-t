package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        DailyStudyLogEntity::class,
        UserFlashcardEntity::class,
        FlashcardMasteryEntity::class,
        CachedTopicEntity::class,
        CachedFlashcardEntity::class,
        CachedExerciseEntity::class,
        ExamAttemptEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: StudyDatabase? = null

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cached_topics ADD COLUMN isAdvanced INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cached_topics ADD COLUMN sourceLabel TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cached_topics ADD COLUMN fingerprint TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cached_flashcards ADD COLUMN fingerprint TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cached_exercises ADD COLUMN difficulty TEXT NOT NULL DEFAULT 'standard'")
                db.execSQL("ALTER TABLE cached_exercises ADD COLUMN sourceLabel TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cached_exercises ADD COLUMN fingerprint TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS exam_attempts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        examType TEXT NOT NULL,
                        subjectId TEXT,
                        grade INTEGER NOT NULL,
                        correctCount INTEGER NOT NULL,
                        totalCount INTEGER NOT NULL,
                        scoreTen REAL NOT NULL,
                        durationSeconds INTEGER NOT NULL,
                        completedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): StudyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    "hoc_tot_study.db",
                )
                    .addMigrations(MIGRATION_4_5)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
