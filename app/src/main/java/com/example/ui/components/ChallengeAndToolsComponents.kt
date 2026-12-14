package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.HscDefaults
import com.example.model.StudentProfile
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SoftApricot
import com.example.ui.theme.SoftApricotContainer
import com.example.ui.theme.SoftApricotText
import com.example.viewmodel.DualStudentState
import com.example.widget.HscCountdownWidgetProvider
import java.util.Locale

@Composable
fun WeeklyChallengeCard(
    dualState: DualStudentState,
    onUpdateChallengeTarget: (Int, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val challenge = dualState.weeklyChallenge
    val mData = dualState.manisha
    val kData = dualState.kanishka

    val mScore = mData.weeklyChapters * 10 + mData.weeklyHours
    val kScore = kData.weeklyChapters * 10 + kData.weeklyHours
    val leaderBadge = when {
        mScore == 0.0 && kScore == 0.0 -> "Week Starting — Log Today!"
        mScore > kScore -> "Manisha Leading"
        kScore > mScore -> "Kanishka Leading"
        else -> "Neck & Neck Tie!"
    }

    var showEditDialog by remember { mutableStateOf(false) }

    if (showEditDialog) {
        var chTarget by remember { mutableStateOf(challenge.targetChapters.toString()) }
        var hrTarget by remember { mutableStateOf(challenge.targetHours.toInt().toString()) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Weekly Challenge Target") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = chTarget,
                        onValueChange = { if (it.length <= 2) chTarget = it.filter(Char::isDigit) },
                        label = { Text("Weekly Chapters Goal (each)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hrTarget,
                        onValueChange = { if (it.length <= 3) hrTarget = it.filter(Char::isDigit) },
                        label = { Text("Weekly Study Hours Goal (each)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val c = chTarget.toIntOrNull()?.coerceIn(1, 30) ?: challenge.targetChapters
                        val h = hrTarget.toDoubleOrNull()?.coerceIn(2.0, 100.0) ?: challenge.targetHours
                        onUpdateChallengeTarget(c, h)
                        showEditDialog = false
                    },
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Save Goal") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    SoftCard(modifier = modifier.testTag("weekly_challenge_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                        color = SoftApricotContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Weekly challenge trophy",
                                tint = SoftApricot,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Weekly Challenge",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${challenge.weekKey} • Goal: ${challenge.targetChapters} ch & ${challenge.targetHours.toInt()}h",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { showEditDialog = true }) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit weekly challenge target",
                        tint = SoftApricot,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                color = SoftApricotContainer,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = leaderBadge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = SoftApricotText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            ChallengeStudentProgressRow(
                name = StudentProfile.MANISHA.displayName,
                chapters = mData.weeklyChapters,
                targetChapters = challenge.targetChapters,
                hours = mData.weeklyHours,
                targetHours = challenge.targetHours,
                accentColor = StudentProfile.MANISHA.accentColor,
                containerColor = StudentProfile.MANISHA.softContainerColor
            )

            ChallengeStudentProgressRow(
                name = StudentProfile.KANISHKA.displayName,
                chapters = kData.weeklyChapters,
                targetChapters = challenge.targetChapters,
                hours = kData.weeklyHours,
                targetHours = challenge.targetHours,
                accentColor = StudentProfile.KANISHKA.accentColor,
                containerColor = StudentProfile.KANISHKA.softContainerColor
            )
        }
    }
}

@Composable
private fun ChallengeStudentProgressRow(
    name: String,
    chapters: Int,
    targetChapters: Int,
    hours: Double,
    targetHours: Double,
    accentColor: Color,
    containerColor: Color
) {
    val chRatio = (chapters.toFloat() / targetChapters.coerceAtLeast(1)).coerceIn(0f, 1f)
    val hrRatio = (hours.toFloat() / targetHours.coerceAtLeast(1.0).toFloat()).coerceIn(0f, 1f)
    val overallRatio = ((chRatio + hrRatio) / 2f).coerceIn(0f, 1f)

    Surface(
        color = containerColor.copy(alpha = 0.65f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%d/%d ch • %.1f/%.0fh",
                        chapters,
                        targetChapters,
                        hours,
                        targetHours
                    ),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            LinearProgressIndicator(
                progress = { overallRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accentColor,
                trackColor = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderAndBackupCard(
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onSendTestReminder: () -> Unit,
    onExportBackupUri: (Uri) -> Unit,
    onRestoreBackupUri: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateReminder(true, reminderHour, reminderMinute)
        } else {
            onUpdateReminder(false, reminderHour, reminderMinute)
        }
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackupUri(uri)
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pendingRestoreUri = uri
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Daily Reminder Time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                Button(
                    onClick = {
                        showTimePicker = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                onUpdateReminder(true, timeState.hour, timeState.minute)
                            } else {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            onUpdateReminder(true, timeState.hour, timeState.minute)
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Set Time") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }

    if (pendingRestoreUri != null) {
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Restore Backup?") },
            text = {
                Text(
                    "This will replace both Manisha and Kanishka's current records with the selected backup file."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val uri = pendingRestoreUri!!
                        pendingRestoreUri = null
                        onRestoreBackupUri(uri)
                    },
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Restore Now") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreUri = null }) { Text("Cancel") }
            }
        )
    }

    SoftCard(modifier = modifier.testTag("reminder_and_backup_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Study Reminder & Backup",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Daily notification + JSON save/restore",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Daily Reminder Toggle Row
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Study Reminder",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (reminderEnabled) {
                                "Scheduled at ${HscDefaults.formatTimeOfDay(reminderHour, reminderMinute)}"
                            } else {
                                "Off • Turn on so streak never breaks"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onUpdateReminder(true, reminderHour, reminderMinute)
                                    } else {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    onUpdateReminder(true, reminderHour, reminderMinute)
                                }
                            } else {
                                onUpdateReminder(false, reminderHour, reminderMinute)
                            }
                        },
                        modifier = Modifier.testTag("reminder_switch")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SoftTonalFullButton(
                    text = "Time (${HscDefaults.formatTimeOfDay(reminderHour, reminderMinute)})",
                    icon = Icons.Filled.Schedule,
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f)
                )
                SoftTonalFullButton(
                    text = "Test Alert",
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onSendTestReminder()
                            } else {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            onSendTestReminder()
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(0.7f)
                )
            }

            // Local Backup & Restore
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Local Data Backup (Manisha & Kanishka)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SoftFullButton(
                    text = "Export Backup (.json)",
                    icon = Icons.Filled.CloudDownload,
                    onClick = {
                        val fileName = "hsc_commerce_backup_${HscDefaults.todayDateKey()}.json"
                        createBackupLauncher.launch(fileName)
                    },
                    modifier = Modifier.testTag("export_backup_button")
                )
                SoftTonalFullButton(
                    text = "Restore from Backup File",
                    icon = Icons.Filled.CloudUpload,
                    onClick = {
                        openBackupLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("restore_backup_button")
                )
            }

            // Home Screen Countdown Widget Pin
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Phone Home Screen Widget",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SoftTonalFullButton(
                    text = "Add Countdown Widget to Home Screen",
                    icon = Icons.Filled.Widgets,
                    onClick = {
                        val requested = HscCountdownWidgetProvider.requestPinWidget(context)
                        if (!requested) {
                            Toast.makeText(
                                context,
                                "Long-press your Home Screen -> Widgets -> HSC Exam Countdown",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.testTag("pin_home_widget_button")
                )
            }
        }
    }
}
