package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HscDefaults
import com.example.model.RevisionFlashcard
import com.example.model.SubjectInfo
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftFullButton
import com.example.ui.components.SoftSectionHeader
import com.example.ui.components.SoftTonalFullButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.HscDashboardData

@Composable
fun RevisionScreen(
    data: HscDashboardData,
    onToggleMastered: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val allCards = HscDefaults.flashcardsSeed
    var selectedSubject by remember { mutableStateOf<SubjectInfo?>(null) }
    var hideMastered by remember { mutableStateOf(false) }

    val filteredCards = remember(selectedSubject, hideMastered, data.masteredFlashcardIds) {
        allCards.filter { card ->
            val subjMatch = selectedSubject == null || card.subject == selectedSubject
            val masteredMatch = !hideMastered || !data.masteredFlashcardIds.contains(card.id)
            subjMatch && masteredMatch
        }
    }

    var currentIndex by remember(selectedSubject, hideMastered) { mutableIntStateOf(0) }
    val safeIndex = if (filteredCards.isEmpty()) 0 else currentIndex.coerceIn(0, filteredCards.lastIndex)
    val activeCard = filteredCards.getOrNull(safeIndex)
    var showAnswer by remember(activeCard?.id) { mutableStateOf(false) }

    val masteredCount = allCards.count { data.masteredFlashcardIds.contains(it.id) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("revision_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SoftSectionHeader(
                icon = Icons.Filled.Style,
                title = "${data.profile.displayName}'s Quick Revision",
                subtitle = "BK formats, formulas, laws & letter templates",
                accentColor = data.profile.accentColor
            )
        }

        // Mastery summary bar
        item {
            SoftCard(containerColor = data.profile.softContainerColor.copy(alpha = 0.65f)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Flashcards Mastered",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$masteredCount / ${allCards.size}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = data.profile.accentColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (masteredCount.toFloat() / allCards.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = data.profile.accentColor,
                        trackColor = Color.White.copy(alpha = 0.75f)
                    )
                }
            }
        }

        // Subject filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSubject == null,
                    onClick = { selectedSubject = null },
                    shape = RoundedCornerShape(999.dp),
                    label = { Text("All (${allCards.size})") }
                )
                SubjectInfo.entries.forEach { subj ->
                    val selected = selectedSubject == subj
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSubject = if (selected) null else subj },
                        shape = RoundedCornerShape(999.dp),
                        label = { Text(subj.code) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = subj.accentColor.copy(alpha = 0.18f),
                            selectedLabelColor = subj.accentColor
                        )
                    )
                }
                FilterChip(
                    selected = hideMastered,
                    onClick = { hideMastered = !hideMastered },
                    shape = RoundedCornerShape(999.dp),
                    label = { Text("Baki Only") }
                )
            }
        }

        // Active Flip Card Deck
        item {
            if (activeCard == null) {
                SoftCard {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "All cards in this filter are mastered!",
                            style = MaterialTheme.typography.titleMedium
                        )
                        SoftTonalFullButton(
                            text = "Show All Cards",
                            onClick = { hideMastered = false }
                        )
                    }
                }
            } else {
                val isMastered = data.masteredFlashcardIds.contains(activeCard.id)
                SoftCard(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { showAnswer = !showAnswer }
                        .testTag("flashcard_deck_card"),
                    borderColor = activeCard.subject.accentColor.copy(alpha = 0.45f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = activeCard.subject.accentColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "${activeCard.subject.code} • ${activeCard.tag}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = activeCard.subject.accentColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = "Card ${safeIndex + 1} / ${filteredCards.size}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedContent(
                            targetState = showAnswer,
                            transitionSpec = {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                            },
                            label = "flashcardFlip"
                        ) { revealingAnswer ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (revealingAnswer) "ANSWER / RULE" else "QUESTION",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (revealingAnswer) MaterialTheme.colorScheme.tertiary else activeCard.subject.accentColor
                                )
                                Text(
                                    text = activeCard.frontTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = if (revealingAnswer) {
                                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (revealingAnswer) activeCard.backAnswer else activeCard.frontPrompt,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }

                        SoftTonalFullButton(
                            text = if (showAnswer) "Show Question" else "Tap to Reveal Answer",
                            icon = Icons.Filled.Flip,
                            containerColor = activeCard.subject.accentColor.copy(alpha = 0.14f),
                            contentColor = activeCard.subject.accentColor,
                            onClick = { showAnswer = !showAnswer },
                            modifier = Modifier.testTag("flashcard_flip_button")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    currentIndex = if (safeIndex > 0) safeIndex - 1 else filteredCards.lastIndex
                                },
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous card")
                            }

                            SoftFullButton(
                                text = if (isMastered) "Mastered (Tap to Undo)" else "Mark Mastered",
                                icon = Icons.Filled.CheckCircle,
                                containerColor = if (isMastered) MaterialTheme.colorScheme.tertiary else data.profile.accentColor,
                                onClick = {
                                    onToggleMastered(activeCard.id, !isMastered)
                                    if (!isMastered && safeIndex < filteredCards.lastIndex) {
                                        currentIndex = safeIndex + 1
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("flashcard_master_button")
                            )

                            OutlinedButton(
                                onClick = {
                                    currentIndex = if (safeIndex < filteredCards.lastIndex) safeIndex + 1 else 0
                                },
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next card")
                            }
                        }
                    }
                }
            }
        }

        // Quick browse list of all cards in filter
        if (filteredCards.isNotEmpty()) {
            item {
                Text(
                    text = "All Key Points in Deck (${filteredCards.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            itemsIndexed(filteredCards, key = { _, card -> card.id }) { idx, card ->
                val mastered = data.masteredFlashcardIds.contains(card.id)
                val isCurrent = idx == safeIndex
                FlashcardQuickRow(
                    card = card,
                    isCurrent = isCurrent,
                    isMastered = mastered,
                    onSelect = {
                        currentIndex = idx
                        showAnswer = false
                    }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun FlashcardQuickRow(
    card: RevisionFlashcard,
    isCurrent: Boolean,
    isMastered: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect),
        shape = RoundedCornerShape(18.dp),
        color = if (isCurrent) card.subject.accentColor.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isCurrent) 1.5.dp else 1.dp,
            color = if (isCurrent) card.subject.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${card.subject.code} • ${card.tag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = card.subject.accentColor
                )
                Text(
                    text = card.frontTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (isMastered) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Mastered",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
