package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NotebookStatus
import com.example.model.SubjectInfo
import com.example.model.SubjectNotebook
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalThemeAccents
import com.example.viewmodel.HscDashboardData
import kotlin.math.roundToInt

@Composable
fun NotebookSummaryHeroCard(
    data: HscDashboardData,
    onAddNotebookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = data.notebooksTotal.coerceAtLeast(1)
    val done = data.notebooksCompleted
    val remaining = data.notebooksRemaining
    val pct = ((done * 100.0) / total).roundToInt()
    val profileAccent = data.profile.themedAccentColor()
    val profileContainer = data.profile.themedContainerColor()

    SoftCard(
        modifier = modifier.testTag("notebook_summary_card"),
        containerColor = profileContainer.copy(alpha = 0.65f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = profileAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Book,
                                contentDescription = null,
                                tint = profileAccent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Notebook Completion",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$done Complete • $remaining Baki (out of ${data.notebooksTotal})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "$pct%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = profileAccent
                )
            }

            LinearProgressIndicator(
                progress = { (done.toFloat() / total).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = profileAccent,
                trackColor = LocalThemeAccents.current.progressTrack
            )

            SoftFullButton(
                text = "Add Subject Notebook",
                icon = Icons.Filled.Add,
                containerColor = profileAccent,
                onClick = onAddNotebookClick,
                modifier = Modifier.testTag("add_subject_notebook_button")
            )
        }
    }
}

@Composable
fun SubjectNotebookCard(
    notebook: SubjectNotebook,
    profileAccent: Color,
    onStatusChange: (NotebookStatus) -> Unit,
    onAdjustChapters: (Int) -> Unit,
    onEditDetails: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val currentStatus = NotebookStatus.fromRaw(notebook.status)
    val matchedSubject = SubjectInfo.entries.firstOrNull { it.code == notebook.subjectCode }
    val accent = matchedSubject?.themedAccentColor() ?: profileAccent
    val pct = if (notebook.totalChapters > 0) {
        ((notebook.completedChapters * 100.0) / notebook.totalChapters).roundToInt()
    } else 0

    SoftCard(
        modifier = modifier.testTag("notebook_card_${notebook.id}"),
        contentPadding = PaddingValues(16.dp),
        borderColor = if (currentStatus == NotebookStatus.COMPLETED) {
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
        } else {
            LocalThemeAccents.current.cardBorder
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = notebook.subjectCode,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = accent
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notebook.subjectName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${notebook.notebookType} • $pct% written",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditDetails,
                        modifier = Modifier.testTag("edit_notebook_${notebook.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit subject name, chapters and note",
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete subject notebook",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Status Segmented Row: Baki / Writing / Complete
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val statuses = NotebookStatus.entries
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

            // Chapters Written Stepper
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Chapters / Units Written",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${notebook.completedChapters} / ${notebook.totalChapters} Complete (${(notebook.totalChapters - notebook.completedChapters).coerceAtLeast(0)} Baki)",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = { onAdjustChapters(-1) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Remove,
                                        contentDescription = "Decrease completed notebook chapters",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { onAdjustChapters(1) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "Increase completed notebook chapters",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = {
                            if (notebook.totalChapters > 0) {
                                (notebook.completedChapters.toFloat() / notebook.totalChapters).coerceIn(0f, 1f)
                            } else 0f
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (currentStatus == NotebookStatus.COMPLETED) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            accent
                        },
                        trackColor = LocalThemeAccents.current.progressTrack
                    )
                }
            }

            if (notebook.notes.isNotBlank()) {
                Surface(
                    onClick = onEditDetails,
                    color = accent.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = notebook.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EditSubjectNotebookDialog(
    notebook: SubjectNotebook,
    onDismiss: () -> Unit,
    onSave: (subjectName: String, notebookType: String, completedChapters: Int, totalChapters: Int, notes: String) -> Unit
) {
    var subjectName by remember(notebook.id) {
        mutableStateOf(notebook.subjectName.replace("\n", " ").trim())
    }
    var notebookType by remember(notebook.id) { mutableStateOf(notebook.notebookType) }
    var completedText by remember(notebook.id) { mutableStateOf(notebook.completedChapters.toString()) }
    var totalText by remember(notebook.id) { mutableStateOf(notebook.totalChapters.toString()) }
    var notesDraft by remember(notebook.id) { mutableStateOf(notebook.notes) }

    val totalParsed = totalText.toIntOrNull() ?: 0
    val isValid = subjectName.trim().isNotEmpty() && totalParsed in 1..200

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = { Text("Edit Notebook") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { if (it.length <= 60) subjectName = it },
                    label = { Text("Subject Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_notebook_subject_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Notebook Type",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Fair Notebook", "Practical Journal", "Assignment", "Homework").forEach { type ->
                            FilterChip(
                                selected = notebookType == type,
                                onClick = { notebookType = type },
                                shape = RoundedCornerShape(999.dp),
                                label = { Text(type) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = completedText,
                        onValueChange = { if (it.length <= 3) completedText = it.filter(Char::isDigit) },
                        label = { Text("Done Ch.") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_notebook_done_input")
                    )
                    OutlinedTextField(
                        value = totalText,
                        onValueChange = { if (it.length <= 3) totalText = it.filter(Char::isDigit) },
                        label = { Text("Total Ch.") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_notebook_total_input")
                    )
                }

                OutlinedTextField(
                    value = notesDraft,
                    onValueChange = { if (it.length <= 250) notesDraft = it },
                    label = { Text("Pending pages or remarks") },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_notebook_notes_input")
                )
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                shape = RoundedCornerShape(14.dp),
                onClick = {
                    val safeTotal = totalParsed.coerceIn(1, 200)
                    val safeDone = (completedText.toIntOrNull() ?: 0).coerceIn(0, safeTotal)
                    onSave(subjectName.trim(), notebookType, safeDone, safeTotal, notesDraft)
                },
                modifier = Modifier.testTag("confirm_edit_notebook_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddSubjectNotebookDialog(
    studentName: String,
    onDismiss: () -> Unit,
    onAdd: (subjectName: String, notebookType: String, totalChapters: Int) -> Unit
) {
    var subjectName by remember { mutableStateOf("") }
    var notebookType by remember { mutableStateOf("Fair Notebook") }
    var totalChaptersText by remember { mutableStateOf("10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = { Text("Add Subject Notebook ($studentName)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { if (it.length <= 60) subjectName = it },
                    label = { Text("Subject Name") },
                    placeholder = { Text("e.g., Hindi, Marathi, Maths, EVS") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_notebook_subject_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Notebook Type",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Fair Notebook", "Practical Journal", "Assignment", "Homework").forEach { type ->
                            FilterChip(
                                selected = notebookType == type,
                                onClick = { notebookType = type },
                                shape = RoundedCornerShape(999.dp),
                                label = { Text(type) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = totalChaptersText,
                    onValueChange = { if (it.length <= 3) totalChaptersText = it.filter(Char::isDigit) },
                    label = { Text("Total Chapters / Parts in Notebook") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_notebook_chapters_input")
                )
            }
        },
        confirmButton = {
            Button(
                enabled = subjectName.trim().isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                onClick = {
                    val total = totalChaptersText.toIntOrNull()?.coerceIn(1, 200) ?: 10
                    onAdd(subjectName.trim(), notebookType, total)
                },
                modifier = Modifier.testTag("confirm_add_notebook_button")
            ) {
                Text("Add Notebook")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
