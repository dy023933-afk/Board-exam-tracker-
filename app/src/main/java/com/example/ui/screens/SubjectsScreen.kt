package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChapterStatus
import com.example.model.NotebookStatus
import com.example.model.SubjectInfo
import com.example.model.SubjectNotebook
import com.example.model.SyllabusChapter
import com.example.ui.components.AddSubjectNotebookDialog
import com.example.ui.components.EditSubjectNotebookDialog
import com.example.ui.components.NotebookSummaryHeroCard
import com.example.ui.components.OverallSyllabusHeroCard
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftSectionHeader
import com.example.ui.components.SoftSegmentedTabs
import com.example.ui.components.SoftTonalFullButton
import com.example.ui.components.StatMiniChip
import com.example.ui.components.SubjectNotebookCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalThemeAccents
import com.example.ui.theme.contrastingForeground
import com.example.viewmodel.HscDashboardData
import com.example.viewmodel.SubjectProgressSummary

@Composable
fun SubjectsOverviewScreen(
    data: HscDashboardData,
    selectedStudySubTab: Int,
    onSelectStudySubTab: (Int) -> Unit,
    onSelectSubject: (SubjectInfo) -> Unit,
    onUpdateNotebookStatus: (SubjectNotebook, NotebookStatus) -> Unit,
    onAdjustNotebookChapters: (SubjectNotebook, Int) -> Unit,
    onUpdateNotebookDetails: (SubjectNotebook, String, String, Int, Int, String) -> Unit,
    onAddSubjectNotebook: (String, String, Int) -> Unit,
    onDeleteSubjectNotebook: (String) -> Unit,
    onToggleMastered: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddNotebookDialog by remember { mutableStateOf(false) }
    var editingNotebook by remember { mutableStateOf<SubjectNotebook?>(null) }
    var notebookFilter by remember { mutableStateOf<NotebookStatus?>(null) }

    if (showAddNotebookDialog) {
        AddSubjectNotebookDialog(
            studentName = data.profile.displayName,
            onDismiss = { showAddNotebookDialog = false },
            onAdd = { name, type, total ->
                onAddSubjectNotebook(name, type, total)
                showAddNotebookDialog = false
            }
        )
    }

    if (editingNotebook != null) {
        val target = editingNotebook!!
        EditSubjectNotebookDialog(
            notebook = target,
            onDismiss = { editingNotebook = null },
            onSave = { name, type, done, total, notes ->
                onUpdateNotebookDetails(target, name, type, done, total, notes)
                editingNotebook = null
            }
        )
    }

    val filteredNotebooks = remember(data.notebooks, notebookFilter) {
        if (notebookFilter == null) data.notebooks
        else data.notebooks.filter { NotebookStatus.fromRaw(it.status) == notebookFilter }
    }

    Column(modifier = modifier.fillMaxSize()) {
        val profileAccent = data.profile.themedAccentColor()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SoftSectionHeader(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                title = "${data.profile.displayName}'s Study Hub",
                subtitle = when (selectedStudySubTab) {
                    1 -> "${data.notebooksCompleted} complete • ${data.notebooksRemaining} baki notebooks"
                    2 -> "${data.masteredFlashcardIds.size}/${com.example.model.HscDefaults.flashcardsSeed.size} flashcards mastered"
                    else -> "${data.overallDone} done • ${data.overallRemaining} baki chapters"
                },
                accentColor = profileAccent
            )

            SoftSegmentedTabs(
                tabs = listOf("Chapters", "Notebooks", "Flashcards"),
                selectedIndex = selectedStudySubTab,
                accentColor = profileAccent,
                onSelectTab = onSelectStudySubTab,
                testTags = listOf("syllabus_tab_chapters", "syllabus_tab_notebooks", "syllabus_tab_flashcards")
            )
        }

        when (selectedStudySubTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        OverallSyllabusHeroCard(
                            data = data,
                            onViewReportsClick = null
                        )
                    }
                    items(data.subjectSummaries, key = { it.subject.code }) { summary ->
                        SubjectOverviewCard(
                            summary = summary,
                            onClick = { onSelectSubject(summary.subject) }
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
                        NotebookSummaryHeroCard(
                            data = data,
                            onAddNotebookClick = { showAddNotebookDialog = true }
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = notebookFilter == null,
                                onClick = { notebookFilter = null },
                                shape = RoundedCornerShape(999.dp),
                                label = { Text("All (${data.notebooksTotal})") }
                            )
                            NotebookStatus.entries.forEach { st ->
                                val count = data.notebooks.count { NotebookStatus.fromRaw(it.status) == st }
                                FilterChip(
                                    selected = notebookFilter == st,
                                    onClick = { notebookFilter = if (notebookFilter == st) null else st },
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text("${st.label} ($count)") }
                                )
                            }
                        }
                    }

                    if (filteredNotebooks.isEmpty()) {
                        item {
                            SoftCard {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "No notebooks in this filter",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Switch filter or tap Add Subject Notebook above.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredNotebooks, key = { it.id }) { notebook ->
                            SubjectNotebookCard(
                                notebook = notebook,
                                profileAccent = profileAccent,
                                onStatusChange = { status -> onUpdateNotebookStatus(notebook, status) },
                                onAdjustChapters = { delta -> onAdjustNotebookChapters(notebook, delta) },
                                onEditDetails = { editingNotebook = notebook },
                                onDelete = if (notebook.isCustom) {
                                    { onDeleteSubjectNotebook(notebook.id) }
                                } else null
                            )
                        }
                    }

                    item { Spacer(Modifier.height(12.dp)) }
                }
            }

            else -> {
                RevisionScreen(
                    data = data,
                    onToggleMastered = onToggleMastered,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectOverviewCard(
    summary: SubjectProgressSummary,
    onClick: () -> Unit
) {
    val totalPending = (summary.total - summary.done).coerceAtLeast(0)
    val subjectAccent = summary.subject.themedAccentColor()
    SoftCard(
        modifier = Modifier.testTag("subject_card_${summary.subject.code}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = subjectAccent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = summary.subject.code,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = subjectAccent
                            )
                        }
                    }
                    Column {
                        Text(
                            text = summary.subject.fullTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = summary.subject.oralFormat,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "${summary.percent}%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = subjectAccent
                )
            }

            LinearProgressIndicator(
                progress = { (summary.percent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = subjectAccent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatMiniChip(
                    text = "${summary.done}/${summary.total} Done",
                    bg = MaterialTheme.colorScheme.tertiaryContainer,
                    fg = MaterialTheme.colorScheme.onTertiaryContainer
                )
                StatMiniChip(
                    text = "$totalPending Baki",
                    bg = MaterialTheme.colorScheme.secondaryContainer,
                    fg = MaterialTheme.colorScheme.onSecondaryContainer
                )
                StatMiniChip(
                    text = "${summary.revised} Revised",
                    bg = MaterialTheme.colorScheme.primaryContainer,
                    fg = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            SoftTonalFullButton(
                text = "Open ${summary.subject.shortTitle} Chapters",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = onClick,
                containerColor = subjectAccent.copy(alpha = 0.13f),
                contentColor = subjectAccent
            )
        }
    }
}

private enum class ChapterFilter(val label: String) {
    ALL("All"),
    REMAINING("Baki"),
    IN_PROGRESS("Studying"),
    COMPLETED("Done")
}

@Composable
fun SubjectDetailScreen(
    subject: SubjectInfo,
    data: HscDashboardData,
    onBack: () -> Unit,
    onUpdateStatus: (String, ChapterStatus) -> Unit,
    onToggleRevised: (String, Boolean) -> Unit,
    onToggleOralReady: (String, Boolean) -> Unit,
    onSaveNotes: (String, String) -> Unit,
    onAddChapter: (SubjectInfo, String, Int, Int) -> Unit,
    onUpdateChapterDetails: (String, Int, String, Int) -> Unit,
    onDeleteChapter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chapters = remember(data.chapters, subject) {
        data.chapters
            .filter { it.subjectCode == subject.code }
            .sortedWith(compareBy({ it.chapterNumber }, { it.id }))
    }
    val summary = remember(data.subjectSummaries, subject) {
        data.subjectSummaries.firstOrNull { it.subject == subject }
    }

    var filter by remember { mutableStateOf(ChapterFilter.ALL) }
    var editingNotesChapter by remember { mutableStateOf<SyllabusChapter?>(null) }
    var editingChapter by remember { mutableStateOf<SyllabusChapter?>(null) }
    var showAddChapterDialog by remember { mutableStateOf(false) }

    val filteredChapters = remember(chapters, filter) {
        when (filter) {
            ChapterFilter.ALL -> chapters
            ChapterFilter.REMAINING -> chapters.filter {
                ChapterStatus.fromRaw(it.status) == ChapterStatus.NOT_STARTED
            }
            ChapterFilter.IN_PROGRESS -> chapters.filter {
                ChapterStatus.fromRaw(it.status) == ChapterStatus.IN_PROGRESS
            }
            ChapterFilter.COMPLETED -> chapters.filter {
                ChapterStatus.fromRaw(it.status) == ChapterStatus.COMPLETED
            }
        }
    }

    if (editingNotesChapter != null) {
        val target = editingNotesChapter!!
        var draftNotes by remember(target.id) { mutableStateOf(target.notes) }
        AlertDialog(
            onDismissRequest = { editingNotesChapter = null },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Chapter ${target.chapterNumber} Notes") },
            text = {
                OutlinedTextField(
                    value = draftNotes,
                    onValueChange = { if (it.length <= 400) draftNotes = it },
                    label = { Text("Key formulas, IMP questions or pages") },
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNotes(target.id, draftNotes)
                        editingNotesChapter = null
                    },
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingNotesChapter = null }) { Text("Cancel") }
            }
        )
    }

    if (editingChapter != null) {
        val target = editingChapter!!
        var numberDraft by remember(target.id) { mutableStateOf(target.chapterNumber.toString()) }
        var titleDraft by remember(target.id) { mutableStateOf(target.title) }
        var marksDraft by remember(target.id) { mutableStateOf(target.weightageMarks.toString()) }
        val parsedNum = numberDraft.toIntOrNull() ?: 0

        AlertDialog(
            onDismissRequest = { editingChapter = null },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Edit Chapter • ${subject.shortTitle}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = numberDraft,
                            onValueChange = { if (it.length <= 3) numberDraft = it.filter(Char::isDigit) },
                            label = { Text("Chapter No.") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_chapter_number_input")
                        )
                        OutlinedTextField(
                            value = marksDraft,
                            onValueChange = { if (it.length <= 3) marksDraft = it.filter(Char::isDigit) },
                            label = { Text("Marks") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_chapter_marks_input")
                        )
                    }
                    OutlinedTextField(
                        value = titleDraft,
                        onValueChange = { if (it.length <= 140) titleDraft = it },
                        label = { Text("Chapter / Topic Name") },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_chapter_title_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = titleDraft.trim().isNotEmpty() && parsedNum in 1..999,
                    shape = RoundedCornerShape(14.dp),
                    onClick = {
                        val marks = marksDraft.toIntOrNull()?.coerceIn(0, 100) ?: target.weightageMarks
                        onUpdateChapterDetails(target.id, parsedNum, titleDraft.trim(), marks)
                        editingChapter = null
                    },
                    modifier = Modifier.testTag("confirm_edit_chapter_button")
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingChapter = null }) { Text("Cancel") }
            }
        )
    }

    if (showAddChapterDialog) {
        val nextNum = (chapters.maxOfOrNull { it.chapterNumber } ?: 0) + 1
        var numberText by remember { mutableStateOf(nextNum.toString()) }
        var title by remember { mutableStateOf("") }
        var marksText by remember { mutableStateOf("8") }
        AlertDialog(
            onDismissRequest = { showAddChapterDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Add Topic for ${data.profile.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = numberText,
                            onValueChange = { if (it.length <= 3) numberText = it.filter(Char::isDigit) },
                            label = { Text("Chapter No.") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = marksText,
                            onValueChange = { if (it.length <= 3) marksText = it.filter(Char::isDigit) },
                            label = { Text("Marks") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 140) title = it },
                        label = { Text("Topic / Chapter name") },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = title.trim().isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    onClick = {
                        val num = numberText.toIntOrNull()?.coerceIn(1, 999) ?: nextNum
                        val marks = marksText.toIntOrNull()?.coerceIn(0, 100) ?: 8
                        onAddChapter(subject, title.trim(), num, marks)
                        showAddChapterDialog = false
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddChapterDialog = false }) { Text("Cancel") }
            }
        )
    }

    val subjectAccent = subject.themedAccentColor()
    val accents = LocalThemeAccents.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = if (accents.hasWallpaper) Color.Transparent else MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddChapterDialog = true },
                containerColor = subjectAccent,
                contentColor = subjectAccent.contrastingForeground(),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("add_chapter_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add custom chapter or topic")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("subject_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to subjects"
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "${data.profile.displayName} • ${subject.shortTitle}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (summary != null) {
                            Text(
                                text = "${summary.done} Done • ${summary.total - summary.done} Baki • ${summary.percent}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                if (summary != null) {
                    LinearProgressIndicator(
                        progress = { (summary.percent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = subjectAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChapterFilter.entries.forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { filter = f },
                            shape = RoundedCornerShape(999.dp),
                            label = { Text(f.label) }
                        )
                    }
                }
            }

            if (filteredChapters.isEmpty()) {
                item {
                    SoftCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "No chapters in '${filter.label}'",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Switch filter or tap + to add a custom revision topic.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredChapters, key = { it.id }) { chapter ->
                    ChapterItemCard(
                        chapter = chapter,
                        accentColor = subjectAccent,
                        onStatusChange = { newStatus -> onUpdateStatus(chapter.id, newStatus) },
                        onToggleRevised = { onToggleRevised(chapter.id, !chapter.revised) },
                        onToggleOralReady = { onToggleOralReady(chapter.id, !chapter.oralReady) },
                        onEditNotes = { editingNotesChapter = chapter },
                        onEditChapter = { editingChapter = chapter },
                        onDelete = if (chapter.id.contains("_custom_")) {
                            { onDeleteChapter(chapter.id) }
                        } else null
                    )
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun ChapterItemCard(
    chapter: SyllabusChapter,
    accentColor: Color,
    onStatusChange: (ChapterStatus) -> Unit,
    onToggleRevised: () -> Unit,
    onToggleOralReady: () -> Unit,
    onEditNotes: () -> Unit,
    onEditChapter: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val currentStatus = ChapterStatus.fromRaw(chapter.status)

    SoftCard(
        modifier = Modifier.testTag("chapter_card_${chapter.id}"),
        contentPadding = PaddingValues(15.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = accentColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "CH ${chapter.chapterNumber}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        if (chapter.weightageMarks > 0) {
                            Text(
                                text = "${chapter.weightageMarks} Marks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditChapter,
                        modifier = Modifier.testTag("edit_chapter_${chapter.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit chapter name and number",
                            tint = accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete custom chapter",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val statuses = ChapterStatus.entries
                statuses.forEachIndexed { idx, status ->
                    SegmentedButton(
                        selected = currentStatus == status,
                        onClick = { onStatusChange(status) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = statuses.size)
                    ) {
                        Text(status.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = chapter.revised,
                    onClick = onToggleRevised,
                    shape = RoundedCornerShape(999.dp),
                    label = { Text("Revised") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (chapter.revised) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                FilterChip(
                    selected = chapter.oralReady,
                    onClick = onToggleOralReady,
                    shape = RoundedCornerShape(999.dp),
                    label = { Text("Oral Ready") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onEditNotes) {
                    Icon(
                        imageVector = Icons.Filled.EditNote,
                        contentDescription = "Edit chapter notes",
                        tint = if (chapter.notes.isNotBlank()) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (chapter.notes.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = chapter.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}
