package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChapterStatus
import com.example.model.DailyStatus
import com.example.model.HscDefaults
import com.example.model.StudentProfile
import com.example.model.SubjectInfo
import com.example.ui.components.AddSubjectNotebookDialog
import com.example.ui.components.DualExamCountdownSection
import com.example.ui.components.DualStudentQuickCompareCard
import com.example.ui.components.EditExamScheduleDialog
import com.example.ui.components.OverallSyllabusHeroCard
import com.example.ui.components.ReminderAndBackupCard
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftFullButton
import com.example.ui.components.SoftSectionHeader
import com.example.ui.components.SoftTonalFullButton
import com.example.ui.components.WeeklyChallengeCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.DualStudentState
import com.example.viewmodel.SubjectProgressSummary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    dualState: DualStudentState,
    nowMillis: Long,
    onSelectProfile: (StudentProfile) -> Unit,
    onOpenSubject: (SubjectInfo) -> Unit,
    onOpenReports: () -> Unit,
    onOpenNotebooks: () -> Unit,
    onAddSubjectNotebook: (String, String, Int) -> Unit,
    onUpdateExamDates: (Long, Long, Double) -> Unit,
    onSaveDailyLog: (Double, DailyStatus, List<String>, Int, String) -> Unit,
    onUpdateChapterStatus: (String, ChapterStatus) -> Unit,
    onUpdateChallengeTarget: (Int, Double) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onSendTestReminder: () -> Unit,
    onExportBackupUri: (Uri) -> Unit,
    onRestoreBackupUri: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val data = dualState.active
    val profile = data.profile
    var showEditSchedule by remember { mutableStateOf(false) }
    var showToolsDialog by remember { mutableStateOf(false) }
    var showAddNotebookDialog by remember { mutableStateOf(false) }

    val todayKey = remember { HscDefaults.todayDateKey() }
    val existingToday = data.todayLog

    var studyHours by remember(profile.id, todayKey, existingToday?.studyHours) {
        mutableDoubleStateOf(existingToday?.studyHours ?: 0.0)
    }
    var dailyStatus by remember(profile.id, todayKey, existingToday?.dailyStatus) {
        mutableStateOf(
            existingToday?.let { DailyStatus.fromRaw(it.dailyStatus) } ?: DailyStatus.ON_TRACK
        )
    }
    var chaptersDoneToday by remember(profile.id, todayKey, existingToday?.chaptersCompletedToday) {
        mutableIntStateOf(existingToday?.chaptersCompletedToday ?: 0)
    }
    var reflectionNote by remember(profile.id, todayKey, existingToday?.reflectionNote) {
        mutableStateOf(existingToday?.reflectionNote ?: "")
    }
    val selectedSubjects = remember(profile.id, todayKey) { mutableStateListOf<String>() }
    LaunchedEffect(profile.id, existingToday?.subjectsStudied) {
        selectedSubjects.clear()
        if (existingToday != null && existingToday.subjectsStudied.isNotEmpty()) {
            selectedSubjects.addAll(existingToday.subjectsStudied)
        }
    }

    if (showEditSchedule) {
        EditExamScheduleDialog(
            studentName = profile.displayName,
            initialOralMillis = data.config.oralExamEpochMillis,
            initialWrittenMillis = data.config.writtenExamEpochMillis,
            initialGoalHours = data.config.dailyGoalHours,
            onDismiss = { showEditSchedule = false },
            onSave = { oral, written, goal ->
                showEditSchedule = false
                onUpdateExamDates(oral, written, goal)
            }
        )
    }

    if (showToolsDialog) {
        AlertDialog(
            onDismissRequest = { showToolsDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Reminders & Backup") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ReminderAndBackupCard(
                        reminderEnabled = dualState.reminderEnabled,
                        reminderHour = dualState.reminderHour,
                        reminderMinute = dualState.reminderMinute,
                        onUpdateReminder = onUpdateReminder,
                        onSendTestReminder = onSendTestReminder,
                        onExportBackupUri = onExportBackupUri,
                        onRestoreBackupUri = onRestoreBackupUri
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showToolsDialog = false }) { Text("Close") }
            }
        )
    }

    if (showAddNotebookDialog) {
        AddSubjectNotebookDialog(
            studentName = profile.displayName,
            onDismiss = { showAddNotebookDialog = false },
            onAdd = { name, type, total ->
                onAddSubjectNotebook(name, type, total)
                showAddNotebookDialog = false
                onOpenNotebooks()
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Active Student Banner
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${profile.displayName}'s Study Desk",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "12th HSC Commerce • ${HscDefaults.formatDateKeyShort(todayKey)} • Local Device",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SoftRoundIconButton(
                        icon = Icons.Filled.NotificationsActive,
                        contentDescription = "Study reminders and local backup",
                        onClick = { showToolsDialog = true },
                        modifier = Modifier.testTag("open_tools_button")
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "Study streak",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${data.studyStreakDays}d",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        // 2. Live Oral & Written Board Countdowns
        item {
            DualExamCountdownSection(
                oralMillis = data.config.oralExamEpochMillis,
                writtenMillis = data.config.writtenExamEpochMillis,
                nowMillis = nowMillis,
                onEditScheduleClick = { showEditSchedule = true }
            )
        }

        // 3. Quick Both-Students Comparison + Weekly Challenge
        item {
            DualStudentQuickCompareCard(
                dualState = dualState,
                onSelectProfile = onSelectProfile,
                onOpenFullComparison = onOpenReports
            )
        }

        item {
            WeeklyChallengeCard(
                dualState = dualState,
                onUpdateChallengeTarget = onUpdateChallengeTarget
            )
        }

        // 4. Active Student Syllabus Readiness
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SoftSectionHeader(
                    icon = Icons.Filled.PieChart,
                    title = "Syllabus Progress",
                    subtitle = "Done chapters, remaining (baki), and daily pace",
                    accentColor = profile.accentColor
                )
                OverallSyllabusHeroCard(
                    data = data,
                    onViewReportsClick = onOpenReports
                )
            }
        }

        // 4.5 Subject Notebook Completion Card
        item {
            val nbTotal = data.notebooksTotal.coerceAtLeast(1)
            val nbRatio = (data.notebooksCompleted.toFloat() / nbTotal).coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SoftSectionHeader(
                    icon = Icons.Filled.Book,
                    title = "Subject Notebooks",
                    subtitle = "${data.notebooksCompleted} Complete • ${data.notebooksRemaining} Baki",
                    accentColor = profile.accentColor
                )
                SoftCard(modifier = Modifier.testTag("dashboard_notebooks_card")) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${data.notebooksCompleted} of ${data.notebooksTotal} Subject Notebooks Complete",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${data.notebooksRemaining} Baki",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = profile.accentColor
                            )
                        }
                        LinearProgressIndicator(
                            progress = { nbRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = profile.accentColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SoftTonalFullButton(
                                text = "All Notebooks",
                                icon = Icons.AutoMirrored.Filled.ArrowForward,
                                containerColor = profile.softContainerColor,
                                contentColor = profile.accentColor,
                                onClick = onOpenNotebooks,
                                modifier = Modifier.weight(1f)
                            )
                            SoftTonalFullButton(
                                text = "Add Subject",
                                icon = Icons.Filled.Add,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                onClick = { showAddNotebookDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 5. Daily Study Check-in Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SoftSectionHeader(
                    icon = Icons.Filled.EditNote,
                    title = "Daily Study Check-In",
                    subtitle = "Update ${profile.displayName}'s study status for today",
                    accentColor = profile.accentColor
                )

                SoftCard(modifier = Modifier.testTag("daily_checkin_card")) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Today • ${HscDefaults.formatDateKeyShort(todayKey)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                color = if (existingToday != null) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (existingToday != null) "SAVED TODAY" else "NOT LOGGED",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (existingToday != null) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Soft Hours Stepper
                        Surface(
                            color = profile.softContainerColor.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Hours Studied Today",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = String.format(
                                                Locale.US,
                                                "%.1f / %.1f hrs goal",
                                                studyHours,
                                                data.config.dailyGoalHours
                                            ),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SoftRoundIconButton(
                                            icon = Icons.Filled.Remove,
                                            contentDescription = "Decrease 0.5 hours",
                                            onClick = { studyHours = (studyHours - 0.5).coerceAtLeast(0.0) },
                                            modifier = Modifier.testTag("decrease_hours_button")
                                        )
                                        SoftRoundIconButton(
                                            icon = Icons.Filled.Add,
                                            contentDescription = "Increase 0.5 hours",
                                            onClick = { studyHours = (studyHours + 0.5).coerceAtMost(24.0) },
                                            modifier = Modifier.testTag("increase_hours_button")
                                        )
                                    }
                                }
                                val goalRatio = (studyHours / data.config.dailyGoalHours.coerceAtLeast(0.5))
                                    .toFloat()
                                    .coerceIn(0f, 1f)
                                LinearProgressIndicator(
                                    progress = { goalRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = if (goalRatio >= 1f) MaterialTheme.colorScheme.tertiary else profile.accentColor,
                                    trackColor = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }

                        // Daily Status Pills
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Today's Study Status",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DailyStatus.entries.forEach { status ->
                                    val selected = dailyStatus == status
                                    FilterChip(
                                        selected = selected,
                                        onClick = { dailyStatus = status },
                                        shape = RoundedCornerShape(999.dp),
                                        label = { Text(status.label) },
                                        leadingIcon = if (selected) {
                                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                        } else null
                                    )
                                }
                            }
                        }

                        // Subjects Studied Chips
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Subjects Studied Today",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SubjectInfo.entries.forEach { subject ->
                                    val selected = selectedSubjects.contains(subject.code)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            if (selected) selectedSubjects.remove(subject.code)
                                            else selectedSubjects.add(subject.code)
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        label = { Text(subject.code) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = subject.accentColor.copy(alpha = 0.16f),
                                            selectedLabelColor = subject.accentColor
                                        )
                                    )
                                }
                            }
                        }

                        // Chapters finished today
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Chapters Finished Today",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SoftRoundIconButton(
                                    icon = Icons.Filled.Remove,
                                    contentDescription = "Decrease chapters today",
                                    onClick = { chaptersDoneToday = (chaptersDoneToday - 1).coerceAtLeast(0) }
                                )
                                Text(
                                    text = chaptersDoneToday.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                SoftRoundIconButton(
                                    icon = Icons.Filled.Add,
                                    contentDescription = "Increase chapters today",
                                    onClick = { chaptersDoneToday = (chaptersDoneToday + 1).coerceAtMost(50) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = reflectionNote,
                            onValueChange = { if (it.length <= 500) reflectionNote = it },
                            label = { Text("Today's note / tomorrow's plan") },
                            placeholder = { Text("e.g., Finished Partnership Final Accounts & OCM Ch. 4") },
                            singleLine = false,
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("daily_reflection_input"),
                            shape = RoundedCornerShape(18.dp)
                        )

                        SoftFullButton(
                            text = "Save ${profile.displayName}'s Today Status",
                            icon = Icons.Filled.Save,
                            containerColor = profile.accentColor,
                            onClick = {
                                onSaveDailyLog(
                                    studyHours,
                                    dailyStatus,
                                    selectedSubjects.toList(),
                                    chaptersDoneToday,
                                    reflectionNote
                                )
                            },
                            modifier = Modifier.testTag("save_daily_log_button")
                        )
                    }
                }
            }
        }

        // 6. Recommended Next Up
        item {
            val nextChapter = data.nextSuggestedChapter
            AnimatedVisibility(visible = nextChapter != null) {
                if (nextChapter != null) {
                    val subject = SubjectInfo.fromCode(nextChapter.subjectCode)
                    val currentStatus = ChapterStatus.fromRaw(nextChapter.status)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SoftSectionHeader(
                            icon = Icons.Filled.Bolt,
                            title = "Recommended Next Chapter",
                            subtitle = "Best next topic for ${profile.displayName}",
                            accentColor = subject.accentColor
                        )
                        SoftCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = subject.accentColor.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = "${subject.shortTitle} • Ch ${nextChapter.chapterNumber}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = subject.accentColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    Text(
                                        text = "${nextChapter.weightageMarks} Marks",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = nextChapter.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (currentStatus == ChapterStatus.NOT_STARTED) {
                                        SoftTonalFullButton(
                                            text = "Start Studying Now",
                                            icon = Icons.Filled.PlayArrow,
                                            containerColor = subject.accentColor.copy(alpha = 0.14f),
                                            contentColor = subject.accentColor,
                                            onClick = {
                                                onUpdateChapterStatus(nextChapter.id, ChapterStatus.IN_PROGRESS)
                                            }
                                        )
                                    }
                                    SoftFullButton(
                                        text = "Mark Chapter Done",
                                        icon = Icons.Filled.CheckCircle,
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        onClick = {
                                            onUpdateChapterStatus(nextChapter.id, ChapterStatus.COMPLETED)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Quick Subject Jump Grid (2 Columns - Easy to find every subject!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SoftSectionHeader(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = "All 6 Subjects",
                    subtitle = "Tap any subject to open its chapters",
                    accentColor = profile.accentColor
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    data.subjectSummaries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { summary ->
                                SubjectSoftGridTile(
                                    summary = summary,
                                    onClick = { onOpenSubject(summary.subject) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SoftRoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SubjectSoftGridTile(
    summary: SubjectProgressSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("dashboard_subject_${summary.subject.code}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = summary.subject.accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = summary.subject.code,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = summary.subject.accentColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "${summary.percent}%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = summary.subject.accentColor
                )
            }
            Text(
                text = summary.subject.shortTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            LinearProgressIndicator(
                progress = { (summary.percent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = summary.subject.accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(
                text = "${summary.done} Done • ${summary.total - summary.done} Baki",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
