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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.Championship
import com.example.model.ContractType
import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.PushLevel
import com.example.model.Wrestler
import com.example.model.WrestlerAttitude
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
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WrestlerDatabaseEditorDialog(
    initial: Wrestler,
    isNew: Boolean,
    allWrestlers: List<Wrestler>,
    supportsWrittenContracts: Boolean,
    onDismiss: () -> Unit,
    onSave: (Wrestler) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(initial.name) }
    var nickname by remember { mutableStateOf(initial.nickname) }
    var gimmick by remember { mutableStateOf(initial.gimmick) }
    var finisher by remember { mutableStateOf(initial.finisher) }
    var status by remember { mutableStateOf(initial.promotionStatus.ifBlank { "ACTIVE" }) }
    var contractType by remember { mutableStateOf(initial.contractTypeEnum) }
    var disposition by remember { mutableStateOf(initial.dispositionEnum) }
    var push by remember { mutableStateOf(initial.pushEnum) }
    var division by remember { mutableStateOf(initial.divisionEnum) }
    var salaryText by remember { mutableStateOf(initial.salary.toString()) }
    var expiryWeekText by remember { mutableStateOf(initial.contractExpiryWeek.toString()) }
    var winsText by remember { mutableStateOf(initial.wins.toString()) }
    var lossesText by remember { mutableStateOf(initial.losses.toString()) }
    var tagPartnerId by remember { mutableStateOf(initial.tagPartnerId) }
    var tagPartnerName by remember { mutableStateOf(initial.tagPartnerName) }
    var partnerExpanded by remember { mutableStateOf(false) }

    var overness by remember { mutableFloatStateOf(initial.overness.toFloat()) }
    var charisma by remember { mutableFloatStateOf(initial.charisma.toFloat()) }
    var brawl by remember { mutableFloatStateOf(initial.brawl.toFloat()) }
    var speed by remember { mutableFloatStateOf(initial.speed.toFloat()) }
    var technical by remember { mutableFloatStateOf(initial.technical.toFloat()) }
    var stamina by remember { mutableFloatStateOf(initial.stamina.toFloat()) }
    var morale by remember { mutableFloatStateOf(initial.morale.toFloat()) }
    var temperament by remember { mutableFloatStateOf(initial.temperament.toFloat()) }
    var fatigue by remember { mutableFloatStateOf(initial.fatigue.toFloat()) }
    var tagChemistry by remember { mutableFloatStateOf(initial.tagChemistry.toFloat()) }
    var attitude by remember { mutableStateOf(initial.attitudeEnum) }
    var moneyPriority by remember { mutableFloatStateOf(initial.moneyPriority.toFloat()) }
    var cardPositionPriority by remember { mutableFloatStateOf(initial.cardPositionPriority.toFloat()) }
    var friendshipPriority by remember { mutableFloatStateOf(initial.friendshipPriority.toFloat()) }
    var loyaltyPriority by remember { mutableFloatStateOf(initial.loyaltyPriority.toFloat()) }
    var injuryName by remember { mutableStateOf(initial.injuryName) }
    var injuryWeeksText by remember { mutableStateOf(initial.injuryWeeksRemaining.toString()) }
    var confirmDelete by remember { mutableStateOf(false) }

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
                .heightIn(max = 680.dp)
                .border(1.dp, ChampionshipGold.copy(alpha = 0.45f), MaterialTheme.shapes.large)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (isNew) "ADD WRESTLER TO DATABASE" else "EDIT WRESTLER DATABASE",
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
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 60) name = it },
                        label = { Text("Ring Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("db_wrestler_name")
                    )
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { if (it.length <= 60) nickname = it },
                        label = { Text("Nickname") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = gimmick,
                        onValueChange = { if (it.length <= 60) gimmick = it },
                        label = { Text("Gimmick") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = finisher,
                        onValueChange = { if (it.length <= 60) finisher = it },
                        label = { Text("Finisher") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Roster Status & Contract", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = status == "ACTIVE",
                            onClick = { status = "ACTIVE" },
                            label = { Text("Active Roster") }
                        )
                        FilterChip(
                            selected = status == "FREE_AGENT",
                            onClick = {
                                status = "FREE_AGENT"
                                contractType = ContractType.VERBAL
                            },
                            label = { Text("Free Agent") }
                        )
                    }
                    if (status == "ACTIVE" && supportsWrittenContracts) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = contractType == ContractType.VERBAL,
                                onClick = { contractType = ContractType.VERBAL },
                                label = { Text("Verbal Deal") }
                            )
                            FilterChip(
                                selected = contractType == ContractType.WRITTEN,
                                onClick = { contractType = ContractType.WRITTEN },
                                label = { Text("Written Deal") }
                            )
                        }
                        if (contractType == ContractType.WRITTEN) {
                            OutlinedTextField(
                                value = expiryWeekText,
                                onValueChange = { if (it.all(Char::isDigit) && it.length <= 4) expiryWeekText = it },
                                label = { Text("Written Expiry Week (0 = indefinite)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Text("Alignment, Push & Division", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Disposition.entries.forEach { d ->
                            FilterChip(
                                selected = disposition == d,
                                onClick = { disposition = d },
                                label = { Text(d.label) }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PushLevel.entries.forEach { p ->
                            FilterChip(
                                selected = push == p,
                                onClick = { push = p },
                                label = { Text(p.label) }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DivisionType.entries.forEach { div ->
                            FilterChip(
                                selected = division == div,
                                onClick = { division = div },
                                label = { Text(div.label) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = salaryText,
                            onValueChange = { if (it.all(Char::isDigit) && it.length <= 8) salaryText = it },
                            label = { Text("Pay ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = winsText,
                            onValueChange = { if (it.all(Char::isDigit) && it.length <= 4) winsText = it },
                            label = { Text("Wins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lossesText,
                            onValueChange = { if (it.all(Char::isDigit) && it.length <= 4) lossesText = it },
                            label = { Text("Losses") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Box {
                        OutlinedButton(
                            onClick = { partnerExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (tagPartnerName.isBlank()) "Tag Partner: None" else "Tag Partner: $tagPartnerName"
                            )
                        }
                        DropdownMenu(
                            expanded = partnerExpanded,
                            onDismissRequest = { partnerExpanded = false },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text("None (Solo Competitor)") },
                                onClick = {
                                    tagPartnerId = ""
                                    tagPartnerName = ""
                                    partnerExpanded = false
                                }
                            )
                            allWrestlers
                                .filter { it.id != initial.id }
                                .sortedBy { it.name }
                                .forEach { candidate ->
                                    DropdownMenuItem(
                                        text = { Text("${candidate.name} (${candidate.overness} OVR)") },
                                        onClick = {
                                            tagPartnerId = candidate.id
                                            tagPartnerName = candidate.name
                                            partnerExpanded = false
                                        }
                                    )
                                }
                        }
                    }

                    HorizontalDivider(color = ArenaOutline)
                    Text("In-Ring & Star Ratings", style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)
                    DbStatSlider("Overness", overness, ChampionshipGold) { overness = it }
                    DbStatSlider("Charisma", charisma, FaceCyan) { charisma = it }
                    DbStatSlider("Brawl", brawl, TextPrimary) { brawl = it }
                    DbStatSlider("Speed", speed, TextPrimary) { speed = it }
                    DbStatSlider("Technical", technical, TextPrimary) { technical = it }
                    DbStatSlider("Stamina", stamina, RingEmerald) { stamina = it }
                    DbStatSlider("Morale", morale, RingEmerald) { morale = it }

                    HorizontalDivider(color = ArenaOutline)
                    Text("Hidden Backstage & Ring Attributes", style = MaterialTheme.typography.labelLarge, color = FaceCyan)
                    DbStatSlider("Temperament", temperament, FaceCyan, testTag = "db_temperament") { temperament = it }
                    DbStatSlider("Ring Wear (Fatigue)", fatigue, RingCrimsonLight, testTag = "db_fatigue") { fatigue = it }
                    DbStatSlider("Tag Chemistry", tagChemistry, RingEmerald, testTag = "db_tag_chemistry") { tagChemistry = it }

                    HorizontalDivider(color = ArenaOutline)
                    Text("Hidden Attitude & Contract Values", style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)
                    Text(
                        text = attitude.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WrestlerAttitude.entries.forEach { option ->
                            FilterChip(
                                selected = attitude == option,
                                onClick = { attitude = option },
                                label = { Text(option.label) },
                                modifier = Modifier.testTag("db_attitude_${option.name.lowercase()}")
                            )
                        }
                    }
                    DbStatSlider("Money Priority", moneyPriority, ChampionshipGold, testTag = "db_money_priority") { moneyPriority = it }
                    DbStatSlider("Card Position Priority", cardPositionPriority, FaceCyan, testTag = "db_card_priority") { cardPositionPriority = it }
                    DbStatSlider("Friendships Priority", friendshipPriority, RingEmerald, testTag = "db_friendship_priority") { friendshipPriority = it }
                    DbStatSlider("Loyalty Priority", loyaltyPriority, RingEmerald, testTag = "db_loyalty_priority") { loyaltyPriority = it }

                    HorizontalDivider(color = ArenaOutline)
                    Text("Medical & Injury Status", style = MaterialTheme.typography.labelLarge, color = RingCrimsonLight)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = injuryName,
                            onValueChange = { if (it.length <= 80) injuryName = it },
                            label = { Text("Injury Diagnosis (blank if healthy)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.7f).testTag("db_injury_name")
                        )
                        OutlinedTextField(
                            value = injuryWeeksText,
                            onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) injuryWeeksText = it },
                            label = { Text("Weeks Out") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("db_injury_weeks")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isNew && onDelete != null) {
                        OutlinedButton(
                            onClick = { confirmDelete = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RingCrimsonLight),
                            modifier = Modifier.testTag("db_delete_wrestler_button")
                        ) {
                            Text("Delete")
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            val updated = initial.copy(
                                name = name,
                                nickname = nickname,
                                promotionStatus = status,
                                contractType = if (status == "ACTIVE" && supportsWrittenContracts) contractType.name else ContractType.VERBAL.name,
                                disposition = disposition.name,
                                push = push.name,
                                division = division.name,
                                gimmick = gimmick,
                                finisher = finisher,
                                brawl = brawl.roundToInt().toLong(),
                                speed = speed.roundToInt().toLong(),
                                technical = technical.roundToInt().toLong(),
                                charisma = charisma.roundToInt().toLong(),
                                overness = overness.roundToInt().toLong(),
                                stamina = stamina.roundToInt().toLong(),
                                morale = morale.roundToInt().toLong(),
                                temperament = temperament.roundToInt().toLong(),
                                fatigue = fatigue.roundToInt().toLong(),
                                tagChemistry = tagChemistry.roundToInt().toLong(),
                                attitude = attitude.name,
                                moneyPriority = moneyPriority.roundToInt().toLong(),
                                cardPositionPriority = cardPositionPriority.roundToInt().toLong(),
                                friendshipPriority = friendshipPriority.roundToInt().toLong(),
                                loyaltyPriority = loyaltyPriority.roundToInt().toLong(),
                                salary = (salaryText.toLongOrNull() ?: initial.salary).coerceIn(0L, 10_000_000L),
                                contractExpiryWeek = if (status == "ACTIVE" && supportsWrittenContracts && contractType == ContractType.WRITTEN) {
                                    (expiryWeekText.toLongOrNull() ?: initial.contractExpiryWeek).coerceAtLeast(0L)
                                } else 0L,
                                wins = (winsText.toLongOrNull() ?: initial.wins).coerceAtLeast(0L),
                                losses = (lossesText.toLongOrNull() ?: initial.losses).coerceAtLeast(0L),
                                tagPartnerId = tagPartnerId,
                                tagPartnerName = tagPartnerName,
                                injuryWeeksRemaining = (injuryWeeksText.toLongOrNull() ?: 0L).coerceIn(0L, 104L),
                                injuryName = if ((injuryWeeksText.toLongOrNull() ?: 0L) > 0L) {
                                    injuryName.trim().ifBlank { "In-Ring Injury" }.take(80)
                                } else ""
                            )
                            onSave(updated)
                        },
                        enabled = name.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                        modifier = Modifier.testTag("db_save_wrestler_button")
                    ) {
                        Text(if (isNew) "Add Wrestler" else "Save")
                    }
                }
            }
        }
    }

    if (confirmDelete && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = ArenaElevated,
            title = { Text("Delete Wrestler?", color = TextPrimary) },
            text = { Text("Remove ${initial.name} permanently from this career database?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RingCrimson, contentColor = TextPrimary)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TitleDatabaseEditorDialog(
    initial: Championship,
    isNew: Boolean,
    activeRoster: List<Wrestler>,
    onDismiss: () -> Unit,
    onSave: (Championship) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(initial.name) }
    var shortName by remember { mutableStateOf(initial.shortName) }
    var tier by remember { mutableStateOf(initial.tier.ifBlank { "MIDCARD" }) }
    var prestige by remember { mutableFloatStateOf(initial.prestige.toFloat()) }
    var holderId by remember { mutableStateOf(initial.holderId) }
    var holderName by remember { mutableStateOf(initial.holderName.ifBlank { "Vacant" }) }
    var defensesText by remember { mutableStateOf(initial.defenses.toString()) }
    var holderExpanded by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaCard,
        title = {
            Text(
                text = if (isNew) "Add Championship" else "Edit Championship",
                style = MaterialTheme.typography.headlineSmall,
                color = ChampionshipGold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text("Title Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("db_title_name")
                )
                OutlinedTextField(
                    value = shortName,
                    onValueChange = { if (it.length <= 20) shortName = it },
                    label = { Text("Short Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Division Tier", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("WORLD", "WOMENS", "MIDCARD", "TAG", "TRIOS").forEach { option ->
                        FilterChip(
                            selected = tier == option,
                            onClick = { tier = option },
                            label = { Text(option) }
                        )
                    }
                }
                DbStatSlider("Prestige", prestige, ChampionshipGold) { prestige = it }
                OutlinedTextField(
                    value = defensesText,
                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 4) defensesText = it },
                    label = { Text("Title Defenses") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box {
                    OutlinedButton(onClick = { holderExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Champion: $holderName")
                    }
                    DropdownMenu(
                        expanded = holderExpanded,
                        onDismissRequest = { holderExpanded = false },
                        modifier = Modifier.heightIn(max = 260.dp)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Vacant") },
                            onClick = {
                                holderId = ""
                                holderName = "Vacant"
                                holderExpanded = false
                            }
                        )
                        activeRoster.sortedBy { it.name }.forEach { w ->
                            DropdownMenuItem(
                                text = { Text("${w.name} (${w.overness} OVR)") },
                                onClick = {
                                    holderId = w.id
                                    holderName = w.name
                                    holderExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!isNew && onDelete != null) {
                    TextButton(
                        onClick = { confirmDelete = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = RingCrimsonLight)
                    ) {
                        Text("Delete")
                    }
                }
                Button(
                    onClick = {
                        onSave(
                            initial.copy(
                                name = name,
                                shortName = shortName.ifBlank { name.take(20) },
                                tier = tier,
                                prestige = prestige.roundToInt().toLong(),
                                holderId = holderId,
                                holderName = holderName,
                                defenses = (defensesText.toLongOrNull() ?: 0L).coerceAtLeast(0L)
                            )
                        )
                    },
                    enabled = name.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                    modifier = Modifier.testTag("db_save_title_button")
                ) {
                    Text(if (isNew) "Add Title" else "Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (confirmDelete && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = ArenaElevated,
            title = { Text("Delete Championship?", color = TextPrimary) },
            text = { Text("Remove ${initial.name} from this career database?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RingCrimson, contentColor = TextPrimary)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun DbStatSlider(
    label: String,
    value: Float,
    accent: Color,
    testTag: String? = null,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                text = value.roundToInt().toString(),
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = ArenaElevated
            ),
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
