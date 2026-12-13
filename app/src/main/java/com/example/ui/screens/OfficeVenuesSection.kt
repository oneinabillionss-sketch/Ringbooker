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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import com.example.data.WorldArenasAndSponsorsData
import com.example.model.ArenaBooking
import com.example.model.ArenaTier
import com.example.model.PromotionSave
import com.example.model.WorldArena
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VenuesAndTicketsPanel(
    save: PromotionSave,
    arenaBookings: List<ArenaBooking>,
    isBusy: Boolean,
    onUpdateTicketPricing: (Long, Boolean) -> Unit,
    onSetDefaultVenueTier: (ArenaTier) -> Unit,
    onReserveArena: (Long, WorldArena, ArenaTier?) -> Unit
) {
    var draftPrice by remember(save.id, save.effectiveTicketPrice) {
        mutableFloatStateOf(save.effectiveTicketPrice.toFloat())
    }
    var selectedTierFilter by remember { mutableStateOf<ArenaTier?>(null) }
    var targetWeek by remember(save.week) { mutableStateOf(save.week) }
    var customTierOverride by remember { mutableStateOf<ArenaTier?>(null) }
    var searchArena by remember { mutableStateOf("") }

    val filteredArenas = remember(selectedTierFilter, searchArena) {
        val q = searchArena.trim()
        WorldArenasAndSponsorsData.worldArenas
            .filter { selectedTierFilter == null || it.tier == selectedTierFilter }
            .filter { a ->
                q.isEmpty() ||
                    a.name.contains(q, ignoreCase = true) ||
                    a.city.contains(q, ignoreCase = true) ||
                    a.country.contains(q, ignoreCase = true)
            }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Ticket Pricing Control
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TICKET PRICING", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                    TagPill(
                        text = if (save.nextShowTicketPrice > 0L) "Next Show: $${save.nextShowTicketPrice} (1-Show)" else "Baseline: $${save.baseTicketPrice}",
                        containerColor = ArenaElevated,
                        contentColor = if (save.nextShowTicketPrice > 0L) WarningAmber else RingEmerald
                    )
                }
                val roundedDraft = draftPrice.roundToInt().toLong()
                Text(
                    text = "Draft Price: $$roundedDraft • Baseline for All Shows: $${save.baseTicketPrice}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Slider(
                    value = draftPrice,
                    onValueChange = { draftPrice = it },
                    valueRange = 15f..300f,
                    colors = SliderDefaults.colors(
                        thumbColor = ChampionshipGold,
                        activeTrackColor = RingEmerald
                    ),
                    modifier = Modifier.testTag("ticket_price_slider")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onUpdateTicketPricing(roundedDraft, false) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("apply_ticket_one_show")
                    ) {
                        Text("Next Show Only", maxLines = 1)
                    }
                    Button(
                        onClick = { onUpdateTicketPricing(roundedDraft, true) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("apply_ticket_all_shows")
                    ) {
                        Text("All Shows Baseline", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Default Venue Tier + Upcoming Reservations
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
                Text("DEFAULT ARENA TIER (UNRESERVED SHOWS)", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ArenaTier.entries.forEach { tier ->
                        FilterChip(
                            selected = save.defaultVenueTierEnum == tier,
                            onClick = { onSetDefaultVenueTier(tier) },
                            label = { Text("${tier.name} (${tier.capacityRange})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampionshipGold,
                                selectedLabelColor = ArenaObsidian
                            ),
                            modifier = Modifier.testTag("default_tier_${tier.name}")
                        )
                    }
                }

                Text("UPCOMING SHOW SCHEDULE", style = MaterialTheme.typography.labelMedium, color = FaceCyan)
                (save.week..(save.week + 3L)).forEach { wk ->
                    val booked = arenaBookings.firstOrNull { it.weekNumber == wk }
                    val label = if (booked != null) {
                        "Week $wk: ${booked.arenaName} (${booked.city}) • ${booked.tier} • Cap ${booked.capacity}"
                    } else if (wk == save.week && save.selectedArenaName.isNotBlank()) {
                        "Week $wk (Tonight): ${save.selectedArenaName} • ${save.selectedArenaTier} • Cap ${save.selectedArenaCapacity}"
                    } else {
                        "Week $wk: Default ${save.defaultVenueTierEnum.label}"
                    }
                    Text(label, style = MaterialTheme.typography.bodySmall, color = if (booked != null) RingEmerald else TextSecondary)
                }
            }
        }

        // Global Arena Booking Controls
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
                Text("RESERVE WORLDWIDE VENUE", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                Text("Select week & optional custom tier classification, then pick an arena below:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (save.week..(save.week + 3L)).forEach { wk ->
                        FilterChip(
                            selected = targetWeek == wk,
                            onClick = { targetWeek = wk },
                            label = { Text(if (wk == save.week) "Tonight (W$wk)" else "W$wk") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FaceCyan,
                                selectedLabelColor = ArenaObsidian
                            )
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = customTierOverride == null,
                        onClick = { customTierOverride = null },
                        label = { Text("Tier: Venue Default") }
                    )
                    ArenaTier.entries.forEach { tier ->
                        FilterChip(
                            selected = customTierOverride == tier,
                            onClick = { customTierOverride = tier },
                            label = { Text("Set ${tier.name}") }
                        )
                    }
                }
                OutlinedTextField(
                    value = searchArena,
                    onValueChange = { searchArena = it },
                    placeholder = { Text("Search Tokyo, London, Mexico City, MSG, Wembley...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedTierFilter == null,
                        onClick = { selectedTierFilter = null },
                        label = { Text("All (${WorldArenasAndSponsorsData.worldArenas.size})") }
                    )
                    ArenaTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTierFilter == tier,
                            onClick = { selectedTierFilter = if (selectedTierFilter == tier) null else tier },
                            label = { Text(tier.name) }
                        )
                    }
                }
            }
        }

        filteredArenas.forEach { arena ->
            val prestigeMet = save.prestige >= arena.minPrestige
            val cashMet = save.cash >= arena.rentalCost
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
                            Text(arena.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${arena.city}, ${arena.country}", style = MaterialTheme.typography.bodySmall, color = FaceCyan)
                        }
                        TagPill(arena.tier.name, ArenaElevated, ChampionshipGold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cap: ${arena.capacity}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("Fee: ${formatCurrency(arena.rentalCost)}", style = MaterialTheme.typography.labelSmall, color = if (cashMet) TextPrimary else RingCrimsonLight)
                        Text("Min Prestige ${arena.minPrestige}", style = MaterialTheme.typography.labelSmall, color = if (prestigeMet) RingEmerald else RingCrimsonLight)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Button(
                        onClick = { onReserveArena(targetWeek, arena, customTierOverride) },
                        enabled = !isBusy && prestigeMet && cashMet,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reserve_arena_${arena.id}")
                    ) {
                        Text(
                            text = when {
                                !prestigeMet -> "Requires Prestige ${arena.minPrestige}"
                                !cashMet -> "Insufficient Funds (${formatCurrency(arena.rentalCost)})"
                                else -> "Reserve for Week $targetWeek (${formatCurrency(arena.rentalCost)})"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
