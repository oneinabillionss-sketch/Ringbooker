package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ContractType
import com.example.model.ExpiringContractTarget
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

fun LazyListScope.expiringContractsContent(
    currentWeek: Long,
    promotionCash: Long,
    supportsWrittenContracts: Boolean,
    ownWrittenExpiring: List<Wrestler>,
    rivalTargets: List<ExpiringContractTarget>,
    onSelectWrestler: (Wrestler) -> Unit,
    onExtendWrittenContract: (Wrestler, Long) -> Unit,
    onPreSignTarget: (ExpiringContractTarget, ContractType) -> Unit
) {
    item {
        Card(
            colors = CardDefaults.cardColors(containerColor = ArenaElevated),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ChampionshipGold.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "WRITTEN CONTRACT EXPIRATIONS & 3-MONTH NEGOTIATION WINDOW",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampionshipGold
                )
                Text(
                    text = "Written contracts are exclusive until 12 weeks (3 months) before expiration. Inside that final 3-month window, stars can negotiate & sign pre-deals with any promotion.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }

    if (ownWrittenExpiring.isNotEmpty()) {
        item {
            Text(
                text = "YOUR WRITTEN CONTRACTS (${ownWrittenExpiring.size})",
                style = MaterialTheme.typography.titleSmall,
                color = ChampionshipGold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        items(ownWrittenExpiring, key = { "own_${it.id}" }) { w ->
            val inWindow = w.isInNegotiationWindow(currentWeek)
            val weeksLeft = w.weeksUntilExpiry(currentWeek)
            val fee24 = (w.salary * 1L).coerceAtLeast(10_000L)
            val fee48 = (w.salary * 2L).coerceAtLeast(10_000L)
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (inWindow) WarningAmber else ArenaOutline, MaterialTheme.shapes.medium)
                    .clickable { onSelectWrestler(w) }
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(w.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = "${formatCurrency(w.salary)}/wk • Expires Week ${w.contractExpiryWeek} ($weeksLeft wks left)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (inWindow) WarningAmber else TextSecondary
                            )
                        }
                        TagPill(
                            text = if (inWindow) "OPEN TO RIVALS" else "LOCKED",
                            containerColor = ArenaElevated,
                            contentColor = if (inWindow) RingCrimsonLight else RingEmerald
                        )
                    }
                    if (supportsWrittenContracts) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onExtendWrittenContract(w, 24L) },
                                enabled = promotionCash >= fee24,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("+24 Wks (${formatCurrency(fee24)})", maxLines = 1)
                            }
                            Button(
                                onClick = { onExtendWrittenContract(w, 48L) },
                                enabled = promotionCash >= fee48,
                                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("+48 Wks (${formatCurrency(fee48)})", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    item {
        Text(
            text = "RIVAL WWE & AEW WRITTEN DEALS (${rivalTargets.size})",
            style = MaterialTheme.typography.titleSmall,
            color = FaceCyan,
            modifier = Modifier.padding(top = 6.dp)
        )
    }

    if (rivalTargets.isEmpty()) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No rival written contract targets tracked right now.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    } else {
        items(rivalTargets, key = { it.id }) { target ->
            val canPoach = target.canNegotiate(currentWeek)
            val writtenBonus = target.salary * 2L
            val verbalBonus = target.salary
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        when {
                            target.status == "PRE_SIGNED" -> RingEmerald
                            canPoach -> ChampionshipGold.copy(alpha = 0.7f)
                            else -> ArenaOutline
                        },
                        MaterialTheme.shapes.medium
                    )
                    .testTag("expiring_target_${target.id}")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(target.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = "${target.currentPromotion} • OVR ${target.overness} • ${formatCurrency(target.salary)}/wk",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        TagPill(
                            text = when {
                                target.status == "PRE_SIGNED" -> "PRE-SIGNED"
                                target.status == "JOINED_PLAYER" -> "ON ROSTER"
                                canPoach -> "OPEN 3-MO WINDOW"
                                else -> "EXP WK ${target.expiryWeek}"
                            },
                            containerColor = ArenaElevated,
                            contentColor = when {
                                target.status == "PRE_SIGNED" || target.status == "JOINED_PLAYER" -> RingEmerald
                                canPoach -> WarningAmber
                                else -> TextMuted
                            }
                        )
                    }

                    when {
                        target.status == "PRE_SIGNED" -> {
                            Text(
                                text = "Signed ${target.offeredContractType} pre-deal — debuts right after Week ${target.expiryWeek}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RingEmerald
                            )
                        }
                        target.status == "JOINED_PLAYER" -> {
                            Text(
                                text = "Contract expired and talent is now active on your roster.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RingEmerald
                            )
                        }
                        canPoach -> {
                            Text(
                                text = "Expires Week ${target.expiryWeek} (${target.weeksRemaining(currentWeek)} wks left) — free to negotiate with anyone now!",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarningAmber
                            )
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (supportsWrittenContracts) {
                                    Button(
                                        onClick = { onPreSignTarget(target, ContractType.WRITTEN) },
                                        enabled = promotionCash >= writtenBonus,
                                        colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                                        modifier = Modifier.height(48.dp).testTag("presign_written_${target.id}")
                                    ) {
                                        Text("Pre-Sign Written (${formatCurrency(writtenBonus)})", fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onPreSignTarget(target, ContractType.VERBAL) },
                                    enabled = promotionCash >= verbalBonus,
                                    modifier = Modifier.height(48.dp).testTag("presign_verbal_${target.id}")
                                ) {
                                    Text("Pre-Sign Verbal (${formatCurrency(verbalBonus)})")
                                }
                            }
                        }
                        else -> {
                            Text(
                                text = "Exclusive to ${target.currentPromotion} until Week ${target.expiryWeek - 12} (${target.weeksUntilWindowOpens(currentWeek)} wks until 3-month window).",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
