package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.ContractDecisionOutcome
import com.example.model.ContractType
import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.ExpiringContractTarget
import com.example.model.PromotionSave
import com.example.model.PushLevel
import com.example.model.RivalPromotion
import com.example.model.Wrestler
import com.example.ui.components.DispositionBadge
import com.example.ui.components.ScoreBadge
import com.example.ui.components.TagPill
import com.example.ui.components.formatCurrency
import com.example.ui.components.ratingColor
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.RingCrimsonContainer
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

private enum class RosterFilterMode {
    MAIN_ROSTER,
    NXT_TALENT,
    FREE_AGENTS,
    EXPIRING_CONTRACTS
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RosterScreen(
    wrestlers: List<Wrestler>,
    promotionSave: PromotionSave? = null,
    promotionShortName: String,
    promotionCash: Long,
    supportsWrittenContracts: Boolean,
    currentWeek: Long = 1L,
    rivals: List<RivalPromotion> = emptyList(),
    isBusy: Boolean = false,
    contractTargets: List<ExpiringContractTarget> = emptyList(),
    onUpdateBooking: (String, Disposition, PushLevel) -> Unit,
    onSignFreeAgent: (Wrestler, ContractType) -> Unit,
    onConvertContract: (Wrestler, ContractType) -> Unit,
    onReleaseWrestler: (Wrestler) -> Unit,
    onDenyReleaseRequest: (Wrestler) -> Unit = {},
    onGrantRest: (Wrestler) -> Unit,
    onGiveBonus: (Wrestler) -> Unit,
    onCallUpNxt: (Wrestler) -> Unit,
    onAssignToNxt: (Wrestler) -> Unit,
    onExtendWrittenContract: (Wrestler, Long, Long, Long, PushLevel, (ContractDecisionOutcome) -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onPreSignTarget: (ExpiringContractTarget, ContractType, Long, Long, Long, PushLevel, (ContractDecisionOutcome) -> Unit) -> Unit = { _, _, _, _, _, _, _ -> },
    onOpenDatabaseEditor: () -> Unit,
    onEditWrestlerInDatabase: (Wrestler) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterMode by remember { mutableStateOf(RosterFilterMode.MAIN_ROSTER) }
    var divisionFilter by remember { mutableStateOf<DivisionType?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedWrestler by remember { mutableStateOf<Wrestler?>(null) }
    var negotiatingWrestler by remember { mutableStateOf<Wrestler?>(null) }
    var negotiatingTarget by remember { mutableStateOf<ExpiringContractTarget?>(null) }

    val hasNxtRoster = remember(wrestlers, promotionShortName) {
        promotionShortName == "WWE" || wrestlers.any { it.isNxtTalent }
    }

    val filteredWrestlers = remember(wrestlers, filterMode, divisionFilter, searchQuery) {
        val q = searchQuery.trim()
        wrestlers
            .filter { w ->
                when (filterMode) {
                    RosterFilterMode.MAIN_ROSTER -> w.isActiveRoster && !w.isNxtTalent
                    RosterFilterMode.NXT_TALENT -> w.isNxtTalent
                    RosterFilterMode.FREE_AGENTS -> !w.isActiveRoster
                    RosterFilterMode.EXPIRING_CONTRACTS -> w.isActiveRoster && w.isWrittenContract && w.contractExpiryWeek > 0L
                }
            }
            .filter { divisionFilter == null || it.divisionEnum == divisionFilter }
            .filter { w ->
                q.isEmpty() ||
                    w.name.contains(q, ignoreCase = true) ||
                    w.nickname.contains(q, ignoreCase = true) ||
                    w.gimmick.contains(q, ignoreCase = true) ||
                    w.tagPartnerName.contains(q, ignoreCase = true)
            }
            .sortedWith(compareBy<Wrestler> { it.isInjured }.thenBy { it.pushEnum.sortOrder }.thenByDescending { it.overness })
    }
    val openNegotiationsCount = remember(wrestlers, contractTargets, currentWeek) {
        wrestlers.count { it.isInNegotiationWindow(currentWeek) } + contractTargets.count { it.canNegotiate(currentWeek) }
    }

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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = filterMode == RosterFilterMode.MAIN_ROSTER,
                    onClick = { filterMode = RosterFilterMode.MAIN_ROSTER },
                    label = { Text("Active (${wrestlers.count { it.isActiveRoster && !it.isNxtTalent }})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampionshipGold,
                        selectedLabelColor = ArenaObsidian
                    ),
                    modifier = Modifier.testTag("tab_active_roster")
                )
                if (hasNxtRoster) {
                    FilterChip(
                        selected = filterMode == RosterFilterMode.NXT_TALENT,
                        onClick = { filterMode = RosterFilterMode.NXT_TALENT },
                        label = { Text("NXT (${wrestlers.count { it.isNxtTalent }})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarningAmber,
                            selectedLabelColor = ArenaObsidian
                        ),
                        modifier = Modifier.testTag("tab_nxt_roster")
                    )
                }
                FilterChip(
                    selected = filterMode == RosterFilterMode.FREE_AGENTS,
                    onClick = { filterMode = RosterFilterMode.FREE_AGENTS },
                    label = { Text("Free Agents (${wrestlers.count { !it.isActiveRoster }})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FaceCyan,
                        selectedLabelColor = ArenaObsidian
                    ),
                    modifier = Modifier.testTag("tab_free_agents")
                )
                FilterChip(
                    selected = filterMode == RosterFilterMode.EXPIRING_CONTRACTS,
                    onClick = { filterMode = RosterFilterMode.EXPIRING_CONTRACTS },
                    label = { Text("Expiring ($openNegotiationsCount Open)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RingCrimsonLight,
                        selectedLabelColor = ArenaObsidian
                    ),
                    modifier = Modifier.testTag("tab_expiring_contracts")
                )
                OutlinedButton(
                    onClick = onOpenDatabaseEditor,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("roster_edit_db_button")
                ) {
                    Icon(Icons.Filled.Storage, contentDescription = null, modifier = Modifier.size(16.dp), tint = ChampionshipGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit DB", color = ChampionshipGold)
                }
            }

            if (filterMode != RosterFilterMode.EXPIRING_CONTRACTS) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = divisionFilter == null,
                        onClick = { divisionFilter = null },
                        label = { Text("All") }
                    )
                    DivisionType.entries.forEach { div ->
                        FilterChip(
                            selected = divisionFilter == div,
                            onClick = { divisionFilter = if (divisionFilter == div) null else div },
                            label = { Text(div.label) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        when (filterMode) {
                            RosterFilterMode.FREE_AGENTS -> "Search indie & global free agents..."
                            RosterFilterMode.NXT_TALENT -> "Search NXT prospects ready for call-up..."
                            RosterFilterMode.MAIN_ROSTER -> "Search roster by name, gimmick, or partner..."
                            RosterFilterMode.EXPIRING_CONTRACTS -> "Search expiring WWE/AEW written contracts..."
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search", tint = TextMuted)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("roster_search_input")
            )
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filterMode == RosterFilterMode.EXPIRING_CONTRACTS) {
                val q = searchQuery.trim()
                val ownWritten = wrestlers
                    .filter { it.isActiveRoster && it.isWrittenContract && it.contractExpiryWeek > 0L }
                    .filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) }
                    .sortedBy { it.contractExpiryWeek }
                val rivalList = contractTargets
                    .filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) || it.currentPromotion.contains(q, ignoreCase = true) }
                    .sortedWith(compareByDescending<ExpiringContractTarget> { it.canNegotiate(currentWeek) }.thenBy { it.expiryWeek })
                expiringContractsContent(
                    currentWeek = currentWeek,
                    promotionCash = promotionCash,
                    supportsWrittenContracts = supportsWrittenContracts,
                    ownWrittenExpiring = ownWritten,
                    rivalTargets = rivalList,
                    onSelectWrestler = { selectedWrestler = it },
                    onNegotiateExtension = { negotiatingWrestler = it },
                    onNegotiatePreSign = { negotiatingTarget = it }
                )
            } else if (filteredWrestlers.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaCard),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No wrestlers match your current filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    divisionFilter = null
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Reset Filters")
                            }
                        }
                    }
                }
            } else {
                items(filteredWrestlers, key = { it.id }) { wrestler ->
                    WrestlerListCard(
                        wrestler = wrestler,
                        currentWeek = currentWeek,
                        onClick = { selectedWrestler = wrestler }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    selectedWrestler?.let { target ->
        val freshWrestler = wrestlers.firstOrNull { it.id == target.id } ?: target
        ModalBottomSheet(
            onDismissRequest = { selectedWrestler = null },
            containerColor = ArenaCard
        ) {
            WrestlerDetailSheet(
                wrestler = freshWrestler,
                promotionCash = promotionCash,
                supportsWrittenContracts = supportsWrittenContracts,
                isWweUniverse = promotionShortName == "WWE",
                currentWeek = currentWeek,
                onUpdateBooking = { disp, push ->
                    onUpdateBooking(freshWrestler.id, disp, push)
                },
                onSignFreeAgent = { contractType ->
                    onSignFreeAgent(freshWrestler, contractType)
                    selectedWrestler = null
                },
                onConvertContract = { targetType ->
                    onConvertContract(freshWrestler, targetType)
                },
                onNegotiateExtension = {
                    selectedWrestler = null
                    negotiatingWrestler = freshWrestler
                },
                onRelease = {
                    onReleaseWrestler(freshWrestler)
                    selectedWrestler = null
                },
                onDenyReleaseRequest = {
                    onDenyReleaseRequest(freshWrestler)
                    selectedWrestler = null
                },
                onGrantRest = { onGrantRest(freshWrestler) },
                onGiveBonus = { onGiveBonus(freshWrestler) },
                onCallUpNxt = {
                    onCallUpNxt(freshWrestler)
                    selectedWrestler = null
                },
                onAssignToNxt = {
                    onAssignToNxt(freshWrestler)
                    selectedWrestler = null
                },
                onEditInDatabase = {
                    selectedWrestler = null
                    onEditWrestlerInDatabase(freshWrestler)
                }
            )
        }
    }

    val effectiveSave = promotionSave ?: PromotionSave(
        shortName = promotionShortName,
        week = currentWeek,
        cash = promotionCash,
        prestige = 80L
    )

    negotiatingWrestler?.let { targetWrestler ->
        val freshTarget = wrestlers.firstOrNull { it.id == targetWrestler.id } ?: targetWrestler
        ExtendContractNegotiationDialog(
            wrestler = freshTarget,
            save = effectiveSave,
            rivals = rivals,
            roster = wrestlers,
            isBusy = isBusy,
            onDismiss = { negotiatingWrestler = null },
            onSubmitOffer = { extraWeeks, offeredSalary, signingBonus, promisedPush, onResult ->
                onExtendWrittenContract(freshTarget, extraWeeks, offeredSalary, signingBonus, promisedPush, onResult)
            }
        )
    }

    negotiatingTarget?.let { target ->
        PreSignTargetNegotiationDialog(
            target = target,
            save = effectiveSave,
            rivals = rivals,
            isBusy = isBusy,
            onDismiss = { negotiatingTarget = null },
            onSubmitOffer = { contractType, termWeeks, offeredSalary, signingBonus, promisedPush, onResult ->
                onPreSignTarget(target, contractType, termWeeks, offeredSalary, signingBonus, promisedPush, onResult)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WrestlerListCard(
    wrestler: Wrestler,
    currentWeek: Long,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("wrestler_card_${wrestler.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = wrestler.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    DispositionBadge(wrestler.dispositionEnum)
                }
                Text(
                    text = "\"${wrestler.nickname}\" • ${wrestler.pushEnum.label} • ${wrestler.divisionEnum.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TagPill("OVR ${wrestler.overallPower}", ArenaElevated, ChampionshipGold)
                    TagPill("STAM ${wrestler.stamina}%", ArenaElevated, if (wrestler.stamina < 60) RingCrimsonLight else RingEmerald)
                    TagPill("MORALE ${wrestler.morale}", ArenaElevated, ratingColor(wrestler.morale.toInt()))
                    TagPill(
                        text = if (wrestler.isWrittenContract) "WRITTEN" else "VERBAL",
                        containerColor = ArenaElevated,
                        contentColor = if (wrestler.isWrittenContract) RingEmerald else FaceCyan
                    )
                    if (wrestler.releaseRequested) {
                        TagPill(
                            text = "RELEASE REQUESTED",
                            containerColor = RingCrimsonContainer,
                            contentColor = WarningAmber
                        )
                    }
                    if (wrestler.isInjured) {
                        val injDetail = if (wrestler.injuryName.isNotBlank()) " • ${wrestler.injuryName}" else ""
                        TagPill(
                            text = "INJURED ${wrestler.injuryWeeksRemaining}w$injDetail",
                            containerColor = RingCrimsonContainer,
                            contentColor = RingCrimsonLight
                        )
                    }
                    if (wrestler.isActiveRoster && wrestler.isWrittenContract && wrestler.contractExpiryWeek > 0L) {
                        val inWindow = wrestler.isInNegotiationWindow(currentWeek)
                        val expSuffix = when {
                            wrestler.isInjured -> " • FROZEN"
                            inWindow -> " • OPEN"
                            else -> ""
                        }
                        TagPill(
                            text = "EXP WK ${wrestler.contractExpiryWeek}$expSuffix",
                            containerColor = ArenaElevated,
                            contentColor = if (inWindow) WarningAmber else TextSecondary
                        )
                    }
                    if (wrestler.isPartnerTalent) {
                        val dealLabel = if (wrestler.isDualContractPartner) "Dual" else "Per-App"
                        TagPill(
                            text = "${wrestler.partnerPromotion} • $dealLabel",
                            containerColor = ArenaElevated,
                            contentColor = FaceCyan
                        )
                    }
                    TagPill(wrestler.backstageVibeLabel, vibeContainerColor(wrestler.backstageVibeLabel), vibeTextColor(wrestler.backstageVibeLabel))
                    TagPill("Wear: ${wrestler.fatigueAlertLabel}", ArenaElevated, wearTextColor(wrestler.fatigueAlertLabel))
                    if (wrestler.isNxtTalent) {
                        TagPill("NXT • Call Up Ready", ArenaElevated, WarningAmber)
                    }
                    if (wrestler.weeklyMerchSales > 0L) {
                        TagPill("Merch ${formatCurrency(wrestler.weeklyMerchSales)}/wk", ArenaElevated, RingEmerald)
                    }
                    if (wrestler.tagPartnerName.isNotBlank()) {
                        TagPill("Tag: ${wrestler.tagPartnerName}", ArenaElevated, FaceCyan)
                    }
                    val payUnit = if (wrestler.isWrittenContract) "wk" else "app"
                    TagPill("${wrestler.wins}-${wrestler.losses} • ${formatCurrency(wrestler.salary)}/$payUnit", ArenaElevated, TextMuted)
                }
            }
            ScoreBadge(score = wrestler.overness.toInt(), label = "")
        }
    }
}

private fun vibeContainerColor(vibe: String): Color = when (vibe) {
    "Volatile", "Unhappy" -> RingCrimsonContainer
    else -> ArenaElevated
}

private fun vibeTextColor(vibe: String): Color = when (vibe) {
    "Locker Room Leader" -> RingEmerald
    "Volatile", "Unhappy" -> RingCrimsonLight
    "Ego-Driven" -> WarningAmber
    else -> TextSecondary
}

private fun wearTextColor(wear: String): Color = when (wear) {
    "Burned Out" -> RingCrimsonLight
    "Heavy Wear" -> WarningAmber
    "Active" -> FaceCyan
    else -> RingEmerald
}
