package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HscRepository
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
import com.example.notifications.StudyReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class CountdownBreakdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isReached: Boolean,
    val totalDaysFloat: Float
) {
    companion object {
        fun fromRemainingMillis(targetMillis: Long, nowMillis: Long): CountdownBreakdown {
            val diff = targetMillis - nowMillis
            if (diff <= 0L) {
                return CountdownBreakdown(0, 0, 0, 0, isReached = true, totalDaysFloat = 0f)
            }
            val totalSeconds = diff / 1000L
            val days = totalSeconds / 86400L
            val hours = (totalSeconds % 86400L) / 3600L
            val minutes = (totalSeconds % 3600L) / 60L
            val seconds = totalSeconds % 60L
            return CountdownBreakdown(
                days = days,
                hours = hours,
                minutes = minutes,
                seconds = seconds,
                isReached = false,
                totalDaysFloat = diff.toFloat() / 86400000f
            )
        }
    }
}

data class SubjectProgressSummary(
    val subject: SubjectInfo,
    val total: Int,
    val done: Int,
    val inProgress: Int,
    val remaining: Int,
    val revised: Int,
    val oralReady: Int,
    val percent: Int,
    val coveredMarks: Int,
    val totalMarks: Int
)

data class HscDashboardData(
    val profile: StudentProfile,
    val config: ExamConfig,
    val chapters: List<SyllabusChapter>,
    val dailyLogs: List<DailyStudyLog>,
    val subjectPreps: List<SubjectExamPrep>,
    val oralChecklist: List<OralChecklistItem>,
    val masteredFlashcardIds: Set<String>,
    val subjectSummaries: List<SubjectProgressSummary>,
    val overallDone: Int,
    val overallInProgress: Int,
    val overallRemaining: Int,
    val overallTotal: Int,
    val overallRevised: Int,
    val overallOralReady: Int,
    val overallPercent: Double,
    val oralChecklistDone: Int,
    val oralChecklistTotal: Int,
    val notebooks: List<SubjectNotebook>,
    val notebooksCompleted: Int,
    val notebooksRemaining: Int,
    val notebooksTotal: Int,
    val todayLog: DailyStudyLog?,
    val recommendedChaptersPerDay: Double,
    val prioritySubject: SubjectProgressSummary?,
    val nextSuggestedChapter: SyllabusChapter?,
    val studyStreakDays: Int,
    val totalHoursLast7Days: Double,
    val weeklyHours: Double,
    val weeklyChapters: Int
)

data class DualStudentState(
    val selectedProfile: StudentProfile,
    val manisha: HscDashboardData,
    val kanishka: HscDashboardData,
    val weeklyChallenge: WeeklyChallenge,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int
) {
    val active: HscDashboardData
        get() = if (selectedProfile == StudentProfile.MANISHA) manisha else kanishka

    fun dataFor(profile: StudentProfile): HscDashboardData =
        if (profile == StudentProfile.MANISHA) manisha else kanishka
}

data class FocusTimerState(
    val presetMinutes: Int = 25,
    val secondsRemaining: Int = 25 * 60,
    val isRunning: Boolean = false,
    val elapsedMinutesEarned: Int = 0
)

private data class CoreRecordsBundle(
    val profile: StudentProfile,
    val configs: List<ExamConfig>,
    val chapters: List<SyllabusChapter>,
    val logs: List<DailyStudyLog>,
    val preps: List<SubjectExamPrep>
)

private data class ExtraRecordsBundle(
    val oralItems: List<OralChecklistItem>,
    val flashcards: List<FlashcardMastery>,
    val challenges: List<WeeklyChallenge>,
    val notebooks: List<SubjectNotebook>
)

class HscDashboardViewModel(
    private val repository: HscRepository
) : ViewModel() {

    private val _selectedProfile = MutableStateFlow(StudentProfile.MANISHA)
    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _focusTimer = MutableStateFlow(FocusTimerState())
    val focusTimer: StateFlow<FocusTimerState> = _focusTimer.asStateFlow()
    private var timerJob: Job? = null

    val nowMillis: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = System.currentTimeMillis()
    )

    private val coreFlow = combine(
        _selectedProfile,
        repository.observeAllExamConfigs(),
        repository.observeAllChapters(),
        repository.observeAllDailyLogs(),
        repository.observeAllSubjectPrep()
    ) { profile, configs, chapters, logs, preps ->
        CoreRecordsBundle(profile, configs, chapters, logs, preps)
    }

    private val extraFlow = combine(
        repository.observeAllOralChecklist(),
        repository.observeAllFlashcardMastery(),
        repository.observeAllWeeklyChallenges(),
        repository.observeAllSubjectNotebooks()
    ) { oralItems, flashcards, challenges, notebooks ->
        ExtraRecordsBundle(oralItems, flashcards, challenges, notebooks)
    }

    val uiState: StateFlow<UiState<DualStudentState>> = combine(coreFlow, extraFlow) { core, extra ->
        val weekKey = HscDefaults.currentWeekKey()
        val challenge = extra.challenges.firstOrNull { it.weekKey == weekKey }
            ?: WeeklyChallenge(weekKey = weekKey, targetChapters = 6, targetHours = 30.0)

        val manishaConfig = core.configs.firstOrNull { it.studentId == StudentProfile.MANISHA.id }
            ?: ExamConfig(studentId = StudentProfile.MANISHA.id)
        val kanishkaConfig = core.configs.firstOrNull { it.studentId == StudentProfile.KANISHKA.id }
            ?: ExamConfig(studentId = StudentProfile.KANISHKA.id)

        val manishaData = buildStudentData(
            profile = StudentProfile.MANISHA,
            config = manishaConfig,
            chapters = core.chapters.filter { it.studentId == StudentProfile.MANISHA.id },
            logs = core.logs.filter { it.studentId == StudentProfile.MANISHA.id },
            preps = core.preps.filter { it.studentId == StudentProfile.MANISHA.id },
            oralChecklist = extra.oralItems.filter { it.studentId == StudentProfile.MANISHA.id },
            flashcards = extra.flashcards.filter { it.studentId == StudentProfile.MANISHA.id },
            notebooks = extra.notebooks.filter { it.studentId == StudentProfile.MANISHA.id }
        )
        val kanishkaData = buildStudentData(
            profile = StudentProfile.KANISHKA,
            config = kanishkaConfig,
            chapters = core.chapters.filter { it.studentId == StudentProfile.KANISHKA.id },
            logs = core.logs.filter { it.studentId == StudentProfile.KANISHKA.id },
            preps = core.preps.filter { it.studentId == StudentProfile.KANISHKA.id },
            oralChecklist = extra.oralItems.filter { it.studentId == StudentProfile.KANISHKA.id },
            flashcards = extra.flashcards.filter { it.studentId == StudentProfile.KANISHKA.id },
            notebooks = extra.notebooks.filter { it.studentId == StudentProfile.KANISHKA.id }
        )

        val reminderConfig = core.configs.firstOrNull { it.reminderEnabled } ?: manishaConfig

        DualStudentState(
            selectedProfile = core.profile,
            manisha = manishaData,
            kanishka = kanishkaData,
            weeklyChallenge = challenge,
            reminderEnabled = core.configs.any { it.reminderEnabled },
            reminderHour = reminderConfig.reminderHour,
            reminderMinute = reminderConfig.reminderMinute
        )
    }
        .map<DualStudentState, UiState<DualStudentState>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing dual-student HSC dashboard state", error)
            emit(UiState.Error(error.localizedMessage ?: "Failed to load local study data"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureInitialDataSeeded()
                .onFailure { error ->
                    _actionMessage.value = "Could not initialize syllabus: ${error.localizedMessage ?: "Unknown error"}"
                }
        }
    }

    fun selectProfile(profile: StudentProfile) {
        _selectedProfile.value = profile
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun updateExamDates(oralMillis: Long, writtenMillis: Long, dailyGoalHours: Double) {
        val studentId = _selectedProfile.value.id
        viewModelScope.launch {
            repository.updateExamDates(studentId, oralMillis, writtenMillis, dailyGoalHours)
                .onSuccess { _actionMessage.value = "${_selectedProfile.value.displayName}'s exam dates & goal saved" }
                .onFailure { _actionMessage.value = "Failed to save exam settings: ${it.localizedMessage}" }
        }
    }

    fun updateReminderSettings(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        val appContext = context.applicationContext
        viewModelScope.launch {
            repository.updateReminderSettings(enabled, hour, minute)
                .onSuccess {
                    if (enabled) {
                        StudyReminderScheduler.scheduleDailyReminder(appContext, hour, minute)
                        _actionMessage.value = "Daily study reminder set for ${HscDefaults.formatTimeOfDay(hour, minute)}"
                    } else {
                        StudyReminderScheduler.cancelDailyReminder(appContext)
                        _actionMessage.value = "Daily study reminder turned off"
                    }
                }
                .onFailure {
                    _actionMessage.value = "Could not update reminder: ${it.localizedMessage}"
                }
        }
    }

    fun sendTestReminder(context: Context) {
        StudyReminderScheduler.showReminderNotification(context.applicationContext, isTest = true)
        _actionMessage.value = "Test reminder sent to notifications"
    }

    fun setChapterStatus(chapterId: String, status: ChapterStatus) {
        viewModelScope.launch {
            repository.updateChapterStatus(chapterId, status)
                .onFailure { _actionMessage.value = "Failed to update chapter: ${it.localizedMessage}" }
        }
    }

    fun toggleChapterRevised(chapterId: String, revised: Boolean) {
        viewModelScope.launch {
            repository.toggleChapterRevised(chapterId, revised)
                .onFailure { _actionMessage.value = "Failed to update revision status" }
        }
    }

    fun toggleChapterOralReady(chapterId: String, oralReady: Boolean) {
        viewModelScope.launch {
            repository.toggleChapterOralReady(chapterId, oralReady)
                .onFailure { _actionMessage.value = "Failed to update oral status" }
        }
    }

    fun saveChapterNotes(chapterId: String, notes: String) {
        viewModelScope.launch {
            repository.updateChapterNotes(chapterId, notes)
                .onSuccess { _actionMessage.value = "Chapter notes saved" }
                .onFailure { _actionMessage.value = "Failed to save notes" }
        }
    }

    fun addCustomChapter(subject: SubjectInfo, title: String, nextNumber: Int, marks: Int) {
        val profile = _selectedProfile.value
        viewModelScope.launch {
            repository.addCustomChapter(profile.id, subject, title, nextNumber, marks)
                .onSuccess { _actionMessage.value = "Added topic for ${profile.displayName} in ${subject.shortTitle}" }
                .onFailure { _actionMessage.value = "Could not add topic: ${it.localizedMessage}" }
        }
    }

    fun updateChapterDetails(chapterId: String, chapterNumber: Int, title: String, marks: Int) {
        viewModelScope.launch {
            repository.updateChapterDetails(chapterId, chapterNumber, title, marks)
                .onSuccess { _actionMessage.value = "Chapter updated" }
                .onFailure { _actionMessage.value = "Could not update chapter: ${it.localizedMessage}" }
        }
    }

    fun deleteChapter(chapterId: String) {
        viewModelScope.launch {
            repository.deleteChapter(chapterId)
                .onSuccess { _actionMessage.value = "Chapter removed" }
                .onFailure { _actionMessage.value = "Could not remove chapter" }
        }
    }

    fun saveTodayLog(
        studyHours: Double,
        dailyStatus: DailyStatus,
        subjectsStudied: List<String>,
        chaptersCompletedToday: Int,
        reflectionNote: String,
        currentData: HscDashboardData
    ) {
        val todayKey = HscDefaults.todayDateKey()
        val profile = currentData.profile
        viewModelScope.launch {
            repository.saveDailyLog(
                studentId = profile.id,
                dateKey = todayKey,
                studyHours = studyHours,
                dailyStatus = dailyStatus,
                subjectsStudied = subjectsStudied,
                chaptersCompletedToday = chaptersCompletedToday,
                totalChaptersDoneSnapshot = currentData.overallDone,
                totalChaptersSnapshot = max(1, currentData.overallTotal),
                completionPercentSnapshot = (currentData.overallPercent * 10.0).roundToInt() / 10.0,
                reflectionNote = reflectionNote
            )
                .onSuccess { _actionMessage.value = "${profile.displayName}'s today report saved!" }
                .onFailure { _actionMessage.value = "Failed to save daily log: ${it.localizedMessage}" }
        }
    }

    fun updateSubjectPrep(
        subject: SubjectInfo,
        journalDone: Boolean,
        oralPrepDone: Boolean,
        mockPapersSolved: Int,
        targetScore: Int,
        paperDateText: String,
        paperEpochMillis: Long
    ) {
        val profile = _selectedProfile.value
        viewModelScope.launch {
            repository.updateSubjectPrep(
                studentId = profile.id,
                subject = subject,
                journalDone = journalDone,
                oralPrepDone = oralPrepDone,
                mockPapersSolved = mockPapersSolved,
                targetScore = targetScore,
                paperDateText = paperDateText,
                paperEpochMillis = paperEpochMillis
            )
                .onFailure { _actionMessage.value = "Failed to update ${subject.shortTitle} prep" }
        }
    }

    fun toggleOralChecklistItem(itemId: String, isDone: Boolean) {
        viewModelScope.launch {
            repository.toggleOralChecklistItem(itemId, isDone)
                .onFailure { _actionMessage.value = "Failed to update checklist item" }
        }
    }

    fun addCustomOralChecklistItem(subject: SubjectInfo, category: String, title: String) {
        val profile = _selectedProfile.value
        viewModelScope.launch {
            repository.addCustomOralChecklistItem(profile.id, subject, category, title)
                .onSuccess { _actionMessage.value = "Added checklist item for ${profile.displayName}" }
                .onFailure { _actionMessage.value = "Could not add checklist item: ${it.localizedMessage}" }
        }
    }

    fun deleteOralChecklistItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteOralChecklistItem(itemId)
                .onSuccess { _actionMessage.value = "Checklist item removed" }
                .onFailure { _actionMessage.value = "Could not delete checklist item" }
        }
    }

    fun toggleFlashcardMastered(cardId: String, mastered: Boolean) {
        val profile = _selectedProfile.value
        viewModelScope.launch {
            repository.setFlashcardMastered(profile.id, cardId, mastered)
                .onFailure { _actionMessage.value = "Failed to update flashcard" }
        }
    }

    fun updateWeeklyChallengeTarget(targetChapters: Int, targetHours: Double) {
        val weekKey = HscDefaults.currentWeekKey()
        viewModelScope.launch {
            repository.updateWeeklyChallengeTarget(weekKey, targetChapters, targetHours)
                .onSuccess { _actionMessage.value = "Weekly challenge target updated!" }
                .onFailure { _actionMessage.value = "Failed to update weekly target" }
        }
    }

    fun exportBackupToUri(context: Context, uri: Uri) {
        val resolver = context.applicationContext.contentResolver
        viewModelScope.launch {
            val result = repository.exportBackupJson()
            result.onSuccess { json ->
                try {
                    withContext(Dispatchers.IO) {
                        resolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                            out.flush()
                        } ?: error("Unable to open destination file")
                    }
                    _actionMessage.value = "Backup saved! Both Manisha & Kanishka's records exported."
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _actionMessage.value = "Backup export failed: ${e.localizedMessage}"
                }
            }.onFailure { err ->
                _actionMessage.value = "Backup export failed: ${err.localizedMessage}"
            }
        }
    }

    fun restoreBackupFromUri(context: Context, uri: Uri) {
        val resolver = context.applicationContext.contentResolver
        viewModelScope.launch {
            try {
                val rawJson = withContext(Dispatchers.IO) {
                    resolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: error("Unable to read backup file")
                }
                repository.restoreBackupJson(rawJson)
                    .onSuccess { summary ->
                        _actionMessage.value = "Restored ${summary.chaptersCount} chapter records & ${summary.dailyLogsCount} daily logs!"
                    }
                    .onFailure { err ->
                        _actionMessage.value = "Invalid backup file: ${err.localizedMessage}"
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _actionMessage.value = "Restore failed: ${e.localizedMessage}"
            }
        }
    }

    fun selectTimerPreset(minutes: Int) {
        timerJob?.cancel()
        _focusTimer.value = FocusTimerState(
            presetMinutes = minutes,
            secondsRemaining = minutes * 60,
            isRunning = false,
            elapsedMinutesEarned = _focusTimer.value.elapsedMinutesEarned
        )
    }

    fun toggleFocusTimer() {
        val current = _focusTimer.value
        if (current.isRunning) {
            timerJob?.cancel()
            _focusTimer.value = current.copy(isRunning = false)
        } else {
            _focusTimer.value = current.copy(isRunning = true)
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_focusTimer.value.secondsRemaining > 0) {
                    delay(1000L)
                    val state = _focusTimer.value
                    val nextSec = (state.secondsRemaining - 1).coerceAtLeast(0)
                    val completedNow = nextSec == 0
                    _focusTimer.value = state.copy(
                        secondsRemaining = nextSec,
                        isRunning = !completedNow,
                        elapsedMinutesEarned = if (completedNow) {
                            state.elapsedMinutesEarned + state.presetMinutes
                        } else {
                            state.elapsedMinutesEarned
                        }
                    )
                    if (completedNow) {
                        _actionMessage.value = "Focus session complete! Tap 'Log to Today' to save."
                        break
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        timerJob?.cancel()
        val preset = _focusTimer.value.presetMinutes
        _focusTimer.value = FocusTimerState(
            presetMinutes = preset,
            secondsRemaining = preset * 60,
            isRunning = false,
            elapsedMinutesEarned = _focusTimer.value.elapsedMinutesEarned
        )
    }

    fun logFocusTimeToToday(minutesToAdd: Int, currentData: HscDashboardData) {
        if (minutesToAdd <= 0) return
        val existingToday = currentData.todayLog
        val addedHours = minutesToAdd / 60.0
        val newHours = (((existingToday?.studyHours ?: 0.0) + addedHours) * 4.0).roundToInt() / 4.0
        val status = existingToday?.let { DailyStatus.fromRaw(it.dailyStatus) } ?: DailyStatus.ON_TRACK
        val subjects = existingToday?.subjectsStudied ?: emptyList()
        val doneToday = existingToday?.chaptersCompletedToday ?: 0
        val note = existingToday?.reflectionNote?.ifBlank { "Logged ${minutesToAdd}m focus session" }
            ?: "Logged ${minutesToAdd}m focus session"

        _focusTimer.value = _focusTimer.value.copy(elapsedMinutesEarned = 0)
        saveTodayLog(
            studyHours = newHours,
            dailyStatus = status,
            subjectsStudied = subjects,
            chaptersCompletedToday = doneToday,
            reflectionNote = note,
            currentData = currentData
        )
    }

    fun updateNotebookStatus(notebook: SubjectNotebook, status: NotebookStatus) {
        val nextDone = when (status) {
            NotebookStatus.COMPLETED -> notebook.totalChapters
            NotebookStatus.BAKI -> 0
            NotebookStatus.WRITING -> notebook.completedChapters.coerceAtMost((notebook.totalChapters - 1).coerceAtLeast(0))
        }
        viewModelScope.launch {
            repository.updateSubjectNotebook(
                notebook.copy(status = status.name, completedChapters = nextDone)
            ).onFailure { _actionMessage.value = "Failed to update notebook" }
        }
    }

    fun adjustNotebookChapters(notebook: SubjectNotebook, delta: Int) {
        val nextDone = (notebook.completedChapters + delta).coerceIn(0, notebook.totalChapters)
        val nextStatus = when {
            nextDone >= notebook.totalChapters -> NotebookStatus.COMPLETED
            nextDone > 0 -> NotebookStatus.WRITING
            else -> NotebookStatus.BAKI
        }
        viewModelScope.launch {
            repository.updateSubjectNotebook(
                notebook.copy(completedChapters = nextDone, status = nextStatus.name)
            ).onFailure { _actionMessage.value = "Failed to update notebook chapters" }
        }
    }

    fun saveNotebookNotes(notebook: SubjectNotebook, notes: String) {
        viewModelScope.launch {
            repository.updateSubjectNotebook(notebook.copy(notes = notes))
                .onSuccess { _actionMessage.value = "Notebook note saved" }
                .onFailure { _actionMessage.value = "Failed to save note" }
        }
    }

    fun updateNotebookDetails(
        notebook: SubjectNotebook,
        subjectName: String,
        notebookType: String,
        completedChapters: Int,
        totalChapters: Int,
        notes: String
    ) {
        val cleanName = subjectName.replace("\n", " ").trim().take(60)
        if (cleanName.isEmpty()) {
            _actionMessage.value = "Subject name cannot be empty"
            return
        }
        val safeTotal = totalChapters.coerceIn(1, 200)
        val safeDone = completedChapters.coerceIn(0, safeTotal)
        val nextStatus = when {
            safeDone >= safeTotal -> NotebookStatus.COMPLETED
            safeDone > 0 -> NotebookStatus.WRITING
            else -> NotebookStatus.BAKI
        }
        val nextCode = if (notebook.isCustom) {
            cleanName.uppercase()
                .filter { it.isLetterOrDigit() }
                .take(4)
                .ifEmpty { notebook.subjectCode }
        } else {
            notebook.subjectCode
        }
        viewModelScope.launch {
            repository.updateSubjectNotebook(
                notebook.copy(
                    subjectName = cleanName,
                    subjectCode = nextCode,
                    notebookType = notebookType.trim().take(40).ifEmpty { "Fair Notebook" },
                    completedChapters = safeDone,
                    totalChapters = safeTotal,
                    status = nextStatus.name,
                    notes = notes
                )
            )
                .onSuccess { _actionMessage.value = "Notebook updated" }
                .onFailure { _actionMessage.value = "Failed to update notebook: ${it.localizedMessage}" }
        }
    }

    fun addCustomSubjectNotebook(subjectName: String, notebookType: String, totalChapters: Int) {
        val profile = _selectedProfile.value
        viewModelScope.launch {
            repository.addCustomSubjectNotebook(
                studentId = profile.id,
                subjectName = subjectName,
                notebookType = notebookType,
                totalChapters = totalChapters
            )
                .onSuccess { _actionMessage.value = "Added notebook '${subjectName.trim()}' for ${profile.displayName}" }
                .onFailure { _actionMessage.value = "Could not add notebook: ${it.localizedMessage}" }
        }
    }

    fun deleteSubjectNotebook(notebookId: String) {
        viewModelScope.launch {
            repository.deleteSubjectNotebook(notebookId)
                .onSuccess { _actionMessage.value = "Subject notebook removed" }
                .onFailure { _actionMessage.value = "Could not remove notebook" }
        }
    }

    private fun buildStudentData(
        profile: StudentProfile,
        config: ExamConfig,
        chapters: List<SyllabusChapter>,
        logs: List<DailyStudyLog>,
        preps: List<SubjectExamPrep>,
        oralChecklist: List<OralChecklistItem>,
        flashcards: List<FlashcardMastery>,
        notebooks: List<SubjectNotebook>
    ): HscDashboardData {
        val grouped = chapters.groupBy { SubjectInfo.fromCode(it.subjectCode) }
        val summaries = SubjectInfo.entries.map { subject ->
            val list = grouped[subject].orEmpty()
            val total = list.size
            val done = list.count { ChapterStatus.fromRaw(it.status) == ChapterStatus.COMPLETED }
            val inProg = list.count { ChapterStatus.fromRaw(it.status) == ChapterStatus.IN_PROGRESS }
            val remaining = (total - done - inProg).coerceAtLeast(0)
            val revised = list.count { it.revised }
            val oralReady = list.count { it.oralReady }
            val percent = if (total > 0) ((done * 100.0) / total).roundToInt() else 0
            val totalMarks = list.sumOf { it.weightageMarks }
            val coveredMarks = list
                .filter { ChapterStatus.fromRaw(it.status) == ChapterStatus.COMPLETED }
                .sumOf { it.weightageMarks }

            SubjectProgressSummary(
                subject = subject,
                total = total,
                done = done,
                inProgress = inProg,
                remaining = remaining,
                revised = revised,
                oralReady = oralReady,
                percent = percent,
                coveredMarks = coveredMarks,
                totalMarks = totalMarks
            )
        }

        val overallTotal = chapters.size
        val overallDone = chapters.count { ChapterStatus.fromRaw(it.status) == ChapterStatus.COMPLETED }
        val overallInProgress = chapters.count { ChapterStatus.fromRaw(it.status) == ChapterStatus.IN_PROGRESS }
        val overallRemaining = (overallTotal - overallDone).coerceAtLeast(0)
        val overallRevised = chapters.count { it.revised }
        val overallOralReady = chapters.count { it.oralReady }
        val overallPercent = if (overallTotal > 0) (overallDone * 100.0) / overallTotal else 0.0

        val notebooksCompleted = notebooks.count { NotebookStatus.fromRaw(it.status) == NotebookStatus.COMPLETED }
        val notebooksTotal = notebooks.size
        val notebooksRemaining = (notebooksTotal - notebooksCompleted).coerceAtLeast(0)

        val todayKey = HscDefaults.todayDateKey()
        val todayLog = logs.firstOrNull { it.dateKey == todayKey }

        val now = System.currentTimeMillis()
        val bufferTargetMillis = config.writtenExamEpochMillis - (7L * 86400000L)
        val daysToFinish = max(
            1.0,
            ceil((bufferTargetMillis - now).toDouble() / 86400000.0)
        )
        val recommendedPace = if (overallRemaining == 0) 0.0 else overallRemaining / daysToFinish

        val prioritySubject = summaries
            .filter { (it.total - it.done) > 0 }
            .minByOrNull { it.percent }

        val nextSuggested = chapters
            .filter { ChapterStatus.fromRaw(it.status) != ChapterStatus.COMPLETED }
            .sortedWith(
                compareBy<SyllabusChapter>(
                    { if (ChapterStatus.fromRaw(it.status) == ChapterStatus.IN_PROGRESS) 0 else 1 },
                    { if (it.subjectCode == prioritySubject?.subject?.code) 0 else 1 },
                    { -it.weightageMarks },
                    { it.chapterNumber }
                )
            )
            .firstOrNull()

        val streak = computeStudyStreak(logs)
        val recentHours = logs.take(7).sumOf { it.studyHours }
        val thisWeekLogs = logs.filter { HscDefaults.isDateKeyInCurrentWeek(it.dateKey, now) }
        val weeklyHours = thisWeekLogs.sumOf { it.studyHours }
        val weeklyChapters = thisWeekLogs.sumOf { it.chaptersCompletedToday }

        val masteredSet = flashcards.filter { it.mastered }.map { it.cardId }.toSet()

        return HscDashboardData(
            profile = profile,
            config = config,
            chapters = chapters,
            dailyLogs = logs,
            subjectPreps = preps,
            oralChecklist = oralChecklist,
            masteredFlashcardIds = masteredSet,
            subjectSummaries = summaries,
            overallDone = overallDone,
            overallInProgress = overallInProgress,
            overallRemaining = overallRemaining,
            overallTotal = overallTotal,
            overallRevised = overallRevised,
            overallOralReady = overallOralReady,
            overallPercent = overallPercent,
            oralChecklistDone = oralChecklist.count { it.isDone },
            oralChecklistTotal = oralChecklist.size,
            notebooks = notebooks,
            notebooksCompleted = notebooksCompleted,
            notebooksRemaining = notebooksRemaining,
            notebooksTotal = notebooksTotal,
            todayLog = todayLog,
            recommendedChaptersPerDay = recommendedPace,
            prioritySubject = prioritySubject,
            nextSuggestedChapter = nextSuggested,
            studyStreakDays = streak,
            totalHoursLast7Days = recentHours,
            weeklyHours = weeklyHours,
            weeklyChapters = weeklyChapters
        )
    }

    private fun computeStudyStreak(logs: List<DailyStudyLog>): Int {
        if (logs.isEmpty()) return 0
        val logMap = logs.associateBy { it.dateKey }
        val cal = Calendar.getInstance()
        var streak = 0
        val todayKey = HscDefaults.todayDateKey(cal.timeInMillis)
        val todayHours = logMap[todayKey]?.studyHours ?: 0.0
        if (todayHours <= 0.0) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        for (i in 0..60) {
            val key = HscDefaults.todayDateKey(cal.timeInMillis)
            val entry = logMap[key]
            if (entry != null && entry.studyHours > 0.0) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "HscDashboardVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
