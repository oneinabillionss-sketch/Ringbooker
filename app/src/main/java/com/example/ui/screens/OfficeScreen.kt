package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.model.ArenaBooking
import com.example.model.ArenaTier
import com.example.model.PressConferenceRecord
import com.example.model.PromotionSave
import com.example.model.RivalPromotion
import com.example.model.SponsorDeal
import com.example.model.WorldArena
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
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import kotlin.math.roundToInt

enum class OfficeSection(val label: String) {
    VENUES_TICKETS("Venues & Tickets"),
    SPONSORS("Sponsors"),
    RIVALS("AI Rivals"),
    MERCH_PRESS("Merch & Press")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficeScreen(
    save: PromotionSave,
    wrestlers: List<Wrestler>,
    rivals: List<RivalPromotion>,
    sponsors: List<SponsorDeal>,
    arenaBookings: List<ArenaBooking>,
    pressConferences: List<PressConferenceRecord>,
    isBusy: Boolean,
    initialSection: OfficeSection = OfficeSection.VENUES_TICKETS,
    onUpdateTicketPricing: (Long, Boolean) -> Unit,
    onSetDefaultVenueTier: (ArenaTier) -> Unit,
    onReserveArena: (Long, WorldArena, ArenaTier?) -> Unit,
    onSignSponsor: (SponsorDeal) -> Unit,
    onDropSponsor: (SponsorDeal) -> Unit,
    onScoutSponsors: () -> Unit,
    onUpdateRivalAggressiveness: (String, Long) -> Unit,
    onSetAllRivalsAggressiveness: (Long) -> Unit,
    onStartPressConference: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentSection by remember(initialSection) { mutableStateOf(initialSection) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaObsidian),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("FRONT OFFICE", style = MaterialTheme.typography.headlineMedium, color = ChampionshipGold)
                        Text(
                            text = "${save.promotionName} • Cash ${formatCurrency(save.cash)} • Prestige ${save.prestige}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = onStartPressConference,
                        colors = ButtonDefaults.buttonColors(containerColor = RingCrimson, contentColor = TextPrimary),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("office_hold_press_button")
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Press Scrum", maxLines = 1)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OfficeSection.entries.forEach { section ->
                        FilterChip(
                            selected = currentSection == section,
                            onClick = { currentSection = section },
                            label = { Text(section.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampionshipGold,
                                selectedLabelColor = ArenaObsidian
                            ),
                            modifier = Modifier.testTag("office_tab_${section.name}")
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                when (currentSection) {
                    OfficeSection.VENUES_TICKETS -> VenuesAndTicketsPanel(
                        save = save,
                        arenaBookings = arenaBookings,
                        isBusy = isBusy,
                        onUpdateTicketPricing = onUpdateTicketPricing,
                        onSetDefaultVenueTier = onSetDefaultVenueTier,
                        onReserveArena = onReserveArena
                    )

                    OfficeSection.SPONSORS -> SponsorsPanel(
                        save = save,
                        sponsors = sponsors,
                        isBusy = isBusy,
                        onSignSponsor = onSignSponsor,
                        onDropSponsor = onDropSponsor,
                        onScoutSponsors = onScoutSponsors
                    )

                    OfficeSection.RIVALS -> RivalsAiPanel(
                        rivals = rivals,
                        isBusy = isBusy,
                        onUpdateRivalAggressiveness = onUpdateRivalAggressiveness,
                        onSetAllRivalsAggressiveness = onSetAllRivalsAggressiveness
                    )

                    OfficeSection.MERCH_PRESS -> MerchAndPressPanel(
                        wrestlers = wrestlers,
                        pressConferences = pressConferences,
                        onStartPressConference = onStartPressConference
                    )
                }
            }
        }
    }
}

@Composable
private fun SponsorsPanel(
    save: PromotionSave,
    sponsors: List<SponsorDeal>,
    isBusy: Boolean,
    onSignSponsor: (SponsorDeal) -> Unit,
    onDropSponsor: (SponsorDeal) -> Unit,
    onScoutSponsors: () -> Unit
) {
    val activeSponsors = sponsors.filter { it.isActive }
    val availableSponsors = sponsors.filter { it.isAvailable }.sortedByDescending { it.advertiserPrestige }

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
                        Text("BRAND DEALS (${activeSponsors.size} ACTIVE)", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                    }
                    TagPill("+${formatCurrency(totalWeekly)}/wk", ArenaElevated, RingEmerald)
                }
                Text(
                    text = "Active merch boost: +$totalBoost% across all talent • Higher promotion prestige unlocks Blue-Chip global sponsors.",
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
                    Text("Scout New Advertisers")
                }
            }
        }

        if (activeSponsors.isNotEmpty()) {
            Text("ACTIVE SPONSORSHIPS", style = MaterialTheme.typography.labelMedium, color = RingEmerald)
            activeSponsors.forEach { sp ->
                SponsorCard(
                    sponsor = sp,
                    promotionPrestige = save.prestige,
                    isBusy = isBusy,
                    onPrimaryAction = { onDropSponsor(sp) }
                )
            }
        }

        Text("AVAILABLE OFFERS (${availableSponsors.size})", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
        availableSponsors.forEach { sp ->
            SponsorCard(
                sponsor = sp,
                promotionPrestige = save.prestige,
                isBusy = isBusy,
                onPrimaryAction = { onSignSponsor(sp) }
            )
        }
    }
}

@Composable
private fun SponsorCard(
    sponsor: SponsorDeal,
    promotionPrestige: Long,
    isBusy: Boolean,
    onPrimaryAction: () -> Unit
) {
    val unlocked = promotionPrestige >= sponsor.minPromotionPrestige
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (sponsor.isActive) RingEmerald.copy(alpha = 0.6f) else ArenaOutline,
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
                text = if (sponsor.isActive) {
                    "${sponsor.weeksRemaining} weeks remaining on agreement"
                } else {
                    "Term: ${sponsor.weeksRemaining} weeks • Requires Promotion Prestige ${sponsor.minPromotionPrestige}+"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (unlocked || sponsor.isActive) TextSecondary else RingCrimsonLight
            )
            if (sponsor.isActive) {
                OutlinedButton(
                    onClick = onPrimaryAction,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Terminate Sponsor Deal", color = RingCrimsonLight)
                }
            } else {
                Button(
                    onClick = onPrimaryAction,
                    enabled = !isBusy && unlocked,
                    colors = ButtonDefaults.buttonColors(containerColor = RingEmerald, contentColor = ArenaObsidian),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_sponsor_${sponsor.id}")
                ) {
                    Text(
                        text = if (unlocked) {
                            "Sign Deal (+${formatCurrency(sponsor.signingBonus)} Upfront)"
                        } else {
                            "Locked (Requires Prestige ${sponsor.minPromotionPrestige})"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RivalsAiPanel(
    rivals: List<RivalPromotion>,
    isBusy: Boolean,
    onUpdateRivalAggressiveness: (String, Long) -> Unit,
    onSetAllRivalsAggressiveness: (Long) -> Unit
) {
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Public, contentDescription = null, tint = ChampionshipGold)
                    Text("COMPUTER RIVAL PROMOTIONS (${rivals.size})", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                }
                Text(
                    text = "Every non-selected promotion runs weekly AI shows, adjusts TV ratings, and aggressively poaches top free agents when Aggressiveness >= 72%.",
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
                            Text("${rival.shortName} • ${rival.name}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "Prestige ${rival.prestige} • TV ${rival.tvRating} • ${formatCurrency(rival.cash)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = FaceCyan
                            )
                        }
                        TagPill(
                            text = "${sliderValue.roundToInt()}% ${rival.aggressivenessLabel}",
                            containerColor = ArenaElevated,
                            contentColor = if (sliderValue >= 75f) RingCrimsonLight else ChampionshipGold
                        )
                    }
                    if (rival.recentHeadline.isNotBlank()) {
                        Text(rival.recentHeadline, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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

@Composable
private fun MerchAndPressPanel(
    wrestlers: List<Wrestler>,
    pressConferences: List<PressConferenceRecord>,
    onStartPressConference: () -> Unit
) {
    val activeRoster = remember(wrestlers) {
        wrestlers.filter { it.isActiveRoster }
            .sortedByDescending { it.weeklyMerchSales.takeIf { s -> s > 0L } ?: it.overness }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ArenaCard),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ChampionshipGold.copy(alpha = 0.55f), MaterialTheme.shapes.medium)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("LIVE MEDIA SCRUM", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                Text(
                    text = "Step up to the microphone and answer reporter questions in your own words. Your answers shape headlines, ticket buzz, backstage morale, and prestige.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Button(
                    onClick = onStartPressConference,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_press_conference_card_button")
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Step Up to the Podium", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (pressConferences.isNotEmpty()) {
            Text("RECENT PRESS HEADLINES", style = MaterialTheme.typography.labelMedium, color = FaceCyan)
            pressConferences.take(5).forEach { rec ->
                Surface(
                    color = ArenaCard,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("WK ${rec.week}: ${rec.headline}", style = MaterialTheme.typography.titleSmall, color = ChampionshipGold)
                        Text("Q (${rec.reporterOutlet}): \"${rec.question}\"", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Text("You said: \"${rec.userResponse}\"", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text(rec.mediaReaction, style = MaterialTheme.typography.bodySmall, color = FaceCyan)
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = RingEmerald)
            Text("WRESTLER MERCHANDISE SALES", style = MaterialTheme.typography.labelMedium, color = RingEmerald)
        }
        activeRoster.take(25).forEachIndexed { idx, w ->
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
                        Text(
                            text = "#${idx + 1} ${w.name}" + if (w.isNxtTalent) " (NXT)" else "",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Last Show: ${formatCurrency(w.weeklyMerchSales)} • Career Total: ${formatCurrency(w.totalMerchSales)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    TagPill(
                        text = if (w.weeklyMerchSales > 0L) "${formatCurrency(w.weeklyMerchSales)}/wk" else "OVR ${w.overness}",
                        containerColor = ArenaElevated,
                        contentColor = if (w.weeklyMerchSales > 0L) RingEmerald else WarningAmber
                    )
                }
            }
        }
    }
}
