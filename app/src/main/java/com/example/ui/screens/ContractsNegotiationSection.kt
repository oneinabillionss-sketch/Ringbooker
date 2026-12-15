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
    onNegotiateExtension: (Wrestler) -> Unit,
    onNegotiatePreSign: (ExpiringContractTarget) -> Unit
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
                    text = "Written extensions unlock only 3 months (12 weeks) before expiration. Stars weigh Morale first, then Money, Card Position, Friendships, Loyalty & rival offers.",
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
            val opensWeek = (w.contractExpiryWeek - 12L).coerceAtLeast(1L)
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
                                text = "${formatCurrency(w.salary)}/wk • Morale ${w.morale}/100 • Expires Wk ${w.contractExpiryWeek} ($weeksLeft wks left)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (inWindow) WarningAmber else TextSecondary
                            )
                        }
                        TagPill(
                            text = if (inWindow) "OPEN 3-MO WINDOW" else "LOCKED",
                            containerColor = ArenaElevated,
                            contentColor = if (inWindow) WarningAmber else RingEmerald
                        )
                    }
                    if (supportsWrittenContracts) {
                        if (inWindow) {
                            Button(
                                onClick = { onNegotiateExtension(w) },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("negotiate_extension_${w.id}")
                            ) {
                                Text("Weigh Rival Offers & Negotiate Extension", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("locked_extension_${w.id}")
                            ) {
                                Text("Extension Unlocks Wk $opensWeek (${(weeksLeft - 12L).coerceAtLeast(1L)} wks away)")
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
                    val isNonCompete = target.isNonCompeteNotice
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaCard),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                when {
                                    target.status == "PRE_SIGNED" -> RingEmerald
                                    isNonCompete -> RingCrimsonLight.copy(alpha = 0.7f)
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
                                        text = "${target.currentPromotion} • OVR ${target.overness} • Morale ${target.morale} • ${formatCurrency(target.salary)}/wk",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                TagPill(
                                    text = when {
                                        target.status == "PRE_SIGNED" -> "DEAL IN PRINCIPLE"
                                        target.status == "JOINED_PLAYER" -> "ON ROSTER"
                                        isNonCompete -> "90-DAY NON-COMPETE"
                                        canPoach -> "OPEN 3-MO WINDOW"
                                        else -> "EXP WK ${target.expiryWeek}"
                                    },
                                    containerColor = ArenaElevated,
                                    contentColor = when {
                                        target.status == "PRE_SIGNED" || target.status == "JOINED_PLAYER" -> RingEmerald
                                        isNonCompete -> RingCrimsonLight
                                        canPoach -> WarningAmber
                                        else -> TextMuted
                                    }
                                )
                            }

                            when {
                                target.status == "PRE_SIGNED" -> {
                                    Text(
                                        text = "Signed ${target.offeredContractType} deal in principle — cleared to debut after Week ${target.expiryWeek}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RingEmerald
                                    )
                                }
                                target.status == "JOINED_PLAYER" -> {
                                    Text(
                                        text = "90-day clause / contract ended — talent is now active on your roster.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RingEmerald
                                    )
                                }
                                isNonCompete -> {
                                    Text(
                                        text = "Released by ${target.currentPromotion} (${target.weeksRemaining(currentWeek)} wks left on 90-day clause). Cannot wrestle anywhere until Wk ${target.expiryWeek + 1}; negotiate a Written deal in principle now.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RingCrimsonLight
                                    )
                                    Button(
                                        onClick = { onNegotiatePreSign(target) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("negotiate_presign_${target.id}")
                                    ) {
                                        Text("Negotiate Written Deal in Principle", fontWeight = FontWeight.Bold)
                                    }
                                }
                                canPoach -> {
                                    Text(
                                        text = "Expires Week ${target.expiryWeek} (${target.weeksRemaining(currentWeek)} wks left) — free to negotiate with anyone now!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarningAmber
                                    )
                                    Button(
                                        onClick = { onNegotiatePreSign(target) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("negotiate_presign_${target.id}")
                                    ) {
                                        Text("Open Pre-Sign Contract Talks", fontWeight = FontWeight.Bold)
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
