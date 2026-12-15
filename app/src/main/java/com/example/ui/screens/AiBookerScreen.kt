package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.ShowSimulatorEngine
import com.example.model.AiCardProposal
import com.example.model.AiProposedSegment
import com.example.model.Championship
import com.example.model.ChatMessage
import com.example.model.PromotionSave
import com.example.model.SegmentKind
import com.example.model.Wrestler
import com.example.ui.AiProposalUiState
import com.example.ui.components.TagPill
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.FaceCyanContainer
import com.example.ui.theme.RingCrimsonContainer
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AiBookerScreen(
    save: PromotionSave,
    wrestlers: List<Wrestler>,
    titles: List<Championship>,
    proposalState: AiProposalUiState,
    chatMessages: List<ChatMessage>,
    isChatStreaming: Boolean,
    chatError: String?,
    isBusy: Boolean,
    onSaveVision: (String) -> Unit,
    onGenerateCard: (String) -> Unit,
    onReviseProposal: (String) -> Unit,
    onUpdateProposalMetadata: (String, String) -> Unit = { _, _ -> },
    onUpdateProposalSegment: (Int, AiProposedSegment) -> Unit,
    onRemoveProposalSegment: (Int) -> Unit,
    onAddProposalSegment: (AiProposedSegment) -> Unit,
    onMoveProposalSegment: (Int, Int) -> Unit,
    onApplyProposal: (AiCardProposal) -> Unit,
    onSendChat: (String) -> Unit,
    onClearChat: () -> Unit,
    onApplyChatToVision: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Auto-Book Card, 1 = Creative Chat

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaObsidian),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = FaceCyan)
                Text(
                    text = "AI CREATIVE ROOM • ${save.shortName}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedMode == 0,
                    onClick = { selectedMode = 0 },
                    label = { Text("Auto-Book Card") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampionshipGold,
                        selectedLabelColor = ArenaObsidian
                    ),
                    modifier = Modifier.testTag("ai_mode_card")
                )
                FilterChip(
                    selected = selectedMode == 1,
                    onClick = { selectedMode = 1 },
                    label = { Text("Creative Chat") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FaceCyan,
                        selectedLabelColor = ArenaObsidian
                    ),
                    modifier = Modifier.testTag("ai_mode_chat")
                )
            }
        }

        if (selectedMode == 0) {
            AutoBookCardPane(
                save = save,
                wrestlers = wrestlers,
                titles = titles,
                proposalState = proposalState,
                isBusy = isBusy,
                onSaveVision = onSaveVision,
                onGenerateCard = onGenerateCard,
                onReviseProposal = onReviseProposal,
                onUpdateProposalMetadata = onUpdateProposalMetadata,
                onUpdateProposalSegment = onUpdateProposalSegment,
                onRemoveProposalSegment = onRemoveProposalSegment,
                onAddProposalSegment = onAddProposalSegment,
                onMoveProposalSegment = onMoveProposalSegment,
                onApplyProposal = onApplyProposal,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            CreativeChatPane(
                save = save,
                messages = chatMessages,
                isStreaming = isChatStreaming,
                error = chatError,
                onSend = onSendChat,
                onClear = onClearChat,
                onApplyChatToVision = onApplyChatToVision,
                onBookFromIdea = { idea ->
                    selectedMode = 0
                    onGenerateCard(idea.take(350))
                },
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AutoBookCardPane(
    save: PromotionSave,
    wrestlers: List<Wrestler>,
    titles: List<Championship>,
    proposalState: AiProposalUiState,
    isBusy: Boolean,
    onSaveVision: (String) -> Unit,
    onGenerateCard: (String) -> Unit,
    onReviseProposal: (String) -> Unit,
    onUpdateProposalMetadata: (String, String) -> Unit,
    onUpdateProposalSegment: (Int, AiProposedSegment) -> Unit,
    onRemoveProposalSegment: (Int) -> Unit,
    onAddProposalSegment: (AiProposedSegment) -> Unit,
    onMoveProposalSegment: (Int, Int) -> Unit,
    onApplyProposal: (AiCardProposal) -> Unit,
    modifier: Modifier = Modifier
) {
    var visionDraft by remember(save.id, save.bookingVision) { mutableStateOf(save.bookingVision) }
    var direction by remember { mutableStateOf("") }
    var revisionPrompt by remember { mutableStateOf("") }
    var editingSegmentIndex by remember { mutableStateOf<Int?>(null) }
    var showAddSegmentDialog by remember { mutableStateOf(false) }
    var showEditMetadataDialog by remember { mutableStateOf(false) }
    val presets = listOf(
        "Escalate top feuds for maximum heat",
        "Headline with a Women's Championship angle",
        "Shocking main event title change",
        "Protect tired main eventers with promos"
    )

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChampionshipGold.copy(alpha = 0.5f), MaterialTheme.shapes.large)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "OVERALL PROMOTION VISION",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampionshipGold
                    )
                    Text(
                        text = "Define your long-term creative identity. Every AI-generated card and creative pitch builds around this vision.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = visionDraft,
                        onValueChange = { if (it.length <= 800) visionDraft = it },
                        label = { Text("Long-Term Booking Vision") },
                        placeholder = { Text("e.g. Build around physical 30-min classics, elevate the Women's division & Trios...") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("booking_vision_input")
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "Workrate & long-term title chases",
                            "Push Women's & Trios divisions heavily",
                            "Hardcore blood feuds & Forbidden Door crossovers"
                        ).forEach { vPreset ->
                            AssistChip(
                                onClick = { visionDraft = vPreset },
                                label = { Text(vPreset, style = MaterialTheme.typography.bodySmall) }
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { onSaveVision(visionDraft) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_booking_vision_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Overall Vision", color = ChampionshipGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, FaceCyan.copy(alpha = 0.45f), MaterialTheme.shapes.large)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Pitch Card for ${save.nextShowName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Gemini analyzes your live roster overness, stamina, champions, and active feuds to book a full show.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = direction,
                        onValueChange = { direction = it },
                        label = { Text("Creative Direction (Optional)") },
                        placeholder = { Text("e.g. Build to a Steel Cage main event...") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("ai_direction_input")
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        presets.forEach { chip ->
                            AssistChip(
                                onClick = { direction = chip },
                                label = { Text(chip, style = MaterialTheme.typography.bodySmall) }
                            )
                        }
                    }
                    Button(
                        onClick = { onGenerateCard(direction) },
                        enabled = proposalState !is AiProposalUiState.Loading && !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = FaceCyan, contentColor = ArenaObsidian),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_ai_card_button")
                    ) {
                        if (proposalState is AiProposalUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ArenaObsidian, strokeWidth = 2.5.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Booking Card...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Tonight's Card", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        when (proposalState) {
            is AiProposalUiState.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RingCrimsonContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("AI Booker Error", style = MaterialTheme.typography.titleSmall, color = RingCrimsonLight)
                            Text(proposalState.message, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }
            }
            is AiProposalUiState.Success -> {
                val proposal = proposalState.proposal
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaCard),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ChampionshipGold.copy(alpha = 0.6f), MaterialTheme.shapes.large)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PROPOSED CARD: ${proposal.showTheme.uppercase()}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ChampionshipGold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { showEditMetadataDialog = true },
                                    modifier = Modifier.size(48.dp).testTag("edit_ai_proposal_metadata_button")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit card theme & summary", tint = ChampionshipGold)
                                }
                            }
                            Text(proposal.creativeSummary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            OutlinedTextField(
                                value = revisionPrompt,
                                onValueChange = { revisionPrompt = it },
                                label = { Text("Ask AI to tweak this card (Optional)") },
                                placeholder = { Text("e.g. Swap main event to Women's Blood & Guts...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("ai_revision_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val dir = revisionPrompt.ifBlank { direction }
                                        revisionPrompt = ""
                                        onReviseProposal(dir)
                                    },
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("revise_ai_card_button")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Revise AI", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { showAddSegmentDialog = true },
                                    enabled = !isBusy && proposal.segments.size < 8,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("add_ai_segment_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Slot", maxLines = 1)
                                }
                            }
                            Button(
                                onClick = { onApplyProposal(proposal) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("apply_ai_card_button")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Apply Card to ${save.nextShowName}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                itemsIndexed(proposal.segments) { idx, seg ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaCard),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (seg.mainEvent) ChampionshipGold.copy(alpha = 0.65f) else ArenaOutline, MaterialTheme.shapes.medium)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (seg.mainEvent) TagPill("MAIN EVENT", ChampionshipGold.copy(alpha = 0.2f), ChampionshipGold)
                                    TagPill(seg.segmentType, ArenaElevated, FaceCyan)
                                    TagPill("${seg.durationMinutes}m", ArenaElevated, TextMuted)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onMoveProposalSegment(idx, -1) },
                                        enabled = idx > 0,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Move up", tint = if (idx > 0) TextSecondary else TextMuted, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { onMoveProposalSegment(idx, 1) },
                                        enabled = idx < proposal.segments.lastIndex,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Move down", tint = if (idx < proposal.segments.lastIndex) TextSecondary else TextMuted, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { editingSegmentIndex = idx },
                                        modifier = Modifier.size(40.dp).testTag("edit_ai_seg_$idx")
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit suggestion", tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { onRemoveProposalSegment(idx) },
                                        enabled = proposal.segments.size > 1,
                                        modifier = Modifier.size(40.dp).testTag("remove_ai_seg_$idx")
                                    ) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove suggestion", tint = RingCrimsonLight, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            val formattedParticipants = when {
                                seg.participantNames.size > 6 -> {
                                    val preview = seg.participantNames.take(5).joinToString(", ")
                                    val extra = seg.participantNames.size - 5
                                    "${seg.participantNames.size}-Star Field: $preview + $extra more"
                                }
                                seg.kind == SegmentKind.MATCH &&
                                    ShowSimulatorEngine.isTriosMatch(seg.segmentType) &&
                                    seg.participantNames.size == 6 -> {
                                    "${seg.participantNames.take(3).joinToString(", ")} vs. ${seg.participantNames.drop(3).joinToString(", ")}"
                                }
                                else -> seg.participantNames.joinToString(if (seg.kind == SegmentKind.MATCH) " vs. " else " & ")
                            }
                            Text(
                                text = formattedParticipants,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            if (seg.titleName.isNotBlank()) {
                                Text("Title: ${seg.titleName}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                            }
                            if (seg.kind == SegmentKind.MATCH && seg.winnerName.isNotBlank()) {
                                Text("Finish: ${seg.winnerName} wins via ${seg.finishType.label}", style = MaterialTheme.typography.bodySmall, color = RingEmerald)
                            }
                            Text(seg.rationale, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
            else -> {}
        }
    }

    val currentProposal = (proposalState as? AiProposalUiState.Success)?.proposal
    val editIdx = editingSegmentIndex
    if (currentProposal != null && editIdx != null && editIdx in currentProposal.segments.indices) {
        AiProposedSegmentEditorDialog(
            initial = currentProposal.segments[editIdx],
            activeRoster = wrestlers.filter { it.canCompeteOnShow },
            titles = titles,
            onDismiss = { editingSegmentIndex = null },
            onSave = { updatedSeg ->
                onUpdateProposalSegment(editIdx, updatedSeg)
                editingSegmentIndex = null
            }
        )
    }

    if (showAddSegmentDialog) {
        AiProposedSegmentEditorDialog(
            initial = null,
            activeRoster = wrestlers.filter { it.canCompeteOnShow },
            titles = titles,
            onDismiss = { showAddSegmentDialog = false },
            onSave = { newSeg ->
                onAddProposalSegment(newSeg)
                showAddSegmentDialog = false
            }
        )
    }

    if (showEditMetadataDialog && currentProposal != null) {
        var themeDraft by remember(currentProposal.showTheme) { mutableStateOf(currentProposal.showTheme) }
        var summaryDraft by remember(currentProposal.creativeSummary) { mutableStateOf(currentProposal.creativeSummary) }
        AlertDialog(
            onDismissRequest = { showEditMetadataDialog = false },
            containerColor = ArenaCard,
            title = { Text("Edit AI Show Theme & Summary", color = ChampionshipGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = themeDraft,
                        onValueChange = { themeDraft = it },
                        label = { Text("Show Theme") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("ai_theme_edit_input")
                    )
                    OutlinedTextField(
                        value = summaryDraft,
                        onValueChange = { summaryDraft = it },
                        label = { Text("Creative Summary") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("ai_summary_edit_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProposalMetadata(
                            themeDraft.trim().ifBlank { currentProposal.showTheme },
                            summaryDraft.trim().ifBlank { currentProposal.creativeSummary }
                        )
                        showEditMetadataDialog = false
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditMetadataDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreativeChatPane(
    save: PromotionSave,
    messages: List<ChatMessage>,
    isStreaming: Boolean,
    error: String?,
    onSend: (String) -> Unit,
    onClear: () -> Unit,
    onApplyChatToVision: (String) -> Unit,
    onBookFromIdea: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        if (messages.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaOutline, MaterialTheme.shapes.large)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Creative Director Hotline", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                    Text(
                        text = "Ask for storyline twists, heel turn timing, title chase plans, or roster push advice for ${save.promotionName}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "Who should dethrone our World Champion?",
                            "Pitch a 4-week betrayal storyline",
                            "Which midcarder is ready for Main Event?"
                        ).forEach { starter ->
                            AssistChip(
                                onClick = { onSend(starter) },
                                label = { Text(starter, style = MaterialTheme.typography.bodySmall) }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onClear, enabled = !isStreaming) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear chat", tint = TextMuted)
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val align = if (msg.isUser) Alignment.End else Alignment.Start
                    val bg = if (msg.isUser) ChampionshipGold.copy(alpha = 0.16f) else ArenaCard
                    val border = if (msg.isUser) ChampionshipGold.copy(alpha = 0.5f) else ArenaOutline
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 460.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .border(1.dp, border, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            horizontalAlignment = align
                        ) {
                            Text(
                                text = if (msg.isUser) "YOU (BOOKER)" else "AI CREATIVE DIRECTOR",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isUser) ChampionshipGold else FaceCyan
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            if (msg.text.isBlank() && msg.isStreaming) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                if (!msg.isUser && !msg.isStreaming && msg.text.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AssistChip(
                                            onClick = { onApplyChatToVision(msg.text) },
                                            label = { Text("Save as Vision", style = MaterialTheme.typography.labelSmall) }
                                        )
                                        AssistChip(
                                            onClick = { onBookFromIdea(msg.text) },
                                            label = { Text("Generate Card from Idea", style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (error != null) {
            Surface(
                color = RingCrimsonContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            ) {
                Text(error, color = RingCrimsonLight, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask the Creative Director...") },
                maxLines = 3,
                modifier = Modifier.weight(1f).testTag("ai_chat_input")
            )
            IconButton(
                onClick = {
                    val toSend = input
                    input = ""
                    onSend(toSend)
                },
                enabled = input.isNotBlank() && !isStreaming,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (input.isNotBlank() && !isStreaming) ChampionshipGold else ArenaElevated)
                    .testTag("ai_chat_send")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send message",
                    tint = if (input.isNotBlank() && !isStreaming) ArenaObsidian else TextMuted
                )
            }
        }
    }
}
