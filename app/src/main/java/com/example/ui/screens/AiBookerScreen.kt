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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.model.ChatMessage
import com.example.model.PromotionSave
import com.example.model.SegmentKind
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
    proposalState: AiProposalUiState,
    chatMessages: List<ChatMessage>,
    isChatStreaming: Boolean,
    chatError: String?,
    isBusy: Boolean,
    onGenerateCard: (String) -> Unit,
    onApplyProposal: (AiCardProposal) -> Unit,
    onSendChat: (String) -> Unit,
    onClearChat: () -> Unit,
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
                proposalState = proposalState,
                isBusy = isBusy,
                onGenerateCard = onGenerateCard,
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
    proposalState: AiProposalUiState,
    isBusy: Boolean,
    onGenerateCard: (String) -> Unit,
    onApplyProposal: (AiCardProposal) -> Unit,
    modifier: Modifier = Modifier
) {
    var direction by remember { mutableStateOf("") }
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
                            Text("PROPOSED CARD: ${proposal.showTheme.uppercase()}", style = MaterialTheme.typography.headlineMedium, color = ChampionshipGold)
                            Text(proposal.creativeSummary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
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
                items(proposal.segments) { seg ->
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (seg.mainEvent) TagPill("MAIN EVENT", ChampionshipGold.copy(alpha = 0.2f), ChampionshipGold)
                                TagPill(seg.segmentType, ArenaElevated, FaceCyan)
                                TagPill("${seg.durationMinutes}m", ArenaElevated, TextMuted)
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
