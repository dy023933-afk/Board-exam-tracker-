package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Wallpaper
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.HscDefaults
import com.example.model.StudentProfile
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalThemeAccents
import com.example.ui.theme.WallpaperStyle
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
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Weekly challenge trophy",
                                tint = MaterialTheme.colorScheme.secondary,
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
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = leaderBadge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            ChallengeStudentProgressRow(
                name = StudentProfile.MANISHA.displayName,
                chapters = mData.weeklyChapters,
                targetChapters = challenge.targetChapters,
                hours = mData.weeklyHours,
                targetHours = challenge.targetHours,
                accentColor = StudentProfile.MANISHA.themedAccentColor(),
                containerColor = StudentProfile.MANISHA.themedContainerColor()
            )

            ChallengeStudentProgressRow(
                name = StudentProfile.KANISHKA.displayName,
                chapters = kData.weeklyChapters,
                targetChapters = challenge.targetChapters,
                hours = kData.weeklyHours,
                targetHours = challenge.targetHours,
                accentColor = StudentProfile.KANISHKA.themedAccentColor(),
                containerColor = StudentProfile.KANISHKA.themedContainerColor()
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
                trackColor = LocalThemeAccents.current.progressTrack
            )
        }
    }
}

@Composable
fun ThemePickerCard(
    currentTheme: AppThemeStyle,
    onSelectTheme: (AppThemeStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    SoftCard(modifier = modifier.testTag("theme_picker_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "App Theme",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Active: ${currentTheme.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppThemeStyle.entries.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { style ->
                            val selected = style == currentTheme
                            val tileInk = if (style.isDark) Color(0xFFF5F3EE) else Color(0xFF191C28)
                            val tileSubInk = if (style.isDark) Color(0xFFA4AAC0) else Color(0xFF666B7D)
                            Surface(
                                onClick = { onSelectTheme(style) },
                                shape = RoundedCornerShape(18.dp),
                                color = style.previewBackground,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                ),
                                shadowElevation = if (selected) 3.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_option_${style.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            style.previewSwatches.forEach { swatch ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(swatch)
                                                )
                                            }
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Selected theme",
                                                tint = style.previewSwatches.first(),
                                                modifier = Modifier.size(17.dp)
                                            )
                                        } else if (style.isDark) {
                                            Text(
                                                text = "DARK",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                color = style.previewSwatches.first()
                                            )
                                        }
                                    }
                                    Text(
                                        text = style.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = tileInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = style.subtitle,
                                        fontSize = 10.sp,
                                        color = tileSubInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WallpaperPickerCard(
    currentWallpaper: WallpaperStyle,
    frostedGlassEnabled: Boolean,
    onToggleWallpaperEnabled: (Boolean) -> Unit,
    onSelectWallpaper: (WallpaperStyle) -> Unit,
    onToggleFrostedGlass: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val wallpaperEnabled = currentWallpaper != WallpaperStyle.NONE

    SoftCard(modifier = modifier.testTag("wallpaper_picker_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Wallpaper,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Wallpaper Theme",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (wallpaperEnabled) "Active: ${currentWallpaper.title}" else "Off • Solid color mode",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = wallpaperEnabled,
                    onCheckedChange = onToggleWallpaperEnabled,
                    modifier = Modifier.testTag("wallpaper_enabled_switch")
                )
            }

            // 2x2 Visual Thumbnail Grid of all 4 Wallpapers
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WallpaperStyle.wallpaperChoices.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { style ->
                            val selected = style == currentWallpaper
                            val resId = style.drawableRes ?: return@forEach
                            Surface(
                                onClick = {
                                    onSelectWallpaper(if (selected) WallpaperStyle.NONE else style)
                                },
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(92.dp)
                                    .testTag("wallpaper_option_${style.id}")
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        painter = painterResource(id = resId),
                                        contentDescription = "${style.title} wallpaper preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Black.copy(alpha = 0.08f),
                                                        Color.Black.copy(alpha = 0.62f)
                                                    )
                                                )
                                            )
                                    )
                                    if (selected) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(7.dp)
                                                .size(22.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Selected wallpaper",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = style.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = style.subtitle,
                                            fontSize = 10.sp,
                                            color = Color.White.copy(alpha = 0.86f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Frosted Glass Card Toggle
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                        Column {
                            Text(
                                text = "Frosted Glass Cards",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (!wallpaperEnabled) {
                                    "Turn on a wallpaper to see glass effect"
                                } else if (frostedGlassEnabled) {
                                    "On • Translucent glass look"
                                } else {
                                    "Off • Clean solid cards"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = frostedGlassEnabled,
                        enabled = wallpaperEnabled,
                        onCheckedChange = onToggleFrostedGlass,
                        modifier = Modifier.testTag("frosted_glass_switch")
                    )
                }
            }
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
