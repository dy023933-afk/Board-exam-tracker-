package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.StudentProfile
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalThemeAccents
import com.example.ui.theme.contrastingForeground
import com.example.viewmodel.DualStudentState
import com.example.viewmodel.HscDashboardData
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StudentProfileSwitcherBar(
    dualState: DualStudentState,
    onSelectProfile: (StudentProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalThemeAccents.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_switcher_bar"),
        shape = RoundedCornerShape(999.dp),
        color = accents.chromeSurface,
        border = BorderStroke(1.dp, accents.cardBorder),
        tonalElevation = if (accents.frostedGlassEnabled) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StudentProfile.entries.forEach { profile ->
                val isSelected = dualState.selectedProfile == profile
                val data = dualState.dataFor(profile)
                val pct = data.overallPercent.roundToInt()
                val profileAccent = profile.themedAccentColor()
                val profileContainer = profile.themedContainerColor()
                val onSelectedAccent = profileAccent.contrastingForeground()

                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) profileAccent else Color.Transparent,
                    label = "profilePillBg"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) onSelectedAccent else MaterialTheme.colorScheme.onSurface,
                    label = "profilePillContent"
                )

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onSelectProfile(profile) }
                        .testTag("switch_profile_${profile.id}"),
                    shape = RoundedCornerShape(999.dp),
                    color = bgColor
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) onSelectedAccent.copy(alpha = 0.2f)
                                    else profileContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.initial,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isSelected) onSelectedAccent else profileAccent
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = if (isSelected) onSelectedAccent.copy(alpha = 0.18f)
                            else profileContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "$pct%",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (isSelected) onSelectedAccent else profileAccent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SoftSectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            val accents = LocalThemeAccents.current
            Surface(
                color = if (accents.hasWallpaper) accents.chromeSurface else accentColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (accents.hasWallpaper) accents.cardBorder else accentColor.copy(alpha = 0.22f)
                ),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    containerColor: Color = LocalThemeAccents.current.cardSurface,
    borderColor: Color = LocalThemeAccents.current.cardBorder,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable () -> Unit
) {
    val accents = LocalThemeAccents.current
    val resolvedContainer = if (accents.frostedGlassEnabled && containerColor.alpha > 0.9f) {
        containerColor.copy(alpha = 0.72f)
    } else {
        containerColor
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = resolvedContainer,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = if (accents.frostedGlassEnabled) 0.dp else 1.dp,
        shadowElevation = accents.cardShadowElevation
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun SoftFullButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = containerColor.contrastingForeground(),
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(18.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun SoftTonalFullButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun SoftSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    accentColor: Color,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTags: List<String> = emptyList()
) {
    val accents = LocalThemeAccents.current
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (accents.frostedGlassEnabled) accents.chromeSurface
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, accents.cardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val bg by animateColorAsState(
                    targetValue = if (selected) accentColor else Color.Transparent,
                    label = "segTabBg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) accentColor.contrastingForeground() else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "segTabFg"
                )
                val tag = testTags.getOrNull(index)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onSelectTab(index) }
                        .then(if (tag != null) Modifier.testTag(tag) else Modifier),
                    shape = RoundedCornerShape(999.dp),
                    color = bg,
                    shadowElevation = if (selected) 2.dp else 0.dp
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SoftRoundActionIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val accents = LocalThemeAccents.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = accents.chromeSurface,
        border = BorderStroke(1.dp, accents.cardBorder),
        shadowElevation = if (accents.frostedGlassEnabled) 0.dp else 2.dp,
        modifier = modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

