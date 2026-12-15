package com.example.engine

import com.example.data.ModernRosters
import com.example.data.WorldArenasAndSponsorsData
import com.example.model.ArenaBooking
import com.example.model.ArenaTier
import com.example.model.CalendarUtils
import com.example.model.Championship
import com.example.model.ContractType
import com.example.model.Disposition
import com.example.model.ExpiringContractTarget
import com.example.model.GameDifficulty
import com.example.model.PromotionSave
import com.example.model.RivalPromotion
import com.example.model.SponsorDeal
import com.example.model.Wrestler
import com.example.model.WrestlerMerchEntry
import kotlin.math.roundToInt
import kotlin.math.roundToLong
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
    val rivalHeadlines: List<String>,
    val releasedFromBankruptcy: List<Wrestler> = emptyList(),
    val releasedNonCompetes: List<ExpiringContractTarget> = emptyList()
)

data class SponsorWeekOutcome(
    val updatedSponsors: List<SponsorDeal>,
    val totalSponsorPayout: Long,
    val totalMerchBoostPercent: Long,
    val sponsorNotes: List<String>
)

data class SponsorRenewalEvaluation(
    val allowed: Boolean,
    val tier: String, // "HIGHER", "SAME", "REFUSED", "LOCKED"
    val newWeeklyPayout: Long,
    val renewalBonus: Long,
    val headline: String,
    val reason: String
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

        val difficulty = save.difficultyEnum
        val ticketPrice = save.effectiveTicketPrice.coerceIn(10L, 500L)
        val priceElasticity = (1.0 - (difficulty.ordinal * 0.03)).coerceAtLeast(0.84)
        val fairPrice = ((save.prestige * 0.72) + if (save.pleWeek) 32.0 else 0.0) * arenaTier.ticketDemandFactor * priceElasticity
        val priceRatio = (fairPrice / ticketPrice.toDouble()).coerceIn(0.42, 1.35)

        val buzzBonus = (save.mediaBuzz * 95L).coerceIn(-1_500L, 4_500L)
        val rawDemand = ((save.prestige * 175L) +
            (if (save.pleWeek) 19_000L else 0L) +
            (overallShowRating * 72L) +
            buzzBonus +
            Random.nextLong(-350L, 550L)) * priceRatio * arenaTier.ticketDemandFactor * difficulty.revenueMultiplier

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
        sponsorMerchBoostPercent: Long,
        revenueMultiplier: Double = 1.0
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

            val weeklySales = (baseSales * alignMult * bookedMult * winnerMult * champMult * attendanceFactor * pleFactor * boostMultiplier * revenueMultiplier)
                .roundToInt()
                .toLong()
                .coerceAtLeast(300L)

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

    fun canSignNewSponsor(
        activeCount: Int,
        save: PromotionSave,
        sponsor: SponsorDeal,
        replacingExpiring: SponsorDeal? = null
    ): String? {
        if (replacingExpiring == null && activeCount >= SponsorDeal.MAX_ACTIVE_SPONSORS) {
            return "Maximum ${SponsorDeal.MAX_ACTIVE_SPONSORS} active sponsors allowed. Wait for an expiry or compare & switch an expiring deal within 90 days."
        }
        if (replacingExpiring != null && !replacingExpiring.inRenewalWindow) {
            return "Early sponsor switching is only unlocked within 90 days (12 weeks) of your current contract expiring."
        }
        if (save.exposureLevel < sponsor.minExposureLevel) {
            return "${sponsor.brandName} requires Promotion Exposure ${sponsor.minExposureLevel}/100 (currently ${save.exposureLevel}/100)."
        }
        if (save.prestige < sponsor.minPromotionPrestige) {
            return "${sponsor.brandName} requires Promotion Prestige ${sponsor.minPromotionPrestige} (currently ${save.prestige})."
        }
        return null
    }

    fun evaluateSponsorRenewal(
        save: PromotionSave,
        sponsor: SponsorDeal
    ): SponsorRenewalEvaluation {
        if (!sponsor.inRenewalWindow) {
            val unlocksIn = (sponsor.weeksRemaining - SponsorDeal.RENEWAL_WINDOW_WEEKS).coerceAtLeast(1L)
            return SponsorRenewalEvaluation(
                allowed = false,
                tier = "LOCKED",
                newWeeklyPayout = sponsor.weeklyPayout,
                renewalBonus = 0L,
                headline = "Renewal locked for $unlocksIn more wks",
                reason = "Sponsorship renewals and offer comparisons open 90 days (12 weeks) before contract expiry."
            )
        }
        val baseExposure = sponsor.signedAtExposure.takeIf { it > 0L } ?: sponsor.minExposureLevel
        val basePrestige = sponsor.signedAtPrestige.takeIf { it > 0L } ?: sponsor.minPromotionPrestige
        val exposureDelta = save.exposureLevel - baseExposure
        val prestigeDelta = save.prestige - basePrestige
        val combinedDelta = exposureDelta + prestigeDelta
        val strictness = save.difficultyEnum.sponsorDipTolerance

        return when {
            exposureDelta >= (5L + (strictness / 2L)) || prestigeDelta >= (4L + (strictness / 2L)) || combinedDelta >= (6L + strictness) -> {
                val growthPct = ((combinedDelta * 2.5).roundToInt().coerceIn(12, 35) / 100.0)
                val upgradedWeekly = (((sponsor.weeklyPayout * (1.0 + growthPct)) / 1000.0).roundToLong() * 1000L)
                    .coerceAtLeast(sponsor.weeklyPayout + 2_000L)
                val bonus = (upgradedWeekly * 1.5).roundToLong()
                SponsorRenewalEvaluation(
                    allowed = true,
                    tier = "HIGHER",
                    newWeeklyPayout = upgradedWeekly,
                    renewalBonus = bonus,
                    headline = "Upgrade Offer (+${(growthPct * 100).roundToInt()}%)",
                    reason = "Your company grew since signing (Exposure $baseExposure→${save.exposureLevel}, Prestige $basePrestige→${save.prestige})."
                )
            }
            exposureDelta >= (-7L + strictness) && prestigeDelta >= (-5L + (strictness / 2L)) && combinedDelta >= (-9L + strictness) -> {
                val bonus = (sponsor.weeklyPayout / 2L).coerceAtLeast(2_000L)
                SponsorRenewalEvaluation(
                    allowed = true,
                    tier = "SAME",
                    newWeeklyPayout = sponsor.weeklyPayout,
                    renewalBonus = bonus,
                    headline = "Flat Renewal (Same Weekly Rate)",
                    reason = "Promotion image held steady or slipped slightly since signing (Exposure $baseExposure→${save.exposureLevel})."
                )
            }
            else -> {
                SponsorRenewalEvaluation(
                    allowed = false,
                    tier = "REFUSED",
                    newWeeklyPayout = sponsor.weeklyPayout,
                    renewalBonus = 0L,
                    headline = "Renewal Refused",
                    reason = "${sponsor.brandName} declined to renew — promotion status dropped too far (Exposure $baseExposure→${save.exposureLevel}, Prestige $basePrestige→${save.prestige})."
                )
            }
        }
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
                    notes.add("Sponsor Expired: ${sp.brandName} 6-month deal concluded after paying final ${sp.weeklyPayout / 1000}K.")
                    sp.copy(weeksRemaining = 0L, status = "EXPIRED")
                } else {
                    if (remaining == SponsorDeal.RENEWAL_WINDOW_WEEKS) {
                        notes.add("Sponsor 90-Day Window: ${sp.brandName} entered its final 12 wks — renew or compare new offers!")
                    }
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
        currentWeek: Long,
        playerShortName: String = "",
        playerCash: Long = 0L,
        existingTargetNames: Set<String> = emptySet(),
        difficulty: GameDifficulty = GameDifficulty.BEGINNER
    ): RivalsSimulationOutcome {
        val availablePool = freeAgents.filter { !it.isActiveRoster }.sortedByDescending { it.overness }.toMutableList()
        val poachedIds = mutableListOf<String>()
        val headlines = mutableListOf<String>()
        val releasedFromBankruptcy = mutableListOf<Wrestler>()
        val releasedNonCompetes = mutableListOf<ExpiringContractTarget>()
        val seenTargetNames = existingTargetNames.toMutableSet()

        val wweRival = rivals.firstOrNull { it.shortName == "WWE" && it.isOperational }
        val aewRival = rivals.firstOrNull { it.shortName == "AEW" && it.isOperational }

        val updatedRivals = rivals.map { rival ->
            if (!rival.isOperational) {
                return@map rival.copy(
                    weeklyRevenue = 0L,
                    weeklyExpenses = 0L,
                    lastNetProfit = 0L
                )
            }

            val preset = ModernRosters.presets.firstOrNull { it.id == rival.presetId }
            val (showName, isPle) = if (preset != null) {
                ModernRosters.showNameForWeek(preset, currentWeek)
            } else {
                "${rival.shortName} TV #$currentWeek" to (currentWeek % 4L == 0L)
            }

            val aggrFactor = (rival.aggressiveness - 50L) / 14.0
            val baseScore = rival.prestige - 4.0 + aggrFactor + difficulty.rivalScoreBonus + Random.nextDouble(-6.0, 7.0) + if (isPle) 4.0 else 0.0
            val showRating = baseScore.roundToInt().coerceIn(38, 99).toLong()

            val prestigeGainBar = (88L - difficulty.ordinal.toLong()).coerceAtLeast(83L)
            val prestigeDelta = when {
                showRating >= prestigeGainBar -> 1L
                showRating < 55L -> -1L
                else -> 0L
            }
            val tvDelta = (((showRating - (rival.prestige * 0.85)) * 0.015) + (aggrFactor * 0.015) + (difficulty.ordinal * 0.012)).coerceIn(-0.18, 0.28)
            val newTv = (((rival.tvRating + tvDelta).coerceIn(0.35, 6.50)) * 100.0).roundToInt() / 100.0

            // Track AI promotion weekly revenue & expenses
            val poachRoll = Random.nextInt(100)
            var poachCost = 0L
            var headline = "${rival.shortName} drew $showRating% on $showName."

            val effectivePoachChance = ((rival.aggressiveness / 5).toInt() + difficulty.freeAgentPoachBonus).coerceIn(5, 85)
            val canPoachByAggr = rival.aggressiveness >= (72L - (difficulty.ordinal * 4L)).coerceAtLeast(52L)
            if (canPoachByAggr && availablePool.isNotEmpty() && rival.cash >= 220_000L && poachRoll < effectivePoachChance) {
                val target = availablePool.removeAt(0)
                poachedIds.add(target.id)
                poachCost = target.salary.coerceAtLeast(15_000L) * 2L
                headline = "${rival.shortName} aggressively signed ${target.name} away from free agency!"
                headlines.add(headline)
            } else if (showRating >= 86L && rival.aggressiveness >= 65L) {
                headlines.add("${rival.shortName} scored a $showRating% blockbuster with $showName (TV $newTv)!")
            }

            val partnershipBonus = if (rival.partneredWithAew) 18_000L else 0L
            val baseRevenue = (
                (rival.prestige * 1_650L) +
                    (newTv * 58_000.0).roundToLong() +
                    (showRating * 1_550L) +
                    partnershipBonus +
                    if (isPle) 185_000L else 0L
                ).coerceAtLeast(28_000L)
            val weeklyRevenue = (baseRevenue * difficulty.rivalRevenueMultiplier).roundToLong()

            val ratingPenaltyCost = if (showRating < rival.prestige - 6L) (rival.prestige - showRating) * 2_200L else 0L
            val marketVariance = Random.nextLong(-8_000L, 18_000L)
            val expenseEfficiency = (1.0 - (difficulty.ordinal * 0.04)).coerceAtLeast(0.80)
            val weeklyExpenses = ((
                35_000L +
                    (rival.prestige * 1_480L) +
                    (rival.aggressiveness * 1_180L) +
                    (newTv * 32_000.0).roundToLong() +
                    (if (isPle) 145_000L else 0L) +
                    poachCost +
                    ratingPenaltyCost +
                    marketVariance
                ) * expenseEfficiency).roundToLong().coerceAtLeast(32_000L)

            val netProfit = weeklyRevenue - weeklyExpenses
            val updatedCash = rival.cash + netProfit
            val lossWeeks = if (netProfit < 0L) rival.consecutiveLossWeeks + 1L else 0L

            val distressCashThreshold = when (rival.shortName) {
                "WWE", "AEW" -> 1_200_000L
                "NXT", "NJPW", "TNA", "CMLL", "AAA" -> 450_000L
                else -> 260_000L
            }

            var newStatus = rival.financialStatus
            var buyoutTarget = rival.buyoutTargetPromotion
            var askingPrice = rival.buyoutAskingPrice
            var ownedBy = rival.ownedByPromotion
            var partneredWithAew = rival.partneredWithAew
            var finalCash = updatedCash

            if (rival.financialStatus == "FOR_SALE") {
                val targetName = rival.buyoutTargetPromotion.ifBlank { chooseBuyoutSuitor(rival, playerShortName) }
                val playerCanRespond = targetName.equals(playerShortName, ignoreCase = true)
                if (!playerCanRespond) {
                    val aiBuyer = when (targetName) {
                        "WWE" -> wweRival
                        "AEW" -> aewRival
                        else -> null
                    }
                    if (aiBuyer != null && aiBuyer.cash >= askingPrice * 2L && aiBuyer.aggressiveness >= 55L) {
                        newStatus = "ACQUIRED"
                        ownedBy = targetName
                        buyoutTarget = ""
                        askingPrice = 0L
                        partneredWithAew = false
                        headline = "$targetName completed a strategic buyout of ${rival.name}!"
                        headlines.add(headline)
                    } else if (updatedCash <= 0L || lossWeeks >= 4L) {
                        newStatus = "BANKRUPT"
                        finalCash = 0L
                        buyoutTarget = ""
                        askingPrice = 0L
                        partneredWithAew = false
                        val released = buildBankruptcyFreeAgents(rival)
                        releasedFromBankruptcy.addAll(released)
                        headline = "BANKRUPTCY: ${rival.shortName} ceased operations and released ${released.size} stars into free agency!"
                        headlines.add(headline)
                    }
                } else if (updatedCash <= -250_000L || lossWeeks >= 7L) {
                    // Even if player didn't respond in time, extreme insolvency forces bankruptcy
                    newStatus = "BANKRUPT"
                    finalCash = 0L
                    buyoutTarget = ""
                    askingPrice = 0L
                    partneredWithAew = false
                    val released = buildBankruptcyFreeAgents(rival)
                    releasedFromBankruptcy.addAll(released)
                    headline = "BANKRUPTCY: ${rival.shortName} folded after failing to secure a $playerShortName buyout!"
                    headlines.add(headline)
                }
            } else if (updatedCash <= 0L || (updatedCash < distressCashThreshold && lossWeeks >= 3L)) {
                val targetName = chooseBuyoutSuitor(rival, playerShortName)
                val price = ((rival.prestige * 11_000L) + 220_000L).coerceIn(220_000L, 4_200_000L)
                val playerIsSuitor = targetName.equals(playerShortName, ignoreCase = true)

                if (playerIsSuitor) {
                    newStatus = "FOR_SALE"
                    buyoutTarget = targetName
                    askingPrice = price
                    headline = "BUYOUT OFFER: ${rival.shortName} approached $playerShortName for a $${price / 1000}K buyout!"
                    headlines.add(headline)
                } else {
                    val aiBuyer = if (targetName == "WWE") wweRival else aewRival
                    if (aiBuyer != null && aiBuyer.cash >= price * 2L && aiBuyer.aggressiveness >= 60L) {
                        newStatus = "ACQUIRED"
                        ownedBy = targetName
                        buyoutTarget = ""
                        askingPrice = 0L
                        partneredWithAew = false
                        headline = "$targetName bought out financially distressed ${rival.name}!"
                        headlines.add(headline)
                    } else if (updatedCash <= 0L) {
                        newStatus = "BANKRUPT"
                        finalCash = 0L
                        buyoutTarget = ""
                        askingPrice = 0L
                        partneredWithAew = false
                        val released = buildBankruptcyFreeAgents(rival)
                        releasedFromBankruptcy.addAll(released)
                        headline = "BANKRUPTCY: ${rival.shortName} declared bankruptcy and released ${released.size} stars to free agency!"
                        headlines.add(headline)
                    } else {
                        newStatus = "FOR_SALE"
                        buyoutTarget = targetName
                        askingPrice = price
                    }
                }
            } else if (netProfit < 0L && (lossWeeks >= 2L || updatedCash < distressCashThreshold * 2L)) {
                newStatus = "STRUGGLING"
            } else if (netProfit >= 0L && updatedCash >= distressCashThreshold * 2L) {
                newStatus = "HEALTHY"
                buyoutTarget = ""
                askingPrice = 0L
            }

            // Operational AI promotions must serve 90 days (12 weeks) notice when cutting Written-tier talent
            if (newStatus in setOf("HEALTHY", "STRUGGLING") &&
                releasedNonCompetes.isEmpty() &&
                rival.shortName.uppercase() in setOf("WWE", "AEW", "NXT", "NJPW", "TNA") &&
                (netProfit < 0L || Random.nextInt(100) < 12) &&
                Random.nextInt(100) < 28
            ) {
                val candidate = ModernRosters.rosterForPreset(rival.presetId)
                    .filter {
                        it.overness in 68L..88L &&
                            it.name.lowercase() !in seenTargetNames
                    }
                    .shuffled()
                    .firstOrNull()
                if (candidate != null) {
                    seenTargetNames.add(candidate.name.lowercase())
                    val noticeTarget = ExpiringContractTarget(
                        id = sanitizeDocId("nc_${rival.presetId}_${candidate.id}_w$currentWeek"),
                        wrestlerId = candidate.id,
                        name = candidate.name,
                        nickname = candidate.nickname,
                        currentPromotion = rival.shortName,
                        disposition = candidate.disposition,
                        push = candidate.push,
                        division = candidate.division,
                        gimmick = candidate.gimmick,
                        finisher = candidate.finisher,
                        brawl = candidate.brawl,
                        speed = candidate.speed,
                        technical = candidate.technical,
                        charisma = candidate.charisma,
                        overness = candidate.overness,
                        morale = 52L,
                        temperament = candidate.temperament,
                        attitude = candidate.attitude,
                        moneyPriority = candidate.moneyPriority,
                        cardPositionPriority = candidate.cardPositionPriority,
                        friendshipPriority = candidate.friendshipPriority,
                        loyaltyPriority = candidate.loyaltyPriority,
                        salary = candidate.salary,
                        expiryWeek = currentWeek + CalendarUtils.NEGOTIATION_WINDOW_WEEKS,
                        status = "NON_COMPETE",
                        offeredContractType = ContractType.WRITTEN.name,
                        offeredTermWeeks = 48L
                    )
                    releasedNonCompetes.add(noticeTarget)
                    headlines.add("90-DAY NOTICE: ${rival.shortName} released ${candidate.name} (eligible to debut after Wk ${noticeTarget.expiryWeek}; Written deal in principle open).")
                }
            }

            rival.copy(
                prestige = (rival.prestige + prestigeDelta).coerceIn(30L, 100L),
                tvRating = newTv,
                cash = finalCash.coerceAtLeast(0L),
                lastShowName = showName,
                lastShowRating = showRating,
                recentHeadline = headline,
                weeklyRevenue = weeklyRevenue,
                weeklyExpenses = weeklyExpenses,
                lastNetProfit = netProfit,
                consecutiveLossWeeks = lossWeeks,
                financialStatus = newStatus,
                buyoutTargetPromotion = buyoutTarget,
                buyoutAskingPrice = askingPrice,
                ownedByPromotion = ownedBy,
                partneredWithAew = partneredWithAew
            )
        }

        return RivalsSimulationOutcome(
            updatedRivals = updatedRivals,
            poachedFreeAgentIds = poachedIds,
            rivalHeadlines = headlines.take(5),
            releasedFromBankruptcy = releasedFromBankruptcy,
            releasedNonCompetes = releasedNonCompetes
        )
    }

    private fun chooseBuyoutSuitor(rival: RivalPromotion, playerShortName: String): String = when {
        rival.shortName.equals("WWE", ignoreCase = true) -> "AEW"
        rival.shortName.equals("AEW", ignoreCase = true) -> "WWE"
        rival.partneredWithAew -> "AEW"
        playerShortName.equals("AEW", ignoreCase = true) && rival.shortName != "NXT" -> "AEW"
        playerShortName.equals("WWE", ignoreCase = true) -> "WWE"
        rival.presetId in setOf("roh", "njpw", "cmll", "revpro", "gcw", "stardom", "tjpw", "ddt") -> "AEW"
        else -> "WWE"
    }

    fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "id_${Random.nextInt(10000, 99999)}" }

    fun buildBankruptcyFreeAgents(rival: RivalPromotion, limit: Int = 3): List<Wrestler> =
        ModernRosters.rosterForPreset(rival.presetId)
            .sortedByDescending { it.overness }
            .take(limit)
            .map { w ->
                w.copy(
                    id = sanitizeDocId("fa_${rival.presetId}_${w.id}"),
                    promotionStatus = "FREE_AGENT",
                    contractType = com.example.model.ContractType.VERBAL.name,
                    contractExpiryWeek = 0L,
                    brandStatus = "MAIN",
                    morale = 64L,
                    releaseRequested = false,
                    partnerPromotion = "",
                    partnershipDealType = "NONE"
                )
            }
}
