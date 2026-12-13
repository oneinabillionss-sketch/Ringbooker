package com.example.engine

import com.example.data.ModernRosters
import com.example.data.WorldArenasAndSponsorsData
import com.example.model.ArenaBooking
import com.example.model.ArenaTier
import com.example.model.Championship
import com.example.model.Disposition
import com.example.model.PromotionSave
import com.example.model.RivalPromotion
import com.example.model.SponsorDeal
import com.example.model.Wrestler
import com.example.model.WrestlerMerchEntry
import kotlin.math.roundToInt
import kotlin.random.Random

data class MerchSimulationOutcome(
    val updatedWrestlers: Map<String, Wrestler>,
    val totalMerchRevenue: Long,
    val topMerchSellers: List<WrestlerMerchEntry>
)

data class VenueAttendanceOutcome(
    val arenaName: String,
    val arenaCity: String,
    val arenaCapacity: Int,
    val arenaTier: ArenaTier,
    val arenaPrestigeBonus: Long,
    val attendance: Int,
    val ticketPriceUsed: Long,
    val gateRevenue: Long,
    val venueHeadlineNote: String?
)

data class RivalsSimulationOutcome(
    val updatedRivals: List<RivalPromotion>,
    val poachedFreeAgentIds: List<String>,
    val rivalHeadlines: List<String>
)

data class SponsorWeekOutcome(
    val updatedSponsors: List<SponsorDeal>,
    val totalSponsorPayout: Long,
    val totalMerchBoostPercent: Long,
    val sponsorNotes: List<String>
)

object BusinessAndRivalsEngine {

    fun calculateVenueAndAttendance(
        save: PromotionSave,
        overallShowRating: Int,
        bookedBookingForWeek: ArenaBooking?
    ): VenueAttendanceOutcome {
        val fallbackArena = WorldArenasAndSponsorsData.defaultArenaForTier(save.defaultVenueTierEnum, save.shortName)
        val arenaName = bookedBookingForWeek?.arenaName?.ifBlank { null }
            ?: save.selectedArenaName.ifBlank { fallbackArena.name }
        val arenaCity = bookedBookingForWeek?.let { "${it.city}, ${it.country}" }
            ?: save.selectedArenaCity.ifBlank { "${fallbackArena.city}, ${fallbackArena.country}" }
        val arenaTier = bookedBookingForWeek?.tierEnum
            ?: if (save.selectedArenaName.isNotBlank()) save.selectedArenaTierEnum else fallbackArena.tier
        val arenaCapacity = (bookedBookingForWeek?.capacity?.toInt()
            ?: if (save.selectedArenaName.isNotBlank()) save.selectedArenaCapacity.toInt() else fallbackArena.capacity)
            .coerceIn(500, 100_000)
        val arenaPrestigeBonus = bookedBookingForWeek?.prestigeBonus
            ?: WorldArenasAndSponsorsData.findArena(save.selectedArenaId)?.prestigeBonus
            ?: fallbackArena.prestigeBonus

        val ticketPrice = save.effectiveTicketPrice.coerceIn(10L, 500L)
        val fairPrice = ((save.prestige * 0.72) + if (save.pleWeek) 32.0 else 0.0) * arenaTier.ticketDemandFactor
        val priceRatio = (fairPrice / ticketPrice.toDouble()).coerceIn(0.45, 1.35)

        val buzzBonus = (save.mediaBuzz * 95L).coerceIn(-1_500L, 4_500L)
        val rawDemand = ((save.prestige * 175L) +
            (if (save.pleWeek) 19_000L else 0L) +
            (overallShowRating * 72L) +
            buzzBonus +
            Random.nextLong(-350L, 550L)) * priceRatio * arenaTier.ticketDemandFactor

        val attendance = rawDemand.roundToInt().coerceIn(450, arenaCapacity)
        val gateRevenue = attendance.toLong() * ticketPrice

        val selloutRatio = attendance.toDouble() / arenaCapacity.toDouble()
        val venueNote = when {
            selloutRatio >= 0.98 -> "SOLD OUT $arenaName ($attendance/$arenaCapacity)!"
            selloutRatio < 0.45 && arenaCapacity >= 14_000 -> "Sparse crowd at $arenaName ($attendance/$arenaCapacity) — consider a lower ticket price or theater venue."
            else -> null
        }

        return VenueAttendanceOutcome(
            arenaName = arenaName,
            arenaCity = arenaCity,
            arenaCapacity = arenaCapacity,
            arenaTier = arenaTier,
            arenaPrestigeBonus = arenaPrestigeBonus,
            attendance = attendance,
            ticketPriceUsed = ticketPrice,
            gateRevenue = gateRevenue,
            venueHeadlineNote = venueNote
        )
    }

    fun calculatePerWrestlerMerch(
        wrestlers: Map<String, Wrestler>,
        bookedWrestlerIds: Set<String>,
        winnerIds: Set<String>,
        titles: Collection<Championship>,
        attendance: Int,
        isPle: Boolean,
        sponsorMerchBoostPercent: Long
    ): MerchSimulationOutcome {
        val titleHolderIds = titles.map { it.holderId }.filter { it.isNotBlank() }.toSet()
        val boostMultiplier = 1.0 + (sponsorMerchBoostPercent.coerceIn(0L, 120L) / 100.0)
        val attendanceFactor = (attendance / 12_000.0).coerceIn(0.35, 2.6)
        val pleFactor = if (isPle) 1.35 else 1.0

        val updatedMap = wrestlers.toMutableMap()
        val entries = mutableListOf<WrestlerMerchEntry>()
        var totalMerch = 0L

        updatedMap.values.filter { it.canCompeteOnShow }.forEach { w ->
            val alignMult = if (w.dispositionEnum == Disposition.FACE) 1.18 else 0.96
            val bookedMult = if (w.id in bookedWrestlerIds) 1.32 else 0.55
            val winnerMult = if (w.id in winnerIds) 1.12 else 1.0
            val champMult = if (w.id in titleHolderIds) 1.28 else 1.0
            val starPower = ((w.overness * 0.72) + (w.charisma * 0.28)).coerceAtLeast(25.0)
            val baseSales = (starPower * starPower) * 1.45

            val weeklySales = (baseSales * alignMult * bookedMult * winnerMult * champMult * attendanceFactor * pleFactor * boostMultiplier)
                .roundToInt()
                .toLong()
                .coerceAtLeast(400L)

            totalMerch += weeklySales
            entries.add(WrestlerMerchEntry(w.id, w.name, weeklySales))
            updatedMap[w.id] = w.copy(
                weeklyMerchSales = weeklySales,
                totalMerchSales = w.totalMerchSales + weeklySales
            )
        }

        val topSellers = entries.sortedByDescending { it.amount }.take(5)
        return MerchSimulationOutcome(
            updatedWrestlers = updatedMap,
            totalMerchRevenue = totalMerch,
            topMerchSellers = topSellers
        )
    }

    fun processSponsorsForShow(sponsors: List<SponsorDeal>): SponsorWeekOutcome {
        var totalPayout = 0L
        var totalMerchBoost = 0L
        val notes = mutableListOf<String>()
        val updated = sponsors.map { sp ->
            if (!sp.isActive) {
                sp
            } else {
                totalPayout += sp.weeklyPayout
                totalMerchBoost += sp.merchBoostPercent
                val remaining = (sp.weeksRemaining - 1L).coerceAtLeast(0L)
                if (remaining == 0L) {
                    notes.add("Sponsor Expired: ${sp.brandName} deal concluded after paying final ${sp.weeklyPayout / 1000}K.")
                    sp.copy(weeksRemaining = 0L, status = "EXPIRED")
                } else {
                    sp.copy(weeksRemaining = remaining)
                }
            }
        }
        return SponsorWeekOutcome(
            updatedSponsors = updated,
            totalSponsorPayout = totalPayout,
            totalMerchBoostPercent = totalMerchBoost,
            sponsorNotes = notes
        )
    }

    fun simulateRivalPromotions(
        rivals: List<RivalPromotion>,
        freeAgents: List<Wrestler>,
        currentWeek: Long
    ): RivalsSimulationOutcome {
        val availablePool = freeAgents.filter { !it.isActiveRoster }.sortedByDescending { it.overness }.toMutableList()
        val poachedIds = mutableListOf<String>()
        val headlines = mutableListOf<String>()

        val updatedRivals = rivals.map { rival ->
            val preset = ModernRosters.presets.firstOrNull { it.id == rival.presetId }
            val showNum = currentWeek + 1L
            val (showName, isPle) = if (preset != null) {
                ModernRosters.showNameForWeek(preset, currentWeek)
            } else {
                "${rival.shortName} TV #$currentWeek" to (currentWeek % 4L == 0L)
            }

            val aggrFactor = (rival.aggressiveness - 50L) / 14.0 // -2.8 .. +3.5
            val baseScore = rival.prestige - 4.0 + aggrFactor + Random.nextDouble(-6.0, 7.0) + if (isPle) 4.0 else 0.0
            val showRating = baseScore.roundToInt().coerceIn(38, 98).toLong()

            val prestigeDelta = when {
                showRating >= 88 -> 1L
                showRating < 55 -> -1L
                else -> 0L
            }
            val tvDelta = (((showRating - (rival.prestige * 0.85)) * 0.015) + (aggrFactor * 0.015)).coerceIn(-0.18, 0.24)
            val newTv = (((rival.tvRating + tvDelta).coerceIn(0.35, 6.50)) * 100.0).roundToInt() / 100.0
            val netGain = (showRating * 2_200L) + if (isPle) 140_000L else 25_000L

            var headline = "${rival.shortName} drew $showRating% on $showName."

            // High-aggressiveness rivals occasionally sign top free agents to compete with the player
            val poachRoll = Random.nextInt(100)
            if (rival.aggressiveness >= 72L && availablePool.isNotEmpty() && rival.cash >= 120_000L && poachRoll < (rival.aggressiveness / 5)) {
                val target = availablePool.removeAt(0)
                poachedIds.add(target.id)
                headline = "${rival.shortName} aggressively signed ${target.name} away from free agency!"
                headlines.add(headline)
            } else if (showRating >= 86L && rival.aggressiveness >= 65L) {
                headlines.add("${rival.shortName} scored a $showRating% blockbuster with $showName (TV $newTv)!")
            }

            rival.copy(
                prestige = (rival.prestige + prestigeDelta).coerceIn(30L, 100L),
                tvRating = newTv,
                cash = (rival.cash + netGain).coerceAtLeast(100_000L),
                lastShowName = showName,
                lastShowRating = showRating,
                recentHeadline = headline
            )
        }

        return RivalsSimulationOutcome(
            updatedRivals = updatedRivals,
            poachedFreeAgentIds = poachedIds,
            rivalHeadlines = headlines.take(4)
        )
    }
}
