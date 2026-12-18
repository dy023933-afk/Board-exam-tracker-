package com.example.data

import android.content.Context
import com.example.data.local.HscDao
import com.example.data.local.HscDatabase
import com.example.model.ChapterStatus
import com.example.model.DailyStatus
import com.example.model.DailyStudyLog
import com.example.model.ExamConfig
import com.example.model.FlashcardMastery
import com.example.model.HscDefaults
import com.example.model.NotebookStatus
import com.example.model.OralChecklistItem
import com.example.model.StudentProfile
import com.example.model.SubjectExamPrep
import com.example.model.SubjectInfo
import com.example.model.SubjectNotebook
import com.example.model.SyllabusChapter
import com.example.model.WeeklyChallenge
import com.example.widget.HscCountdownWidgetProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class HscRepository(
    private val dao: HscDao,
    private val appContext: Context? = null
) {

    private val seedMutex = Mutex()

    constructor(context: Context) : this(
        dao = HscDatabase.getInstance(context).hscDao(),
        appContext = context.applicationContext
    )

    private fun refreshHomeWidget() {
        appContext?.let { HscCountdownWidgetProvider.requestWidgetRefresh(it) }
    }

    fun observeAllExamConfigs(): Flow<List<ExamConfig>> = dao.observeAllExamConfigs()

    fun observeAllChapters(): Flow<List<SyllabusChapter>> = dao.observeAllChapters()

    fun observeAllDailyLogs(): Flow<List<DailyStudyLog>> = dao.observeAllDailyLogs()

    fun observeAllSubjectPrep(): Flow<List<SubjectExamPrep>> = dao.observeAllSubjectPrep()

    fun observeAllOralChecklist(): Flow<List<OralChecklistItem>> = dao.observeAllOralChecklist()

    fun observeAllFlashcardMastery(): Flow<List<FlashcardMastery>> = dao.observeAllFlashcardMastery()

    fun observeAllWeeklyChallenges(): Flow<List<WeeklyChallenge>> = dao.observeAllWeeklyChallenges()

    fun observeAllSubjectNotebooks(): Flow<List<SubjectNotebook>> = dao.observeAllSubjectNotebooks()

    suspend fun ensureInitialDataSeeded(): Result<Unit> = seedMutex.withLock {
        return try {
            val isFreshDatabase = dao.getAllExamConfigsOnce().isEmpty() &&
                dao.getAllChaptersOnce().isEmpty() &&
                dao.getAllSubjectNotebooksOnce().isEmpty()

            if (isFreshDatabase && appContext != null) {
                val preloadedJson = withContext(Dispatchers.IO) {
                    runCatching {
                        appContext.assets.open("initial_backup.json").bufferedReader().use { it.readText() }
                    }.getOrNull()
                }
                if (!preloadedJson.isNullOrBlank()) {
                    val snapshot = runCatching { BackupManager.deserialize(preloadedJson) }.getOrNull()
                    if (snapshot != null) {
                        dao.replaceAllData(
                            configs = snapshot.configs,
                            chapters = snapshot.chapters,
                            logs = snapshot.logs,
                            preps = snapshot.preps,
                            oralItems = snapshot.oralItems,
                            flashcards = snapshot.flashcards,
                            challenges = snapshot.challenges,
                            notebooks = snapshot.notebooks
                        )
                    }
                }
            }

            val now = System.currentTimeMillis()
            StudentProfile.entries.forEach { profile ->
                val studentId = profile.id
                val existingConfig = dao.getExamConfigOnce(studentId)
                if (existingConfig == null) {
                    dao.upsertExamConfig(
                        ExamConfig(
                            studentId = studentId,
                            oralExamEpochMillis = HscDefaults.defaultOralExamMillis(),
                            writtenExamEpochMillis = HscDefaults.defaultWrittenExamMillis(),
                            oralTitle = "HSC Oral & Practicals",
                            writtenTitle = "HSC Written Board Exams",
                            dailyGoalHours = 6.0,
                            reminderEnabled = false,
                            reminderHour = 19,
                            reminderMinute = 30,
                            syllabusSeeded = true,
                            updatedAtMillis = now
                        )
                    )
                } else if (!existingConfig.syllabusSeeded) {
                    dao.upsertExamConfig(
                        existingConfig.copy(
                            syllabusSeeded = true,
                            updatedAtMillis = now
                        )
                    )
                }

                if (dao.getChapterCountForStudent(studentId) == 0) {
                    val chapters = HscDefaults.syllabusSeed.map { spec ->
                        SyllabusChapter(
                            id = "${studentId}_${spec.docId}",
                            studentId = studentId,
                            subjectCode = spec.subject.code,
                            chapterNumber = spec.chapterNumber,
                            title = spec.title,
                            status = ChapterStatus.NOT_STARTED.name,
                            revised = false,
                            oralReady = false,
                            weightageMarks = spec.weightageMarks,
                            notes = "",
                            updatedAtMillis = now
                        )
                    }
                    dao.insertChapters(chapters)
                }

                if (dao.getPrepCountForStudent(studentId) == 0) {
                    val preps = SubjectInfo.entries.map { subject ->
                        SubjectExamPrep(
                            id = "${studentId}_${subject.code}",
                            studentId = studentId,
                            subjectCode = subject.code,
                            journalDone = false,
                            oralPrepDone = false,
                            mockPapersSolved = 0,
                            targetScore = 85,
                            paperDateText = subject.defaultPaperDate,
                            paperEpochMillis = HscDefaults.defaultSubjectPaperMillis(subject),
                            updatedAtMillis = now
                        )
                    }
                    dao.insertSubjectPreps(preps)
                }

                if (dao.getOralChecklistCountForStudent(studentId) == 0) {
                    val oralItems = HscDefaults.oralChecklistSeed.map { spec ->
                        OralChecklistItem(
                            id = "${studentId}_${spec.itemId}",
                            studentId = studentId,
                            subjectCode = spec.subject.code,
                            category = spec.category,
                            title = spec.title,
                            isDone = false,
                            updatedAtMillis = now
                        )
                    }
                    dao.insertOralChecklistItems(oralItems)
                }

                if (dao.getNotebookCountForStudent(studentId) == 0) {
                    val notebooks = SubjectInfo.entries.map { subject ->
                        val chapterCount = HscDefaults.syllabusSeed.count { it.subject == subject }
                        SubjectNotebook(
                            id = "${studentId}_nb_${subject.code.lowercase()}",
                            studentId = studentId,
                            subjectName = subject.fullTitle,
                            subjectCode = subject.code,
                            notebookType = if (subject == SubjectInfo.IT) "Practical Journal" else "Fair Notebook",
                            completedChapters = 0,
                            totalChapters = chapterCount.coerceAtLeast(1),
                            status = NotebookStatus.BAKI.name,
                            notes = "",
                            isCustom = false,
                            updatedAtMillis = now
                        )
                    }
                    dao.insertSubjectNotebooks(notebooks)
                }
            }

            val weekKey = HscDefaults.currentWeekKey(now)
            if (dao.getWeeklyChallengeOnce(weekKey) == null) {
                dao.upsertWeeklyChallenge(
                    WeeklyChallenge(
                        weekKey = weekKey,
                        targetChapters = 6,
                        targetHours = 30.0,
                        updatedAtMillis = now
                    )
                )
            }
            refreshHomeWidget()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateExamDates(
        studentId: String,
        oralExamEpochMillis: Long,
        writtenExamEpochMillis: Long,
        dailyGoalHours: Double
    ): Result<Unit> {
        return try {
            require(oralExamEpochMillis > 0L) { "Invalid oral exam date" }
            require(writtenExamEpochMillis > 0L) { "Invalid written exam date" }
            val clampedGoal = dailyGoalHours.coerceIn(0.5, 16.0)
            val existing = dao.getExamConfigOnce(studentId)
            if (existing == null) {
                dao.upsertExamConfig(
                    ExamConfig(
                        studentId = studentId,
                        oralExamEpochMillis = oralExamEpochMillis,
                        writtenExamEpochMillis = writtenExamEpochMillis,
                        dailyGoalHours = clampedGoal,
                        syllabusSeeded = true,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            } else {
                dao.updateExamDates(
                    studentId = studentId,
                    oralMillis = oralExamEpochMillis,
                    writtenMillis = writtenExamEpochMillis,
                    dailyGoalHours = clampedGoal,
                    updatedAt = System.currentTimeMillis()
                )
            }
            refreshHomeWidget()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateReminderSettings(
        enabled: Boolean,
        hour: Int,
        minute: Int
    ): Result<Unit> {
        return try {
            dao.updateReminderSettingsForAll(
                enabled = enabled,
                hour = hour.coerceIn(0, 23),
                minute = minute.coerceIn(0, 59),
                updatedAt = System.currentTimeMillis()
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateChapterStatus(chapterId: String, status: ChapterStatus): Result<Unit> {
        return try {
            require(chapterId.isNotBlank()) { "Chapter ID required" }
            dao.updateChapterStatus(chapterId, status.name, System.currentTimeMillis())
            refreshHomeWidget()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleChapterRevised(chapterId: String, revised: Boolean): Result<Unit> {
        return try {
            require(chapterId.isNotBlank()) { "Chapter ID required" }
            dao.updateChapterRevised(chapterId, revised, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleChapterOralReady(chapterId: String, oralReady: Boolean): Result<Unit> {
        return try {
            require(chapterId.isNotBlank()) { "Chapter ID required" }
            dao.updateChapterOralReady(chapterId, oralReady, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateChapterNotes(chapterId: String, notes: String): Result<Unit> {
        return try {
            require(chapterId.isNotBlank()) { "Chapter ID required" }
            dao.updateChapterNotes(chapterId, notes.trim().take(400), System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCustomChapter(
        studentId: String,
        subject: SubjectInfo,
        title: String,
        chapterNumber: Int,
        weightageMarks: Int
    ): Result<Unit> {
        return try {
            val cleanTitle = title.trim().take(140)
            require(cleanTitle.isNotEmpty()) { "Chapter title cannot be empty" }
            val chapter = SyllabusChapter(
                id = "${studentId}_${subject.code.lowercase()}_custom_${System.currentTimeMillis()}",
                studentId = studentId,
                subjectCode = subject.code,
                chapterNumber = chapterNumber.coerceIn(1, 99),
                title = cleanTitle,
                status = ChapterStatus.NOT_STARTED.name,
                revised = false,
                oralReady = false,
                weightageMarks = weightageMarks.coerceIn(0, 100),
                notes = "",
                updatedAtMillis = System.currentTimeMillis()
            )
            dao.upsertChapter(chapter)
            refreshHomeWidget()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateChapterDetails(
        chapterId: String,
        chapterNumber: Int,
        title: String,
        weightageMarks: Int
    ): Result<Unit> {
        return try {
            require(chapterId.isNotBlank()) { "Chapter ID required" }
            val cleanTitle = title.trim().take(140)
            require(cleanTitle.isNotEmpty()) { "Chapter name cannot be empty" }
            val existing = dao.getChapterByIdOnce(chapterId)
                ?: return Result.failure(IllegalArgumentException("Chapter not found"))
            dao.upsertChapter(
                existing.copy(
                    chapterNumber = chapterNumber.coerceIn(1, 999),
                    title = cleanTitle,
                    weightageMarks = weightageMarks.coerceIn(0, 100),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            refreshHomeWidget()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteChapter(chapterId: String): Result<Unit> {
        return try {
            require(chapterId.isNotBlank()) { "Chapter ID required" }
            dao.deleteChapterById(chapterId)
            refreshHomeWidget()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveDailyLog(
        studentId: String,
        dateKey: String,
        studyHours: Double,
        dailyStatus: DailyStatus,
        subjectsStudied: List<String>,
        chaptersCompletedToday: Int,
        totalChaptersDoneSnapshot: Int,
        totalChaptersSnapshot: Int,
        completionPercentSnapshot: Double,
        reflectionNote: String
    ): Result<Unit> {
        return try {
            val log = DailyStudyLog(
                id = "${studentId}_${dateKey}",
                studentId = studentId,
                dateKey = dateKey,
                studyHours = studyHours.coerceIn(0.0, 24.0),
                dailyStatus = dailyStatus.name,
                subjectsStudied = subjectsStudied.distinct().take(6),
                chaptersCompletedToday = chaptersCompletedToday.coerceIn(0, 50),
                totalChaptersDoneSnapshot = totalChaptersDoneSnapshot.coerceIn(0, 300),
                totalChaptersSnapshot = totalChaptersSnapshot.coerceIn(1, 300),
                completionPercentSnapshot = completionPercentSnapshot.coerceIn(0.0, 100.0),
                reflectionNote = reflectionNote.trim().take(500),
                updatedAtMillis = System.currentTimeMillis()
            )
            dao.upsertDailyLog(log)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSubjectPrep(
        studentId: String,
        subject: SubjectInfo,
        journalDone: Boolean,
        oralPrepDone: Boolean,
        mockPapersSolved: Int,
        targetScore: Int,
        paperDateText: String,
        paperEpochMillis: Long
    ): Result<Unit> {
        return try {
            val prep = SubjectExamPrep(
                id = "${studentId}_${subject.code}",
                studentId = studentId,
                subjectCode = subject.code,
                journalDone = journalDone,
                oralPrepDone = oralPrepDone,
                mockPapersSolved = mockPapersSolved.coerceIn(0, 50),
                targetScore = targetScore.coerceIn(0, 100),
                paperDateText = paperDateText.trim().take(40),
                paperEpochMillis = paperEpochMillis,
                updatedAtMillis = System.currentTimeMillis()
            )
            dao.upsertSubjectPrep(prep)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleOralChecklistItem(itemId: String, isDone: Boolean): Result<Unit> {
        return try {
            dao.updateOralChecklistDone(itemId, isDone, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCustomOralChecklistItem(
        studentId: String,
        subject: SubjectInfo,
        category: String,
        title: String
    ): Result<Unit> {
        return try {
            val clean = title.trim().take(140)
            require(clean.isNotEmpty()) { "Checklist item cannot be empty" }
            dao.upsertOralChecklistItem(
                OralChecklistItem(
                    id = "${studentId}_oral_custom_${System.currentTimeMillis()}",
                    studentId = studentId,
                    subjectCode = subject.code,
                    category = category.trim().ifEmpty { "Oral & Viva" },
                    title = clean,
                    isDone = false,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteOralChecklistItem(itemId: String): Result<Unit> {
        return try {
            dao.deleteOralChecklistItemById(itemId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setFlashcardMastered(
        studentId: String,
        cardId: String,
        mastered: Boolean
    ): Result<Unit> {
        return try {
            dao.upsertFlashcardMastery(
                FlashcardMastery(
                    id = "${studentId}_${cardId}",
                    studentId = studentId,
                    cardId = cardId,
                    mastered = mastered,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateWeeklyChallengeTarget(
        weekKey: String,
        targetChapters: Int,
        targetHours: Double
    ): Result<Unit> {
        return try {
            dao.upsertWeeklyChallenge(
                WeeklyChallenge(
                    weekKey = weekKey,
                    targetChapters = targetChapters.coerceIn(1, 30),
                    targetHours = targetHours.coerceIn(2.0, 100.0),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSubjectNotebook(notebook: SubjectNotebook): Result<Unit> {
        return try {
            val cleanName = notebook.subjectName
                .replace("\n", " ")
                .trim()
                .take(60)
                .ifEmpty { "Subject Notebook" }
            val cleanCode = notebook.subjectCode.trim().take(6).ifEmpty { "SUB" }
            val cleanType = notebook.notebookType.trim().take(40).ifEmpty { "Fair Notebook" }
            val safeTotal = notebook.totalChapters.coerceIn(1, 200)
            val safeDone = notebook.completedChapters.coerceIn(0, safeTotal)
            val resolvedStatus = when {
                notebook.status == NotebookStatus.COMPLETED.name && safeDone < safeTotal -> NotebookStatus.COMPLETED.name
                safeDone >= safeTotal -> NotebookStatus.COMPLETED.name
                else -> notebook.status
            }
            dao.upsertSubjectNotebook(
                notebook.copy(
                    subjectName = cleanName,
                    subjectCode = cleanCode,
                    notebookType = cleanType,
                    completedChapters = safeDone,
                    totalChapters = safeTotal,
                    status = resolvedStatus,
                    notes = notebook.notes.trim().take(250),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCustomSubjectNotebook(
        studentId: String,
        subjectName: String,
        notebookType: String,
        totalChapters: Int
    ): Result<Unit> {
        return try {
            val cleanName = subjectName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Subject name cannot be empty" }
            val code = cleanName
                .uppercase()
                .filter { it.isLetterOrDigit() }
                .take(4)
                .ifEmpty { "SUB" }
            val cleanType = notebookType.trim().take(40).ifEmpty { "Fair Notebook" }
            val notebook = SubjectNotebook(
                id = "${studentId}_nb_custom_${System.currentTimeMillis()}",
                studentId = studentId,
                subjectName = cleanName,
                subjectCode = code,
                notebookType = cleanType,
                completedChapters = 0,
                totalChapters = totalChapters.coerceIn(1, 200),
                status = NotebookStatus.BAKI.name,
                notes = "",
                isCustom = true,
                updatedAtMillis = System.currentTimeMillis()
            )
            dao.upsertSubjectNotebook(notebook)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSubjectNotebook(notebookId: String): Result<Unit> {
        return try {
            dao.deleteSubjectNotebookById(notebookId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportBackupJson(): Result<String> {
        return try {
            val payload = BackupSnapshot(
                configs = dao.getAllExamConfigsOnce(),
                chapters = dao.getAllChaptersOnce(),
                logs = dao.getAllDailyLogsOnce(),
                preps = dao.getAllSubjectPrepOnce(),
                oralItems = dao.getAllOralChecklistOnce(),
                flashcards = dao.getAllFlashcardMasteryOnce(),
                challenges = dao.getAllWeeklyChallengesOnce(),
                notebooks = dao.getAllSubjectNotebooksOnce()
            )
            Result.success(BackupManager.serialize(payload))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreBackupJson(rawJson: String): Result<BackupRestoreSummary> {
        return try {
            val snapshot = BackupManager.deserialize(rawJson)
            dao.replaceAllData(
                configs = snapshot.configs,
                chapters = snapshot.chapters,
                logs = snapshot.logs,
                preps = snapshot.preps,
                oralItems = snapshot.oralItems,
                flashcards = snapshot.flashcards,
                challenges = snapshot.challenges,
                notebooks = snapshot.notebooks
            )
            ensureInitialDataSeeded()
            refreshHomeWidget()
            Result.success(
                BackupRestoreSummary(
                    chaptersCount = snapshot.chapters.size,
                    dailyLogsCount = snapshot.logs.size,
                    oralItemsCount = snapshot.oralItems.size
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class BackupSnapshot(
    val configs: List<ExamConfig>,
    val chapters: List<SyllabusChapter>,
    val logs: List<DailyStudyLog>,
    val preps: List<SubjectExamPrep>,
    val oralItems: List<OralChecklistItem>,
    val flashcards: List<FlashcardMastery>,
    val challenges: List<WeeklyChallenge>,
    val notebooks: List<SubjectNotebook> = emptyList()
)

data class BackupRestoreSummary(
    val chaptersCount: Int,
    val dailyLogsCount: Int,
    val oralItemsCount: Int
)
