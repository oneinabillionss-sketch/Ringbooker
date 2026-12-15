package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ModernRosters
import com.example.data.PromotionCircuit
import com.example.data.PromotionPreset
import com.example.model.GameDifficulty
import com.example.model.PromotionSave
import com.example.ui.components.TagPill
import com.example.ui.components.formatCurrency
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.RingCrimson
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun PromotionPickerScreen(
    existingSaves: List<PromotionSave>,
    isBusy: Boolean,
    onSelectSave: (String) -> Unit,
    onDeleteSave: (String) -> Unit,
    onStartPreset: (String, Int, GameDifficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var saveToDelete by remember { mutableStateOf<PromotionSave?>(null) }
    var selectedCircuit by remember { mutableStateOf(PromotionCircuit.ALL) }
    var selectedDifficulty by remember { mutableStateOf(GameDifficulty.BEGINNER) }
    var aiAggressiveness by remember { mutableFloatStateOf(GameDifficulty.BEGINNER.defaultAggressiveness.toFloat()) }
    val filteredPresets = remember(selectedCircuit) {
        if (selectedCircuit == PromotionCircuit.ALL) {
            ModernRosters.presets
        } else {
            ModernRosters.presets.filter { it.circuit == selectedCircuit }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaObsidian),
        contentPadding = PaddingValues(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_arena_hero_1797134316659),
                    contentDescription = "Wrestling Arena Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x33090B10), ArenaObsidian)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    TagPill(
                        text = "CHOOSE YOUR PROMOTION",
                        containerColor = RingCrimson.copy(alpha = 0.25f),
                        contentColor = ChampionshipGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "STEP INTO GORILLA POSITION",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Take over 20 global promotions across North America, Japan, UK, Europe & Mexico — and sign 200+ active indie stars.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        if (existingSaves.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "RESUME SAVED CAREERS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampionshipGold
                    )
                    Text(
                        text = "Tap a save to resume • Long press a save file to remove it",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
            items(existingSaves, key = { it.id }) { save ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .border(1.dp, ChampionshipGold.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                        .combinedClickable(
                            enabled = !isBusy,
                            onClick = { onSelectSave(save.id) },
                            onLongClickLabel = "Remove save file",
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                saveToDelete = save
                            }
                        )
                        .testTag("saved_career_card_${save.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TagPill(save.shortName, ArenaElevated, ChampionshipGold)
                                TagPill(save.difficultyEnum.label, ArenaElevated, FaceCyan)
                                Text(
                                    text = save.promotionName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Week ${save.week} • ${save.nextShowName} • TV ${save.tvRating} • ${formatCurrency(save.cash)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Resume career",
                            tint = ChampionshipGold
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "LAUNCH A REAL PROMOTION (${filteredPresets.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val diffTint = when (selectedDifficulty) {
                            GameDifficulty.BEGINNER -> RingEmerald
                            GameDifficulty.EASY -> FaceCyan
                            GameDifficulty.INTERMEDIATE -> ChampionshipGold
                            GameDifficulty.EXPERT -> WarningAmber
                            GameDifficulty.DIABOLICAL -> RingCrimsonLight
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DIFFICULTY TIER",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampionshipGold
                            )
                            TagPill("${selectedDifficulty.label} (${selectedDifficulty.badge})", ArenaElevated, diffTint)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GameDifficulty.entries.forEach { tier ->
                                val tierSelected = selectedDifficulty == tier
                                FilterChip(
                                    selected = tierSelected,
                                    onClick = {
                                        selectedDifficulty = tier
                                        aiAggressiveness = tier.defaultAggressiveness.toFloat()
                                    },
                                    label = {
                                        Text(
                                            if (tier == GameDifficulty.BEGINNER) "Beginner (Current AI)" else tier.label
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = when (tier) {
                                            GameDifficulty.DIABOLICAL -> RingCrimson
                                            GameDifficulty.EXPERT -> WarningAmber
                                            else -> ChampionshipGold
                                        },
                                        selectedLabelColor = if (tier == GameDifficulty.DIABOLICAL) TextPrimary else ArenaObsidian
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("difficulty_chip_${tier.name}")
                                )
                            }
                        }
                        Text(
                            text = selectedDifficulty.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "TV Bar +${selectedDifficulty.expectedRatingOffset}% • Gate ${(selectedDifficulty.revenueMultiplier * 100).roundToInt()}% • Overhead ${(selectedDifficulty.overheadMultiplier * 100).roundToInt()}% • Injury ${selectedDifficulty.injuryMultiplier}x • Poach ${selectedDifficulty.poachChancePercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = FaceCyan
                        )

                        val aggrValue = aiAggressiveness.roundToInt()
                        val aggrLabel = when {
                            aggrValue >= 80 -> "Cutthroat ($aggrValue%)"
                            aggrValue >= 55 -> "Competitive ($aggrValue%)"
                            aggrValue >= 30 -> "Steady ($aggrValue%)"
                            else -> "Passive ($aggrValue%)"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "COMPUTER RIVAL AGGRESSIVENESS",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampionshipGold
                            )
                            TagPill(aggrLabel, ArenaElevated, FaceCyan)
                        }
                        Text(
                            text = "Every non-selected promotion is run by the AI each week — tune rivalry intensity independently or stick with the ${selectedDifficulty.label} default (${selectedDifficulty.defaultAggressiveness}%).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Slider(
                            value = aiAggressiveness,
                            onValueChange = { aiAggressiveness = it },
                            valueRange = 10f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = ChampionshipGold,
                                activeTrackColor = RingCrimson
                            ),
                            modifier = Modifier.testTag("new_game_aggressiveness_slider")
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PromotionCircuit.entries.forEach { circuit ->
                        FilterChip(
                            selected = selectedCircuit == circuit,
                            onClick = { selectedCircuit = circuit },
                            label = { Text(circuit.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampionshipGold,
                                selectedLabelColor = ArenaObsidian
                            )
                        )
                    }
                }
            }
        }

        items(filteredPresets, key = { it.id }) { preset ->
            PresetPromotionCard(
                preset = preset,
                isBusy = isBusy,
                onSelect = { onStartPreset(preset.id, aiAggressiveness.roundToInt(), selectedDifficulty) }
            )
        }
    }

    saveToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { saveToDelete = null },
            containerColor = ArenaCard,
            title = {
                Text(
                    text = "Remove Saved Career?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Delete \"${target.promotionName}\" (Week ${target.week} • ${target.nextShowName}) and all of its wrestlers, titles, feuds, and show records? This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSave(target.id)
                        saveToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RingCrimson,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier.testTag("confirm_delete_save")
                ) {
                    Text("Delete Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { saveToDelete = null },
                    modifier = Modifier.testTag("cancel_delete_save")
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PresetPromotionCard(
    preset: PromotionPreset,
    isBusy: Boolean,
    onSelect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(1.dp, ArenaOutline, MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = ChampionshipGold.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.border(1.dp, ChampionshipGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = preset.shortName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampionshipGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Column {
                        Text(text = preset.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(text = "${preset.style.label} • ${preset.weeklyShowName}", style = MaterialTheme.typography.bodySmall, color = FaceCyan)
                    }
                }
                TagPill(preset.difficultyLabel, ArenaElevated, TextSecondary)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Tv, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(16.dp))
                Text(
                    text = "${preset.tvNetwork} • ${preset.featuredTitlesSummary}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampionshipGold
                )
            }

            TagPill(
                text = if (preset.supportsWrittenContracts) {
                    "Contracts: Written & Verbal"
                } else {
                    "Contracts: Verbal Only"
                },
                containerColor = ArenaElevated,
                contentColor = if (preset.supportsWrittenContracts) RingEmerald else FaceCyan
            )

            Text(text = preset.tagline, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PresetStatChip(
                    icon = Icons.Filled.Payments,
                    label = formatCurrency(preset.cash),
                    tint = RingEmerald,
                    modifier = Modifier.weight(1f)
                )
                PresetStatChip(
                    icon = Icons.Filled.EmojiEvents,
                    label = "Prestige ${preset.prestige}",
                    tint = ChampionshipGold,
                    modifier = Modifier.weight(1f)
                )
                PresetStatChip(
                    icon = Icons.Filled.LiveTv,
                    label = "TV ${preset.tvRating}",
                    tint = FaceCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = onSelect,
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampionshipGold,
                    contentColor = ArenaObsidian
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("start_preset_${preset.id}")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ArenaObsidian, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = "Take Over ${preset.shortName}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ArenaElevated)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
    }
}
