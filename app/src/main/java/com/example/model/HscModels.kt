package com.example.model

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.theme.SoftIndigo
import com.example.ui.theme.SoftIndigoContainer
import com.example.ui.theme.SoftRose
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SubjectBkColor
import com.example.ui.theme.SubjectEcoColor
import com.example.ui.theme.SubjectEngColor
import com.example.ui.theme.SubjectItColor
import com.example.ui.theme.SubjectOcmColor
import com.example.ui.theme.SubjectSpColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class StudentProfile(
    val id: String,
    val displayName: String,
    val initial: String,
    val accentColor: Color,
    val softContainerColor: Color
) {
    MANISHA(
        id = "manisha",
        displayName = "Manisha",
        initial = "M",
        accentColor = SoftIndigo,
        softContainerColor = SoftIndigoContainer
    ),
    KANISHKA(
        id = "kanishka",
        displayName = "Kanishka",
        initial = "K",
        accentColor = SoftRose,
        softContainerColor = SoftRoseContainer
    );

    @Composable
    @ReadOnlyComposable
    fun themedAccentColor(): Color = when (this) {
        MANISHA -> MaterialTheme.colorScheme.primary
        KANISHKA -> MaterialTheme.colorScheme.secondary
    }

    @Composable
    @ReadOnlyComposable
    fun themedContainerColor(): Color = when (this) {
        MANISHA -> MaterialTheme.colorScheme.primaryContainer
        KANISHKA -> MaterialTheme.colorScheme.secondaryContainer
    }

    companion object {
        fun fromId(raw: String): StudentProfile =
            entries.firstOrNull { it.id == raw } ?: MANISHA
    }
}

enum class SubjectInfo(
    val code: String,
    val shortTitle: String,
    val fullTitle: String,
    val oralFormat: String,
    val accentColor: Color,
    val defaultPaperDate: String,
    val defaultPaperDayFeb: Int
) {
    BK(
        code = "BK",
        shortTitle = "Accountancy",
        fullTitle = "Book-Keeping & Accountancy",
        oralFormat = "ABT & Journal (20M)",
        accentColor = SubjectBkColor,
        defaultPaperDate = "18 Feb",
        defaultPaperDayFeb = 18
    ),
    OCM(
        code = "OCM",
        shortTitle = "OCM",
        fullTitle = "Organisation of Commerce & Mgmt",
        oralFormat = "ABT / Project (20M)",
        accentColor = SubjectOcmColor,
        defaultPaperDate = "12 Feb",
        defaultPaperDayFeb = 12
    ),
    SP(
        code = "SP",
        shortTitle = "SP",
        fullTitle = "Secretarial Practice",
        oralFormat = "ABT / Case Study (20M)",
        accentColor = SubjectSpColor,
        defaultPaperDate = "15 Feb",
        defaultPaperDayFeb = 15
    ),
    ECO(
        code = "ECO",
        shortTitle = "Economics",
        fullTitle = "Economics",
        oralFormat = "ABT / Viva (20M)",
        accentColor = SubjectEcoColor,
        defaultPaperDate = "21 Feb",
        defaultPaperDayFeb = 21
    ),
    ENG(
        code = "ENG",
        shortTitle = "English",
        fullTitle = "English (Yuvakbharati)",
        oralFormat = "Oral & Listening (20M)",
        accentColor = SubjectEngColor,
        defaultPaperDate = "08 Feb",
        defaultPaperDayFeb = 8
    ),
    IT(
        code = "IT",
        shortTitle = "IT",
        fullTitle = "Information Technology",
        oralFormat = "SOP Practical & Viva (20M)",
        accentColor = SubjectItColor,
        defaultPaperDate = "25 Feb",
        defaultPaperDayFeb = 25
    );

    @Composable
    @ReadOnlyComposable
    fun themedAccentColor(): Color {
        val cs = MaterialTheme.colorScheme
        return when (this) {
            BK -> cs.primary
            IT -> lerp(cs.primary, cs.tertiary, 0.28f)
            OCM -> cs.tertiary
            ECO -> lerp(cs.tertiary, cs.primary, 0.25f)
            SP -> cs.secondary
            ENG -> lerp(cs.secondary, cs.tertiary, 0.25f)
        }
    }

    companion object {
        fun fromCode(raw: String): SubjectInfo =
            entries.firstOrNull { it.code == raw } ?: BK
    }
}

enum class ChapterStatus(val label: String) {
    NOT_STARTED("Baki"),
    IN_PROGRESS("Studying"),
    COMPLETED("Done");

    companion object {
        fun fromRaw(raw: String): ChapterStatus =
            entries.firstOrNull { it.name == raw } ?: NOT_STARTED
    }
}

enum class DailyStatus(val label: String, val hindiTag: String) {
    ON_TRACK("On Track", "Sahi Raftar"),
    GOOD_PROGRESS("Great Day", "Badhiya Kaam"),
    NEED_BOOST("Need Boost", "Kal Cover Karna"),
    REVISION_DAY("Revision Day", "Full Revision");

    companion object {
        fun fromRaw(raw: String): DailyStatus =
            entries.firstOrNull { it.name == raw } ?: ON_TRACK
    }
}

@Entity(tableName = "exam_config")
data class ExamConfig(
    @PrimaryKey val studentId: String = StudentProfile.MANISHA.id,
    val oralExamEpochMillis: Long = HscDefaults.defaultOralExamMillis(),
    val writtenExamEpochMillis: Long = HscDefaults.defaultWrittenExamMillis(),
    val oralTitle: String = "HSC Oral & Practicals",
    val writtenTitle: String = "HSC Written Board Exams",
    val dailyGoalHours: Double = 6.0,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 30,
    val syllabusSeeded: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chapters")
data class SyllabusChapter(
    @PrimaryKey val id: String,
    val studentId: String = StudentProfile.MANISHA.id,
    val subjectCode: String = "BK",
    val chapterNumber: Int = 1,
    val title: String = "",
    val status: String = ChapterStatus.NOT_STARTED.name,
    val revised: Boolean = false,
    val oralReady: Boolean = false,
    val weightageMarks: Int = 8,
    val notes: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_logs")
data class DailyStudyLog(
    @PrimaryKey val id: String,
    val studentId: String = StudentProfile.MANISHA.id,
    val dateKey: String = "",
    val studyHours: Double = 0.0,
    val dailyStatus: String = DailyStatus.ON_TRACK.name,
    val subjectsStudied: List<String> = emptyList(),
    val chaptersCompletedToday: Int = 0,
    val totalChaptersDoneSnapshot: Int = 0,
    val totalChaptersSnapshot: Int = 59,
    val completionPercentSnapshot: Double = 0.0,
    val reflectionNote: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "subject_prep")
data class SubjectExamPrep(
    @PrimaryKey val id: String,
    val studentId: String = StudentProfile.MANISHA.id,
    val subjectCode: String = "BK",
    val journalDone: Boolean = false,
    val oralPrepDone: Boolean = false,
    val mockPapersSolved: Int = 0,
    val targetScore: Int = 85,
    val paperDateText: String = "",
    val paperEpochMillis: Long = 0L,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "oral_checklist")
data class OralChecklistItem(
    @PrimaryKey val id: String,
    val studentId: String = StudentProfile.MANISHA.id,
    val subjectCode: String = "IT",
    val category: String = "Oral & Viva",
    val title: String = "",
    val isDone: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcard_mastery")
data class FlashcardMastery(
    @PrimaryKey val id: String,
    val studentId: String = StudentProfile.MANISHA.id,
    val cardId: String = "",
    val mastered: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "weekly_challenge")
data class WeeklyChallenge(
    @PrimaryKey val weekKey: String,
    val targetChapters: Int = 6,
    val targetHours: Double = 30.0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

enum class NotebookStatus(val label: String) {
    BAKI("Baki"),
    WRITING("Writing"),
    COMPLETED("Complete");

    companion object {
        fun fromRaw(raw: String): NotebookStatus =
            entries.firstOrNull { it.name == raw } ?: BAKI
    }
}

@Entity(tableName = "subject_notebooks")
data class SubjectNotebook(
    @PrimaryKey val id: String,
    val studentId: String = StudentProfile.MANISHA.id,
    val subjectName: String = "",
    val subjectCode: String = "SUB",
    val notebookType: String = "Classwork Notebook",
    val completedChapters: Int = 0,
    val totalChapters: Int = 10,
    val status: String = NotebookStatus.BAKI.name,
    val notes: String = "",
    val isCustom: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class SeedChapterSpec(
    val docId: String,
    val subject: SubjectInfo,
    val chapterNumber: Int,
    val title: String,
    val weightageMarks: Int
)

data class SeedOralItemSpec(
    val itemId: String,
    val subject: SubjectInfo,
    val category: String,
    val title: String
)

data class RevisionFlashcard(
    val id: String,
    val subject: SubjectInfo,
    val tag: String,
    val frontTitle: String,
    val frontPrompt: String,
    val backAnswer: String
)

object HscDefaults {
    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date(nowMillis))
    }

    fun currentWeekKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = nowMillis
        }
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    fun isDateKeyInCurrentWeek(dateKey: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = fmt.parse(dateKey) ?: return false
            currentWeekKey(parsed.time) == currentWeekKey(nowMillis)
        } catch (_: Exception) {
            false
        }
    }

    fun formatDateKeyShort(dateKey: String): String {
        return try {
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outFmt = SimpleDateFormat("dd MMM", Locale.US)
            val parsed = inFmt.parse(dateKey)
            if (parsed != null) outFmt.format(parsed) else dateKey
        } catch (_: Exception) {
            dateKey
        }
    }

    fun formatShortDate(epochMillis: Long): String {
        val fmt = SimpleDateFormat("dd MMM", Locale.US)
        return fmt.format(Date(epochMillis))
    }

    fun formatDateTimeDisplay(epochMillis: Long): String {
        val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        return fmt.format(Date(epochMillis))
    }

    fun formatTimeOfDay(hour: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
        }
        return SimpleDateFormat("hh:mm a", Locale.US).format(cal.time)
    }

    private fun nextExamYear(): Int {
        val now = Calendar.getInstance()
        return if (now.get(Calendar.MONTH) > Calendar.FEBRUARY) {
            now.get(Calendar.YEAR) + 1
        } else {
            now.get(Calendar.YEAR)
        }
    }

    fun defaultOralExamMillis(): Long {
        val year = nextExamYear()
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 20)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun defaultWrittenExamMillis(): Long {
        val year = nextExamYear()
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, Calendar.FEBRUARY)
            set(Calendar.DAY_OF_MONTH, 8)
            set(Calendar.HOUR_OF_DAY, 11)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun defaultSubjectPaperMillis(subject: SubjectInfo): Long {
        val year = nextExamYear()
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, Calendar.FEBRUARY)
            set(Calendar.DAY_OF_MONTH, subject.defaultPaperDayFeb)
            set(Calendar.HOUR_OF_DAY, 11)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val syllabusSeed: List<SeedChapterSpec> = listOf(
        // Book-Keeping & Accountancy (10 Chapters)
        SeedChapterSpec("bk_01", SubjectInfo.BK, 1, "Introduction to Partnership & Partnership Final Accounts", 12),
        SeedChapterSpec("bk_02", SubjectInfo.BK, 2, "Accounts of 'Not for Profit' Concerns", 12),
        SeedChapterSpec("bk_03", SubjectInfo.BK, 3, "Reconstitution of Partnership (Admission of Partner)", 10),
        SeedChapterSpec("bk_04", SubjectInfo.BK, 4, "Reconstitution of Partnership (Retirement of Partner)", 10),
        SeedChapterSpec("bk_05", SubjectInfo.BK, 5, "Reconstitution of Partnership (Death of Partner)", 8),
        SeedChapterSpec("bk_06", SubjectInfo.BK, 6, "Dissolution of Partnership Firm", 10),
        SeedChapterSpec("bk_07", SubjectInfo.BK, 7, "Bills of Exchange", 10),
        SeedChapterSpec("bk_08", SubjectInfo.BK, 8, "Company Accounts - Issue of Shares", 8),
        SeedChapterSpec("bk_09", SubjectInfo.BK, 9, "Analysis of Financial Statements", 8),
        SeedChapterSpec("bk_10", SubjectInfo.BK, 10, "Computer in Accounting", 4),

        // Organisation of Commerce and Management (8 Chapters)
        SeedChapterSpec("ocm_01", SubjectInfo.OCM, 1, "Principles of Management", 12),
        SeedChapterSpec("ocm_02", SubjectInfo.OCM, 2, "Functions of Management", 15),
        SeedChapterSpec("ocm_03", SubjectInfo.OCM, 3, "Entrepreneurship Development", 5),
        SeedChapterSpec("ocm_04", SubjectInfo.OCM, 4, "Business Services", 27),
        SeedChapterSpec("ocm_05", SubjectInfo.OCM, 5, "Emerging Modes of Business", 10),
        SeedChapterSpec("ocm_06", SubjectInfo.OCM, 6, "Social Responsibilities of Business", 10),
        SeedChapterSpec("ocm_07", SubjectInfo.OCM, 7, "Consumer Protection", 17),
        SeedChapterSpec("ocm_08", SubjectInfo.OCM, 8, "Marketing", 20),

        // Secretarial Practice (12 Chapters)
        SeedChapterSpec("sp_01", SubjectInfo.SP, 1, "Introduction to Corporate Finance", 8),
        SeedChapterSpec("sp_02", SubjectInfo.SP, 2, "Sources of Corporate Finance", 25),
        SeedChapterSpec("sp_03", SubjectInfo.SP, 3, "Issue of Shares", 20),
        SeedChapterSpec("sp_04", SubjectInfo.SP, 4, "Issue of Debentures", 8),
        SeedChapterSpec("sp_05", SubjectInfo.SP, 5, "Deposits", 8),
        SeedChapterSpec("sp_06", SubjectInfo.SP, 6, "Correspondence with Members", 10),
        SeedChapterSpec("sp_07", SubjectInfo.SP, 7, "Correspondence with Debentureholders", 8),
        SeedChapterSpec("sp_08", SubjectInfo.SP, 8, "Correspondence with Depositors", 8),
        SeedChapterSpec("sp_09", SubjectInfo.SP, 9, "Depository System", 8),
        SeedChapterSpec("sp_10", SubjectInfo.SP, 10, "Dividend and Interest", 10),
        SeedChapterSpec("sp_11", SubjectInfo.SP, 11, "Financial Market", 10),
        SeedChapterSpec("sp_12", SubjectInfo.SP, 12, "Stock Exchange", 8),

        // Economics (10 Chapters)
        SeedChapterSpec("eco_01", SubjectInfo.ECO, 1, "Introduction to Micro and Macro Economics", 10),
        SeedChapterSpec("eco_02", SubjectInfo.ECO, 2, "Utility Analysis", 10),
        SeedChapterSpec("eco_03", SubjectInfo.ECO, 3, "Demand Analysis & Elasticity of Demand", 24),
        SeedChapterSpec("eco_04", SubjectInfo.ECO, 4, "Supply Analysis", 10),
        SeedChapterSpec("eco_05", SubjectInfo.ECO, 5, "Forms of Market", 10),
        SeedChapterSpec("eco_06", SubjectInfo.ECO, 6, "Index Numbers", 11),
        SeedChapterSpec("eco_07", SubjectInfo.ECO, 7, "National Income", 12),
        SeedChapterSpec("eco_08", SubjectInfo.ECO, 8, "Public Finance in India", 12),
        SeedChapterSpec("eco_09", SubjectInfo.ECO, 9, "Money Market and Capital Market in India", 11),
        SeedChapterSpec("eco_10", SubjectInfo.ECO, 10, "Foreign Trade of India", 6),

        // English Yuvakbharati (12 Modules)
        SeedChapterSpec("eng_01", SubjectInfo.ENG, 1, "Prose 1.1-1.4 (Astrologer's Day, On Saying Please, Cop & Anthem, Big Data)", 16),
        SeedChapterSpec("eng_02", SubjectInfo.ENG, 2, "Prose 1.5-1.8 (New Dress, Into the Wild, Why We Travel, Voyaging)", 16),
        SeedChapterSpec("eng_03", SubjectInfo.ENG, 3, "Poetry 2.1-2.4 (Open Road, Indian Weavers, Inchcape Rock, Tomorrow)", 7),
        SeedChapterSpec("eng_04", SubjectInfo.ENG, 4, "Poetry 2.5-2.8 (Father Returning Home, Money, Beauty, Small Towns)", 7),
        SeedChapterSpec("eng_05", SubjectInfo.ENG, 5, "Grammar, Unseen Passage & Summary Writing", 15),
        SeedChapterSpec("eng_06", SubjectInfo.ENG, 6, "Writing Skills: Mind Mapping & Note Making", 6),
        SeedChapterSpec("eng_07", SubjectInfo.ENG, 7, "Writing Skills: Virtual Message, SOP & Group Discussion", 8),
        SeedChapterSpec("eng_08", SubjectInfo.ENG, 8, "Writing Skills: Email, Report Writing, Interview & Speech", 8),
        SeedChapterSpec("eng_09", SubjectInfo.ENG, 9, "Novel 4.1: History of Novel", 4),
        SeedChapterSpec("eng_10", SubjectInfo.ENG, 10, "Novel 4.2: To Sir, with Love", 4),
        SeedChapterSpec("eng_11", SubjectInfo.ENG, 11, "Novel 4.3: Around the World in Eighty Days", 4),
        SeedChapterSpec("eng_12", SubjectInfo.ENG, 12, "Novel 4.4: The Sign of Four", 4),

        // Information Technology - Commerce (7 Units)
        SeedChapterSpec("it_01", SubjectInfo.IT, 1, "Advanced Web Designing (HTML5 & CSS)", 20),
        SeedChapterSpec("it_02", SubjectInfo.IT, 2, "Digital Marketing", 15),
        SeedChapterSpec("it_03", SubjectInfo.IT, 3, "Computerised Accounting with GST", 15),
        SeedChapterSpec("it_04", SubjectInfo.IT, 4, "E-Commerce and E-Governance", 12),
        SeedChapterSpec("it_05", SubjectInfo.IT, 5, "Database Concepts using LibreOffice Base", 12),
        SeedChapterSpec("it_06", SubjectInfo.IT, 6, "Enterprise Resource Planning (ERP)", 6),
        SeedChapterSpec("it_07", SubjectInfo.IT, 7, "IT SOP Practicals & Oral Viva Prep", 20)
    )

    val oralChecklistSeed: List<SeedOralItemSpec> = listOf(
        // IT Practicals (SOPs & Journal)
        SeedOralItemSpec("oral_it_1", SubjectInfo.IT, "IT Practical", "SOP 1-2: HTML5 Webpage with Audio/Video & CSS Styling"),
        SeedOralItemSpec("oral_it_2", SubjectInfo.IT, "IT Practical", "SOP 3-4: HTML5 Image Map, Forms & SEO Optimization"),
        SeedOralItemSpec("oral_it_3", SubjectInfo.IT, "IT Practical", "SOP 5-6: Computerised Accounting with GST Voucher Entry"),
        SeedOralItemSpec("oral_it_4", SubjectInfo.IT, "IT Practical", "SOP 7-8: LibreOffice Base Tables, Queries & Forms"),
        SeedOralItemSpec("oral_it_5", SubjectInfo.IT, "IT Practical", "IT Practical Journal Signed & Certified"),

        // English Oral
        SeedOralItemSpec("oral_eng_1", SubjectInfo.ENG, "English Oral", "Listening Skill Practice (Comprehension Notes)"),
        SeedOralItemSpec("oral_eng_2", SubjectInfo.ENG, "English Oral", "Speaking Skill: 3-Min Speech Topic Prepared"),
        SeedOralItemSpec("oral_eng_3", SubjectInfo.ENG, "English Oral", "Poem Appreciation & Novel Viva Points Ready"),

        // BK ABT & Journal
        SeedOralItemSpec("oral_bk_1", SubjectInfo.BK, "ABT & Viva", "BK Journal / Practical Assignment Certified"),
        SeedOralItemSpec("oral_bk_2", SubjectInfo.BK, "ABT & Viva", "ABT Practice: Objectives, Ratios & Adjustments (20M)"),
        SeedOralItemSpec("oral_bk_3", SubjectInfo.BK, "ABT & Viva", "All Ledger Formats & Balance Sheet Order Revised"),

        // OCM ABT & Project
        SeedOralItemSpec("oral_ocm_1", SubjectInfo.OCM, "ABT & Viva", "OCM Project / Application-Based Test Book Ready"),
        SeedOralItemSpec("oral_ocm_2", SubjectInfo.OCM, "ABT & Viva", "Case Study & Distinguish-Between Viva Questions"),

        // SP ABT & Viva
        SeedOralItemSpec("oral_sp_1", SubjectInfo.SP, "ABT & Viva", "SP ABT Assignment & Letter Formats Checked"),
        SeedOralItemSpec("oral_sp_2", SubjectInfo.SP, "ABT & Viva", "Shares, Debentures & Depository Viva Prep"),

        // Economics ABT & Viva
        SeedOralItemSpec("oral_eco_1", SubjectInfo.ECO, "ABT & Viva", "Economics ABT Tables, Diagrams & Index Numbers"),
        SeedOralItemSpec("oral_eco_2", SubjectInfo.ECO, "ABT & Viva", "Micro vs Macro & National Income Viva Questions"),

        // Common Exam Readiness
        SeedOralItemSpec("oral_gen_1", SubjectInfo.BK, "Exam Day", "Hall Ticket, College ID & Stationery Kit Ready")
    )

    val flashcardsSeed: List<RevisionFlashcard> = listOf(
        // BK (6)
        RevisionFlashcard(
            id = "fc_bk_1",
            subject = SubjectInfo.BK,
            tag = "Final Accounts",
            frontTitle = "Closing Stock Adjustment",
            frontPrompt = "Where does Closing Stock appear in Partnership Final Accounts?",
            backAnswer = "1) Credit side of Trading A/c (cost or market price, whichever is less).\n2) Asset side of Balance Sheet."
        ),
        RevisionFlashcard(
            id = "fc_bk_2",
            subject = SubjectInfo.BK,
            tag = "Final Accounts",
            frontTitle = "Bad Debts & New RDD Formula",
            frontPrompt = "How do you calculate Net Debtors after Further Bad Debts and New RDD?",
            backAnswer = "Debtors (-) Further Bad Debts (-) New RDD.\nIn P&L Debit: Old Bad Debts + Further Bad Debts + New RDD (-) Old RDD."
        ),
        RevisionFlashcard(
            id = "fc_bk_3",
            subject = SubjectInfo.BK,
            tag = "Not-For-Profit",
            frontTitle = "Subscription Income Calculation",
            frontPrompt = "How to adjust Current Year Subscription in Income & Expenditure A/c?",
            backAnswer = "Received during year (+) Current Yr Outstanding (+) Last Yr Advance (-) Last Yr Outstanding (-) Current Yr Advance."
        ),
        RevisionFlashcard(
            id = "fc_bk_4",
            subject = SubjectInfo.BK,
            tag = "Admission / Retirement",
            frontTitle = "Sacrifice vs Gain Ratio",
            frontPrompt = "State the formulas for Sacrifice Ratio and Gain Ratio.",
            backAnswer = "Sacrifice Ratio = Old Ratio - New Ratio (used on Admission).\nGain Ratio = New Ratio - Old Ratio (used on Retirement/Death)."
        ),
        RevisionFlashcard(
            id = "fc_bk_5",
            subject = SubjectInfo.BK,
            tag = "Dissolution",
            frontTitle = "Realisation A/c Transfer Rule",
            frontPrompt = "Which items are NOT transferred to Realisation Account on Dissolution?",
            backAnswer = "Cash/Bank balance, Partners' Capital/Current A/c, General Reserve / P&L (transferred to Partners' Capital A/c), and Partner's Loan (separate A/c)."
        ),
        RevisionFlashcard(
            id = "fc_bk_6",
            subject = SubjectInfo.BK,
            tag = "Financial Ratios",
            frontTitle = "Current & Liquid Ratio",
            frontPrompt = "Write Current Ratio and Quick/Liquid Ratio formulas with ideal norms.",
            backAnswer = "Current Ratio = Current Assets / Current Liabilities (Ideal 2:1).\nLiquid Ratio = Quick Assets / Quick Liabilities (Ideal 1:1), where Quick Assets = CA - Stock - Prepaid Exp."
        ),

        // OCM (4)
        RevisionFlashcard(
            id = "fc_ocm_1",
            subject = SubjectInfo.OCM,
            tag = "Ch 1 • Fayol",
            frontTitle = "Henry Fayol's Key Principles",
            frontPrompt = "Recall at least 8 of Fayol's 14 Principles of Management.",
            backAnswer = "Division of Work, Authority & Responsibility, Discipline, Unity of Command, Unity of Direction, Equity, Esprit de Corps, Scalar Chain, Order, Remuneration, Centralisation, Initiative."
        ),
        RevisionFlashcard(
            id = "fc_ocm_2",
            subject = SubjectInfo.OCM,
            tag = "Ch 2 • Functions",
            frontTitle = "6 Functions of Management",
            frontPrompt = "List the sequence of Management Functions (Distinguish Between favorite).",
            backAnswer = "Planning -> Organising -> Staffing -> Directing -> Co-ordinating -> Controlling. Planning is the base; Controlling is the end check."
        ),
        RevisionFlashcard(
            id = "fc_ocm_3",
            subject = SubjectInfo.OCM,
            tag = "Ch 7 • Consumer",
            frontTitle = "Consumer Redressal Commissions (2019 Act)",
            frontPrompt = "State pecuniary jurisdiction limits for District, State & National Commissions.",
            backAnswer = "District Commission: up to Rs 1 Crore.\nState Commission: Rs 1 Crore to Rs 10 Crore.\nNational Commission: above Rs 10 Crore."
        ),
        RevisionFlashcard(
            id = "fc_ocm_4",
            subject = SubjectInfo.OCM,
            tag = "Ch 8 • Marketing",
            frontTitle = "7 Ps of Marketing Mix",
            frontPrompt = "Name the 4 Product Ps + 3 Service Ps in Marketing Mix.",
            backAnswer = "4 Ps: Product, Price, Place, Promotion.\n3 Service Ps: People, Process, Physical Environment."
        ),

        // SP (4)
        RevisionFlashcard(
            id = "fc_sp_1",
            subject = SubjectInfo.SP,
            tag = "Ch 2 • Capital",
            frontTitle = "Owned vs Borrowed Capital",
            frontPrompt = "Key differences between Shares (Owned) and Debentures (Borrowed).",
            backAnswer = "Shares: Owners, Dividend (fluctuating), Voting rights, Permanent/Long-term.\nDebentures: Creditors, Fixed Interest, No voting rights, Charge on assets."
        ),
        RevisionFlashcard(
            id = "fc_sp_2",
            subject = SubjectInfo.SP,
            tag = "Ch 3 • Issue",
            frontTitle = "IPO vs FPO vs Bonus vs Rights Issue",
            frontPrompt = "Quick distinction among methods of issuing shares.",
            backAnswer = "IPO: First public offer.\nFPO: Subsequent public offer.\nRights Issue: Offered to existing equity holders first.\nBonus Shares: Free shares out of accumulated profits/reserves."
        ),
        RevisionFlashcard(
            id = "fc_sp_3",
            subject = SubjectInfo.SP,
            tag = "Ch 6-8 • Letters",
            frontTitle = "SP Letter Writing Checklist (10 Marks)",
            frontPrompt = "Mandatory parts of a Company Secretary's formal letter.",
            backAnswer = "1) Company Name & CIN/Address (center)\n2) Phone/Email/Website & Ref No. + Date\n3) Inside Address\n4) Subject & Salutation\n5) Body (3 short paras)\n6) Complimentary close & Sign (For XYZ Ltd., Company Secretary)."
        ),
        RevisionFlashcard(
            id = "fc_sp_4",
            subject = SubjectInfo.SP,
            tag = "Ch 9 • Depository",
            frontTitle = "Depository Participants & NSDL/CDSL",
            frontPrompt = "What is Dematerialisation & name India's 2 Depositories?",
            backAnswer = "Conversion of physical share certificates into electronic form = Demat.\nDepositories: NSDL (National Securities Depository Ltd) & CDSL (Central Depository Services Ltd)."
        ),

        // Economics (4)
        RevisionFlashcard(
            id = "fc_eco_1",
            subject = SubjectInfo.ECO,
            tag = "Ch 2 • Utility",
            frontTitle = "Law of Diminishing Marginal Utility (DMU)",
            frontPrompt = "State the Law of DMU and 4 exceptions.",
            backAnswer = "As stock of a commodity increases, MU derived from each additional unit diminishes (ceteris paribus).\nExceptions: Hobbies, Miser, Addictions, Power, Money (only apparent exceptions)."
        ),
        RevisionFlashcard(
            id = "fc_eco_2",
            subject = SubjectInfo.ECO,
            tag = "Ch 3 • Demand",
            frontTitle = "5 Types of Price Elasticity (Ed)",
            frontPrompt = "Give Ed values for all 5 price elasticity types.",
            backAnswer = "Perfectly Elastic: Ed = ∞ (horizontal)\nPerfectly Inelastic: Ed = 0 (vertical)\nUnitary Elastic: Ed = 1 (rectangular hyperbola)\nRelatively Elastic: Ed > 1 (flatter)\nRelatively Inelastic: Ed < 1 (steeper)."
        ),
        RevisionFlashcard(
            id = "fc_eco_3",
            subject = SubjectInfo.ECO,
            tag = "Ch 6 • Index",
            frontTitle = "Laspeyres vs Paasche Price Index",
            frontPrompt = "How do Laspeyres and Paasche Price Index formulas differ?",
            backAnswer = "Laspeyres uses Base Year Quantities (q0): Σ(p1 q0) / Σ(p0 q0) × 100.\nPaasche uses Current Year Quantities (q1): Σ(p1 q1) / Σ(p0 q1) × 100."
        ),
        RevisionFlashcard(
            id = "fc_eco_4",
            subject = SubjectInfo.ECO,
            tag = "Ch 7 • National Income",
            frontTitle = "GDP, GNP, NDP & NNP",
            frontPrompt = "Write the core identities for National Income.",
            backAnswer = "GDP = C + I + G + (X - M)\nGNP = GDP + (R - P) [Net factor income from abroad]\nNDP = GDP - Depreciation\nNNP = GNP - Depreciation."
        ),

        // English (3)
        RevisionFlashcard(
            id = "fc_eng_1",
            subject = SubjectInfo.ENG,
            tag = "Poetry",
            frontTitle = "Poem Appreciation 5-Point Template",
            frontPrompt = "What 5 points fetch full 4 marks in Poetry Appreciation?",
            backAnswer = "1) About poem, poet & title\n2) Theme / Central idea\n3) Poetic style, language & devices\n4) Special features / Rhyme scheme\n5) Message / Your opinion."
        ),
        RevisionFlashcard(
            id = "fc_eng_2",
            subject = SubjectInfo.ENG,
            tag = "Writing Skills",
            frontTitle = "Virtual Message & SOP Format",
            frontPrompt = "Key layout rules for Drafting a Virtual Message (4 Marks).",
            backAnswer = "Draw a neat box! Include: Date, Time, Receiver's Name, concise message body (caller's reason/action), and Sender's Name at bottom. Keep under 50 words."
        ),
        RevisionFlashcard(
            id = "fc_eng_3",
            subject = SubjectInfo.ENG,
            tag = "Section 4 • Novels",
            frontTitle = "Novels 4.2, 4.3 & 4.4 Protagonists",
            frontPrompt = "Match protagonists & authors for all 3 HSC novels.",
            backAnswer = "4.2 To Sir, with Love: E.R. Braithwaite (Greenslade School).\n4.3 Around the World in 80 Days: Phileas Fogg & Passepartout (Jules Verne).\n4.4 The Sign of Four: Sherlock Holmes, Dr Watson & Mary Morstan (Arthur Conan Doyle)."
        ),

        // IT (3)
        RevisionFlashcard(
            id = "fc_it_1",
            subject = SubjectInfo.IT,
            tag = "Ch 1 • HTML5/CSS",
            frontTitle = "HTML5 Semantic Tags & CSS Positioning",
            frontPrompt = "List 5 HTML5 semantic tags & 4 CSS position values.",
            backAnswer = "Semantic: <header>, <nav>, <section>, <article>, <aside>, <footer>.\nCSS position: static (default), relative, absolute, fixed."
        ),
        RevisionFlashcard(
            id = "fc_it_2",
            subject = SubjectInfo.IT,
            tag = "Ch 2-3 • SEO & GST",
            frontTitle = "On-Page vs Off-Page SEO & GSTIN",
            frontPrompt = "Distinguish On-Page/Off-Page SEO and state GSTIN length.",
            backAnswer = "On-Page SEO: Content, <title>, <meta> tags, keywords inside site.\nOff-Page SEO: Backlinks & social sharing outside site.\nGSTIN = 15-digit alphanumeric PAN-based number."
        ),
        RevisionFlashcard(
            id = "fc_it_3",
            subject = SubjectInfo.IT,
            tag = "Ch 5 • Database",
            frontTitle = "Primary Key vs Foreign Key & RDBMS",
            frontPrompt = "Differentiate Primary Key & Foreign Key in LibreOffice Base.",
            backAnswer = "Primary Key: Uniquely identifies each record in a table (no nulls, no duplicates).\nForeign Key: Links a field to the Primary Key of another table to form relationships."
        )
    )
}
