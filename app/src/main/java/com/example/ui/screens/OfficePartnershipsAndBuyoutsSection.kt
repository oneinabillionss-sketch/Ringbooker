package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ModernRosters
import com.example.model.GameDifficulty
import com.example.model.PromotionSave
import com.example.model.RivalPromotion
import com.example.model.Wrestler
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
import com.example.ui.theme.WarningAmber
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RivalsAiPanel(
    save: PromotionSave,
    rivals: List<RivalPromotion>,
    isBusy: Boolean,
    onUpdateRivalAggressiveness: (String, Long) -> Unit,
    onSetAllRivalsAggressiveness: (Long) -> Unit,
    onUpdateDifficulty: (GameDifficulty) -> Unit = {},
    onAcceptBuyout: (RivalPromotion) -> Unit,
    onDeclineBuyout: (RivalPromotion) -> Unit
) {
    val buyoutOffers = remember(rivals, save.shortName) {
        rivals.filter { it.isBuyoutOfferFor(save.shortName) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (buyoutOffers.isNotEmpty()) {
            buyoutOffers.forEach { offer ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ChampionshipGold, MaterialTheme.shapes.medium)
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
                            Text(
                                text = "BUYOUT APPROACH • ${offer.shortName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampionshipGold
                            )
                            TagPill("ASKING ${formatCurrency(offer.buyoutAskingPrice)}", ArenaElevated, WarningAmber)
                        }
                        Text(
                            text = "${offer.name} is financially distressed (Cash ${formatCurrency(offer.cash)}, ${offer.consecutiveLossWeeks} loss wks) and approached ${save.shortName} about an acquisition buyout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onDeclineBuyout(offer) },
                                enabled = !isBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("decline_buyout_${offer.presetId}")
                            ) {
                                Text("Decline", color = RingCrimsonLight)
                            }
                            Button(
                                onClick = { onAcceptBuyout(offer) },
                                enabled = !isBusy && save.cash >= offer.buyoutAskingPrice,
                                colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(48.dp)
                                    .testTag("accept_buyout_${offer.presetId}")
                            ) {
                                Text(
                                    text = if (save.cash >= offer.buyoutAskingPrice) "Buy Out & Absorb Stars" else "Need ${formatCurrency(offer.buyoutAskingPrice)}",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        val activeDiff = save.difficultyEnum
        val activeDiffTint = when (activeDiff) {
            GameDifficulty.BEGINNER -> RingEmerald
            GameDifficulty.EASY -> FaceCyan
            GameDifficulty.INTERMEDIATE -> ChampionshipGold
            GameDifficulty.EXPERT -> WarningAmber
            GameDifficulty.DIABOLICAL -> RingCrimsonLight
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = ArenaCard),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, activeDiffTint.copy(alpha = 0.55f), MaterialTheme.shapes.medium)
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
                    Text(
                        text = "GAME DIFFICULTY",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampionshipGold
                    )
                    TagPill("${activeDiff.label} (${activeDiff.badge})", ArenaElevated, activeDiffTint)
                }
                Text(
                    text = activeDiff.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                Text(
                    text = "TV Bar +${activeDiff.expectedRatingOffset}% • Gate ${(activeDiff.revenueMultiplier * 100).roundToInt()}% • Overhead ${(activeDiff.overheadMultiplier * 100).roundToInt()}% • Injury ${activeDiff.injuryMultiplier}x • Poach ${activeDiff.poachChancePercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = FaceCyan
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameDifficulty.entries.forEach { tier ->
                        FilterChip(
                            selected = activeDiff == tier,
                            onClick = { if (!isBusy && activeDiff != tier) onUpdateDifficulty(tier) },
                            enabled = !isBusy,
                            label = { Text(if (tier == GameDifficulty.BEGINNER) "Beginner (Current AI)" else tier.label) },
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
                                .testTag("office_difficulty_${tier.name}")
                        )
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = ArenaCard),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Public, contentDescription = null, tint = ChampionshipGold)
                    Text("AI-RUN PROMOTIONS (${rivals.size})", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                }
                Text(
                    text = "Every non-selected promotion is run by the AI: simulating shows, tracking weekly revenue & expenses, pitching WWE/AEW buyouts if distressed, or declaring bankruptcy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All Passive (25%)" to 25L, "Balanced (65%)" to 65L, "Cutthroat (92%)" to 92L).forEach { (label, level) ->
                        OutlinedButton(
                            onClick = { onSetAllRivalsAggressiveness(level) },
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        rivals.forEach { rival ->
            var sliderValue by remember(rival.id, rival.aggressiveness) {
                mutableFloatStateOf(rival.aggressiveness.toFloat())
            }
            val statusColor = when {
                rival.isBankrupt -> RingCrimsonLight
                rival.isAcquired -> FaceCyan
                rival.isForSale || rival.financialStatus == "STRUGGLING" -> WarningAmber
                else -> RingEmerald
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (rival.isForSale) WarningAmber.copy(alpha = 0.65f) else ArenaOutline,
                        MaterialTheme.shapes.medium
                    )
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rival.shortName} • ${rival.name}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "Prestige ${rival.prestige} • TV ${rival.tvRating} • Cash ${formatCurrency(rival.cash)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = FaceCyan
                            )
                        }
                        TagPill(
                            text = rival.financialStatusLabel,
                            containerColor = if (rival.isBankrupt) RingCrimsonContainer else ArenaElevated,
                            contentColor = statusColor
                        )
                    }
                    if (rival.isOperational) {
                        val netColor = if (rival.lastNetProfit >= 0L) RingEmerald else RingCrimsonLight
                        val sign = if (rival.lastNetProfit >= 0L) "+" else ""
                        Text(
                            text = "Rev ${formatCurrency(rival.weeklyRevenue)} • Exp ${formatCurrency(rival.weeklyExpenses)} • Net $sign${formatCurrency(rival.lastNetProfit)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = netColor
                        )
                    }
                    if (rival.recentHeadline.isNotBlank()) {
                        Text(rival.recentHeadline, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    if (rival.isOperational) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Aggressiveness: ${sliderValue.roundToInt()}% (${rival.aggressivenessLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (sliderValue >= 75f) RingCrimsonLight else ChampionshipGold
                            )
                            if (rival.partneredWithAew) {
                                TagPill("AEW Partner", ArenaElevated, FaceCyan)
                            }
                        }
                        Slider(
                            value = sliderValue,
                            onValueChange = { sliderValue = it },
                            onValueChangeFinished = {
                                onUpdateRivalAggressiveness(rival.id, sliderValue.roundToInt().toLong())
                            },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = ChampionshipGold,
                                activeTrackColor = RingCrimson
                            ),
                            modifier = Modifier.testTag("rival_aggr_${rival.presetId}")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartnershipsPanel(
    save: PromotionSave,
    wrestlers: List<Wrestler>,
    rivals: List<RivalPromotion>,
    isBusy: Boolean,
    onTogglePartnership: (RivalPromotion, Boolean) -> Unit,
    onSignPartnerTalent: (RivalPromotion, Wrestler, String) -> Unit,
    onSendAewTalent: (RivalPromotion, Wrestler) -> Unit
) {
    val isAew = save.shortName.equals("AEW", ignoreCase = true)
    var browsingPartner by remember { mutableStateOf<RivalPromotion?>(null) }
    var loaningToPartner by remember { mutableStateOf<RivalPromotion?>(null) }

    val partnerStarsOnRoster = remember(wrestlers) {
        wrestlers.filter { it.isActiveRoster && it.isPartnerTalent }
    }
    val eligiblePromotions = remember(rivals) {
        rivals.filter { it.shortName !in setOf("WWE", "NXT") && it.isOperational }
            .sortedWith(compareByDescending<RivalPromotion> { it.partneredWithAew }.thenByDescending { it.prestige })
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ArenaCard),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, FaceCyan.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Handshake, contentDescription = null, tint = FaceCyan)
                    Text("FORBIDDEN DOOR PARTNERSHIPS", style = MaterialTheme.typography.labelLarge, color = FaceCyan)
                }
                Text(
                    text = if (isAew) {
                        "Form alliances with global promotions to bring in partner stars on Per-Appearance fees (paid only when booked) or Dual Contracts (60% split payroll), or loan AEW stars abroad."
                    } else {
                        "Forbidden Door cross-promotion alliances are an AEW specialty. View active global AEW partnerships below."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        if (isAew && partnerStarsOnRoster.isNotEmpty()) {
            Text("ACTIVE PARTNER TALENT ON ROSTER (${partnerStarsOnRoster.size})", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
            partnerStarsOnRoster.forEach { star ->
                Surface(
                    color = ArenaCard,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(star.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = "From ${star.partnerPromotion} • ${if (star.isDualContractPartner) "Dual Contract (60% split)" else "Per-Appearance"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = FaceCyan
                            )
                        }
                        TagPill("OVR ${star.overness}", ArenaElevated, ChampionshipGold)
                    }
                }
            }
        }

        eligiblePromotions.forEach { rival ->
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (rival.partneredWithAew) RingEmerald.copy(alpha = 0.6f) else ArenaOutline,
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
                            Text("${rival.shortName} • ${rival.name}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Prestige ${rival.prestige} • TV ${rival.tvRating}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        TagPill(
                            text = if (rival.partneredWithAew) "ALLIANCE ACTIVE" else "OPEN",
                            containerColor = ArenaElevated,
                            contentColor = if (rival.partneredWithAew) RingEmerald else TextMuted
                        )
                    }

                    if (isAew) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onTogglePartnership(rival, !rival.partneredWithAew) },
                                enabled = !isBusy,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("toggle_partner_${rival.presetId}")
                            ) {
                                Text(
                                    text = if (rival.partneredWithAew) "End Alliance" else "Form Alliance",
                                    color = if (rival.partneredWithAew) RingCrimsonLight else RingEmerald
                                )
                            }
                            if (rival.partneredWithAew) {
                                Button(
                                    onClick = { browsingPartner = rival },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("browse_partner_${rival.presetId}")
                                ) {
                                    Text("Bring In Stars", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { loaningToPartner = rival },
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("loan_to_${rival.presetId}")
                                ) {
                                    Text("Send AEW Star", color = FaceCyan)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    browsingPartner?.let { partner ->
        val partnerPool = remember(partner.presetId) {
            ModernRosters.rosterForPreset(partner.presetId)
                .sortedByDescending { it.overness }
                .take(18)
        }
        val activeNames = remember(wrestlers) {
            wrestlers.filter { it.isActiveRoster }.map { it.name.lowercase() }.toSet()
        }
        AlertDialog(
            onDismissRequest = { browsingPartner = null },
            containerColor = ArenaCard,
            title = {
                Text("${partner.shortName} TALENT EXCHANGE", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Per-Appearance: $0 upfront, paid 115% per show only when booked. Dual Contract: 60% shared weekly payroll + exclusive dual status.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    HorizontalDivider(color = ArenaOutline)
                    partnerPool.forEach { star ->
                        val alreadyHere = star.name.lowercase() in activeNames
                        Surface(
                            color = ArenaElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${star.name} (${star.divisionEnum.label})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("OVR ${star.overness}", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                                }
                                if (alreadyHere) {
                                    Text("Already active on AEW roster", style = MaterialTheme.typography.bodySmall, color = RingEmerald)
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                onSignPartnerTalent(partner, star, "PER_APPEARANCE")
                                                browsingPartner = null
                                            },
                                            modifier = Modifier.weight(1f).height(44.dp)
                                        ) {
                                            Text("Per-App", maxLines = 1)
                                        }
                                        val dualFee = ((star.salary * 60L) / 100L).coerceAtLeast(4_000L)
                                        Button(
                                            onClick = {
                                                onSignPartnerTalent(partner, star, "DUAL_CONTRACT")
                                                browsingPartner = null
                                            },
                                            enabled = save.cash >= dualFee,
                                            colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                                            modifier = Modifier.weight(1f).height(44.dp)
                                        ) {
                                            Text("Dual ${formatCurrency(dualFee)}", maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { browsingPartner = null }) { Text("Close") }
            }
        )
    }

    loaningToPartner?.let { partner ->
        val eligibleAew = remember(wrestlers) {
            wrestlers.filter { it.canCompeteOnShow && !it.isPartnerTalent }
                .sortedByDescending { it.overness }
                .take(18)
        }
        AlertDialog(
            onDismissRequest = { loaningToPartner = null },
            containerColor = ArenaCard,
            title = {
                Text("SEND AEW TALENT TO ${partner.shortName}", style = MaterialTheme.typography.titleLarge, color = FaceCyan)
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Loan an AEW star to headline a ${partner.shortName} event for an appearance fee, +1 Overness, and +4 Morale.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    eligibleAew.forEach { star ->
                        val feeEstimate = ((star.overness * 550L) + 10_000L).coerceIn(15_000L, 75_000L)
                        Surface(
                            color = ArenaElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(star.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("OVR ${star.overness} • Fee +${formatCurrency(feeEstimate)}", style = MaterialTheme.typography.bodySmall, color = RingEmerald)
                                }
                                Button(
                                    onClick = {
                                        onSendAewTalent(partner, star)
                                        loaningToPartner = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Text("Send")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { loaningToPartner = null }) { Text("Close") }
            }
        )
    }
}
