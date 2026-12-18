package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChapterStatus
import com.example.model.DailyStatus
import com.example.model.HscDefaults
import com.example.model.SubjectInfo
import com.example.ui.components.DualExamCountdownSection
import com.example.ui.components.EditExamScheduleDialog
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftFullButton
import com.example.ui.components.SoftSectionHeader
import com.example.ui.components.SoftTonalFullButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalThemeAccents
import com.example.viewmodel.DualStudentState
import com.example.viewmodel.HscDashboardData
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    dualState: DualStudentState,
    nowMillis: Long,
    onOpenSyllabusChapters: () -> Unit,
    onOpenNotebooks: () -> Unit,
    onOpenOralChecklist: () -> Unit,
    onOpenSubject: (SubjectInfo) -> Unit,
    onUpdateExamDates: (Long, Long, Double) -> Unit,
    onSaveDailyLog: (Double, DailyStatus, List<String>, Int, String) -> Unit,
    onUpdateChapterStatus: (String, ChapterStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val data = dualState.active
    val profile = data.profile
    var showEditSchedule by remember { mutableStateOf(false) }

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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("today_dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // 1. Clean Active Student Editorial Header + Study Streak
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "12TH HSC COMMERCE • ${HscDefaults.formatDateKeyShort(todayKey).uppercase(Locale.US)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.1.sp,
                        color = profile.themedAccentColor()
                    )
                    Text(
                        text = "${profile.displayName}'s Study Desk",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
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
                            text = "${data.studyStreakDays}d streak",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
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

        // 3. Compact 3-Tile Quick Overview Strip (Jump directly to Syllabus, Notebooks, or Oral & IT)
        item {
            QuickOverviewStrip(
                data = data,
                onOpenSyllabus = onOpenSyllabusChapters,
                onOpenNotebooks = onOpenNotebooks,
                onOpenOralChecklist = onOpenOralChecklist
            )
        }

        // 4. Recommended Next Chapter (Quick Focus Action)
        item {
            val nextChapter = data.nextSuggestedChapter
            AnimatedVisibility(visible = nextChapter != null) {
                if (nextChapter != null) {
                    val subject = SubjectInfo.fromCode(nextChapter.subjectCode)
                    val currentStatus = ChapterStatus.fromRaw(nextChapter.status)
                    val subjectAccent = subject.themedAccentColor()
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SoftSectionHeader(
                            icon = Icons.Filled.Bolt,
                            title = "Up Next",
                            subtitle = "Best next topic for ${profile.displayName}",
                            accentColor = subjectAccent
                        )
                        SoftCard(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { onOpenSubject(subject) }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = subjectAccent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = "${subject.shortTitle} • Ch ${nextChapter.chapterNumber}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = subjectAccent,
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (currentStatus == ChapterStatus.NOT_STARTED) {
                                        SoftTonalFullButton(
                                            text = "Start",
                                            icon = Icons.Filled.PlayArrow,
                                            containerColor = subjectAccent.copy(alpha = 0.14f),
                                            contentColor = subjectAccent,
                                            onClick = {
                                                onUpdateChapterStatus(nextChapter.id, ChapterStatus.IN_PROGRESS)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    SoftFullButton(
                                        text = "Mark Done",
                                        icon = Icons.Filled.CheckCircle,
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        onClick = {
                                            onUpdateChapterStatus(nextChapter.id, ChapterStatus.COMPLETED)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Daily Study Check-in Card
        item {
            val profileAccent = profile.themedAccentColor()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftSectionHeader(
                    icon = Icons.Filled.EditNote,
                    title = "Daily Study Check-In",
                    subtitle = "Log ${profile.displayName}'s study hours & notes for today",
                    accentColor = profileAccent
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

                        Surface(
                            color = profile.themedContainerColor().copy(alpha = 0.55f),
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
                                    color = if (goalRatio >= 1f) MaterialTheme.colorScheme.tertiary else profileAccent,
                                    trackColor = LocalThemeAccents.current.progressTrack
                                )
                            }
                        }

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
                                    val subjectAccent = subject.themedAccentColor()
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            if (selected) selectedSubjects.remove(subject.code)
                                            else selectedSubjects.add(subject.code)
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        label = { Text(subject.code) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = subjectAccent.copy(alpha = 0.16f),
                                            selectedLabelColor = subjectAccent
                                        )
                                    )
                                }
                            }
                        }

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
                            containerColor = profileAccent,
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

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickOverviewStrip(
    data: HscDashboardData,
    onOpenSyllabus: () -> Unit,
    onOpenNotebooks: () -> Unit,
    onOpenOralChecklist: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickStatTile(
            icon = Icons.AutoMirrored.Filled.MenuBook,
            label = "Syllabus",
            value = "${data.overallPercent.roundToInt()}%",
            subtext = "${data.overallRemaining} Baki",
            accent = data.profile.themedAccentColor(),
            onClick = onOpenSyllabus,
            modifier = Modifier
                .weight(1f)
                .testTag("quick_tile_syllabus")
        )
        QuickStatTile(
            icon = Icons.Filled.Book,
            label = "Notebooks",
            value = "${data.notebooksCompleted}/${data.notebooksTotal}",
            subtext = "${data.notebooksRemaining} Baki",
            accent = MaterialTheme.colorScheme.secondary,
            onClick = onOpenNotebooks,
            modifier = Modifier
                .weight(1f)
                .testTag("quick_tile_notebooks")
        )
        QuickStatTile(
            icon = Icons.Filled.Checklist,
            label = "Oral & IT",
            value = "${data.oralChecklistDone}/${data.oralChecklistTotal}",
            subtext = "Checklist",
            accent = MaterialTheme.colorScheme.tertiary,
            onClick = onOpenOralChecklist,
            modifier = Modifier
                .weight(1f)
                .testTag("quick_tile_oral")
        )
    }
}

@Composable
private fun QuickStatTile(
    icon: ImageVector,
    label: String,
    value: String,
    subtext: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalThemeAccents.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = accents.cardSurface,
        border = BorderStroke(1.dp, if (accents.frostedGlassEnabled) accents.cardBorder else accent.copy(alpha = 0.24f)),
        shadowElevation = if (accents.frostedGlassEnabled) 0.dp else 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = accent,
                maxLines = 1
            )
            Text(
                text = subtext,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SoftRoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalThemeAccents.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = accents.chromeSurface,
        border = BorderStroke(1.dp, accents.cardBorder),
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
