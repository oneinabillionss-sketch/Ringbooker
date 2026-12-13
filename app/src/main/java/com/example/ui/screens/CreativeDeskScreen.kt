package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CalendarUtils
import com.example.model.Championship
import com.example.model.ContinentalClassicMatch
import com.example.model.ContinentalClassicTournament
import com.example.model.Feud
import com.example.model.ShowHistory
import com.example.model.Wrestler
import com.example.ui.components.ScoreBadge
import com.example.ui.components.TagPill
import com.example.ui.components.formatCurrency
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.RingCrimson
import com.example.ui.theme.RingCrimsonContainer
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CreativeDeskScreen(
    titles: List<Championship>,
    feuds: List<Feud>,
    shows: List<ShowHistory>,
    activeRoster: List<Wrestler>,
    currentWeek: Long = 1L,
    tournaments: List<ContinentalClassicTournament> = emptyList(),
    tournamentMatches: List<ContinentalClassicMatch> = emptyList(),
    onOpenContinentalClassic: () -> Unit = {},
    onCreateFeud: (String, Wrestler, Wrestler) -> Unit,
    onToggleFeud: (Feud) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNewFeudDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Continental Classic Annual Tournament Hub Card
        item {
            val targetYear = CalendarUtils.nextOrActiveNovemberYear(currentWeek)
            val novStart = CalendarUtils.novemberStartWeekForYear(targetYear)
            val currentTour = tournaments.firstOrNull { it.year == targetYear } ?: tournaments.maxByOrNull { it.year }
            val completedCount = currentTour?.let { t ->
                tournamentMatches.count { it.tournamentId == t.id && it.completed }
            } ?: 0
            val totalCount = currentTour?.let { t ->
                tournamentMatches.count { it.tournamentId == t.id }
            } ?: 0
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .border(1.dp, ChampionshipGold.copy(alpha = 0.55f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("CONTINENTAL CLASSIC", style = MaterialTheme.typography.headlineSmall, color = ChampionshipGold)
                        TagPill(
                            text = if (CalendarUtils.isNovember(currentWeek)) "NOVEMBER LIVE" else "NOV (WK $novStart)",
                            containerColor = ArenaElevated,
                            contentColor = if (CalendarUtils.isNovember(currentWeek)) RingEmerald else FaceCyan
                        )
                    }
                    Text(
                        text = when {
                            currentTour == null -> "Plan the 12-wrestler Blue & Gold round-robin tournament for November Year $targetYear and pre-book winners ahead of time."
                            currentTour.championName.isNotBlank() -> "Year ${currentTour.year} Champion: ${currentTour.championName} ($completedCount/$totalCount bouts)"
                            else -> "Year ${currentTour.year} (${currentTour.status.replace("_", " ")}) • $completedCount/$totalCount bouts complete"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = onOpenContinentalClassic,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_c2_hub_button")
                    ) {
                        Text(if (currentTour == null) "Plan & Advance Book Continental Classic" else "Open Continental Classic Standings & Schedule")
                    }
                }
            }
        }

        // Championships Hero Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .border(1.dp, ChampionshipGold.copy(alpha = 0.45f), MaterialTheme.shapes.large)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_championship_belt_1797134317051),
                            contentDescription = "Championship Belt",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, ArenaCard))
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ChampionshipGold)
                            Text("CHAMPIONSHIPS", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        }
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        titles.forEach { belt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ArenaElevated)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(belt.name, style = MaterialTheme.typography.titleSmall, color = ChampionshipGold)
                                    Text(
                                        text = "Champion: ${belt.holderName} • ${belt.defenses} defenses",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TagPill(belt.tier, ArenaCard, FaceCyan)
                                    TagPill("Prestige ${belt.prestige}", ArenaCard, TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Rivalries / Feuds Header
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = RingCrimson)
                    Text("ACTIVE RIVALRIES", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
                Button(
                    onClick = { showNewFeudDialog = true },
                    enabled = activeRoster.size >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = RingCrimson, contentColor = TextPrimary),
                    modifier = Modifier.testTag("start_feud_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("New Feud")
                }
            }
        }

        if (feuds.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                ) {
                    Text(
                        text = "No rivalries yet. Start a feud to supercharge segment crowd heat!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(feuds, key = { it.id }) { feud ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (feud.active) RingCrimson.copy(alpha = 0.5f) else ArenaOutline,
                            MaterialTheme.shapes.medium
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(feud.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    text = "${feud.wrestlerAName} vs. ${feud.wrestlerBName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampionshipGold
                                )
                            }
                            TagPill(
                                text = if (feud.active) feud.intensity.replace("_", " ") else "BLOWOFF COMPLETE",
                                containerColor = if (feud.active) RingCrimsonContainer else ArenaElevated,
                                contentColor = if (feud.active) RingCrimsonLight else TextMuted
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Heat: ${feud.heat}/100", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text("Week ${feud.weeksActive}", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        }
                        LinearProgressIndicator(
                            progress = { (feud.heat / 100f).coerceIn(0f, 1f) },
                            color = if (feud.heat >= 80) RingCrimson else ChampionshipGold,
                            trackColor = ArenaElevated,
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                        )
                        OutlinedButton(
                            onClick = { onToggleFeud(feud) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(if (feud.active) "End Feud" else "Reignite Feud")
                        }
                    }
                }
            }
        }

        // Show Archive
        item {
            Text(
                text = "BROADCAST ARCHIVE",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            )
        }

        if (shows.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                ) {
                    Text(
                        text = "No shows aired yet. Book tonight's card and go live!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(shows, key = { it.id }) { show ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(show.showName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    text = "Week ${show.week} • TV ${show.tvRating} • Att ${show.attendance}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FaceCyan
                                )
                            }
                            ScoreBadge(score = show.overallRating.toInt())
                        }
                        Text(show.headline, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(
                            text = "Net: ${formatCurrency(show.netProfit)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (show.netProfit >= 0) RingEmerald else RingCrimsonLight
                        )
                        show.segmentSummaries.forEach { summary ->
                            Text("• $summary", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        if (show.backstageEvents.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ArenaElevated)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Backstage Notes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampionshipGold
                                )
                                show.backstageEvents.forEach { event ->
                                    Text("• $event", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showNewFeudDialog && activeRoster.size >= 2) {
        NewFeudDialog(
            roster = activeRoster,
            onDismiss = { showNewFeudDialog = false },
            onConfirm = { title, a, b ->
                onCreateFeud(title, a, b)
                showNewFeudDialog = false
            }
        )
    }
}

@Composable
private fun NewFeudDialog(
    roster: List<Wrestler>,
    onDismiss: () -> Unit,
    onConfirm: (String, Wrestler, Wrestler) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var wrestlerA by remember { mutableStateOf(roster[0]) }
    var wrestlerB by remember { mutableStateOf(roster[1]) }
    var expandA by remember { mutableStateOf(false) }
    var expandB by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaCard,
        title = { Text("Ignite New Rivalry", style = MaterialTheme.typography.headlineMedium, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 80) title = it },
                    label = { Text("Storyline Title") },
                    placeholder = { Text("e.g. Blood for the Belt") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box {
                    OutlinedButton(onClick = { expandA = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Star A: ${wrestlerA.name}")
                    }
                    DropdownMenu(expanded = expandA, onDismissRequest = { expandA = false }) {
                        roster.forEach { w ->
                            DropdownMenuItem(
                                text = { Text("${w.name} (${w.dispositionEnum.label})") },
                                onClick = {
                                    wrestlerA = w
                                    expandA = false
                                }
                            )
                        }
                    }
                }
                Box {
                    OutlinedButton(onClick = { expandB = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Star B: ${wrestlerB.name}")
                    }
                    DropdownMenu(expanded = expandB, onDismissRequest = { expandB = false }) {
                        roster.forEach { w ->
                            DropdownMenuItem(
                                text = { Text("${w.name} (${w.dispositionEnum.label})") },
                                onClick = {
                                    wrestlerB = w
                                    expandB = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title.ifBlank { "${wrestlerA.name} vs ${wrestlerB.name}" }, wrestlerA, wrestlerB) },
                enabled = wrestlerA.id != wrestlerB.id,
                colors = ButtonDefaults.buttonColors(containerColor = RingCrimson)
            ) {
                Text("Start Feud")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
