package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.engine.ShowSimulatorEngine
import com.example.model.AiProposedSegment
import com.example.model.Championship
import com.example.model.DivisionType
import com.example.model.FinishType
import com.example.model.SegmentKind
import com.example.model.Wrestler
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiProposedSegmentEditorDialog(
    initial: AiProposedSegment?,
    activeRoster: List<Wrestler>,
    titles: List<Championship>,
    onDismiss: () -> Unit,
    onSave: (AiProposedSegment) -> Unit
) {
    val isNew = initial == null
    var kind by remember { mutableStateOf(initial?.kind ?: SegmentKind.MATCH) }
    var segmentType by remember {
        mutableStateOf(
            initial?.segmentType?.ifBlank { ShowSimulatorEngine.matchTypes.first() }
                ?: ShowSimulatorEngine.matchTypes.first()
        )
    }
    var expandType by remember { mutableStateOf(false) }

    val selectedNames = remember {
        mutableStateListOf<String>().apply {
            initial?.participantNames?.forEach { add(it) }
        }
    }
    var winnerName by remember { mutableStateOf(initial?.winnerName.orEmpty()) }
    var finishType by remember { mutableStateOf(initial?.finishType ?: FinishType.CLEAN_PIN) }
    var expandFinish by remember { mutableStateOf(false) }
    var titleName by remember { mutableStateOf(initial?.titleName.orEmpty()) }
    var expandTitle by remember { mutableStateOf(false) }
    var duration by remember { mutableFloatStateOf((initial?.durationMinutes ?: 14).toFloat().coerceIn(5f, 35f)) }
    var rationale by remember { mutableStateOf(initial?.rationale.orEmpty()) }
    var search by remember { mutableStateOf("") }
    var womensOnly by remember { mutableStateOf(false) }

    val typeOptions = if (kind == SegmentKind.MATCH) ShowSimulatorEngine.matchTypes else ShowSimulatorEngine.angleTypes
    val maxTalent = if (kind == SegmentKind.MATCH) ShowSimulatorEngine.maxParticipantsFor(segmentType) else 6

    val filteredRoster = remember(activeRoster, search, womensOnly) {
        activeRoster
            .filter { !womensOnly || it.divisionEnum == DivisionType.WOMENS }
            .filter {
                search.isBlank() ||
                    it.name.contains(search, ignoreCase = true) ||
                    it.divisionEnum.label.contains(search, ignoreCase = true)
            }
            .sortedByDescending { it.overness }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ArenaCard,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .heightIn(max = 690.dp)
                .border(1.dp, ChampionshipGold.copy(alpha = 0.55f), MaterialTheme.shapes.large)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (isNew) "ADD AI CARD SEGMENT" else "EDIT AI SUGGESTED SEGMENT",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ChampionshipGold
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SegmentKind.entries.forEach { k ->
                            FilterChip(
                                selected = kind == k,
                                onClick = {
                                    kind = k
                                    segmentType = if (k == SegmentKind.MATCH) {
                                        ShowSimulatorEngine.matchTypes.first()
                                    } else {
                                        ShowSimulatorEngine.angleTypes.first()
                                    }
                                    finishType = if (k == SegmentKind.MATCH) FinishType.CLEAN_PIN else FinishType.PROMO
                                },
                                label = { Text(k.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampionshipGold,
                                    selectedLabelColor = ArenaObsidian
                                )
                            )
                        }
                    }

                    Box {
                        OutlinedButton(
                            onClick = { expandType = true },
                            modifier = Modifier.fillMaxWidth().testTag("ai_edit_segment_type")
                        ) {
                            Text("Format: $segmentType")
                        }
                        DropdownMenu(expanded = expandType, onDismissRequest = { expandType = false }) {
                            typeOptions.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t) },
                                    onClick = {
                                        segmentType = t
                                        val limit = if (kind == SegmentKind.MATCH) ShowSimulatorEngine.maxParticipantsFor(t) else 6
                                        while (selectedNames.size > limit) selectedNames.removeAt(selectedNames.lastIndex)
                                        expandType = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Talent (${selectedNames.size}/$maxTalent)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        FilterChip(
                            selected = womensOnly,
                            onClick = { womensOnly = !womensOnly },
                            label = { Text("Women's") }
                        )
                    }

                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Filter bookable roster...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredRoster.take(36).forEach { w ->
                            val picked = selectedNames.any { it.equals(w.name, ignoreCase = true) }
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    if (picked) {
                                        selectedNames.removeAll { it.equals(w.name, ignoreCase = true) }
                                        if (winnerName.equals(w.name, ignoreCase = true)) {
                                            winnerName = selectedNames.firstOrNull().orEmpty()
                                        }
                                    } else if (selectedNames.size < maxTalent) {
                                        selectedNames.add(w.name)
                                        if (winnerName.isBlank() && kind == SegmentKind.MATCH) {
                                            winnerName = w.name
                                        }
                                    }
                                },
                                label = { Text("${w.name} (${w.overness})") }
                            )
                        }
                    }

                    if (kind == SegmentKind.MATCH && selectedNames.isNotEmpty()) {
                        Text("Booked Winner", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            selectedNames.forEach { pName ->
                                FilterChip(
                                    selected = winnerName.equals(pName, ignoreCase = true),
                                    onClick = { winnerName = pName },
                                    label = { Text(pName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RingEmerald,
                                        selectedLabelColor = ArenaObsidian
                                    )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(onClick = { expandFinish = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(finishType.label, maxLines = 1)
                                }
                                DropdownMenu(expanded = expandFinish, onDismissRequest = { expandFinish = false }) {
                                    FinishType.entries.filter { it != FinishType.PROMO }.forEach { f ->
                                        DropdownMenuItem(
                                            text = { Text(f.label) },
                                            onClick = { finishType = f; expandFinish = false }
                                        )
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(onClick = { expandTitle = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(titleName.ifBlank { "Non-Title" }, maxLines = 1)
                                }
                                DropdownMenu(expanded = expandTitle, onDismissRequest = { expandTitle = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Non-Title") },
                                        onClick = { titleName = ""; expandTitle = false }
                                    )
                                    titles.forEach { t ->
                                        DropdownMenuItem(
                                            text = { Text(t.shortName) },
                                            onClick = { titleName = t.shortName; expandTitle = false }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text("Duration: ${duration.roundToInt()} minutes", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Slider(
                        value = duration,
                        onValueChange = { duration = it },
                        valueRange = 5f..35f
                    )

                    OutlinedTextField(
                        value = rationale,
                        onValueChange = { if (it.length <= 280) rationale = it },
                        label = { Text("Creative Note / Rationale") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            onSave(
                                AiProposedSegment(
                                    kind = kind,
                                    segmentType = segmentType,
                                    participantNames = selectedNames.toList(),
                                    winnerName = if (kind == SegmentKind.MATCH && finishType != FinishType.DRAW) {
                                        winnerName.ifBlank { selectedNames.firstOrNull().orEmpty() }
                                    } else "",
                                    finishType = if (kind == SegmentKind.MATCH) finishType else FinishType.PROMO,
                                    titleName = if (kind == SegmentKind.MATCH) titleName else "",
                                    durationMinutes = duration.roundToInt(),
                                    mainEvent = initial?.mainEvent ?: false,
                                    rationale = rationale.trim().ifBlank { "Custom booker edit" }
                                )
                            )
                        },
                        enabled = selectedNames.size >= if (kind == SegmentKind.MATCH) 2 else 1,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                        modifier = Modifier.height(48.dp).testTag("ai_edit_segment_save")
                    ) {
                        Text(if (isNew) "Add Segment" else "Save Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
