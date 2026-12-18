package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DailyStatus
import com.example.model.DailyStudyLog
import com.example.model.HscDefaults
import com.example.model.StudentProfile
import com.example.model.SubjectInfo
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftSectionHeader
import com.example.ui.components.SoftSegmentedTabs
import com.example.ui.components.StatMiniChip
import com.example.ui.components.WeeklyChallengeCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalThemeAccents
import com.example.viewmodel.DualStudentState
import com.example.viewmodel.HscDashboardData
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ReportsScreen(
    dualState: DualStudentState,
    onSelectProfile: (StudentProfile) -> Unit,
    onUpdateChallengeTarget: (Int, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeData = dualState.active
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Compare, 1 = Daily Logs
    val recentLogs = remember(activeData.dailyLogs) {
        activeData.dailyLogs.take(14).reversed()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("reports_screen")
    ) {
        val activeAccent = activeData.profile.themedAccentColor()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SoftSectionHeader(
                icon = if (selectedTab == 0) Icons.AutoMirrored.Filled.CompareArrows else Icons.Filled.BarChart,
                title = if (selectedTab == 0) "Manisha vs Kanishka" else "${activeData.profile.displayName}'s Daily Logs",
                subtitle = if (selectedTab == 0) {
                    "Syllabus, notebooks & weekly challenge side-by-side"
                } else {
                    "7-day hours trend & check-in history (${activeData.dailyLogs.size})"
                },
                accentColor = activeAccent
            )

            SoftSegmentedTabs(
                tabs = listOf("Compare", "Daily Logs (${activeData.dailyLogs.size})"),
                selectedIndex = selectedTab,
                accentColor = activeAccent,
                onSelectTab = { selectedTab = it },
                testTags = listOf("reports_tab_compare", "reports_tab_logs")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StudentComparisonHeroCard(
                            data = dualState.manisha,
                            isSelected = dualState.selectedProfile == StudentProfile.MANISHA,
                            onClick = { onSelectProfile(StudentProfile.MANISHA) },
                            modifier = Modifier.weight(1f)
                        )
                        StudentComparisonHeroCard(
                            data = dualState.kanishka,
                            isSelected = dualState.selectedProfile == StudentProfile.KANISHKA,
                            onClick = { onSelectProfile(StudentProfile.KANISHKA) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    WeeklyChallengeCard(
                        dualState = dualState,
                        onUpdateChallengeTarget = onUpdateChallengeTarget
                    )
                }

                item {
                    SoftCard {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Subject-Wise Comparison",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatMiniChip(
                                        text = "Manisha",
                                        bg = StudentProfile.MANISHA.themedContainerColor(),
                                        fg = StudentProfile.MANISHA.themedAccentColor()
                                    )
                                    StatMiniChip(
                                        text = "Kanishka",
                                        bg = StudentProfile.KANISHKA.themedContainerColor(),
                                        fg = StudentProfile.KANISHKA.themedAccentColor()
                                    )
                                }
                            }

                            SubjectInfo.entries.forEachIndexed { idx, subject ->
                                val manishaSum = dualState.manisha.subjectSummaries.firstOrNull { it.subject == subject }
                                val kanishkaSum = dualState.kanishka.subjectSummaries.firstOrNull { it.subject == subject }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "${subject.shortTitle} (${subject.code})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    DualProgressBarRow(
                                        label = "M",
                                        percent = manishaSum?.percent ?: 0,
                                        done = manishaSum?.done ?: 0,
                                        remaining = (manishaSum?.total ?: 0) - (manishaSum?.done ?: 0),
                                        barColor = StudentProfile.MANISHA.themedAccentColor()
                                    )
                                    DualProgressBarRow(
                                        label = "K",
                                        percent = kanishkaSum?.percent ?: 0,
                                        done = kanishkaSum?.done ?: 0,
                                        remaining = (kanishkaSum?.total ?: 0) - (kanishkaSum?.done ?: 0),
                                        barColor = StudentProfile.KANISHKA.themedAccentColor()
                                    )
                                }

                                if (idx < SubjectInfo.entries.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReportStatCard(
                            title = "Overall %",
                            value = String.format(Locale.US, "%.1f%%", activeData.overallPercent),
                            subtitle = "${activeData.overallDone}/${activeData.overallTotal} done",
                            accentColor = activeAccent,
                            modifier = Modifier.weight(1f)
                        )
                        ReportStatCard(
                            title = "7-Day Study",
                            value = String.format(Locale.US, "%.1fh", activeData.totalHoursLast7Days),
                            subtitle = "${activeData.studyStreakDays}d streak",
                            accentColor = activeAccent,
                            modifier = Modifier.weight(1f)
                        )
                        ReportStatCard(
                            title = "Notebooks",
                            value = "${activeData.notebooksCompleted}/${activeData.notebooksTotal}",
                            subtitle = "${activeData.notebooksRemaining} baki",
                            accentColor = activeAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    DailyHoursChartCard(
                        logs = recentLogs,
                        goalHours = activeData.config.dailyGoalHours,
                        accentColor = activeAccent
                    )
                }

                item {
                    SoftSectionHeader(
                        icon = Icons.Filled.History,
                        title = "${activeData.profile.displayName}'s Check-In History",
                        subtitle = "${activeData.dailyLogs.size} days logged",
                        accentColor = activeAccent
                    )
                }

                if (activeData.dailyLogs.isEmpty()) {
                    item {
                        SoftCard {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "No daily logs saved for ${activeData.profile.displayName} yet",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Go to the Today tab and tap Save Today Status to start tracking daily reports.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(activeData.dailyLogs, key = { it.id }) { log ->
                        DailyLogHistoryCard(log = log, accentColor = activeAccent)
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun StudentComparisonHeroCard(
    data: HscDashboardData,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = data.profile
    val profileAccent = profile.themedAccentColor()
    val profileContainer = profile.themedContainerColor()
    val accents = LocalThemeAccents.current
    val pct = data.overallPercent.roundToInt()

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("compare_card_${profile.id}"),
        shape = RoundedCornerShape(24.dp),
        color = if (isSelected) {
            if (accents.frostedGlassEnabled) profileContainer.copy(alpha = 0.78f) else profileContainer
        } else accents.cardSurface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) profileAccent else accents.cardBorder
        ),
        shadowElevation = if (accents.frostedGlassEnabled) 0.dp else if (isSelected) 3.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = profileAccent
                )
                Text(
                    text = "$pct%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = profileAccent
                )
            }
            LinearProgressIndicator(
                progress = { (data.overallPercent.toFloat() / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = profileAccent,
                trackColor = LocalThemeAccents.current.progressTrack
            )
            Text(
                text = "${data.overallDone} Done • ${data.overallRemaining} Baki",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = String.format(
                    Locale.US,
                    "Revised: %d • 7d: %.1fh",
                    data.overallRevised,
                    data.totalHoursLast7Days
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DualProgressBarRow(
    label: String,
    percent: Int,
    done: Int,
    remaining: Int,
    barColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = barColor
        )
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Text(
            text = "$percent% ($done/${done + remaining})",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ReportStatCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    SoftCard(
        modifier = modifier,
        contentPadding = PaddingValues(13.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = accentColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DailyHoursChartCard(
    logs: List<DailyStudyLog>,
    goalHours: Double,
    accentColor: Color
) {
    val goalReachedColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    SoftCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Study Hours Trend",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = String.format(Locale.US, "Goal: %.1fh/day", goalHours),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (logs.isEmpty()) {
                Text(
                    text = "Log at least one day to view your daily hours bar chart.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val maxHours = maxOf(goalHours, logs.maxOfOrNull { it.studyHours } ?: 6.0, 4.0).toFloat()
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val count = logs.size.coerceAtLeast(1)
                    val slotWidth = size.width / count
                    val barWidth = (slotWidth * 0.56f).coerceAtMost(28.dp.toPx())

                    logs.forEachIndexed { index, entry ->
                        val left = index * slotWidth + (slotWidth - barWidth) / 2f
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                        )
                        val ratio = (entry.studyHours.toFloat() / maxHours).coerceIn(0f, 1f)
                        val barHeight = size.height * ratio
                        if (barHeight > 0f) {
                            drawRoundRect(
                                color = if (entry.studyHours >= goalHours) goalReachedColor else accentColor,
                                topLeft = Offset(left, size.height - barHeight),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = HscDefaults.formatDateKeyShort(logs.first().dateKey),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = HscDefaults.formatDateKeyShort(logs.last().dateKey),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyLogHistoryCard(
    log: DailyStudyLog,
    accentColor: Color
) {
    val status = DailyStatus.fromRaw(log.dailyStatus)
    SoftCard(contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = HscDefaults.formatDateKeyShort(log.dateKey),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.1f hrs • %d ch finished today",
                            log.studyHours,
                            log.chaptersCompletedToday
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "${log.completionPercentSnapshot.roundToInt()}% Syllabus",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatMiniChip(
                    text = status.label,
                    bg = MaterialTheme.colorScheme.secondaryContainer,
                    fg = MaterialTheme.colorScheme.onSecondaryContainer
                )
                log.subjectsStudied.forEach { code ->
                    StatMiniChip(
                        text = code,
                        bg = MaterialTheme.colorScheme.surfaceVariant,
                        fg = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (log.reflectionNote.isNotBlank()) {
                Text(
                    text = log.reflectionNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
