package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.DailyStudyLog
import com.example.model.ExamConfig
import com.example.model.FlashcardMastery
import com.example.model.OralChecklistItem
import com.example.model.SubjectExamPrep
import com.example.model.SubjectNotebook
import com.example.model.SyllabusChapter
import com.example.model.WeeklyChallenge
import kotlinx.coroutines.flow.Flow

class HscTypeConverters {
    @TypeConverter
    fun fromStringList(list: List<String>): String =
        list.joinToString(separator = ",")

    @TypeConverter
    fun toStringList(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else raw.split(",").filter { it.isNotBlank() }
}

@Dao
interface HscDao {
    // Exam Configs
    @Query("SELECT * FROM exam_config")
    fun observeAllExamConfigs(): Flow<List<ExamConfig>>

    @Query("SELECT * FROM exam_config")
    suspend fun getAllExamConfigsOnce(): List<ExamConfig>

    @Query("SELECT * FROM exam_config WHERE studentId = :studentId LIMIT 1")
    suspend fun getExamConfigOnce(studentId: String): ExamConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamConfig(config: ExamConfig)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamConfigs(configs: List<ExamConfig>)

    @Query("UPDATE exam_config SET oralExamEpochMillis = :oralMillis, writtenExamEpochMillis = :writtenMillis, dailyGoalHours = :dailyGoalHours, updatedAtMillis = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExamDates(
        studentId: String,
        oralMillis: Long,
        writtenMillis: Long,
        dailyGoalHours: Double,
        updatedAt: Long
    )

    @Query("UPDATE exam_config SET reminderEnabled = :enabled, reminderHour = :hour, reminderMinute = :minute, updatedAtMillis = :updatedAt")
    suspend fun updateReminderSettingsForAll(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        updatedAt: Long
    )

    // Chapters
    @Query("SELECT * FROM chapters ORDER BY subjectCode ASC, chapterNumber ASC")
    fun observeAllChapters(): Flow<List<SyllabusChapter>>

    @Query("SELECT * FROM chapters")
    suspend fun getAllChaptersOnce(): List<SyllabusChapter>

    @Query("SELECT COUNT(*) FROM chapters WHERE studentId = :studentId")
    suspend fun getChapterCountForStudent(studentId: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChapters(chapters: List<SyllabusChapter>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapters(chapters: List<SyllabusChapter>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapter(chapter: SyllabusChapter)

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    suspend fun getChapterByIdOnce(chapterId: String): SyllabusChapter?

    @Query("UPDATE chapters SET status = :status, updatedAtMillis = :updatedAt WHERE id = :chapterId")
    suspend fun updateChapterStatus(chapterId: String, status: String, updatedAt: Long)

    @Query("UPDATE chapters SET revised = :revised, updatedAtMillis = :updatedAt WHERE id = :chapterId")
    suspend fun updateChapterRevised(chapterId: String, revised: Boolean, updatedAt: Long)

    @Query("UPDATE chapters SET oralReady = :oralReady, updatedAtMillis = :updatedAt WHERE id = :chapterId")
    suspend fun updateChapterOralReady(chapterId: String, oralReady: Boolean, updatedAt: Long)

    @Query("UPDATE chapters SET notes = :notes, updatedAtMillis = :updatedAt WHERE id = :chapterId")
    suspend fun updateChapterNotes(chapterId: String, notes: String, updatedAt: Long)

    @Query("DELETE FROM chapters WHERE id = :chapterId")
    suspend fun deleteChapterById(chapterId: String)

    // Daily Logs
    @Query("SELECT * FROM daily_logs ORDER BY dateKey DESC")
    fun observeAllDailyLogs(): Flow<List<DailyStudyLog>>

    @Query("SELECT * FROM daily_logs")
    suspend fun getAllDailyLogsOnce(): List<DailyStudyLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyStudyLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLogs(logs: List<DailyStudyLog>)

    // Subject Prep & Timetable
    @Query("SELECT * FROM subject_prep")
    fun observeAllSubjectPrep(): Flow<List<SubjectExamPrep>>

    @Query("SELECT * FROM subject_prep")
    suspend fun getAllSubjectPrepOnce(): List<SubjectExamPrep>

    @Query("SELECT COUNT(*) FROM subject_prep WHERE studentId = :studentId")
    suspend fun getPrepCountForStudent(studentId: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSubjectPreps(preps: List<SubjectExamPrep>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjectPrep(prep: SubjectExamPrep)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjectPreps(preps: List<SubjectExamPrep>)

    // Oral & IT Practical Checklist
    @Query("SELECT * FROM oral_checklist ORDER BY subjectCode ASC, id ASC")
    fun observeAllOralChecklist(): Flow<List<OralChecklistItem>>

    @Query("SELECT * FROM oral_checklist")
    suspend fun getAllOralChecklistOnce(): List<OralChecklistItem>

    @Query("SELECT COUNT(*) FROM oral_checklist WHERE studentId = :studentId")
    suspend fun getOralChecklistCountForStudent(studentId: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOralChecklistItems(items: List<OralChecklistItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOralChecklistItems(items: List<OralChecklistItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOralChecklistItem(item: OralChecklistItem)

    @Query("UPDATE oral_checklist SET isDone = :isDone, updatedAtMillis = :updatedAt WHERE id = :itemId")
    suspend fun updateOralChecklistDone(itemId: String, isDone: Boolean, updatedAt: Long)

    @Query("DELETE FROM oral_checklist WHERE id = :itemId")
    suspend fun deleteOralChecklistItemById(itemId: String)

    // Flashcard Mastery
    @Query("SELECT * FROM flashcard_mastery")
    fun observeAllFlashcardMastery(): Flow<List<FlashcardMastery>>

    @Query("SELECT * FROM flashcard_mastery")
    suspend fun getAllFlashcardMasteryOnce(): List<FlashcardMastery>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcardMastery(item: FlashcardMastery)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcardMasteries(items: List<FlashcardMastery>)

    // Weekly Challenges
    @Query("SELECT * FROM weekly_challenge")
    fun observeAllWeeklyChallenges(): Flow<List<WeeklyChallenge>>

    @Query("SELECT * FROM weekly_challenge")
    suspend fun getAllWeeklyChallengesOnce(): List<WeeklyChallenge>

    @Query("SELECT * FROM weekly_challenge WHERE weekKey = :weekKey LIMIT 1")
    suspend fun getWeeklyChallengeOnce(weekKey: String): WeeklyChallenge?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyChallenge(challenge: WeeklyChallenge)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyChallenges(challenges: List<WeeklyChallenge>)

    // Subject Notebooks
    @Query("SELECT * FROM subject_notebooks ORDER BY isCustom ASC, subjectName ASC")
    fun observeAllSubjectNotebooks(): Flow<List<SubjectNotebook>>

    @Query("SELECT * FROM subject_notebooks")
    suspend fun getAllSubjectNotebooksOnce(): List<SubjectNotebook>

    @Query("SELECT COUNT(*) FROM subject_notebooks WHERE studentId = :studentId")
    suspend fun getNotebookCountForStudent(studentId: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSubjectNotebooks(items: List<SubjectNotebook>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjectNotebook(item: SubjectNotebook)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjectNotebooks(items: List<SubjectNotebook>)

    @Query("DELETE FROM subject_notebooks WHERE id = :notebookId")
    suspend fun deleteSubjectNotebookById(notebookId: String)

    // Clear tables before full backup restore
    @Query("DELETE FROM exam_config")
    suspend fun clearExamConfigs()

    @Query("DELETE FROM chapters")
    suspend fun clearChapters()

    @Query("DELETE FROM daily_logs")
    suspend fun clearDailyLogs()

    @Query("DELETE FROM subject_prep")
    suspend fun clearSubjectPreps()

    @Query("DELETE FROM oral_checklist")
    suspend fun clearOralChecklist()

    @Query("DELETE FROM flashcard_mastery")
    suspend fun clearFlashcardMastery()

    @Query("DELETE FROM weekly_challenge")
    suspend fun clearWeeklyChallenges()

    @Query("DELETE FROM subject_notebooks")
    suspend fun clearSubjectNotebooks()

    @Transaction
    suspend fun replaceAllData(
        configs: List<ExamConfig>,
        chapters: List<SyllabusChapter>,
        logs: List<DailyStudyLog>,
        preps: List<SubjectExamPrep>,
        oralItems: List<OralChecklistItem>,
        flashcards: List<FlashcardMastery>,
        challenges: List<WeeklyChallenge>,
        notebooks: List<SubjectNotebook>
    ) {
        clearExamConfigs()
        clearChapters()
        clearDailyLogs()
        clearSubjectPreps()
        clearOralChecklist()
        clearFlashcardMastery()
        clearWeeklyChallenges()
        clearSubjectNotebooks()

        if (configs.isNotEmpty()) upsertExamConfigs(configs)
        if (chapters.isNotEmpty()) upsertChapters(chapters)
        if (logs.isNotEmpty()) upsertDailyLogs(logs)
        if (preps.isNotEmpty()) upsertSubjectPreps(preps)
        if (oralItems.isNotEmpty()) upsertOralChecklistItems(oralItems)
        if (flashcards.isNotEmpty()) upsertFlashcardMasteries(flashcards)
        if (challenges.isNotEmpty()) upsertWeeklyChallenges(challenges)
        if (notebooks.isNotEmpty()) upsertSubjectNotebooks(notebooks)
    }
}

@Database(
    entities = [
        ExamConfig::class,
        SyllabusChapter::class,
        DailyStudyLog::class,
        SubjectExamPrep::class,
        OralChecklistItem::class,
        FlashcardMastery::class,
        WeeklyChallenge::class,
        SubjectNotebook::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(HscTypeConverters::class)
abstract class HscDatabase : RoomDatabase() {
    abstract fun hscDao(): HscDao

    companion object {
        @Volatile
        private var instance: HscDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `subject_notebooks` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `subjectName` TEXT NOT NULL, `subjectCode` TEXT NOT NULL, `notebookType` TEXT NOT NULL, `completedChapters` INTEGER NOT NULL, `totalChapters` INTEGER NOT NULL, `status` TEXT NOT NULL, `notes` TEXT NOT NULL, `isCustom` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        fun getInstance(context: Context): HscDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HscDatabase::class.java,
                    "hsc_commerce_tracker.db"
                )
                    .addMigrations(MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
