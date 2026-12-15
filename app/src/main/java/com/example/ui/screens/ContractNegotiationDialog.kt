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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.engine.ContractDecisionOutcome
import com.example.engine.ContractNegotiationEngine
import com.example.model.ContractType
import com.example.model.ExpiringContractTarget
import com.example.model.PromotionSave
import com.example.model.PushLevel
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
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExtendContractNegotiationDialog(
    wrestler: Wrestler,
    save: PromotionSave,
    rivals: List<RivalPromotion>,
    roster: List<Wrestler>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmitOffer: (
        extraWeeks: Long,
        offeredSalary: Long,
        signingBonus: Long,
        promisedPush: PushLevel,
        onResult: (ContractDecisionOutcome) -> Unit
    ) -> Unit
) {
    val competingOffers = remember(wrestler.id, save.id, rivals) {
        ContractNegotiationEngine.generateCompetingOffers(
            wrestler = wrestler,
            save = save,
            rivals = rivals
        )
    }
    val baseSalary = wrestler.salary.coerceAtLeast(3_000L)
    val maxSalary = maxOf(
        (baseSalary * 1.85).roundToLong(),
        (competingOffers.maxOfOrNull { it.offeredWeeklySalary } ?: baseSalary) + 10_000L
    )
    val minSalary = (baseSalary * 0.85).roundToLong().coerceAtLeast(2_000L)

    var termWeeks by remember { mutableLongStateOf(48L) }
    var salarySlider by remember { mutableFloatStateOf(baseSalary.toFloat()) }
    var bonusMultiplier by remember { mutableLongStateOf(2L) }
    var promisedPush by remember { mutableStateOf(wrestler.pushEnum) }
    var latestOutcome by remember { mutableStateOf<ContractDecisionOutcome?>(null) }

    val offeredSalary = (((salarySlider / 500f).roundToLong()) * 500L).coerceIn(minSalary, maxSalary)
    val signingBonus = (offeredSalary * bonusMultiplier).coerceAtLeast(0L)

    val previewOutcome = remember(
        wrestler.id,
        save.week,
        offeredSalary,
        signingBonus,
        promisedPush,
        termWeeks,
        competingOffers
    ) {
        ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = wrestler,
            save = save,
            roster = roster,
            competingOffers = competingOffers,
            offeredWeeklySalary = offeredSalary,
            offeredSigningBonus = signingBonus,
            promisedPush = promisedPush,
            termWeeks = termWeeks
        )
    }

    val moraleColor = when {
        wrestler.morale >= 75L -> RingEmerald
        wrestler.morale >= 55L -> WarningAmber
        else -> RingCrimsonLight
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONTRACT EXTENSION TALKS",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGold
                        )
                        Text(
                            text = wrestler.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Expires Week ${wrestler.contractExpiryWeek} (${wrestler.weeksUntilExpiry(save.week)} wks left) • Current ${formatCurrency(wrestler.salary)}/wk",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber
                        )
                    }
                    TagPill(
                        text = "${wrestler.overallPower} OVR",
                        containerColor = ArenaElevated,
                        contentColor = ChampionshipGold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Morale primary factor card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, moraleColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "MAIN DECISION FACTOR: MORALE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = moraleColor
                                )
                                Text(
                                    text = "${wrestler.morale} / 100",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = moraleColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (wrestler.morale / 100f).coerceIn(0f, 1f) },
                                color = moraleColor,
                                trackColor = ArenaCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            )
                            Text(
                                text = when {
                                    wrestler.morale >= 78L -> "Happy backstage — wants to stay if your offer stays competitive."
                                    wrestler.morale >= 58L -> "On the fence — weigh rival promotion bids carefully."
                                    else -> "Unhappy flight risk — boost morale with Rest/Bonus or beat rival bids!"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    // Competing Promotion Offers
                    Text(
                        text = "COMPETING PROMOTION OFFERS (${competingOffers.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = FaceCyan
                    )
                    if (competingOffers.isEmpty()) {
                        Text(
                            text = "No competing promotion bids reported right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    } else {
                        competingOffers.forEach { offer ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
                                    .testTag("competing_offer_${offer.promotionShortName}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${offer.promotionName} (${offer.contractType.label})",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${formatCurrency(offer.offeredWeeklySalary)}/wk • ${formatCurrency(offer.offeredSigningBonus)} bonus",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarningAmber
                                        )
                                        Text(
                                            text = offer.pitchSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    TagPill(
                                        text = "PRESTIGE ${offer.promotionPrestige}",
                                        containerColor = ArenaCard,
                                        contentColor = FaceCyan
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = ArenaOutline)

                    // Your Offer Package
                    Text("YOUR EXTENSION PACKAGE", style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)

                    Text("Contract Length", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(24L, 48L, 72L, 96L).forEach { wks ->
                            FilterChip(
                                selected = termWeeks == wks,
                                onClick = { termWeeks = wks; latestOutcome = null },
                                label = { Text("+$wks Wks") },
                                modifier = Modifier.testTag("extend_term_${wks}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Weekly Guarantee", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text(
                            text = "${formatCurrency(offeredSalary)}/wk",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold
                        )
                    }
                    Slider(
                        value = salarySlider.coerceIn(minSalary.toFloat(), maxSalary.toFloat()),
                        onValueChange = { salarySlider = it; latestOutcome = null },
                        valueRange = minSalary.toFloat()..maxSalary.toFloat().coerceAtLeast(minSalary.toFloat() + 500f),
                        colors = SliderDefaults.colors(
                            thumbColor = ChampionshipGold,
                            activeTrackColor = ChampionshipGold,
                            inactiveTrackColor = ArenaElevated
                        ),
                        modifier = Modifier.testTag("extend_salary_slider")
                    )

                    Text("Signing Bonus", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0L to "No Bonus", 1L to "1x", 2L to "2x", 3L to "3x").forEach { (mult, lbl) ->
                            val fee = offeredSalary * mult
                            FilterChip(
                                selected = bonusMultiplier == mult,
                                onClick = { bonusMultiplier = mult; latestOutcome = null },
                                label = { Text("$lbl (${formatCurrency(fee)})") },
                                modifier = Modifier.testTag("extend_bonus_${mult}x")
                            )
                        }
                    }

                    Text("Promised Card Position", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PushLevel.entries.forEach { push ->
                            FilterChip(
                                selected = promisedPush == push,
                                onClick = { promisedPush = push; latestOutcome = null },
                                label = { Text(push.label) },
                                modifier = Modifier.testTag("extend_push_${push.name.lowercase()}")
                            )
                        }
                    }

                    // Agent / Scout Negotiation Read
                    val readColor = when {
                        previewOutcome.playerScore >= previewOutcome.rivalThreshold + 8 -> RingEmerald
                        previewOutcome.playerScore >= previewOutcome.rivalThreshold -> WarningAmber
                        else -> RingCrimsonLight
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, readColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = when {
                                    previewOutcome.playerScore >= previewOutcome.rivalThreshold + 8 -> "SCOUT READ: STRONG FAVORITE TO RE-SIGN"
                                    previewOutcome.playerScore >= previewOutcome.rivalThreshold -> "SCOUT READ: COMPETITIVE — CLOSE CALL"
                                    else -> "SCOUT READ: RIVAL OFFER CURRENTLY LEADS"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = readColor
                            )
                            previewOutcome.breakdownNotes.forEach { note ->
                                Text("• $note", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }

                    latestOutcome?.let { outcome ->
                        if (!outcome.accepted) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, RingCrimsonLight, RoundedCornerShape(10.dp))
                            ) {
                                Text(
                                    text = outcome.headline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RingCrimsonLight,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                val hasCash = save.cash >= signingBonus
                if (!hasCash) {
                    Text(
                        text = "Insufficient promotion cash (${formatCurrency(save.cash)}) for ${formatCurrency(signingBonus)} bonus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RingCrimsonLight
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                        Text("Close")
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            onSubmitOffer(termWeeks, offeredSalary, signingBonus, promisedPush) { result ->
                                latestOutcome = result
                                if (result.accepted) onDismiss()
                            }
                        },
                        enabled = !isBusy && hasCash,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("submit_extension_offer_button")
                    ) {
                        Text(
                            text = if (signingBonus > 0L) "Offer Extension (${formatCurrency(signingBonus)})" else "Offer Extension",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreSignTargetNegotiationDialog(
    target: ExpiringContractTarget,
    save: PromotionSave,
    rivals: List<RivalPromotion>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmitOffer: (
        contractType: ContractType,
        termWeeks: Long,
        offeredSalary: Long,
        signingBonus: Long,
        promisedPush: PushLevel,
        onResult: (ContractDecisionOutcome) -> Unit
    ) -> Unit
) {
    val baseSalary = target.salary.coerceAtLeast(3_000L)
    val minSalary = (baseSalary * 0.90).roundToLong().coerceAtLeast(2_000L)
    val maxSalary = (baseSalary * 1.90).roundToLong()

    var contractType by remember {
        mutableStateOf(
            if (save.supportsWrittenContracts || target.requiresWrittenDealInPrinciple) ContractType.WRITTEN
            else ContractType.VERBAL
        )
    }
    var termWeeks by remember { mutableLongStateOf(48L) }
    var salarySlider by remember { mutableFloatStateOf((baseSalary * 1.15f)) }
    var bonusMultiplier by remember { mutableLongStateOf(if (save.supportsWrittenContracts || target.requiresWrittenDealInPrinciple) 2L else 1L) }
    var promisedPush by remember { mutableStateOf(PushLevel.fromRaw(target.push)) }
    var latestOutcome by remember { mutableStateOf<ContractDecisionOutcome?>(null) }

    val offeredSalary = (((salarySlider / 500f).roundToLong()) * 500L).coerceIn(minSalary, maxSalary)
    val signingBonus = (offeredSalary * bonusMultiplier).coerceAtLeast(0L)

    val previewOutcome = remember(
        target.id,
        save.week,
        contractType,
        termWeeks,
        offeredSalary,
        signingBonus,
        promisedPush
    ) {
        ContractNegotiationEngine.evaluateRivalTargetOffer(
            target = target,
            save = save,
            rivals = rivals,
            offeredContractType = contractType,
            offeredWeeklySalary = offeredSalary,
            offeredSigningBonus = signingBonus,
            promisedPush = promisedPush,
            termWeeks = termWeeks
        )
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
                .heightIn(max = 680.dp)
                .border(1.dp, RingEmerald.copy(alpha = 0.55f), MaterialTheme.shapes.large)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (target.isNonCompeteNotice) "90-DAY NON-COMPETE • DEAL IN PRINCIPLE" else "FREE-WINDOW TALENT NEGOTIATION",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (target.isNonCompeteNotice) WarningAmber else RingEmerald
                )
                Text(target.name, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(
                    text = if (target.isNonCompeteNotice) {
                        "Released by ${target.currentPromotion} • 90-day clause ends Wk ${target.expiryWeek} (${target.weeksRemaining(save.week)} wks left) • Current ${formatCurrency(target.salary)}/wk"
                    } else {
                        "${target.currentPromotion} • Expires Wk ${target.expiryWeek} • Current ${formatCurrency(target.salary)}/wk"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = WarningAmber
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (target.isNonCompeteNotice) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, RingCrimsonLight.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = "${target.name} is serving a mandatory 90-day notice after being released by ${target.currentPromotion}. They cannot appear for any promotion until Week ${target.expiryWeek + 1}, and can only sign a Written deal in principle now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("CURRENT ${target.currentPromotion} MORALE", style = MaterialTheme.typography.labelMedium, color = FaceCyan)
                                Text("${target.morale} / 100", style = MaterialTheme.typography.labelLarge, color = FaceCyan)
                            }
                            LinearProgressIndicator(
                                progress = { (target.morale / 100f).coerceIn(0f, 1f) },
                                color = FaceCyan,
                                trackColor = ArenaCard,
                                modifier = Modifier.fillMaxWidth().height(8.dp)
                            )
                        }
                    }

                    if (target.requiresWrittenDealInPrinciple) {
                        Text("Contract Type (Locked by 90-Day Clause)", style = MaterialTheme.typography.labelMedium, color = WarningAmber)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = true,
                                onClick = {},
                                label = { Text("Written Deal in Principle") }
                            )
                        }
                        if (!save.supportsWrittenContracts) {
                            Text(
                                text = "Your promotion only offers Verbal deals; only WWE/NXT & AEW can sign Written deals in principle during 90-day non-competes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RingCrimsonLight
                            )
                        }
                    } else if (save.supportsWrittenContracts) {
                        Text("Contract Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = contractType == ContractType.WRITTEN,
                                onClick = { contractType = ContractType.WRITTEN; latestOutcome = null },
                                label = { Text("Written") }
                            )
                            FilterChip(
                                selected = contractType == ContractType.VERBAL,
                                onClick = { contractType = ContractType.VERBAL; latestOutcome = null },
                                label = { Text("Verbal") }
                            )
                        }
                    }

                    if (contractType == ContractType.WRITTEN) {
                        Text("Contract Term", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(24L, 48L, 72L).forEach { wks ->
                                FilterChip(
                                    selected = termWeeks == wks,
                                    onClick = { termWeeks = wks; latestOutcome = null },
                                    label = { Text("$wks Wks") }
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Offered Pay", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text("${formatCurrency(offeredSalary)}/wk", style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)
                    }
                    Slider(
                        value = salarySlider.coerceIn(minSalary.toFloat(), maxSalary.toFloat()),
                        onValueChange = { salarySlider = it; latestOutcome = null },
                        valueRange = minSalary.toFloat()..maxSalary.toFloat().coerceAtLeast(minSalary.toFloat() + 500f),
                        colors = SliderDefaults.colors(
                            thumbColor = RingEmerald,
                            activeTrackColor = RingEmerald,
                            inactiveTrackColor = ArenaElevated
                        )
                    )

                    Text("Signing Bonus", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0L to "No Bonus", 1L to "1x", 2L to "2x", 3L to "3x").forEach { (mult, lbl) ->
                            val fee = offeredSalary * mult
                            FilterChip(
                                selected = bonusMultiplier == mult,
                                onClick = { bonusMultiplier = mult; latestOutcome = null },
                                label = { Text("$lbl (${formatCurrency(fee)})") }
                            )
                        }
                    }

                    Text("Promised Card Position", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PushLevel.entries.forEach { push ->
                            FilterChip(
                                selected = promisedPush == push,
                                onClick = { promisedPush = push; latestOutcome = null },
                                label = { Text(push.label) }
                            )
                        }
                    }

                    val readColor = if (previewOutcome.accepted) RingEmerald else RingCrimsonLight
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, readColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (previewOutcome.accepted) "SCOUT READ: LIKELY TO JUMP SHIP" else "SCOUT READ: NEEDS SWEETER OFFER",
                                style = MaterialTheme.typography.labelMedium,
                                color = readColor
                            )
                            previewOutcome.breakdownNotes.forEach { note ->
                                Text("• $note", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }

                    latestOutcome?.let { outcome ->
                        if (!outcome.accepted) {
                            Text(
                                text = outcome.headline,
                                style = MaterialTheme.typography.bodySmall,
                                color = RingCrimsonLight
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                val hasCash = save.cash >= signingBonus
                val writtenAllowed = !target.requiresWrittenDealInPrinciple || save.supportsWrittenContracts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                        Text("Close")
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            onSubmitOffer(contractType, termWeeks, offeredSalary, signingBonus, promisedPush) { res ->
                                latestOutcome = res
                                if (res.accepted) onDismiss()
                            }
                        },
                        enabled = !isBusy && hasCash && writtenAllowed,
                        colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("submit_presign_offer_button")
                    ) {
                        Text(
                            text = if (target.isNonCompeteNotice) {
                                "Sign Written in Principle (${formatCurrency(signingBonus)})"
                            } else {
                                "Submit Pre-Sign (${formatCurrency(signingBonus)})"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
