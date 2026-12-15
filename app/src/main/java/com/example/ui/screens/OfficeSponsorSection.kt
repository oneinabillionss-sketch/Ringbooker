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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.engine.BusinessAndRivalsEngine
import com.example.model.PromotionSave
import com.example.model.SponsorDeal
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun SponsorsPanel(
    save: PromotionSave,
    sponsors: List<SponsorDeal>,
    isBusy: Boolean,
    onSignSponsor: (SponsorDeal) -> Unit,
    onRenewSponsor: (SponsorDeal) -> Unit,
    onSwitchSponsorEarly: (SponsorDeal, SponsorDeal) -> Unit,
    onDropSponsor: (SponsorDeal) -> Unit,
    onScoutSponsors: () -> Unit
) {
    val activeSponsors = sponsors.filter { it.isActive }
    val availableSponsors = sponsors.filter { it.isAvailable }.sortedByDescending { it.advertiserPrestige }
    var comparingForSponsor by remember { mutableStateOf<SponsorDeal?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                val totalWeekly = activeSponsors.sumOf { it.weeklyPayout }
                val totalBoost = activeSponsors.sumOf { it.merchBoostPercent }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = ChampionshipGold)
                        Text(
                            text = "BRAND DEALS (${activeSponsors.size} / ${SponsorDeal.MAX_ACTIVE_SPONSORS} ACTIVE)",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGold
                        )
                    }
                    TagPill("+${formatCurrency(totalWeekly)}/wk", ArenaElevated, RingEmerald)
                }
                Text(
                    text = "Exposure ${save.exposureLevel}/100 • Prestige ${save.prestige}/100 • +$totalBoost% Merch Boost. Contracts run 6 months (24 wks); renewals & early switches unlock 90 days (12 wks) before expiry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedButton(
                    onClick = onScoutSponsors,
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("scout_sponsors_button")
                ) {
                    Text("Scout New 6-Month Advertisers")
                }
            }
        }

        if (activeSponsors.isNotEmpty()) {
            Text(
                text = "ACTIVE SPONSORSHIPS (${activeSponsors.size}/${SponsorDeal.MAX_ACTIVE_SPONSORS})",
                style = MaterialTheme.typography.labelMedium,
                color = RingEmerald
            )
            activeSponsors.forEach { sp ->
                ActiveSponsorCard(
                    sponsor = sp,
                    save = save,
                    isBusy = isBusy,
                    onRenew = { onRenewSponsor(sp) },
                    onOpenCompare = { comparingForSponsor = sp },
                    onDrop = { onDropSponsor(sp) }
                )
            }
        }

        Text("AVAILABLE OFFERS (${availableSponsors.size})", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
        availableSponsors.forEach { sp ->
            AvailableSponsorCard(
                sponsor = sp,
                save = save,
                activeCount = activeSponsors.size,
                isBusy = isBusy,
                onSign = { onSignSponsor(sp) }
            )
        }
    }

    comparingForSponsor?.let { expiring ->
        SponsorComparisonDialog(
            expiringSponsor = expiring,
            availableOffers = availableSponsors,
            save = save,
            isBusy = isBusy,
            onDismiss = { comparingForSponsor = null },
            onConfirmSwitch = { newOffer ->
                onSwitchSponsorEarly(expiring, newOffer)
                comparingForSponsor = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveSponsorCard(
    sponsor: SponsorDeal,
    save: PromotionSave,
    isBusy: Boolean,
    onRenew: () -> Unit,
    onOpenCompare: () -> Unit,
    onDrop: () -> Unit
) {
    val renewalEval = remember(sponsor, save.prestige, save.exposureLevel) {
        BusinessAndRivalsEngine.evaluateSponsorRenewal(save, sponsor)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (sponsor.inRenewalWindow) WarningAmber.copy(alpha = 0.7f) else RingEmerald.copy(alpha = 0.6f),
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
                    Text(sponsor.brandName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("${sponsor.category} • ${sponsor.prestigeTierLabel}", style = MaterialTheme.typography.bodySmall, color = FaceCyan)
                }
                TagPill(
                    text = if (sponsor.inRenewalWindow) "${sponsor.weeksRemaining}w • 90-DAY WINDOW" else "${sponsor.weeksRemaining}w LEFT",
                    containerColor = ArenaElevated,
                    contentColor = if (sponsor.inRenewalWindow) WarningAmber else RingEmerald
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Weekly: ${formatCurrency(sponsor.weeklyPayout)}", style = MaterialTheme.typography.labelSmall, color = RingEmerald)
                Text("+${sponsor.merchBoostPercent}% Merch", style = MaterialTheme.typography.labelSmall, color = FaceCyan)
                val signedExp = sponsor.signedAtExposure.takeIf { it > 0L } ?: sponsor.minExposureLevel
                val signedPre = sponsor.signedAtPrestige.takeIf { it > 0L } ?: sponsor.minPromotionPrestige
                Text("Signed @ Pre $signedPre / Exp $signedExp", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }

            if (sponsor.inRenewalWindow) {
                Surface(
                    color = if (renewalEval.allowed) ArenaElevated else RingCrimsonContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "RENEWAL OFFER: ${renewalEval.headline}",
                            style = MaterialTheme.typography.labelMedium,
                            color = when (renewalEval.tier) {
                                "HIGHER" -> RingEmerald
                                "SAME" -> FaceCyan
                                else -> RingCrimsonLight
                            }
                        )
                        Text(renewalEval.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        if (renewalEval.allowed) {
                            Text(
                                text = "New Terms: ${formatCurrency(renewalEval.newWeeklyPayout)}/wk + ${formatCurrency(renewalEval.renewalBonus)} renewal bonus (+24 wks)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampionshipGold
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRenew,
                        enabled = !isBusy && !sponsor.isRefusedRenewal && renewalEval.allowed,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (renewalEval.tier == "HIGHER") RingEmerald else ChampionshipGold,
                            contentColor = ArenaObsidian
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("renew_sponsor_${sponsor.id}")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text(if (renewalEval.allowed) "Renew +24w" else "Refused", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenCompare,
                        enabled = !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("compare_sponsor_${sponsor.id}")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("Compare/Switch", maxLines = 1)
                    }
                }
            } else {
                val unlocksIn = (sponsor.weeksRemaining - SponsorDeal.RENEWAL_WINDOW_WEEKS).coerceAtLeast(1L)
                Text(
                    text = "6-month (24w) term • Renewal & early-switch offers open in $unlocksIn wk(s).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            OutlinedButton(
                onClick = onDrop,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Terminate Sponsor Deal", color = RingCrimsonLight)
            }
        }
    }
}

@Composable
private fun AvailableSponsorCard(
    sponsor: SponsorDeal,
    save: PromotionSave,
    activeCount: Int,
    isBusy: Boolean,
    onSign: () -> Unit
) {
    val blockReason = BusinessAndRivalsEngine.canSignNewSponsor(
        activeCount = activeCount,
        save = save,
        sponsor = sponsor
    )
    val unlocked = blockReason == null
    val meetsCriteria = save.exposureLevel >= sponsor.minExposureLevel && save.prestige >= sponsor.minPromotionPrestige

    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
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
                    Text(sponsor.brandName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("${sponsor.category} • ${sponsor.prestigeTierLabel}", style = MaterialTheme.typography.bodySmall, color = FaceCyan)
                }
                TagPill(
                    text = "Adv. Prestige ${sponsor.advertiserPrestige}",
                    containerColor = ArenaElevated,
                    contentColor = ChampionshipGold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Weekly: ${formatCurrency(sponsor.weeklyPayout)}", style = MaterialTheme.typography.labelSmall, color = RingEmerald)
                Text("Bonus: ${formatCurrency(sponsor.signingBonus)}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                Text("+${sponsor.merchBoostPercent}% Merch", style = MaterialTheme.typography.labelSmall, color = FaceCyan)
            }
            Text(
                text = "6-Month (24w) Term • Req: Prestige ${sponsor.minPromotionPrestige}+ & Exposure ${sponsor.minExposureLevel}/100",
                style = MaterialTheme.typography.bodySmall,
                color = if (meetsCriteria) TextSecondary else RingCrimsonLight
            )
            Button(
                onClick = onSign,
                enabled = !isBusy && unlocked,
                colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_sponsor_${sponsor.id}")
            ) {
                Text(
                    text = when {
                        unlocked -> "Sign 6-Mo Deal (+${formatCurrency(sponsor.signingBonus)})"
                        activeCount >= SponsorDeal.MAX_ACTIVE_SPONSORS -> "Cap 5/5 Active (Compare Expiring)"
                        save.exposureLevel < sponsor.minExposureLevel -> "Need Exposure ${sponsor.minExposureLevel}/100"
                        else -> "Need Prestige ${sponsor.minPromotionPrestige}+"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SponsorComparisonDialog(
    expiringSponsor: SponsorDeal,
    availableOffers: List<SponsorDeal>,
    save: PromotionSave,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmSwitch: (SponsorDeal) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ArenaCard,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .heightIn(max = 660.dp)
                .border(1.dp, ChampionshipGold.copy(alpha = 0.6f), MaterialTheme.shapes.large)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("COMPARE & SWITCH SPONSOR EARLY", style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)
                Text(
                    text = "Replacing ${expiringSponsor.brandName} (${formatCurrency(expiringSponsor.weeklyPayout)}/wk, ${expiringSponsor.weeksRemaining}w left) immediately ends the current deal and locks a fresh 24-week agreement.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                HorizontalDivider(color = ArenaOutline)
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (availableOffers.isEmpty()) {
                        Text("No available offers yet — scout new advertisers first.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    } else {
                        availableOffers.forEach { offer ->
                            val diff = offer.weeklyPayout - expiringSponsor.weeklyPayout
                            val eligible = save.exposureLevel >= offer.minExposureLevel && save.prestige >= offer.minPromotionPrestige
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ArenaElevated),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(offer.brandName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        TagPill(
                                            text = if (diff >= 0) "+${formatCurrency(diff)}/wk" else "${formatCurrency(diff)}/wk",
                                            containerColor = ArenaCard,
                                            contentColor = if (diff >= 0) RingEmerald else WarningAmber
                                        )
                                    }
                                    Text(
                                        text = "${formatCurrency(offer.weeklyPayout)}/wk • ${formatCurrency(offer.signingBonus)} bonus • +${offer.merchBoostPercent}% merch",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = FaceCyan
                                    )
                                    Text(
                                        text = "Requires Prestige ${offer.minPromotionPrestige}+ & Exposure ${offer.minExposureLevel}/100",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (eligible) TextSecondary else RingCrimsonLight
                                    )
                                    Button(
                                        onClick = { onConfirmSwitch(offer) },
                                        enabled = !isBusy && eligible,
                                        colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("switch_to_sponsor_${offer.id}")
                                    ) {
                                        Text(if (eligible) "Switch Immediately (+${formatCurrency(offer.signingBonus)})" else "Requirements Not Met")
                                    }
                                }
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                        Text("Close")
                    }
                }
            }
        }
    }
}
