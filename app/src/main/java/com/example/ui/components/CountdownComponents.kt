package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HscDefaults
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalThemeAccents
import com.example.viewmodel.CountdownBreakdown
import com.example.viewmodel.HscDashboardData
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DualExamCountdownSection(
    oralMillis: Long,
    writtenMillis: Long,
    nowMillis: Long,
    onEditScheduleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oralCountdown = remember(oralMillis, nowMillis) {
        CountdownBreakdown.fromRemainingMillis(oralMillis, nowMillis)
    }
    val writtenCountdown = remember(writtenMillis, nowMillis) {
        CountdownBreakdown.fromRemainingMillis(writtenMillis, nowMillis)
    }

    val themeAccents = LocalThemeAccents.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SoftSectionHeader(
            icon = Icons.Filled.Timer,
            title = "Exam Countdowns",
            subtitle = "Live ulta timer for Oral & Written Boards",
            accentColor = MaterialTheme.colorScheme.secondary,
            trailing = {
                FilledTonalButton(
                    onClick = onEditScheduleClick,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("edit_exam_dates_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.EditCalendar,
                        contentDescription = "Edit exam dates",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Dates", style = MaterialTheme.typography.labelMedium)
                }
            }
        )

        CountdownHeroCard(
            title = "Oral & Practical Exam",
            dateSubtitle = HscDefaults.formatDateTimeDisplay(oralMillis),
            icon = Icons.Filled.RecordVoiceOver,
            countdown = oralCountdown,
            gradientColors = listOf(themeAccents.oralGradientStart, themeAccents.oralGradientEnd),
            badgeText = if (oralCountdown.isReached) "EXAM DAY" else "${oralCountdown.days}D LEFT",
            modifier = Modifier.testTag("oral_countdown_card")
        )

        CountdownHeroCard(
            title = "Written Board Exam",
            dateSubtitle = HscDefaults.formatDateTimeDisplay(writtenMillis),
            icon = Icons.Filled.School,
            countdown = writtenCountdown,
            gradientColors = listOf(themeAccents.writtenGradientStart, themeAccents.writtenGradientEnd),
            badgeText = if (writtenCountdown.isReached) "BOARD DAY" else "${writtenCountdown.days}D LEFT",
            modifier = Modifier.testTag("written_countdown_card")
        )
    }
}

@Composable
private fun CountdownHeroCard(
    title: String,
    dateSubtitle: String,
    icon: ImageVector,
    countdown: CountdownBreakdown,
    gradientColors: List<Color>,
    badgeText: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(gradientColors))
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = dateSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
                Surface(
                    color = Color.White.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (countdown.isReached) {
                Text(
                    text = "Exam day has arrived! Give it your best!",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CountdownUnitBox(value = countdown.days, label = "DAYS", modifier = Modifier.weight(1f))
                    CountdownUnitBox(value = countdown.hours, label = "HRS", modifier = Modifier.weight(1f))
                    CountdownUnitBox(value = countdown.minutes, label = "MIN", modifier = Modifier.weight(1f))
                    CountdownUnitBox(value = countdown.seconds, label = "SEC", modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CountdownUnitBox(
    value: Long,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.18f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            Text(
                text = String.format(Locale.US, "%02d", value),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White
            )
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun OverallSyllabusHeroCard(
    data: HscDashboardData,
    onViewReportsClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val pct = data.overallPercent.roundToInt().coerceIn(0, 100)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val accentColor = data.profile.themedAccentColor()
    val containerColor = data.profile.themedContainerColor()
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    SoftCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(100.dp)
                ) {
                    Canvas(modifier = Modifier.size(94.dp)) {
                        val stroke = 11.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        val sweep = (data.overallPercent.toFloat() / 100f).coerceIn(0f, 1f) * 360f
                        drawArc(
                            color = if (pct >= 75) tertiaryColor else accentColor,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format(Locale.US, "%.0f%%", data.overallPercent),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = accentColor
                        )
                        Text(
                            text = "COVERED",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${data.profile.displayName}'s Syllabus",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${data.overallDone} of ${data.overallTotal} chapters done",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatMiniChip(
                            text = "${data.overallRemaining} Baki",
                            bg = MaterialTheme.colorScheme.secondaryContainer,
                            fg = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        StatMiniChip(
                            text = "${data.overallRevised} Revised",
                            bg = MaterialTheme.colorScheme.tertiaryContainer,
                            fg = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            Surface(
                color = containerColor.copy(alpha = 0.65f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                    Column {
                        val paceText = if (data.overallRemaining == 0) {
                            "All chapters complete! Focus on mock papers."
                        } else {
                            String.format(
                                Locale.US,
                                "Daily Pace Needed: %.1f chapters/day",
                                data.recommendedChaptersPerDay.coerceAtLeast(0.5)
                            )
                        }
                        Text(
                            text = paceText,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Keeps 7 days free before Written Boards",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (onViewReportsClick != null) {
                SoftTonalFullButton(
                    text = "Open ${data.profile.displayName}'s Daily % Report",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    onClick = onViewReportsClick,
                    containerColor = containerColor,
                    contentColor = accentColor
                )
            }
        }
    }
}

@Composable
fun StatMiniChip(
    text: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun EditExamScheduleDialog(
    studentName: String,
    initialOralMillis: Long,
    initialWrittenMillis: Long,
    initialGoalHours: Double,
    onDismiss: () -> Unit,
    onSave: (Long, Long, Double) -> Unit
) {
    val context = LocalContext.current
    var oralMillis by remember { mutableLongStateOf(initialOralMillis) }
    var writtenMillis by remember { mutableLongStateOf(initialWrittenMillis) }
    var goalHours by remember { mutableDoubleStateOf(initialGoalHours) }

    fun pickDateTime(currentMillis: Long, onPicked: (Long) -> Unit) {
        val cal = Calendar.getInstance().apply { timeInMillis = currentMillis }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        val updated = Calendar.getInstance().apply {
                            set(year, month, day, hour, minute, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        onPicked(updated.timeInMillis)
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    false
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                "$studentName's Exam Dates",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Oral / Practical Exam", style = MaterialTheme.typography.labelMedium)
                    OutlinedButton(
                        onClick = { pickDateTime(oralMillis) { oralMillis = it } },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(HscDefaults.formatDateTimeDisplay(oralMillis))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Written Board Exam", style = MaterialTheme.typography.labelMedium)
                    OutlinedButton(
                        onClick = { pickDateTime(writtenMillis) { writtenMillis = it } },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(HscDefaults.formatDateTimeDisplay(writtenMillis))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = String.format(Locale.US, "Daily Study Target: %.1f hrs", goalHours),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = goalHours.toFloat(),
                        onValueChange = { goalHours = ((it * 2f).roundToInt() / 2.0) },
                        valueRange = 1f..14f
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(oralMillis, writtenMillis, goalHours) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("save_exam_dates_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
