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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ContractType
import com.example.model.Disposition
import com.example.model.PushLevel
import com.example.model.Wrestler
import com.example.ui.components.DispositionBadge
import com.example.ui.components.StatMeter
import com.example.ui.components.TagPill
import com.example.ui.components.formatCurrency
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.RingCrimsonContainer
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WrestlerDetailSheet(
    wrestler: Wrestler,
    promotionCash: Long,
    supportsWrittenContracts: Boolean,
    isWweUniverse: Boolean = false,
    currentWeek: Long = 1L,
    onUpdateBooking: (Disposition, PushLevel) -> Unit,
    onSignFreeAgent: (ContractType) -> Unit,
    onConvertContract: (ContractType) -> Unit,
    onNegotiateExtension: (() -> Unit)? = null,
    onRelease: () -> Unit,
    onDenyReleaseRequest: () -> Unit = {},
    onGrantRest: () -> Unit,
    onGiveBonus: () -> Unit,
    onCallUpNxt: (() -> Unit)? = null,
    onAssignToNxt: (() -> Unit)? = null,
    onEditInDatabase: (() -> Unit)? = null
) {
    val verbalBonus = (wrestler.salary / 2L).coerceAtLeast(1_500L)
    val writtenBonus = wrestler.salary * 2L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = wrestler.name, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text(
                    text = "${wrestler.nickname} • ${wrestler.gimmick}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampionshipGold
                )
                Text(
                    text = "Finisher: ${wrestler.finisher}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            DispositionBadge(wrestler.dispositionEnum)
        }

        if (wrestler.isInjured) {
            Surface(
                color = RingCrimsonContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, RingCrimsonLight.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "INJURED LIST • OUT ${wrestler.injuryWeeksRemaining} WEEK(S)",
                        style = MaterialTheme.typography.labelLarge,
                        color = RingCrimsonLight
                    )
                    Text(
                        text = "Diagnosis: ${wrestler.injuryName.ifBlank { "In-Ring Injury" }}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = if (wrestler.isWrittenContract) {
                            "Cleared from match bookings until recovered. Written contract expiration is FROZEN (+1 wk per week out) while weekly salary continues."
                        } else {
                            "Cleared from match bookings until recovered. Verbal per-appearance talent incurs $0 while sidelined."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        if (wrestler.releaseRequested) {
            Surface(
                color = RingCrimsonContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, WarningAmber.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "RELEASE REQUEST SUBMITTED",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarningAmber
                    )
                    Text(
                        text = "${wrestler.name} is unhappy backstage (Morale ${wrestler.morale}/100) and formally asked for their immediate release.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onRelease,
                            colors = ButtonDefaults.buttonColors(containerColor = RingCrimsonLight, contentColor = ArenaObsidian),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("grant_release_request_button")
                        ) {
                            Text("Grant Release", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onDenyReleaseRequest,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("deny_release_request_button")
                        ) {
                            Text("Deny (-4 Morale)", maxLines = 1, color = WarningAmber)
                        }
                    }
                }
            }
        }

        if (onEditInDatabase != null) {
            OutlinedButton(
                onClick = onEditInDatabase,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampionshipGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("edit_wrestler_db_button")
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Edit in Database")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatMeter("Overness", wrestler.overness.toInt(), Modifier.weight(1f), ChampionshipGold)
                StatMeter("Charisma", wrestler.charisma.toInt(), Modifier.weight(1f), FaceCyan)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatMeter("Brawl", wrestler.brawl.toInt(), Modifier.weight(1f))
                StatMeter("Speed", wrestler.speed.toInt(), Modifier.weight(1f))
                StatMeter("Technical", wrestler.technical.toInt(), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatMeter("Stamina", wrestler.stamina.toInt(), Modifier.weight(1f))
                StatMeter("Morale", wrestler.morale.toInt(), Modifier.weight(1f))
            }
        }

        Surface(
            color = ArenaElevated,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "BACKSTAGE & CHEMISTRY SCOUT",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampionshipGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TagPill("Vibe: ${wrestler.backstageVibeLabel}", detailVibeContainer(wrestler.backstageVibeLabel), detailVibeText(wrestler.backstageVibeLabel))
                    TagPill("Ring Wear: ${wrestler.fatigueAlertLabel}", ArenaCard, detailWearText(wrestler.fatigueAlertLabel))
                }
                Text(
                    text = if (wrestler.tagPartnerName.isNotBlank()) {
                        "Tag Chemistry Partner: ${wrestler.tagPartnerName}"
                    } else {
                        "Tag Chemistry Partner: Open (pair with matching workrate/style)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Contract Terms Card
        Surface(
            color = ArenaElevated,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CONTRACT TERMS",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampionshipGold
                    )
                    if (wrestler.isActiveRoster) {
                        TagPill(
                            text = if (wrestler.isWrittenContract) "WRITTEN" else "VERBAL",
                            containerColor = ArenaCard,
                            contentColor = if (wrestler.isWrittenContract) RingEmerald else FaceCyan
                        )
                    }
                }
                if (wrestler.isActiveRoster) {
                    if (wrestler.isPartnerTalent) {
                        TagPill(
                            text = if (wrestler.isDualContractPartner) {
                                "Forbidden Door • ${wrestler.partnerPromotion} Dual (60% Split)"
                            } else {
                                "Forbidden Door • ${wrestler.partnerPromotion} Per-Appearance"
                            },
                            containerColor = ArenaCard,
                            contentColor = FaceCyan
                        )
                    }
                    Text(
                        text = when {
                            wrestler.isDualContractPartner -> "Dual Cross-Promotion Deal • ${formatCurrency((wrestler.salary * 60L) / 100L)}/week (60% split payroll)"
                            wrestler.isPerAppearancePartner -> "Forbidden Door Appearance Deal • ${formatCurrency((wrestler.salary * 115L) / 100L)}/show (paid only when booked)"
                            wrestler.isWrittenContract -> "Guaranteed Written Deal • ${formatCurrency(wrestler.salary)}/week (paid even while injured)"
                            else -> "Verbal Pay-Per-Appearance • ${formatCurrency(wrestler.salary)}/show (only paid when booked)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (wrestler.isWrittenContract && wrestler.contractExpiryWeek > 0L) {
                        val weeksLeft = wrestler.weeksUntilExpiry(currentWeek)
                        val inWindow = wrestler.isInNegotiationWindow(currentWeek)
                        val frozenNote = if (wrestler.isInjured) " [FROZEN DURING INJURY]" else ""
                        Text(
                            text = if (inWindow) {
                                "Expires Week ${wrestler.contractExpiryWeek} ($weeksLeft wks left)$frozenNote — 3-Month Open Negotiation Window Active!"
                            } else {
                                "Expires Week ${wrestler.contractExpiryWeek} ($weeksLeft wks left • 3-mo window opens Wk ${wrestler.contractExpiryWeek - 12})$frozenNote"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (inWindow) WarningAmber else FaceCyan
                        )
                    }
                    if (supportsWrittenContracts) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = wrestler.contractTypeEnum == ContractType.VERBAL,
                                onClick = {
                                    if (wrestler.contractTypeEnum != ContractType.VERBAL) {
                                        onConvertContract(ContractType.VERBAL)
                                    }
                                },
                                label = { Text("Verbal") },
                                modifier = Modifier.testTag("contract_chip_verbal")
                            )
                            FilterChip(
                                selected = wrestler.contractTypeEnum == ContractType.WRITTEN,
                                onClick = {
                                    if (wrestler.contractTypeEnum != ContractType.WRITTEN) {
                                        onConvertContract(ContractType.WRITTEN)
                                    }
                                },
                                enabled = wrestler.contractTypeEnum == ContractType.WRITTEN || promotionCash >= writtenBonus,
                                label = {
                                    Text(
                                        if (wrestler.contractTypeEnum == ContractType.WRITTEN) {
                                            "Written"
                                        } else {
                                            "Upgrade Written (${formatCurrency(writtenBonus)})"
                                        }
                                    )
                                },
                                modifier = Modifier.testTag("contract_chip_written")
                            )
                        }
                        if (wrestler.isWrittenContract && wrestler.contractExpiryWeek > 0L && onNegotiateExtension != null) {
                            val inWindow = wrestler.isInNegotiationWindow(currentWeek)
                            val opensWeek = (wrestler.contractExpiryWeek - 12L).coerceAtLeast(1L)
                            if (inWindow) {
                                Button(
                                    onClick = onNegotiateExtension,
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("detail_negotiate_extension_button")
                                ) {
                                    Text("Negotiate Extension & Rival Offers (Morale ${wrestler.morale})")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("detail_extension_locked_button")
                                ) {
                                    Text("Extension Locked Until Wk $opensWeek (3-Mo Rule)")
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Exclusive Written contracts are available only to WWE/NXT & AEW. Unbooked verbal talent saves weekly payroll.",
                            style = MaterialTheme.typography.bodySmall,
                            color = FaceCyan
                        )
                    }
                } else {
                    Text(
                        text = if (supportsWrittenContracts) {
                            "Choose between a low-cost Verbal appearance deal or an exclusive Written weekly contract."
                        } else {
                            "Written contracts are exclusive to WWE/NXT & AEW. Sign talent on a pay-per-appearance Verbal contract."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        if (wrestler.isActiveRoster) {
            Surface(
                color = ArenaElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "MERCHANDISE & BRAND STATUS",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampionshipGold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Last Show Merch: ${formatCurrency(wrestler.weeklyMerchSales)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RingEmerald
                        )
                        Text(
                            text = "Total Merch: ${formatCurrency(wrestler.totalMerchSales)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                    if (wrestler.isNxtTalent && onCallUpNxt != null) {
                        Text(
                            text = "Currently signed under WWE NXT developmental. Call up to unlock for WWE TV & PLE bookings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber
                        )
                        Button(
                            onClick = onCallUpNxt,
                            colors = ButtonDefaults.buttonColors(containerColor = WarningAmber, contentColor = ArenaObsidian),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("call_up_nxt_button")
                        ) {
                            Text("Call Up to Main Roster")
                        }
                    } else if (isWweUniverse && onAssignToNxt != null) {
                        Text(
                            text = "Active on Main Roster (RAW/SmackDown). Can also spend time in NXT.",
                            style = MaterialTheme.typography.bodySmall,
                            color = FaceCyan
                        )
                        OutlinedButton(
                            onClick = onAssignToNxt,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("assign_to_nxt_button")
                        ) {
                            Text("Assign to NXT Developmental")
                        }
                    }
                }
            }
        }

        if (wrestler.isActiveRoster) {
            Text(text = "Locker Room Care", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onGrantRest,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FaceCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("grant_rest_button")
                ) {
                    Text("Grant Rest", maxLines = 1)
                }
                Button(
                    onClick = onGiveBonus,
                    enabled = promotionCash >= 25_000L,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("give_bonus_button")
                ) {
                    Text("$25K Bonus", maxLines = 1)
                }
            }

            Text(text = "Alignment & Push", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Disposition.entries.forEach { disp ->
                    FilterChip(
                        selected = wrestler.dispositionEnum == disp,
                        onClick = { onUpdateBooking(disp, wrestler.pushEnum) },
                        label = { Text("Turn ${disp.label}") }
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PushLevel.entries.forEach { push ->
                    FilterChip(
                        selected = wrestler.pushEnum == push,
                        onClick = { onUpdateBooking(wrestler.dispositionEnum, push) },
                        label = { Text(push.label) }
                    )
                }
            }
            OutlinedButton(
                onClick = onRelease,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RingCrimsonLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("release_wrestler_button")
            ) {
                Text("Release Immediately to Free Agency")
            }
        } else {
            if (supportsWrittenContracts) {
                Button(
                    onClick = { onSignFreeAgent(ContractType.WRITTEN) },
                    enabled = promotionCash >= writtenBonus,
                    colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_written_button")
                ) {
                    Text("Sign Written Deal (${formatCurrency(writtenBonus)} • ${formatCurrency(wrestler.salary)}/wk)")
                }
            }
            OutlinedButton(
                onClick = { onSignFreeAgent(ContractType.VERBAL) },
                enabled = promotionCash >= verbalBonus,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = FaceCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_verbal_button")
            ) {
                Text("Sign Verbal Deal (${formatCurrency(verbalBonus)} • ${formatCurrency(wrestler.salary)}/app)")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun detailVibeContainer(vibe: String): Color = when (vibe) {
    "Volatile", "Unhappy" -> RingCrimsonContainer
    else -> ArenaCard
}

private fun detailVibeText(vibe: String): Color = when (vibe) {
    "Locker Room Leader" -> RingEmerald
    "Volatile", "Unhappy" -> RingCrimsonLight
    "Ego-Driven" -> WarningAmber
    else -> TextSecondary
}

private fun detailWearText(wear: String): Color = when (wear) {
    "Burned Out" -> RingCrimsonLight
    "Heavy Wear" -> WarningAmber
    "Active" -> FaceCyan
    else -> RingEmerald
}
