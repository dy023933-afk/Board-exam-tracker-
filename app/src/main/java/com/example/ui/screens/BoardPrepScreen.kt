package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HscDefaults
import com.example.model.OralChecklistItem
import com.example.model.SubjectExamPrep
import com.example.model.SubjectInfo
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftFullButton
import com.example.ui.components.SoftSectionHeader
import com.example.ui.components.SoftSegmentedTabs
import com.example.ui.components.SoftTonalFullButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalThemeAccents
import com.example.viewmodel.FocusTimerState
import com.example.viewmodel.HscDashboardData
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoardPrepScreen(
    data: HscDashboardData,
    nowMillis: Long,
    focusTimer: FocusTimerState,
    selectedPrepSubTab: Int,
    onSelectPrepSubTab: (Int) -> Unit,
    onSelectPreset: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onLogEarnedFocusTime: (Int) -> Unit,
    onUpdateSubjectPrep: (SubjectInfo, Boolean, Boolean, Int, Int, String, Long) -> Unit,
    onToggleOralItem: (String, Boolean) -> Unit,
    onAddCustomOralItem: (SubjectInfo, String, String) -> Unit,
    onDeleteOralItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val prepMap = remember(data.subjectPreps) {
        data.subjectPreps.associateBy { SubjectInfo.fromCode(it.subjectCode) }
    }
    var editingPrepSubject by remember { mutableStateOf<SubjectInfo?>(null) }
    var showAddOralDialog by remember { mutableStateOf(false) }
    var oralCategoryFilter by remember { mutableStateOf("All") }

    // Sorted timetable items
    val sortedSubjects = remember(prepMap) {
        SubjectInfo.entries.sortedBy { subj ->
            val prep = prepMap[subj]
            val millis = prep?.paperEpochMillis?.takeIf { it > 0L }
                ?: HscDefaults.defaultSubjectPaperMillis(subj)
            millis
        }
    }

    if (editingPrepSubject != null) {
        val subj = editingPrepSubject!!
        val existing = prepMap[subj] ?: SubjectExamPrep(
            id = "${data.profile.id}_${subj.code}",
            studentId = data.profile.id,
            subjectCode = subj.code,
            paperDateText = subj.defaultPaperDate,
            paperEpochMillis = HscDefaults.defaultSubjectPaperMillis(subj)
        )
        val initialMillis = existing.paperEpochMillis.takeIf { it > 0L }
            ?: HscDefaults.defaultSubjectPaperMillis(subj)
        var selectedDateMillis by remember(subj) { mutableLongStateOf(initialMillis) }
        var targetScore by remember(subj) { mutableStateOf(existing.targetScore.toString()) }
        var showDatePicker by remember { mutableStateOf(false) }

        if (showDatePicker) {
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val picked = pickerState.selectedDateMillis
                            if (picked != null) {
                                val oldCal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
                                val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                                    timeInMillis = picked
                                }
                                selectedDateMillis = Calendar.getInstance().apply {
                                    set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                    set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                    set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                                    set(Calendar.HOUR_OF_DAY, oldCal.get(Calendar.HOUR_OF_DAY))
                                    set(Calendar.MINUTE, oldCal.get(Calendar.MINUTE))
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                            }
                            showDatePicker = false
                        }
                    ) { Text("Select") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = pickerState)
            }
        }

        AlertDialog(
            onDismissRequest = { editingPrepSubject = null },
            shape = RoundedCornerShape(26.dp),
            title = { Text("${data.profile.displayName} • ${subj.shortTitle}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Board Paper Date",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = HscDefaults.formatShortDate(selectedDateMillis),
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            TextButton(onClick = { showDatePicker = true }) {
                                Text("Pick Date")
                            }
                        }
                    }
                    OutlinedTextField(
                        value = targetScore,
                        onValueChange = { if (it.length <= 3) targetScore = it.filter(Char::isDigit) },
                        label = { Text("Target Marks (out of 100)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val safeScore = targetScore.toIntOrNull()?.coerceIn(0, 100) ?: 85
                        onUpdateSubjectPrep(
                            subj,
                            existing.journalDone,
                            existing.oralPrepDone,
                            existing.mockPapersSolved,
                            safeScore,
                            HscDefaults.formatShortDate(selectedDateMillis),
                            selectedDateMillis
                        )
                        editingPrepSubject = null
                    },
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingPrepSubject = null }) { Text("Cancel") }
            }
        )
    }

    if (showAddOralDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newSubject by remember { mutableStateOf(SubjectInfo.IT) }
        var newCategory by remember { mutableStateOf("IT Practical") }

        AlertDialog(
            onDismissRequest = { showAddOralDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Add Oral / Practical Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { if (it.length <= 140) newTitle = it },
                        label = { Text("Task / Viva / SOP Title") },
                        placeholder = { Text("e.g., IT SOP JavaScript Event Program") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Subject", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SubjectInfo.entries.forEach { subj ->
                            FilterChip(
                                selected = newSubject == subj,
                                onClick = { newSubject = subj },
                                label = { Text(subj.code) }
                            )
                        }
                    }
                    Text("Category", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("IT Practical", "ABT & Viva", "English Oral", "Exam Day").forEach { cat ->
                            FilterChip(
                                selected = newCategory == cat,
                                onClick = { newCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank()) {
                            onAddCustomOralItem(newSubject, newCategory, newTitle)
                            showAddOralDialog = false
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Add Task") }
            },
            dismissButton = {
                TextButton(onClick = { showAddOralDialog = false }) { Text("Cancel") }
            }
        )
    }

    val categories = remember(data.oralChecklist) {
        listOf("All") + data.oralChecklist.map { it.category }.distinct()
    }
    val filteredOralItems = remember(data.oralChecklist, oralCategoryFilter) {
        if (oralCategoryFilter == "All") data.oralChecklist
        else data.oralChecklist.filter { it.category == oralCategoryFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("board_prep_screen")
    ) {
        val profileAccent = data.profile.themedAccentColor()
        val profileContainer = data.profile.themedContainerColor()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SoftSectionHeader(
                icon = Icons.Filled.School,
                title = "${data.profile.displayName}'s Exam Prep",
                subtitle = when (selectedPrepSubTab) {
                    1 -> "20 Jan Oral, Viva & IT checklist (${data.oralChecklistDone}/${data.oralChecklistTotal})"
                    2 -> "Pomodoro timer • logs straight to Today hours"
                    else -> "HSC Board timetable, targets & mock papers"
                },
                accentColor = profileAccent
            )

            SoftSegmentedTabs(
                tabs = listOf("Timetable", "Oral & IT", "Timer"),
                selectedIndex = selectedPrepSubTab,
                accentColor = profileAccent,
                onSelectTab = onSelectPrepSubTab,
                testTags = listOf("prep_tab_timetable", "prep_tab_oral_checklist", "prep_tab_timer")
            )
        }

        when (selectedPrepSubTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        SoftSectionHeader(
                            icon = Icons.Filled.CalendarMonth,
                            title = "HSC Board Exam Timetable",
                            subtitle = "Tap edit icon to customize date or target score",
                            accentColor = profileAccent
                        )
                    }

                    items(sortedSubjects, key = { it.code }) { subject ->
                        val prep = prepMap[subject] ?: SubjectExamPrep(
                            id = "${data.profile.id}_${subject.code}",
                            studentId = data.profile.id,
                            subjectCode = subject.code,
                            paperDateText = subject.defaultPaperDate,
                            paperEpochMillis = HscDefaults.defaultSubjectPaperMillis(subject)
                        )
                        val paperMillis = prep.paperEpochMillis.takeIf { it > 0L }
                            ?: HscDefaults.defaultSubjectPaperMillis(subject)
                        val daysLeft = ceil((paperMillis - nowMillis).toDouble() / 86400000.0).toInt().coerceAtLeast(0)

                        SubjectPrepCard(
                            subject = subject,
                            prep = prep,
                            paperMillis = paperMillis,
                            daysLeft = daysLeft,
                            onToggleJournal = {
                                onUpdateSubjectPrep(
                                    subject,
                                    !prep.journalDone,
                                    prep.oralPrepDone,
                                    prep.mockPapersSolved,
                                    prep.targetScore,
                                    prep.paperDateText.ifBlank { HscDefaults.formatShortDate(paperMillis) },
                                    paperMillis
                                )
                            },
                            onToggleOral = {
                                onUpdateSubjectPrep(
                                    subject,
                                    prep.journalDone,
                                    !prep.oralPrepDone,
                                    prep.mockPapersSolved,
                                    prep.targetScore,
                                    prep.paperDateText.ifBlank { HscDefaults.formatShortDate(paperMillis) },
                                    paperMillis
                                )
                            },
                            onMockDelta = { delta ->
                                val nextMocks = (prep.mockPapersSolved + delta).coerceIn(0, 50)
                                onUpdateSubjectPrep(
                                    subject,
                                    prep.journalDone,
                                    prep.oralPrepDone,
                                    nextMocks,
                                    prep.targetScore,
                                    prep.paperDateText.ifBlank { HscDefaults.formatShortDate(paperMillis) },
                                    paperMillis
                                )
                            },
                            onEditSchedule = { editingPrepSubject = subject }
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        SoftCard(containerColor = profileContainer.copy(alpha = 0.6f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Checklist,
                                            contentDescription = null,
                                            tint = profileAccent
                                        )
                                        Text(
                                            text = "20 Jan Oral & IT Practical Readiness",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    Text(
                                        text = "${data.oralChecklistDone}/${data.oralChecklistTotal}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = profileAccent
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = {
                                        val total = data.oralChecklistTotal.coerceAtLeast(1)
                                        (data.oralChecklistDone.toFloat() / total).coerceIn(0f, 1f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = profileAccent,
                                    trackColor = LocalThemeAccents.current.progressTrack
                                )
                                SoftTonalFullButton(
                                    text = "Add Custom Practical / Viva Task",
                                    icon = Icons.Filled.Add,
                                    containerColor = LocalThemeAccents.current.softButtonSurface,
                                    contentColor = profileAccent,
                                    onClick = { showAddOralDialog = true },
                                    modifier = Modifier.testTag("add_oral_task_button")
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = oralCategoryFilter == cat,
                                    onClick = { oralCategoryFilter = cat },
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }

                    items(filteredOralItems, key = { it.id }) { item ->
                        OralChecklistRowCard(
                            item = item,
                            onToggle = { onToggleOralItem(item.id, !item.isDone) },
                            onDelete = if (item.id.contains("_oral_custom_")) {
                                { onDeleteOralItem(item.id) }
                            } else null
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        FocusTimerCard(
                            studentName = data.profile.displayName,
                            accentColor = profileAccent,
                            timer = focusTimer,
                            onSelectPreset = onSelectPreset,
                            onToggle = onToggleTimer,
                            onReset = onResetTimer,
                            onLogToToday = onLogEarnedFocusTime
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OralChecklistRowCard(
    item: OralChecklistItem,
    onToggle: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val subject = SubjectInfo.fromCode(item.subjectCode)
    val accents = LocalThemeAccents.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        color = if (item.isDone) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = if (accents.frostedGlassEnabled) 0.56f else 0.45f)
        else accents.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isDone) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
            else accents.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isDone,
                onCheckedChange = { onToggle() }
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${subject.code} • ${item.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = subject.themedAccentColor()
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete custom task",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusTimerCard(
    studentName: String,
    accentColor: Color,
    timer: FocusTimerState,
    onSelectPreset: (Int) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    onLogToToday: (Int) -> Unit
) {
    val mins = timer.secondsRemaining / 60
    val secs = timer.secondsRemaining % 60

    SoftCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = accentColor
                    )
                    Text(
                        text = "Focus Study Timer",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(25, 45, 60).forEach { preset ->
                        FilterChip(
                            selected = timer.presetMinutes == preset,
                            onClick = { onSelectPreset(preset) },
                            shape = RoundedCornerShape(999.dp),
                            label = { Text("${preset}m") }
                        )
                    }
                }
            }

            Text(
                text = String.format(Locale.US, "%02d:%02d", mins, secs),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 46.sp,
                color = accentColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SoftFullButton(
                    text = if (timer.isRunning) "Pause Session" else "Start Focus",
                    icon = if (timer.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    containerColor = accentColor,
                    onClick = onToggle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("focus_timer_toggle")
                )
                OutlinedButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset timer", modifier = Modifier.size(20.dp))
                }
            }

            if (timer.elapsedMinutesEarned > 0) {
                SoftTonalFullButton(
                    text = "Log +${timer.elapsedMinutesEarned}m to $studentName's Today Hours",
                    onClick = { onLogToToday(timer.elapsedMinutesEarned) },
                    containerColor = accentColor.copy(alpha = 0.14f),
                    contentColor = accentColor
                )
            }
        }
    }
}

@Composable
private fun SubjectPrepCard(
    subject: SubjectInfo,
    prep: SubjectExamPrep,
    paperMillis: Long,
    daysLeft: Int,
    onToggleJournal: () -> Unit,
    onToggleOral: () -> Unit,
    onMockDelta: (Int) -> Unit,
    onEditSchedule: () -> Unit
) {
    val subjectAccent = subject.themedAccentColor()
    SoftCard(contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = subjectAccent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = HscDefaults.formatShortDate(paperMillis),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = subjectAccent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${daysLeft}d left",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = subject.fullTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "11:00 AM • Target Score: ${prep.targetScore}/100",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEditSchedule) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit ${subject.shortTitle} schedule",
                        tint = subjectAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = prep.journalDone,
                    onClick = onToggleJournal,
                    shape = RoundedCornerShape(999.dp),
                    label = { Text("Journal / ABT") }
                )
                FilterChip(
                    selected = prep.oralPrepDone,
                    onClick = onToggleOral,
                    shape = RoundedCornerShape(999.dp),
                    label = { Text("Oral Ready") }
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Full Mock Papers Solved",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onMockDelta(-1) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease mock papers")
                        }
                        Text(
                            text = prep.mockPapersSolved.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        IconButton(onClick = { onMockDelta(1) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase mock papers")
                        }
                    }
                }
            }
        }
    }
}
