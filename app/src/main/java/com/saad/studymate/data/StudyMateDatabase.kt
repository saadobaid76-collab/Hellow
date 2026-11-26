package com.saad.studymate.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SubjectEntity::class,
        TaskEntity::class,
        StudySessionEntity::class,
        WeeklyGoalEntity::class,
        StudyNoteEntity::class,
        QuizRecordEntity::class,
        ReminderScheduleEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class StudyMateDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun taskDao(): TaskDao
    abstract fun sessionDao(): StudySessionDao
    abstract fun weeklyGoalDao(): WeeklyGoalDao
    abstract fun noteDao(): StudyNoteDao
    abstract fun quizDao(): QuizRecordDao
    abstract fun reminderDao(): ReminderScheduleDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE tasks ADD COLUMN completedAtMillis INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        @Volatile private var INSTANCE: StudyMateDatabase? = null

        fun get(context: Context): StudyMateDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                StudyMateDatabase::class.java,
                "studymate.db"
            ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
        }
    }
}
