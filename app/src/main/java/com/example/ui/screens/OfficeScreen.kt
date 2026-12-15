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
import androidx.compose.material.icons.filled.Mic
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
import com.example.model.GameDifficulty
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
    PARTNERSHIPS("Forbidden Door"),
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
    onRenewSponsor: (SponsorDeal) -> Unit = {},
    onSwitchSponsorEarly: (SponsorDeal, SponsorDeal) -> Unit = { _, _ -> },
    onDropSponsor: (SponsorDeal) -> Unit,
    onScoutSponsors: () -> Unit,
    onUpdateRivalAggressiveness: (String, Long) -> Unit,
    onSetAllRivalsAggressiveness: (Long) -> Unit,
    onUpdateDifficulty: (GameDifficulty) -> Unit = {},
    onAcceptBuyout: (RivalPromotion) -> Unit,
    onDeclineBuyout: (RivalPromotion) -> Unit,
    onTogglePartnership: (RivalPromotion, Boolean) -> Unit,
    onSignPartnerTalent: (RivalPromotion, Wrestler, String) -> Unit,
    onSendAewTalent: (RivalPromotion, Wrestler) -> Unit,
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
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("FRONT OFFICE", style = MaterialTheme.typography.headlineMedium, color = ChampionshipGold)
                            TagPill(save.difficultyEnum.label, ArenaElevated, FaceCyan)
                        }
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
                        onRenewSponsor = onRenewSponsor,
                        onSwitchSponsorEarly = onSwitchSponsorEarly,
                        onDropSponsor = onDropSponsor,
                        onScoutSponsors = onScoutSponsors
                    )

                    OfficeSection.RIVALS -> RivalsAiPanel(
                        save = save,
                        rivals = rivals,
                        isBusy = isBusy,
                        onUpdateRivalAggressiveness = onUpdateRivalAggressiveness,
                        onSetAllRivalsAggressiveness = onSetAllRivalsAggressiveness,
                        onUpdateDifficulty = onUpdateDifficulty,
                        onAcceptBuyout = onAcceptBuyout,
                        onDeclineBuyout = onDeclineBuyout
                    )

                    OfficeSection.PARTNERSHIPS -> PartnershipsPanel(
                        save = save,
                        wrestlers = wrestlers,
                        rivals = rivals,
                        isBusy = isBusy,
                        onTogglePartnership = onTogglePartnership,
                        onSignPartnerTalent = onSignPartnerTalent,
                        onSendAewTalent = onSendAewTalent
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
