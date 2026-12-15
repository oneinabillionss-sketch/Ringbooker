package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.ShowSimulatorEngine
import com.example.model.CalendarUtils
import com.example.model.CardSegment
import com.example.model.Championship
import com.example.model.ContinentalClassicMatch
import com.example.model.ContinentalClassicTournament
import com.example.model.DivisionType
import com.example.model.FinishType
import com.example.model.PromotionSave
import com.example.model.SegmentKind
import com.example.model.ShowSimulationReport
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
import com.example.ui.theme.FaceCyanContainer
import com.example.ui.theme.RingCrimson
import com.example.ui.theme.RingCrimsonContainer
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowCardScreen(
    save: PromotionSave,
    segments: List<CardSegment>,
    activeRoster: List<Wrestler>,
    titles: List<Championship>,
    isBusy: Boolean,
    latestReport: ShowSimulationReport?,
    tournaments: List<ContinentalClassicTournament> = emptyList(),
    tournamentMatches: List<ContinentalClassicMatch> = emptyList(),
    onAddSegment: (CardSegment) -> Unit,
    onRemoveSegment: (String) -> Unit,
    onRunShow: () -> Unit,
    onOpenAiBooker: () -> Unit,
    onOpenContinentalClassic: () -> Unit = {},
    onQueueC2Week: () -> Unit = {},
    onOpenOfficeVenues: () -> Unit = {},
    onStartPressConference: () -> Unit = {},
    onDismissReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Broadcast Arena Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(205.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_arena_hero_1797134316659),
                        contentDescription = "Show Arena",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x44090B10), Color(0xCC090B10), ArenaObsidian)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TagPill(
                                text = if (save.pleWeek) "WEEK ${save.week} • ${save.majorEventLabel}" else "WEEK ${save.week} • TV BROADCAST",
                                containerColor = if (save.pleWeek) RingCrimson else ChampionshipGoldContainerOrDark(),
                                contentColor = if (save.pleWeek) TextPrimary else ChampionshipGold
                            )
                            TagPill(save.tvNetwork, ArenaElevated, FaceCyan)
                        }
                        Text(
                            text = save.nextShowName.uppercase(),
                            style = MaterialTheme.typography.displayMedium,
                            color = TextPrimary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(CalendarUtils.formattedDate(save.week), style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                            Text("TV ${save.tvRating}", style = MaterialTheme.typography.labelMedium, color = FaceCyan)
                            Text("Prestige ${save.prestige}", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                            Text(formatCurrency(save.cash), style = MaterialTheme.typography.labelMedium, color = RingEmerald)
                        }
                        val arenaLabel = save.selectedArenaName.ifBlank { "Home Arena" }
                        val ticketTag = if (save.nextShowTicketPrice > 0L) "$${save.effectiveTicketPrice} (1-Show)" else "$${save.effectiveTicketPrice} Tix"
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(onClick = onOpenOfficeVenues)
                        ) {
                            TagPill("$arenaLabel • ${save.selectedArenaCapacity} cap", ArenaElevated, TextPrimary)
                            TagPill(ticketTag, ArenaElevated, WarningAmber)
                        }
                    }
                }
            }

            // Continental Classic November / Advance Tournament Quick Bar
            val targetYear = CalendarUtils.nextOrActiveNovemberYear(save.week)
            val activeTournament = tournaments.firstOrNull { it.year == targetYear } ?: tournaments.maxByOrNull { it.year }
            val dueC2Count = tournamentMatches.count { !it.completed && !it.queuedOnCard && it.scheduledWeek <= save.week }
            if (activeTournament != null || CalendarUtils.isNovember(save.week)) {
                item {
                    Surface(
                        color = ArenaCard,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(1.dp, ChampionshipGold.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (CalendarUtils.isNovember(save.week)) "NOVEMBER CONTINENTAL CLASSIC" else "C2 TOURNAMENT PLANNED",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampionshipGold
                                )
                                Text(
                                    text = when {
                                        activeTournament == null -> "Launch 12-star Blue & Gold round-robin field."
                                        dueC2Count > 0 -> "$dueC2Count scheduled C2 bout(s) ready to queue for Week ${save.week}."
                                        else -> "${tournamentMatches.count { it.tournamentId == activeTournament.id && it.completed }}/${tournamentMatches.count { it.tournamentId == activeTournament.id }} bouts complete."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (dueC2Count > 0) {
                                    Button(
                                        onClick = onQueueC2Week,
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = RingCrimson, contentColor = TextPrimary),
                                        modifier = Modifier.height(48.dp).testTag("show_queue_c2_button")
                                    ) {
                                        Text("Queue ($dueC2Count)")
                                    }
                                }
                                OutlinedButton(
                                    onClick = onOpenContinentalClassic,
                                    modifier = Modifier.height(48.dp).testTag("show_open_c2_button")
                                ) {
                                    Text("C2 Hub")
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showAddSheet = true },
                        enabled = !isBusy && activeRoster.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaElevated, contentColor = TextPrimary),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("add_segment_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = ChampionshipGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Segment")
                    }

                    Button(
                        onClick = onOpenAiBooker,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = FaceCyanContainer, contentColor = FaceCyan),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .border(1.dp, FaceCyan.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
                            .testTag("open_ai_booker_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Booker")
                    }
                }
            }

            // Rundown Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TONIGHT'S RUNDOWN (${segments.size})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    val totalMins = segments.sumOf { it.durationMinutes }
                    Text(
                        text = "${totalMins}m booked",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }

            if (segments.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaCard),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(1.dp, ArenaOutline, MaterialTheme.shapes.large)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = ChampionshipGold,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Your show card is wide open",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Add matches or promo angles manually, or let the AI Head Booker build tonight's card around your hot feuds.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Button(
                                onClick = onOpenAiBooker,
                                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text("Let AI Pitch Tonight's Card", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(segments, key = { _, seg -> seg.id }) { index, segment ->
                    SegmentCard(
                        index = index,
                        totalCount = segments.size,
                        segment = segment,
                        onDelete = { onRemoveSegment(segment.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                item {
                    Button(
                        onClick = onRunShow,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RingCrimson,
                            contentColor = TextPrimary
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .height(54.dp)
                            .testTag("run_show_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = TextPrimary, strokeWidth = 2.5.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("BROADCASTING LIVE...")
                        } else {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GO LIVE — SIMULATE ${save.nextShowName.uppercase()}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            containerColor = ArenaCard
        ) {
            BookSegmentSheet(
                nextOrderIndex = segments.size.toLong(),
                activeRoster = activeRoster,
                titles = titles,
                onDismiss = { showAddSheet = false },
                onSaveSegment = { newSeg ->
                    onAddSegment(newSeg)
                    showAddSheet = false
                }
            )
        }
    }

    if (latestReport != null) {
        ShowSimulationReportDialog(
            report = latestReport,
            onHoldPressConference = {
                onDismissReport()
                onStartPressConference()
            },
            onDismiss = onDismissReport
        )
    }
}

@Composable
private fun ChampionshipGoldContainerOrDark(): Color = Color(0xFF423108)

@Composable
private fun SegmentCard(
    index: Int,
    totalCount: Int,
    segment: CardSegment,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slotLabel = when {
        segment.mainEvent || index == totalCount - 1 && totalCount > 1 -> "MAIN EVENT"
        index == 0 -> "OPENER"
        else -> "SEGMENT #${index + 1}"
    }
    val borderColor = if (segment.mainEvent) ChampionshipGold.copy(alpha = 0.75f) else ArenaOutline

    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, MaterialTheme.shapes.medium)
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TagPill(
                        text = slotLabel,
                        containerColor = if (segment.mainEvent) ChampionshipGold.copy(alpha = 0.20f) else ArenaElevated,
                        contentColor = if (segment.mainEvent) ChampionshipGold else TextSecondary
                    )
                    TagPill(
                        text = segment.segmentType,
                        containerColor = if (segment.kindEnum == SegmentKind.ANGLE) FaceCyanContainer else RingCrimsonContainer,
                        contentColor = if (segment.kindEnum == SegmentKind.ANGLE) FaceCyan else RingCrimsonLight
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove segment",
                        tint = TextMuted
                    )
                }
            }

            val participantsLabel = when {
                segment.participantNames.isEmpty() -> "Open Segment"
                segment.participantNames.size > 6 -> {
                    val preview = segment.participantNames.take(5).joinToString(", ")
                    val remaining = segment.participantNames.size - 5
                    "${segment.participantNames.size}-Star Field: $preview + $remaining more"
                }
                segment.kindEnum == SegmentKind.MATCH &&
                    ShowSimulatorEngine.isTriosMatch(segment.segmentType) &&
                    segment.participantNames.size == 6 -> {
                    val t1 = segment.participantNames.take(3).joinToString(", ")
                    val t2 = segment.participantNames.drop(3).joinToString(", ")
                    "$t1 vs. $t2"
                }
                else -> segment.participantNames.joinToString(
                    if (segment.kindEnum == SegmentKind.MATCH) " vs. " else " & "
                )
            }
            Text(
                text = participantsLabel,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (segment.titleName.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(15.dp))
                        Text(segment.titleName, style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                    }
                }
                if (segment.kindEnum == SegmentKind.MATCH && segment.winnerName.isNotBlank()) {
                    Text(
                        text = "Winner: ${segment.winnerName} (${segment.finishEnum.label})",
                        style = MaterialTheme.typography.bodySmall,
                        color = RingEmerald
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                    Text("${segment.durationMinutes}m", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }

            if (segment.aiNotes.isNotBlank()) {
                Text(
                    text = "Road Agent: ${segment.aiNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookSegmentSheet(
    nextOrderIndex: Long,
    activeRoster: List<Wrestler>,
    titles: List<Championship>,
    onDismiss: () -> Unit,
    onSaveSegment: (CardSegment) -> Unit
) {
    var kind by remember { mutableStateOf(SegmentKind.MATCH) }
    var segmentType by remember { mutableStateOf(ShowSimulatorEngine.matchTypes.first()) }
    var expandType by remember { mutableStateOf(false) }

    val selectedParticipants = remember { mutableStateListOf<Wrestler>() }
    var selectedWinner by remember { mutableStateOf<Wrestler?>(null) }
    var finishType by remember { mutableStateOf(FinishType.CLEAN_PIN) }
    var expandFinish by remember { mutableStateOf(false) }
    var selectedTitle by remember { mutableStateOf<Championship?>(null) }
    var expandTitle by remember { mutableStateOf(false) }
    var duration by remember { mutableFloatStateOf(14f) }
    var mainEvent by remember { mutableStateOf(false) }
    var talentQuery by remember { mutableStateOf("") }
    var triosDivisionOnly by remember { mutableStateOf(false) }
    var womensOnly by remember { mutableStateOf(false) }

    val typeOptions = if (kind == SegmentKind.MATCH) ShowSimulatorEngine.matchTypes else ShowSimulatorEngine.angleTypes
    val isBattleRoyale = kind == SegmentKind.MATCH && ShowSimulatorEngine.isBattleRoyale(segmentType)
    val isTrios = kind == SegmentKind.MATCH && ShowSimulatorEngine.isTriosMatch(segmentType)
    val maxTalent = if (kind == SegmentKind.MATCH) ShowSimulatorEngine.maxParticipantsFor(segmentType) else 6

    val filteredRoster = remember(activeRoster, talentQuery, triosDivisionOnly, womensOnly, isTrios) {
        activeRoster.filter { w ->
            val matchesQuery = talentQuery.isBlank() ||
                w.name.contains(talentQuery, ignoreCase = true) ||
                w.divisionEnum.label.contains(talentQuery, ignoreCase = true)
            val matchesTrios = !isTrios || !triosDivisionOnly || w.divisionEnum == DivisionType.TRIOS
            val matchesWomens = !womensOnly || w.divisionEnum == DivisionType.WOMENS
            matchesQuery && matchesTrios && matchesWomens
        }
    }

    fun applyTypeSelection(newType: String) {
        segmentType = newType
        val newMax = if (kind == SegmentKind.MATCH) ShowSimulatorEngine.maxParticipantsFor(newType) else 6
        while (selectedParticipants.size > newMax) {
            selectedParticipants.removeAt(selectedParticipants.lastIndex)
        }
        if (selectedWinner != null && selectedParticipants.none { it.id == selectedWinner?.id }) {
            selectedWinner = selectedParticipants.firstOrNull()
        }
        if (kind == SegmentKind.MATCH && ShowSimulatorEngine.isBattleRoyale(newType)) {
            finishType = FinishType.ELIMINATION
            if (duration < 20f) duration = 24f
        } else if (kind == SegmentKind.MATCH && finishType == FinishType.ELIMINATION) {
            finishType = FinishType.CLEAN_PIN
        }
        if (!ShowSimulatorEngine.isTriosMatch(newType)) {
            triosDivisionOnly = false
        }
    }

    fun fillEntrants(pool: List<Wrestler>, targetDuration: Float) {
        selectedParticipants.clear()
        selectedParticipants.addAll(pool)
        selectedWinner = selectedParticipants.firstOrNull()
        duration = targetDuration
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Book Segment", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SegmentKind.entries.forEach { k ->
                FilterChip(
                    selected = kind == k,
                    onClick = {
                        kind = k
                        val defaultType = if (k == SegmentKind.MATCH) ShowSimulatorEngine.matchTypes.first() else ShowSimulatorEngine.angleTypes.first()
                        finishType = if (k == SegmentKind.MATCH) FinishType.CLEAN_PIN else FinishType.PROMO
                        applyTypeSelection(defaultType)
                    },
                    label = { Text(k.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampionshipGold,
                        selectedLabelColor = ArenaObsidian
                    )
                )
            }
        }

        // Segment Type Dropdown
        Box {
            OutlinedButton(
                onClick = { expandType = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("segment_type_dropdown")
            ) {
                Text("Format: $segmentType")
            }
            DropdownMenu(expanded = expandType, onDismissRequest = { expandType = false }) {
                typeOptions.forEach { t ->
                    DropdownMenuItem(
                        text = { Text(t) },
                        onClick = {
                            applyTypeSelection(t)
                            expandType = false
                        }
                    )
                }
            }
        }

        Text("Select Talent (${selectedParticipants.size}/$maxTalent)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)

        if (isBattleRoyale) {
            Text(
                text = "Select 10–30 entrants for $segmentType or auto-fill top stars below.",
                style = MaterialTheme.typography.bodySmall,
                color = ChampionshipGold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(10, 20, 30).forEach { count ->
                    val actualCount = minOf(count, activeRoster.size)
                    if (actualCount >= 2) {
                        FilterChip(
                            selected = selectedParticipants.size == actualCount,
                            onClick = {
                                val topPool = activeRoster.sortedByDescending { it.overness }.take(actualCount)
                                fillEntrants(topPool, if (count >= 30) 32f else if (count >= 20) 25f else 20f)
                            },
                            label = { Text("Fill $actualCount") },
                            modifier = Modifier.testTag("br_fill_$count")
                        )
                    }
                }
                val womensPool = activeRoster.filter { it.divisionEnum == DivisionType.WOMENS }.sortedByDescending { it.overness }.take(30)
                if (womensPool.size >= 4) {
                    FilterChip(
                        selected = false,
                        onClick = { fillEntrants(womensPool, 22f) },
                        label = { Text("Women's (${womensPool.size})") },
                        modifier = Modifier.testTag("br_fill_womens")
                    )
                }
                if (selectedParticipants.isNotEmpty()) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            selectedParticipants.clear()
                            selectedWinner = null
                        },
                        label = { Text("Clear") },
                        modifier = Modifier.testTag("br_clear")
                    )
                }
            }
        } else if (isTrios) {
            Text(
                text = "Pick 6 competitors: Slots 1–3 form Trio 1 vs. Slots 4–6 (Trio 2).",
                style = MaterialTheme.typography.bodySmall,
                color = ChampionshipGold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (activeRoster.size >= 6) {
                    FilterChip(
                        selected = selectedParticipants.size == 6,
                        onClick = {
                            val triosFirst = activeRoster
                                .sortedWith(compareByDescending<Wrestler> { it.divisionEnum == DivisionType.TRIOS }.thenByDescending { it.overness })
                                .take(6)
                            fillEntrants(triosFirst, 18f)
                        },
                        label = { Text("Auto-Pick 6 (3v3)") },
                        modifier = Modifier.testTag("trios_auto_fill")
                    )
                }
                FilterChip(
                    selected = triosDivisionOnly,
                    onClick = { triosDivisionOnly = !triosDivisionOnly },
                    label = { Text("Trios Div Only") },
                    modifier = Modifier.testTag("trios_filter_chip")
                )
                val womensSix = activeRoster.filter { it.divisionEnum == DivisionType.WOMENS }.sortedByDescending { it.overness }.take(6)
                if (womensSix.size == 6) {
                    FilterChip(
                        selected = false,
                        onClick = { fillEntrants(womensSix, 18f) },
                        label = { Text("Women's 6 (3v3)") },
                        modifier = Modifier.testTag("trios_womens_auto_fill")
                    )
                }
                if (selectedParticipants.isNotEmpty()) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            selectedParticipants.clear()
                            selectedWinner = null
                        },
                        label = { Text("Clear") },
                        modifier = Modifier.testTag("trios_clear")
                    )
                }
            }
        } else if (segmentType in listOf("Blood & Guts", "Anarchy in the Arena", "Stadium Stampede")) {
            Text(
                text = "Tip: Select up to 6 competitors for Faction Warfare ($segmentType) — open to Men's & Women's divisions.",
                style = MaterialTheme.typography.bodySmall,
                color = ChampionshipGold
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilterChip(
                selected = !womensOnly,
                onClick = { womensOnly = false },
                label = { Text("All Divisions") }
            )
            FilterChip(
                selected = womensOnly,
                onClick = { womensOnly = !womensOnly },
                label = { Text("Women's Division") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = FaceCyan,
                    selectedLabelColor = ArenaObsidian
                ),
                modifier = Modifier.testTag("book_segment_womens_filter")
            )
        }

        if (activeRoster.size > 12) {
            OutlinedTextField(
                value = talentQuery,
                onValueChange = { talentQuery = it },
                placeholder = { Text("Filter roster by name or division...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_segment_talent_search")
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            filteredRoster.forEach { w ->
                val isSelected = selectedParticipants.any { it.id == w.id }
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) {
                            selectedParticipants.removeAll { it.id == w.id }
                            if (selectedWinner?.id == w.id) selectedWinner = selectedParticipants.firstOrNull()
                        } else if (selectedParticipants.size < maxTalent) {
                            selectedParticipants.add(w)
                            if (selectedWinner == null) selectedWinner = w
                        }
                    },
                    label = { Text("${w.name} (${w.overness})") }
                )
            }
        }

        if (isTrios && selectedParticipants.size >= 4) {
            val trio1 = selectedParticipants.take(3).joinToString(", ") { it.name }
            val trio2 = selectedParticipants.drop(3).joinToString(", ") { it.name }
            Surface(
                color = ArenaElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChampionshipGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("3V3 TRIOS LINEUP", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                    Text("Trio 1: $trio1", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Text("Trio 2: $trio2", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
            }
        }

        if (selectedParticipants.isNotEmpty()) {
            val isTag = segmentType.contains("Tag", ignoreCase = true) || isTrios
            val chemHint = when {
                isBattleRoyale && selectedParticipants.size >= 2 -> {
                    val topStar = selectedParticipants.maxByOrNull { it.overness }?.name ?: "Top Star"
                    "Battle Royale Draw: ${selectedParticipants.size} entrants, headlined by $topStar."
                }
                kind == SegmentKind.MATCH && selectedParticipants.size >= 2 -> {
                    val hasTagPartners = selectedParticipants.any { a ->
                        selectedParticipants.any { b -> b.id != a.id && (a.tagPartnerId == b.id || b.tagPartnerId == a.id) }
                    }
                    val pairs = mutableListOf<Int>()
                    for (i in 0 until selectedParticipants.size) {
                        for (j in i + 1 until selectedParticipants.size) {
                            pairs.add(ShowSimulatorEngine.computePairwiseChemistry(selectedParticipants[i], selectedParticipants[j], isTag))
                        }
                    }
                    val avgChem = pairs.average()
                    when {
                        hasTagPartners && isTag -> "Signature Tag Synergy: Proven tag partners will elevate this bout."
                        hasTagPartners -> "Natural Rivalry Chemistry: Familiar partners know each other's timing."
                        avgChem >= 4.5 -> "Scout Chemistry Hint: Strong natural ring chemistry expected."
                        avgChem <= -2.5 -> "Scout Chemistry Hint: Styles may clash — awkward chemistry risk."
                        else -> "Scout Chemistry Hint: Balanced matchup chemistry."
                    }
                }
                else -> null
            }

            val wornStars = if (isBattleRoyale) emptyList() else selectedParticipants.filter { it.fatigue >= 55L }.map { it.name }
            val tenseStars = if (isBattleRoyale) emptyList() else selectedParticipants.filter { it.backstageVibeLabel in listOf("Volatile", "Unhappy") }.map { it.name }

            if (chemHint != null || wornStars.isNotEmpty() || tenseStars.isNotEmpty()) {
                Surface(
                    color = ArenaElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (chemHint != null) {
                            Text(
                                text = chemHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = if ("clash" in chemHint) WarningAmber else FaceCyan
                            )
                        }
                        if (wornStars.isNotEmpty()) {
                            Text(
                                text = "Wear Warning: ${wornStars.joinToString(", ")} carrying heavy ring wear.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarningAmber
                            )
                        }
                        if (tenseStars.isNotEmpty()) {
                            Text(
                                text = "Backstage Alert: ${tenseStars.joinToString(", ")} tense — protect finish if possible.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RingCrimsonLight
                            )
                        }
                    }
                }
            }
        }

        if (kind == SegmentKind.MATCH && selectedParticipants.isNotEmpty()) {
            Text(
                text = if (finishType == FinishType.DRAW) "Time-Limit Draw (No Winner)" else "Booked Winner",
                style = MaterialTheme.typography.titleSmall,
                color = if (finishType == FinishType.DRAW) WarningAmber else TextPrimary
            )
            if (finishType != FinishType.DRAW) {
                if (isTrios && selectedParticipants.size == 6) {
                    val trio1Anchor = selectedParticipants.first()
                    val trio2Anchor = selectedParticipants[3]
                    val trio1Ids = selectedParticipants.take(3).map { it.id }.toSet()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedWinner?.id in trio1Ids,
                            onClick = { selectedWinner = trio1Anchor },
                            label = { Text("Win: Trio 1") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RingEmerald,
                                selectedLabelColor = ArenaObsidian
                            ),
                            modifier = Modifier.testTag("trios_win_team_1")
                        )
                        FilterChip(
                            selected = selectedWinner?.id !in trio1Ids && selectedWinner != null,
                            onClick = { selectedWinner = trio2Anchor },
                            label = { Text("Win: Trio 2") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RingEmerald,
                                selectedLabelColor = ArenaObsidian
                            ),
                            modifier = Modifier.testTag("trios_win_team_2")
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedParticipants.forEach { w ->
                        FilterChip(
                            selected = selectedWinner?.id == w.id,
                            onClick = { selectedWinner = w },
                            label = { Text(w.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RingEmerald,
                                selectedLabelColor = ArenaObsidian
                            )
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(onClick = { expandFinish = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(finishType.label, maxLines = 1)
                    }
                    DropdownMenu(expanded = expandFinish, onDismissRequest = { expandFinish = false }) {
                        FinishType.entries.filter { it != FinishType.PROMO }.forEach { f ->
                            DropdownMenuItem(text = { Text(f.label) }, onClick = { finishType = f; expandFinish = false })
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(onClick = { expandTitle = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(selectedTitle?.shortName ?: "Non-Title", maxLines = 1)
                    }
                    DropdownMenu(expanded = expandTitle, onDismissRequest = { expandTitle = false }) {
                        DropdownMenuItem(text = { Text("Non-Title") }, onClick = { selectedTitle = null; expandTitle = false })
                        titles.forEach { t ->
                            DropdownMenuItem(text = { Text(t.shortName) }, onClick = { selectedTitle = t; expandTitle = false })
                        }
                    }
                }
            }
        }

        Column {
            Text("Length: ${duration.roundToInt()} minutes", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Slider(
                value = duration,
                onValueChange = { duration = it },
                valueRange = 5f..35f
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Designate as Main Event", style = MaterialTheme.typography.titleSmall, color = ChampionshipGold)
            Switch(checked = mainEvent, onCheckedChange = { mainEvent = it })
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    val participants = selectedParticipants.toList()
                    val winner = if (kind == SegmentKind.MATCH && finishType != FinishType.DRAW) {
                        selectedWinner ?: participants.firstOrNull()
                    } else null
                    onSaveSegment(
                        CardSegment(
                            orderIndex = nextOrderIndex,
                            kind = kind.name,
                            segmentType = segmentType,
                            participantIds = participants.map { it.id },
                            participantNames = participants.map { it.name },
                            winnerId = winner?.id.orEmpty(),
                            winnerName = when {
                                kind == SegmentKind.MATCH && finishType == FinishType.DRAW -> "Time Limit Draw"
                                else -> winner?.name.orEmpty()
                            },
                            finishType = finishType.name,
                            titleId = selectedTitle?.id.orEmpty(),
                            titleName = selectedTitle?.shortName.orEmpty(),
                            durationMinutes = duration.roundToInt().toLong(),
                            mainEvent = mainEvent
                        )
                    )
                },
                enabled = selectedParticipants.size >= if (kind == SegmentKind.MATCH) 2 else 1,
                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Lock Segment", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ShowSimulationReportDialog(
    report: ShowSimulationReport,
    onHoldPressConference: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaCard,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("BROADCAST RESULTS", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                    Text(report.showName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
                ScoreBadge(score = report.overallRating)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(report.headline, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)

                Surface(
                    color = ArenaElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val deltaSign = if (report.tvDelta >= 0) "+" else ""
                        Text("TV Rating: ${report.tvRating} ($deltaSign${report.tvDelta})", style = MaterialTheme.typography.labelMedium, color = FaceCyan)
                        if (report.arenaUsed.isNotBlank()) {
                            Text("Venue: ${report.arenaUsed} • Ticket $${report.ticketPriceUsed}", style = MaterialTheme.typography.bodySmall, color = ChampionshipGold)
                        }
                        Text("Attendance: ${report.attendance} • Gate: ${formatCurrency(report.gateRevenue)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Merch: ${formatCurrency(report.merchRevenue)} • Sponsors: ${formatCurrency(report.sponsorRevenue)} • Payroll: ${formatCurrency(report.payrollCost)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(
                            text = "Net Profit: ${formatCurrency(report.netProfit)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (report.netProfit >= 0) RingEmerald else RingCrimsonLight
                        )
                    }
                }

                if (report.topMerchSellers.isNotEmpty()) {
                    Surface(
                        color = ArenaElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("TOP MERCHANDISE MOVERS", style = MaterialTheme.typography.labelMedium, color = RingEmerald)
                            report.topMerchSellers.forEach { entry ->
                                Text("• ${entry.wrestlerName}: ${formatCurrency(entry.amount)}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                        }
                    }
                }

                HorizontalDivider(color = ArenaOutline)

                report.segmentResults.forEach { seg ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ArenaElevated)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(seg.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(14.dp))
                                Text("${seg.starRating} (${seg.overallScore}%)", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                            }
                        }
                        if (seg.winnerName.isNotBlank()) {
                            Text("Winner: ${seg.winnerName}", style = MaterialTheme.typography.bodySmall, color = RingEmerald)
                        }
                        seg.roadAgentNotes.forEach { note ->
                            Text("• $note", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }

                if (report.injuryReports.isNotEmpty()) {
                    HorizontalDivider(color = ArenaOutline)
                    Surface(
                        color = RingCrimsonContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, RingCrimsonLight.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "MEDICAL & INJURY REPORT",
                                style = MaterialTheme.typography.labelMedium,
                                color = RingCrimsonLight
                            )
                            report.injuryReports.forEach { injury ->
                                Text("• $injury", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                        }
                    }
                }

                if (report.backstageEvents.isNotEmpty()) {
                    HorizontalDivider(color = ArenaOutline)
                    Surface(
                        color = ArenaElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "BACKSTAGE & LOCKER ROOM REPORT",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampionshipGold
                            )
                            report.backstageEvents.forEach { event ->
                                Text("• $event", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }

                if (report.rivalHeadlines.isNotEmpty()) {
                    Surface(
                        color = ArenaElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "RIVAL PROMOTIONS WATCH",
                                style = MaterialTheme.typography.labelMedium,
                                color = FaceCyan
                            )
                            report.rivalHeadlines.forEach { news ->
                                Text("• $news", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onHoldPressConference) {
                Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp), tint = ChampionshipGold)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Press Scrum", color = ChampionshipGold)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian)
            ) {
                Text("Week ${report.week + 1}")
            }
        }
    )
}
