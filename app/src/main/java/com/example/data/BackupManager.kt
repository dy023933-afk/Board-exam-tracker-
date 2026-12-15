package com.example.data

import com.example.model.DailyStudyLog
import com.example.model.ExamConfig
import com.example.model.FlashcardMastery
import com.example.model.OralChecklistItem
import com.example.model.SubjectExamPrep
import com.example.model.SubjectNotebook
import com.example.model.SyllabusChapter
import com.example.model.WeeklyChallenge
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    private const val BACKUP_VERSION = 1

    fun serialize(snapshot: BackupSnapshot): String {
        val root = JSONObject()
        root.put("app", "HSC Commerce Tracker")
        root.put("backupVersion", BACKUP_VERSION)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val configsArr = JSONArray()
        snapshot.configs.forEach { cfg ->
            configsArr.put(
                JSONObject().apply {
                    put("studentId", cfg.studentId)
                    put("oralExamEpochMillis", cfg.oralExamEpochMillis)
                    put("writtenExamEpochMillis", cfg.writtenExamEpochMillis)
                    put("oralTitle", cfg.oralTitle)
                    put("writtenTitle", cfg.writtenTitle)
                    put("dailyGoalHours", cfg.dailyGoalHours)
                    put("reminderEnabled", cfg.reminderEnabled)
                    put("reminderHour", cfg.reminderHour)
                    put("reminderMinute", cfg.reminderMinute)
                    put("syllabusSeeded", cfg.syllabusSeeded)
                    put("updatedAtMillis", cfg.updatedAtMillis)
                }
            )
        }
        root.put("examConfigs", configsArr)

        val chaptersArr = JSONArray()
        snapshot.chapters.forEach { ch ->
            chaptersArr.put(
                JSONObject().apply {
                    put("id", ch.id)
                    put("studentId", ch.studentId)
                    put("subjectCode", ch.subjectCode)
                    put("chapterNumber", ch.chapterNumber)
                    put("title", ch.title)
                    put("status", ch.status)
                    put("revised", ch.revised)
                    put("oralReady", ch.oralReady)
                    put("weightageMarks", ch.weightageMarks)
                    put("notes", ch.notes)
                    put("updatedAtMillis", ch.updatedAtMillis)
                }
            )
        }
        root.put("chapters", chaptersArr)

        val logsArr = JSONArray()
        snapshot.logs.forEach { log ->
            val subjArr = JSONArray()
            log.subjectsStudied.forEach { subjArr.put(it) }
            logsArr.put(
                JSONObject().apply {
                    put("id", log.id)
                    put("studentId", log.studentId)
                    put("dateKey", log.dateKey)
                    put("studyHours", log.studyHours)
                    put("dailyStatus", log.dailyStatus)
                    put("subjectsStudied", subjArr)
                    put("chaptersCompletedToday", log.chaptersCompletedToday)
                    put("totalChaptersDoneSnapshot", log.totalChaptersDoneSnapshot)
                    put("totalChaptersSnapshot", log.totalChaptersSnapshot)
                    put("completionPercentSnapshot", log.completionPercentSnapshot)
                    put("reflectionNote", log.reflectionNote)
                    put("updatedAtMillis", log.updatedAtMillis)
                }
            )
        }
        root.put("dailyLogs", logsArr)

        val prepsArr = JSONArray()
        snapshot.preps.forEach { prep ->
            prepsArr.put(
                JSONObject().apply {
                    put("id", prep.id)
                    put("studentId", prep.studentId)
                    put("subjectCode", prep.subjectCode)
                    put("journalDone", prep.journalDone)
                    put("oralPrepDone", prep.oralPrepDone)
                    put("mockPapersSolved", prep.mockPapersSolved)
                    put("targetScore", prep.targetScore)
                    put("paperDateText", prep.paperDateText)
                    put("paperEpochMillis", prep.paperEpochMillis)
                    put("updatedAtMillis", prep.updatedAtMillis)
                }
            )
        }
        root.put("subjectPreps", prepsArr)

        val oralArr = JSONArray()
        snapshot.oralItems.forEach { item ->
            oralArr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("studentId", item.studentId)
                    put("subjectCode", item.subjectCode)
                    put("category", item.category)
                    put("title", item.title)
                    put("isDone", item.isDone)
                    put("updatedAtMillis", item.updatedAtMillis)
                }
            )
        }
        root.put("oralChecklist", oralArr)

        val flashArr = JSONArray()
        snapshot.flashcards.forEach { card ->
            flashArr.put(
                JSONObject().apply {
                    put("id", card.id)
                    put("studentId", card.studentId)
                    put("cardId", card.cardId)
                    put("mastered", card.mastered)
                    put("updatedAtMillis", card.updatedAtMillis)
                }
            )
        }
        root.put("flashcardMastery", flashArr)

        val challengeArr = JSONArray()
        snapshot.challenges.forEach { ch ->
            challengeArr.put(
                JSONObject().apply {
                    put("weekKey", ch.weekKey)
                    put("targetChapters", ch.targetChapters)
                    put("targetHours", ch.targetHours)
                    put("updatedAtMillis", ch.updatedAtMillis)
                }
            )
        }
        root.put("weeklyChallenges", challengeArr)

        val notebooksArr = JSONArray()
        snapshot.notebooks.forEach { nb ->
            notebooksArr.put(
                JSONObject().apply {
                    put("id", nb.id)
                    put("studentId", nb.studentId)
                    put("subjectName", nb.subjectName)
                    put("subjectCode", nb.subjectCode)
                    put("notebookType", nb.notebookType)
                    put("completedChapters", nb.completedChapters)
                    put("totalChapters", nb.totalChapters)
                    put("status", nb.status)
                    put("notes", nb.notes)
                    put("isCustom", nb.isCustom)
                    put("updatedAtMillis", nb.updatedAtMillis)
                }
            )
        }
        root.put("subjectNotebooks", notebooksArr)

        return root.toString(2)
    }

    fun deserialize(rawJson: String): BackupSnapshot {
        val root = JSONObject(rawJson)
        require(root.has("chapters") && root.has("examConfigs")) {
            "Not a valid HSC Commerce backup file"
        }

        val configs = mutableListOf<ExamConfig>()
        val configsArr = root.optJSONArray("examConfigs") ?: JSONArray()
        for (i in 0 until configsArr.length()) {
            val o = configsArr.getJSONObject(i)
            configs.add(
                ExamConfig(
                    studentId = o.getString("studentId"),
                    oralExamEpochMillis = o.getLong("oralExamEpochMillis"),
                    writtenExamEpochMillis = o.getLong("writtenExamEpochMillis"),
                    oralTitle = o.optString("oralTitle", "HSC Oral & Practicals"),
                    writtenTitle = o.optString("writtenTitle", "HSC Written Board Exams"),
                    dailyGoalHours = o.optDouble("dailyGoalHours", 6.0),
                    reminderEnabled = o.optBoolean("reminderEnabled", false),
                    reminderHour = o.optInt("reminderHour", 19),
                    reminderMinute = o.optInt("reminderMinute", 30),
                    syllabusSeeded = o.optBoolean("syllabusSeeded", true),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val chapters = mutableListOf<SyllabusChapter>()
        val chaptersArr = root.optJSONArray("chapters") ?: JSONArray()
        for (i in 0 until chaptersArr.length()) {
            val o = chaptersArr.getJSONObject(i)
            chapters.add(
                SyllabusChapter(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    subjectCode = o.getString("subjectCode"),
                    chapterNumber = o.getInt("chapterNumber"),
                    title = o.getString("title"),
                    status = o.getString("status"),
                    revised = o.optBoolean("revised", false),
                    oralReady = o.optBoolean("oralReady", false),
                    weightageMarks = o.optInt("weightageMarks", 8),
                    notes = o.optString("notes", ""),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val logs = mutableListOf<DailyStudyLog>()
        val logsArr = root.optJSONArray("dailyLogs") ?: JSONArray()
        for (i in 0 until logsArr.length()) {
            val o = logsArr.getJSONObject(i)
            val subjJson = o.optJSONArray("subjectsStudied") ?: JSONArray()
            val subjects = mutableListOf<String>()
            for (j in 0 until subjJson.length()) {
                subjects.add(subjJson.getString(j))
            }
            logs.add(
                DailyStudyLog(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    dateKey = o.getString("dateKey"),
                    studyHours = o.optDouble("studyHours", 0.0),
                    dailyStatus = o.optString("dailyStatus", "ON_TRACK"),
                    subjectsStudied = subjects,
                    chaptersCompletedToday = o.optInt("chaptersCompletedToday", 0),
                    totalChaptersDoneSnapshot = o.optInt("totalChaptersDoneSnapshot", 0),
                    totalChaptersSnapshot = o.optInt("totalChaptersSnapshot", 59),
                    completionPercentSnapshot = o.optDouble("completionPercentSnapshot", 0.0),
                    reflectionNote = o.optString("reflectionNote", ""),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val preps = mutableListOf<SubjectExamPrep>()
        val prepsArr = root.optJSONArray("subjectPreps") ?: JSONArray()
        for (i in 0 until prepsArr.length()) {
            val o = prepsArr.getJSONObject(i)
            preps.add(
                SubjectExamPrep(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    subjectCode = o.getString("subjectCode"),
                    journalDone = o.optBoolean("journalDone", false),
                    oralPrepDone = o.optBoolean("oralPrepDone", false),
                    mockPapersSolved = o.optInt("mockPapersSolved", 0),
                    targetScore = o.optInt("targetScore", 85),
                    paperDateText = o.optString("paperDateText", ""),
                    paperEpochMillis = o.optLong("paperEpochMillis", 0L),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val oralItems = mutableListOf<OralChecklistItem>()
        val oralArr = root.optJSONArray("oralChecklist") ?: JSONArray()
        for (i in 0 until oralArr.length()) {
            val o = oralArr.getJSONObject(i)
            oralItems.add(
                OralChecklistItem(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    subjectCode = o.getString("subjectCode"),
                    category = o.optString("category", "Oral & Viva"),
                    title = o.getString("title"),
                    isDone = o.optBoolean("isDone", false),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val flashcards = mutableListOf<FlashcardMastery>()
        val flashArr = root.optJSONArray("flashcardMastery") ?: JSONArray()
        for (i in 0 until flashArr.length()) {
            val o = flashArr.getJSONObject(i)
            flashcards.add(
                FlashcardMastery(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    cardId = o.getString("cardId"),
                    mastered = o.optBoolean("mastered", false),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val challenges = mutableListOf<WeeklyChallenge>()
        val challengeArr = root.optJSONArray("weeklyChallenges") ?: JSONArray()
        for (i in 0 until challengeArr.length()) {
            val o = challengeArr.getJSONObject(i)
            challenges.add(
                WeeklyChallenge(
                    weekKey = o.getString("weekKey"),
                    targetChapters = o.optInt("targetChapters", 6),
                    targetHours = o.optDouble("targetHours", 30.0),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val notebooks = mutableListOf<SubjectNotebook>()
        val notebooksArr = root.optJSONArray("subjectNotebooks") ?: JSONArray()
        for (i in 0 until notebooksArr.length()) {
            val o = notebooksArr.getJSONObject(i)
            notebooks.add(
                SubjectNotebook(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    subjectName = o.getString("subjectName"),
                    subjectCode = o.optString("subjectCode", "SUB"),
                    notebookType = o.optString("notebookType", "Classwork Notebook"),
                    completedChapters = o.optInt("completedChapters", 0),
                    totalChapters = o.optInt("totalChapters", 10),
                    status = o.optString("status", "BAKI"),
                    notes = o.optString("notes", ""),
                    isCustom = o.optBoolean("isCustom", false),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        return BackupSnapshot(
            configs = configs,
            chapters = chapters,
            logs = logs,
            preps = preps,
            oralItems = oralItems,
            flashcards = flashcards,
            challenges = challenges,
            notebooks = notebooks
        )
    }
}
