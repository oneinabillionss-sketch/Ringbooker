package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.engine.ContinentalClassicEngine
import com.example.model.C2StandingRow
import com.example.model.CalendarUtils
import com.example.model.ContinentalClassicMatch
import com.example.model.ContinentalClassicTournament
import com.example.model.FinishType
import com.example.model.Wrestler
import com.example.ui.components.TagPill
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSlate
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.RingCrimson
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

private enum class C2StageFilter(val label: String) {
    ALL("All"),
    BLUE("Blue"),
    GOLD("Gold"),
    KNOCKOUT("Knockouts"),
    OPEN("Unbooked")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContinentalClassicDialog(
    currentWeek: Long,
    activeRoster: List<Wrestler>,
    tournaments: List<ContinentalClassicTournament>,
    tournamentMatches: List<ContinentalClassicMatch>,
    isBusy: Boolean,
    onLaunchTournament: (String, List<Wrestler>?, List<Wrestler>?) -> Unit,
    onUpdateMatchPlan: (String, Long, String, String, FinishType) -> Unit,
    onQueueWeekToCard: (Long?) -> Unit,
    onGenerateNextKnockoutRound: (ContinentalClassicTournament) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDivision by remember { mutableStateOf("MENS") }
    val targetYear = if (selectedDivision == "WOMENS") {
        CalendarUtils.seasonYear(currentWeek)
    } else {
        CalendarUtils.nextOrActiveNovemberYear(currentWeek)
    }
    val startWeekForTarget = if (selectedDivision == "WOMENS") {
        currentWeek
    } else {
        CalendarUtils.novemberStartWeekForYear(targetYear)
    }

    val canStartWomens = remember(tournaments, currentWeek) {
        ContinentalClassicEngine.canStartWomensTournament(tournaments, currentWeek)
    }
    val womensCooldown = remember(tournaments, currentWeek) {
        ContinentalClassicEngine.womensCooldownRemainingWeeks(tournaments, currentWeek)
    }

    val currentTournament = remember(tournaments, selectedDivision, targetYear, canStartWomens) {
        if (selectedDivision == "WOMENS") {
            ContinentalClassicEngine.activeWomensTournament(tournaments)
                ?: if (!canStartWomens) tournaments.filter { it.isWomensDivision }.maxByOrNull { it.startWeek } else null
        } else {
            tournaments.firstOrNull { !it.isWomensDivision && it.year == targetYear }
                ?: tournaments.filter { !it.isWomensDivision }.maxByOrNull { it.year }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ArenaCard,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .padding(14.dp)
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .heightIn(max = 720.dp)
                .border(1.dp, ChampionshipGold.copy(alpha = 0.55f), MaterialTheme.shapes.large)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ArenaSlate)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ChampionshipGold)
                        Column {
                            Text(
                                text = if (selectedDivision == "WOMENS") "WOMEN'S CONTINENTAL CLASSIC" else "CONTINENTAL CLASSIC",
                                style = MaterialTheme.typography.titleLarge,
                                color = ChampionshipGold
                            )
                            Text(
                                text = if (selectedDivision == "WOMENS") {
                                    "${CalendarUtils.formattedDate(currentWeek)} • Anytime (1 per 52 wks)"
                                } else {
                                    "${CalendarUtils.formattedDate(currentWeek)} • Every November (Wks $startWeekForTarget–${startWeekForTarget + 3})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("c2_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Continental Classic", tint = TextPrimary)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ArenaElevated)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedDivision == "MENS",
                        onClick = { selectedDivision = "MENS" },
                        label = { Text("Men's (Nov)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampionshipGold,
                            selectedLabelColor = ArenaObsidian
                        ),
                        modifier = Modifier.testTag("c2_div_mens")
                    )
                    FilterChip(
                        selected = selectedDivision == "WOMENS",
                        onClick = { selectedDivision = "WOMENS" },
                        label = {
                            Text(
                                if (womensCooldown > 0L) "Women's (${womensCooldown}w CD)" else "Women's (Ready)"
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FaceCyan,
                            selectedLabelColor = ArenaObsidian
                        ),
                        modifier = Modifier.testTag("c2_div_womens")
                    )
                }

                if (selectedDivision == "WOMENS" && womensCooldown > 0L && currentTournament?.status == "COMPLETE") {
                    Text(
                        text = "Cooldown active: Next Women's Continental Classic unlocks in $womensCooldown week(s) (1 every 52 weeks).",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarningAmber,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                if (currentTournament == null) {
                    C2SetupView(
                        division = selectedDivision,
                        targetYear = targetYear,
                        startWeek = startWeekForTarget,
                        activeRoster = activeRoster,
                        isBusy = isBusy,
                        onLaunchTournament = { blue, gold -> onLaunchTournament(selectedDivision, blue, gold) }
                    )
                } else {
                    C2ActiveTournamentView(
                        currentWeek = currentWeek,
                        tournament = currentTournament,
                        matches = tournamentMatches.filter { it.tournamentId == currentTournament.id },
                        isBusy = isBusy,
                        onUpdateMatchPlan = onUpdateMatchPlan,
                        onQueueWeekToCard = onQueueWeekToCard,
                        onGenerateNextKnockoutRound = onGenerateNextKnockoutRound
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun C2SetupView(
    division: String,
    targetYear: Long,
    startWeek: Long,
    activeRoster: List<Wrestler>,
    isBusy: Boolean,
    onLaunchTournament: (List<Wrestler>?, List<Wrestler>?) -> Unit
) {
    val isWomens = division == "WOMENS"
    val eligibleRoster = remember(activeRoster, isWomens) {
        if (isWomens) {
            activeRoster.filter { it.divisionEnum == com.example.model.DivisionType.WOMENS }
        } else {
            activeRoster.filter { it.divisionEnum != com.example.model.DivisionType.WOMENS }
        }
    }
    val defaultPair = remember(activeRoster, division) {
        ContinentalClassicEngine.pickDefaultEntrants(activeRoster, division)
    }
    val blueList = remember(defaultPair) { mutableStateListOf<Wrestler>().apply { addAll(defaultPair.first) } }
    val goldList = remember(defaultPair) { mutableStateListOf<Wrestler>().apply { addAll(defaultPair.second) } }
    var customizeField by remember(division) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isWomens) {
                            "WOMEN'S CONTINENTAL CLASSIC (ANYTIME • 1/52 WKS)"
                        } else {
                            "TRUE AEW CONTINENTAL CLASSIC FORMAT (YEAR $targetYear)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isWomens) FaceCyan else ChampionshipGold
                    )
                    Text(
                        text = if (isWomens) {
                            "• 12 Women's division stars split into Blue League (6) & Gold League (6)\n" +
                                "• Can launch at any point in the year (once every 52 weeks)\n" +
                                "• Strict 20-minute time limit & no interference (Win = 3 pts, Draw = 1 pt)\n" +
                                "• Semifinals: Blue #1 vs Gold #2 & Gold #1 vs Blue #2 -> Women's Final"
                        } else {
                            "• 12 competitors split into Blue League (6) & Gold League (6)\n" +
                                "• 30 round-robin matches across November (Weeks $startWeek–${startWeek + 3})\n" +
                                "• Strict 20-minute time limit & no interference (Win = 3 pts, Draw = 1 pt)\n" +
                                "• Semifinals: Blue #1 vs Gold #2 & Gold #1 vs Blue #2 -> Final"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            Button(
                onClick = { onLaunchTournament(null, null) },
                enabled = !isBusy && eligibleRoster.size >= 12,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isWomens) FaceCyan else ChampionshipGold,
                    contentColor = ArenaObsidian
                ),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("c2_auto_launch_button")
            ) {
                Text(
                    text = if (eligibleRoster.size < 12) {
                        "Need 12 Active ${if (isWomens) "Women's" else "Men's"} Stars (${eligibleRoster.size}/12)"
                    } else if (isWomens) {
                        "Launch Women's C2 Now (Auto-Pick Top 12)"
                    } else {
                        "Plan Year $targetYear C2 (Auto-Pick Top 12)"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            OutlinedButton(
                onClick = { customizeField = !customizeField },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("c2_customize_toggle")
            ) {
                Text(if (customizeField) "Hide Custom League Picker" else "Customize Blue (6) & Gold (6) Field")
            }
        }

        if (customizeField) {
            item {
                Text(
                    text = "Blue League (${blueList.size}/6) • Gold League (${goldList.size}/6)",
                    style = MaterialTheme.typography.titleSmall,
                    color = FaceCyan
                )
                Text(
                    text = "Tap a wrestler to cycle: Bench -> Blue League -> Gold League -> Bench.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    eligibleRoster.sortedByDescending { it.overness }.take(30).forEach { w ->
                        val inBlue = blueList.any { it.id == w.id }
                        val inGold = goldList.any { it.id == w.id }
                        val labelSuffix = when {
                            inBlue -> " [BLUE]"
                            inGold -> " [GOLD]"
                            else -> ""
                        }
                        FilterChip(
                            selected = inBlue || inGold,
                            onClick = {
                                when {
                                    inBlue -> {
                                        blueList.removeAll { it.id == w.id }
                                        if (goldList.size < 6) goldList.add(w)
                                    }
                                    inGold -> goldList.removeAll { it.id == w.id }
                                    blueList.size < 6 -> blueList.add(w)
                                    goldList.size < 6 -> goldList.add(w)
                                }
                            },
                            label = { Text("${w.name}$labelSuffix") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (inBlue) FaceCyan else ChampionshipGold,
                                selectedLabelColor = ArenaObsidian
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onLaunchTournament(blueList.toList(), goldList.toList()) },
                    enabled = !isBusy && blueList.size == 6 && goldList.size == 6,
                    colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("c2_custom_launch_button")
                ) {
                    Text("Launch Custom Bracket (${blueList.size}/6 Blue, ${goldList.size}/6 Gold)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun C2ActiveTournamentView(
    currentWeek: Long,
    tournament: ContinentalClassicTournament,
    matches: List<ContinentalClassicMatch>,
    isBusy: Boolean,
    onUpdateMatchPlan: (String, Long, String, String, FinishType) -> Unit,
    onQueueWeekToCard: (Long?) -> Unit,
    onGenerateNextKnockoutRound: (ContinentalClassicTournament) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var stageFilter by remember { mutableStateOf(C2StageFilter.ALL) }

    val blueStandings = remember(tournament, matches) {
        ContinentalClassicEngine.computeLeagueStandings(tournament, matches, "BLUE")
    }
    val goldStandings = remember(tournament, matches) {
        ContinentalClassicEngine.computeLeagueStandings(tournament, matches, "GOLD")
    }
    val dueThisWeek = remember(matches, currentWeek) {
        matches.count { !it.completed && !it.queuedOnCard && it.scheduledWeek <= currentWeek }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TagPill(
                text = "YEAR ${tournament.year} • ${tournament.status.replace("_", " ")}",
                containerColor = ArenaElevated,
                contentColor = if (tournament.status == "COMPLETE") RingEmerald else ChampionshipGold
            )
            if (tournament.championName.isNotBlank()) {
                TagPill("CHAMPION: ${tournament.championName}", ArenaElevated, RingEmerald)
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ArenaSlate,
            contentColor = ChampionshipGold
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Standings") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Advance Book") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Bracket") })
        }

        when (selectedTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { LeagueStandingsCard("BLUE LEAGUE STANDINGS", FaceCyan, blueStandings) }
                item { LeagueStandingsCard("GOLD LEAGUE STANDINGS", ChampionshipGold, goldStandings) }
            }

            1 -> {
                val filteredMatches = remember(matches, stageFilter) {
                    matches.filter { m ->
                        when (stageFilter) {
                            C2StageFilter.ALL -> true
                            C2StageFilter.BLUE -> m.stage == "BLUE"
                            C2StageFilter.GOLD -> m.stage == "GOLD"
                            C2StageFilter.KNOCKOUT -> !m.isLeagueStage
                            C2StageFilter.OPEN -> !m.completed && !m.queuedOnCard
                        }
                    }.sortedWith(compareBy<ContinentalClassicMatch> { it.completed }.thenBy { it.scheduledWeek }.thenBy { it.roundNumber })
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onQueueWeekToCard(null) },
                                enabled = !isBusy && dueThisWeek > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = RingCrimson, contentColor = TextPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("c2_queue_due_button")
                            ) {
                                Text("Queue Week $currentWeek Due Bouts to Card ($dueThisWeek)")
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                C2StageFilter.entries.forEach { f ->
                                    FilterChip(
                                        selected = stageFilter == f,
                                        onClick = { stageFilter = f },
                                        label = { Text(f.label) }
                                    )
                                }
                            }
                        }
                    }

                    items(filteredMatches, key = { it.id }) { match ->
                        C2MatchAdvanceCard(
                            match = match,
                            tournamentStartWeek = tournament.startWeek,
                            currentWeek = currentWeek,
                            isBusy = isBusy,
                            onSavePlan = onUpdateMatchPlan,
                            onQueueWeek = onQueueWeekToCard
                        )
                    }
                }
            }

            2 -> {
                val semi1 = matches.firstOrNull { it.stage == "SEMIFINAL_1" }
                val semi2 = matches.firstOrNull { it.stage == "SEMIFINAL_2" }
                val finalMatch = matches.firstOrNull { it.stage == "FINAL" }
                val leagueDone = matches.count { it.isLeagueStage && it.completed } >= 30

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        val blue1 = blueStandings.getOrNull(0)?.wrestlerName ?: "Blue #1"
                        val blue2 = blueStandings.getOrNull(1)?.wrestlerName ?: "Blue #2"
                        val gold1 = goldStandings.getOrNull(0)?.wrestlerName ?: "Gold #1"
                        val gold2 = goldStandings.getOrNull(1)?.wrestlerName ?: "Gold #2"
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth().border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("KNOCKOUT PLAYOFF BRACKET", style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)
                                Text(
                                    text = if (semi1 != null) "Semifinal 1: ${semi1.wrestlerAName} vs ${semi1.wrestlerBName}"
                                    else "Projected SF1: $blue1 (Blue #1) vs $gold2 (Gold #2)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                if (semi1?.completed == true) {
                                    Text("Winner: ${semi1.actualWinnerName}", style = MaterialTheme.typography.bodySmall, color = RingEmerald)
                                }
                                HorizontalDivider(color = ArenaOutline)
                                Text(
                                    text = if (semi2 != null) "Semifinal 2: ${semi2.wrestlerAName} vs ${semi2.wrestlerBName}"
                                    else "Projected SF2: $gold1 (Gold #1) vs $blue2 (Blue #2)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                if (semi2?.completed == true) {
                                    Text("Winner: ${semi2.actualWinnerName}", style = MaterialTheme.typography.bodySmall, color = RingEmerald)
                                }
                                HorizontalDivider(color = ArenaOutline)
                                Text(
                                    text = if (finalMatch != null) "Final: ${finalMatch.wrestlerAName} vs ${finalMatch.wrestlerBName}"
                                    else "Final: Winner SF1 vs Winner SF2",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChampionshipGold
                                )
                                if (tournament.championName.isNotBlank()) {
                                    Text(
                                        text = "CONTINENTAL CLASSIC WINNER: ${tournament.championName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RingEmerald
                                    )
                                }
                            }
                        }
                    }

                    item {
                        val canUnlockSemis = leagueDone && (semi1 == null || semi2 == null)
                        val canUnlockFinal = semi1?.completed == true && semi2?.completed == true && finalMatch == null
                        if (canUnlockSemis || canUnlockFinal) {
                            Button(
                                onClick = { onGenerateNextKnockoutRound(tournament) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("c2_unlock_knockout_button")
                            ) {
                                Text(
                                    text = if (canUnlockFinal) "Generate Continental Classic Final" else "Generate Semifinals Bracket",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeagueStandingsCard(
    title: String,
    accent: androidx.compose.ui.graphics.Color,
    rows: List<C2StandingRow>
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaElevated),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().border(1.dp, accent.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = accent)
                Text("W-D-L • PTS", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            rows.forEachIndexed { idx, row ->
                val qualifies = idx < 2
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (qualifies) ArenaCard else ArenaElevated)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}. ${row.wrestlerName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (qualifies) ChampionshipGold else TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${row.wins}-${row.draws}-${row.losses} • ${row.points} pts",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (qualifies) RingEmerald else TextSecondary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun C2MatchAdvanceCard(
    match: ContinentalClassicMatch,
    tournamentStartWeek: Long,
    currentWeek: Long,
    isBusy: Boolean,
    onSavePlan: (String, Long, String, String, FinishType) -> Unit,
    onQueueWeek: (Long?) -> Unit
) {
    var scheduledWeek by remember(match.id, match.scheduledWeek) { mutableLongStateOf(match.scheduledWeek) }
    var winnerId by remember(match.id, match.preselectedWinnerId) { mutableStateOf(match.preselectedWinnerId) }
    var winnerName by remember(match.id, match.preselectedWinnerName) { mutableStateOf(match.preselectedWinnerName) }
    var finish by remember(match.id, match.preselectedFinish) {
        mutableStateOf(FinishType.fromRaw(match.preselectedFinish))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaElevated),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TagPill(match.stageLabel, ArenaCard, FaceCyan)
                when {
                    match.completed -> TagPill("FINAL", ArenaCard, RingEmerald)
                    match.queuedOnCard -> TagPill("QUEUED ON CARD", ArenaCard, ChampionshipGold)
                    else -> TagPill("WK ${match.scheduledWeek}", ArenaCard, WarningAmber)
                }
            }
            Text(
                text = "${match.wrestlerAName} vs. ${match.wrestlerBName}",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )

            if (match.completed) {
                val resultText = if (match.actualFinish == FinishType.DRAW.name || match.actualWinnerName.isBlank()) {
                    "20-Minute Time Limit Draw (1 pt each)"
                } else {
                    "Winner: ${match.actualWinnerName} (${FinishType.fromRaw(match.actualFinish).label})"
                }
                Text(resultText, style = MaterialTheme.typography.bodySmall, color = RingEmerald)
            } else {
                Text("Schedule Week:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (0L..4L).forEach { offset ->
                        val wk = tournamentStartWeek + offset
                        FilterChip(
                            selected = scheduledWeek == wk,
                            onClick = { scheduledWeek = wk },
                            label = { Text("Wk $wk") }
                        )
                    }
                }
                Text("Pre-Selected Winner / Finish:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = winnerId == match.wrestlerAId && finish != FinishType.DRAW,
                        onClick = {
                            winnerId = match.wrestlerAId
                            winnerName = match.wrestlerAName
                            if (finish == FinishType.DRAW) finish = FinishType.CLEAN_PIN
                        },
                        label = { Text(match.wrestlerAName) }
                    )
                    FilterChip(
                        selected = winnerId == match.wrestlerBId && finish != FinishType.DRAW,
                        onClick = {
                            winnerId = match.wrestlerBId
                            winnerName = match.wrestlerBName
                            if (finish == FinishType.DRAW) finish = FinishType.CLEAN_PIN
                        },
                        label = { Text(match.wrestlerBName) }
                    )
                    if (match.isLeagueStage) {
                        FilterChip(
                            selected = finish == FinishType.DRAW,
                            onClick = {
                                winnerId = ""
                                winnerName = ""
                                finish = FinishType.DRAW
                            },
                            label = { Text("Time-Limit Draw") }
                        )
                    }
                    FilterChip(
                        selected = winnerId.isBlank() && finish != FinishType.DRAW,
                        onClick = {
                            winnerId = ""
                            winnerName = ""
                            finish = FinishType.CLEAN_PIN
                        },
                        label = { Text("Auto Outcome") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSavePlan(match.id, scheduledWeek, winnerId, winnerName, finish) },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Save Plan", maxLines = 1)
                    }
                    if (!match.queuedOnCard && scheduledWeek <= currentWeek) {
                        Button(
                            onClick = { onQueueWeek(scheduledWeek) },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Queue Wk $scheduledWeek", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
