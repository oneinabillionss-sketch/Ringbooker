package com.example.engine

import com.example.data.ModernRosters
import com.example.data.WorldArenasAndSponsorsData
import com.example.model.ArenaBooking
import com.example.model.CardSegment
import com.example.model.Championship
import com.example.model.ContinentalClassicMatch
import com.example.model.ContinentalClassicTournament
import com.example.model.ContractType
import com.example.model.Disposition
import com.example.model.ExpiringContractTarget
import com.example.model.Feud
import com.example.model.FinishType
import com.example.model.GameDifficulty
import com.example.model.PromotionSave
import com.example.model.PromotionStyle
import com.example.model.PushLevel
import com.example.model.RivalPromotion
import com.example.model.SegmentKind
import com.example.model.SegmentResult
import com.example.model.ShowSimulationReport
import com.example.model.SponsorDeal
import com.example.model.Wrestler
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

object ShowSimulatorEngine {

    val matchTypes = listOf(
        "Singles Match",
        "Tag Team Match",
        "Trios Match",
        "6-Person Trios Tag",
        "Trios Tornado Tag",
        "Triple Threat",
        "Fatal 4-Way",
        "Battle Royale",
        "Over-the-Top Battle Royale",
        "Casino Battle Royale",
        "Royal Rumble",
        "No DQ Street Fight",
        "Steel Cage Match",
        "Ladder Match",
        "Anarchy in the Arena",
        "Stadium Stampede",
        "Blood & Guts",
        "Texas Death Match",
        "30-Min Iron Man"
    )

    fun isTriosMatch(segmentType: String): Boolean =
        segmentType.contains("Trios", ignoreCase = true)

    fun isBattleRoyale(segmentType: String): Boolean =
        segmentType.contains("Battle Royale", ignoreCase = true) ||
            segmentType.contains("Rumble", ignoreCase = true)

    fun maxParticipantsFor(segmentType: String): Int =
        if (isBattleRoyale(segmentType)) 30 else 6

    val angleTypes = listOf(
        "In-Ring Promo",
        "Backstage Brawl",
        "Contract Signing",
        "Post-Match Beatdown",
        "Mystery Challenge",
        "Hype Video Package"
    )

    /**
     * Deterministic chemistry between two wrestlers (-8 to +12) combining hidden tagChemistry,
     * designated tagPartnerId bond, and hash-seeded in-ring chemistry.
     */
    fun computePairwiseChemistry(a: Wrestler, b: Wrestler, isTagContext: Boolean): Int {
        if (a.id == b.id) return 0
        if (a.tagPartnerId == b.id || b.tagPartnerId == a.id) {
            return if (isTagContext) 11 else 7
        }
        val ordered = listOf(a.id, b.id).sorted()
        val seed = (ordered[0] + ":" + ordered[1]).hashCode()
        val baseRoll = (abs(seed) % 13) - 5 // -5..+7
        val avgTagChem = ((a.tagChemistry + b.tagChemistry) / 2.0)
        val chemOffset = ((avgTagChem - 72.0) / 6.0).roundToInt()
        val raw = baseRoll + chemOffset
        return if (isTagContext) raw.coerceIn(-8, 12) else (raw / 2).coerceIn(-5, 8)
    }

    fun simulateShow(
        save: PromotionSave,
        segments: List<CardSegment>,
        wrestlers: List<Wrestler>,
        titles: List<Championship>,
        feuds: List<Feud>,
        rivals: List<RivalPromotion> = emptyList(),
        sponsors: List<SponsorDeal> = emptyList(),
        arenaBookings: List<ArenaBooking> = emptyList(),
        tournaments: List<ContinentalClassicTournament> = emptyList(),
        tournamentMatches: List<ContinentalClassicMatch> = emptyList(),
        contractTargets: List<ExpiringContractTarget> = emptyList()
    ): SimulationOutcome {
        val wrestlerMap = wrestlers.associateBy { it.id }.toMutableMap()
        val titleMap = titles.associateBy { it.id }.toMutableMap()
        val feudMap = feuds.associateBy { it.id }.toMutableMap()
        val c2MatchMap = tournamentMatches.associateBy { it.id }.toMutableMap()
        val tournamentMap = tournaments.associateBy { it.id }.toMutableMap()
        val style = save.styleEnum
        val difficulty = save.difficultyEnum
        val isPle = save.pleWeek

        val segmentResults = mutableListOf<SegmentResult>()
        val backstageEvents = mutableListOf<String>()
        val injuryReports = mutableListOf<String>()
        val bookedWrestlerIds = mutableSetOf<String>()
        val winnerIds = mutableSetOf<String>()
        val completedC2Matches = mutableListOf<ContinentalClassicMatch>()
        val updatedTournaments = mutableListOf<ContinentalClassicTournament>()

        // Advance recovery & freeze Written contract expiration for already-injured active wrestlers
        wrestlerMap.values.filter { it.isActiveRoster && it.isInjured }.forEach { w ->
            val nextInjuryWeeks = (w.injuryWeeksRemaining - 1L).coerceAtLeast(0L)
            val frozenExpiry = if (w.isWrittenContract && w.contractExpiryWeek > 0L) {
                w.contractExpiryWeek + 1L
            } else {
                w.contractExpiryWeek
            }
            if (nextInjuryWeeks == 0L) {
                val msg = "Medical Clearance: ${w.name} recovered from ${w.injuryName.ifBlank { "injury" }} and is cleared to compete!"
                backstageEvents.add(msg)
                injuryReports.add(msg)
            }
            wrestlerMap[w.id] = w.copy(
                injuryWeeksRemaining = nextInjuryWeeks,
                injuryName = if (nextInjuryWeeks == 0L) "" else w.injuryName,
                contractExpiryWeek = frozenExpiry,
                stamina = (w.stamina + 8L).coerceIn(15L, 100L),
                fatigue = (w.fatigue - 10L).coerceIn(0L, 100L)
            )
        }

        segments.sortedBy { it.orderIndex }.forEach { segment ->
            val participants = segment.participantIds.mapNotNull { wrestlerMap[it] }
            bookedWrestlerIds.addAll(segment.participantIds)

            val activeFeud = findMatchingFeud(segment, feudMap.values.toList())
            val title = segment.titleId.takeIf { it.isNotBlank() }?.let { titleMap[it] }

            val result = evaluateSegment(
                segment = segment,
                participants = participants,
                style = style,
                isPle = isPle,
                feud = activeFeud,
                title = title,
                backstageEvents = backstageEvents
            )
            segmentResults.add(result)

            // Resolve Continental Classic match if this segment was tagged with C2:<matchId>
            val c2MatchId = ContinentalClassicEngine.extractC2MatchId(segment.aiNotes)
            val c2Match = c2MatchId?.let { c2MatchMap[it] }
            if (c2Match != null && !c2Match.completed && segment.kindEnum == SegmentKind.MATCH) {
                val isDraw = segment.finishEnum == FinishType.DRAW
                val resolvedWinnerId = if (isDraw) {
                    ""
                } else {
                    segment.winnerId.takeIf { it == c2Match.wrestlerAId || it == c2Match.wrestlerBId }
                        ?: c2Match.preselectedWinnerId.takeIf { it == c2Match.wrestlerAId || it == c2Match.wrestlerBId }
                        ?: c2Match.wrestlerAId
                }
                val resolvedWinnerName = if (isDraw) {
                    "Time Limit Draw"
                } else {
                    wrestlerMap[resolvedWinnerId]?.name
                        ?: if (resolvedWinnerId == c2Match.wrestlerBId) c2Match.wrestlerBName else c2Match.wrestlerAName
                }
                val resolvedFinish = if (isDraw) FinishType.DRAW.name else segment.finishType
                val doneMatch = c2Match.copy(
                    completed = true,
                    actualWinnerId = resolvedWinnerId,
                    actualWinnerName = resolvedWinnerName,
                    actualFinish = resolvedFinish
                )
                c2MatchMap[doneMatch.id] = doneMatch
                completedC2Matches.add(doneMatch)

                tournamentMap[doneMatch.tournamentId]?.let { t ->
                    if (doneMatch.stage == "FINAL") {
                        val completedT = t.copy(
                            status = "COMPLETE",
                            championId = resolvedWinnerId,
                            championName = resolvedWinnerName
                        )
                        tournamentMap[t.id] = completedT
                        updatedTournaments.add(completedT)
                        backstageEvents.add("Continental Classic Crown: $resolvedWinnerName wins the Year ${t.year} C2 Final!")
                    } else if (t.status == "PLANNED") {
                        val startedT = t.copy(status = "IN_PROGRESS")
                        tournamentMap[t.id] = startedT
                        updatedTournaments.add(startedT)
                    }
                }
            }

            // Apply post-segment consequences
            var titleChangeNote: String? = null
            if (segment.kindEnum == SegmentKind.MATCH && title != null && segment.winnerId.isNotBlank()) {
                val cleanTitleChange = segment.finishEnum in listOf(
                    FinishType.CLEAN_PIN,
                    FinishType.SUBMISSION,
                    FinishType.ROLL_UP
                )
                if (cleanTitleChange && segment.winnerId != title.holderId) {
                    val newChamp = wrestlerMap[segment.winnerId]
                    if (newChamp != null) {
                        titleMap[title.id] = title.copy(
                            holderId = newChamp.id,
                            holderName = newChamp.name,
                            defenses = 0L,
                            prestige = (title.prestige + 2L).coerceIn(50L, 100L)
                        )
                        titleChangeNote = "NEW CHAMPION: ${newChamp.name} wins the ${title.shortName}!"
                        wrestlerMap[newChamp.id] = newChamp.copy(
                            overness = (newChamp.overness + 4L).coerceIn(10L, 100L),
                            morale = (newChamp.morale + 10L).coerceIn(10L, 100L)
                        )
                    }
                } else if (segment.winnerId == title.holderId) {
                    titleMap[title.id] = title.copy(
                        defenses = title.defenses + 1L,
                        prestige = (title.prestige + 1L).coerceIn(50L, 100L)
                    )
                }
            }

            if (titleChangeNote != null) {
                val lastIdx = segmentResults.lastIndex
                segmentResults[lastIdx] = segmentResults[lastIdx].copy(
                    titleChangeSummary = titleChangeNote,
                    roadAgentNotes = segmentResults[lastIdx].roadAgentNotes + titleChangeNote
                )
            }

            // Update participant stamina, hidden fatigue, overness, morale, wins/losses
            val isBattleRoyaleMatch = segment.kindEnum == SegmentKind.MATCH && isBattleRoyale(segment.segmentType)
            val isTriosTeamMatch = segment.kindEnum == SegmentKind.MATCH &&
                isTriosMatch(segment.segmentType) &&
                participants.size == 6 &&
                segment.winnerId.isNotBlank() &&
                segment.finishEnum != FinishType.DRAW
            val triosWinningTeamIds: Set<String> = if (isTriosTeamMatch) {
                val firstTrio = participants.take(3).map { it.id }.toSet()
                val secondTrio = participants.drop(3).map { it.id }.toSet()
                if (segment.winnerId in firstTrio) firstTrio else secondTrio
            } else emptySet()

            participants.forEach { p ->
                val current = wrestlerMap[p.id] ?: p
                val isMatch = segment.kindEnum == SegmentKind.MATCH
                val isHardcore = segment.segmentType in listOf(
                    "Steel Cage Match",
                    "Ladder Match",
                    "No DQ Street Fight",
                    "30-Min Iron Man",
                    "Anarchy in the Arena",
                    "Stadium Stampede",
                    "Blood & Guts",
                    "Texas Death Match"
                )
                val extraToll = if (segment.segmentType in listOf("Anarchy in the Arena", "Stadium Stampede", "Blood & Guts", "Texas Death Match")) 3L else 0L
                val staminaCost = when {
                    !isMatch -> 2L
                    isBattleRoyaleMatch -> (segment.durationMinutes / 3L + 6L).coerceIn(8L, 18L)
                    else -> (segment.durationMinutes / 2L + 8L + if (isHardcore) 5L + extraToll else 0L).coerceIn(8L, 32L)
                }
                val baseFatigueGain = when {
                    !isMatch -> -3L // Promo/angle nights let minor bruises heal
                    isBattleRoyaleMatch -> (6L + (segment.durationMinutes / 4L)).coerceIn(6L, 14L)
                    else -> (8L + (segment.durationMinutes / 3L) + if (isHardcore) 8L + extraToll else 0L).coerceIn(8L, 28L)
                }
                val fatigueGain = if (baseFatigueGain > 0L) {
                    (baseFatigueGain * difficulty.fatigueMultiplier).roundToLong().coerceIn(6L, 36L)
                } else {
                    baseFatigueGain
                }

                val isWinner = isMatch && (current.id == segment.winnerId || current.id in triosWinningTeamIds)
                if (isWinner) winnerIds.add(current.id)
                val isLoser = isMatch &&
                    !isBattleRoyaleMatch &&
                    segment.winnerId.isNotBlank() &&
                    !isWinner &&
                    segment.finishEnum != FinishType.DRAW

                val overDelta = when {
                    isBattleRoyaleMatch && isWinner -> 3L
                    isBattleRoyaleMatch -> if (result.overallScore >= 85) 1L else 0L
                    result.overallScore >= 85 && isWinner -> 2L
                    result.overallScore >= 82 -> 1L
                    result.overallScore < 55 && isLoser -> -2L
                    isWinner -> 1L
                    isLoser && segment.finishEnum == FinishType.CLEAN_PIN -> -1L
                    else -> 0L
                }

                // Hidden temperament amplifies morale swings on clean losses or main events
                val egoPenalty = if (isLoser && segment.finishEnum == FinishType.CLEAN_PIN) {
                    val tempFactor = if (current.temperament < 55L) -5L else -2L
                    val pushFactor = if (current.pushEnum == PushLevel.MAIN_EVENT) -3L else 0L
                    tempFactor + pushFactor
                } else 0L

                val moraleDelta = when {
                    isBattleRoyaleMatch && isWinner -> 6L + if (segment.mainEvent) 2L else 0L
                    isBattleRoyaleMatch -> 1L
                    isWinner -> 4L + if (segment.mainEvent) 2L else 0L
                    isLoser -> egoPenalty
                    else -> if (segment.mainEvent) 3L else 1L
                }

                if (isBattleRoyaleMatch && isWinner && participants.size >= 10) {
                    backstageEvents.add("Battle Royale Triumph: ${current.name} outlasted ${participants.size - 1} rivals in ${segment.segmentType}!")
                }

                if (isLoser && segment.finishEnum == FinishType.CLEAN_PIN && current.temperament < 50L && current.overness >= 85L) {
                    backstageEvents.add("Ego Clash: ${current.name} grumbled backstage after taking a clean pinfall.")
                }

                val newFatigue = (current.fatigue + fatigueGain).coerceIn(0L, 100L)
                if (newFatigue >= 72L && current.fatigue < 72L) {
                    backstageEvents.add("Wear & Tear: ${current.name} is accumulating heavy ring fatigue — consider a rest week or promo.")
                }

                val injuryThisMatchCap = if (segment.segmentType in listOf("Blood & Guts", "Anarchy in the Arena", "Stadium Stampede")) 2 else 1
                var updatedParticipant = current.copy(
                    stamina = (current.stamina - staminaCost).coerceIn(15L, 100L),
                    fatigue = newFatigue,
                    overness = (current.overness + overDelta).coerceIn(15L, 100L),
                    morale = (current.morale + moraleDelta).coerceIn(10L, 100L),
                    wins = current.wins + if (isWinner) 1L else 0L,
                    losses = current.losses + if (isLoser) 1L else 0L
                )

                val injuriesInSegment = participants.count { pCheck ->
                    pCheck.id != current.id && (wrestlerMap[pCheck.id]?.isInjured == true)
                }
                if (isMatch && !current.isInjured && injuriesInSegment < injuryThisMatchCap) {
                    val rolledInjury = maybeRollPostMatchInjury(
                        segmentType = segment.segmentType,
                        wrestler = updatedParticipant,
                        durationMinutes = segment.durationMinutes,
                        difficulty = difficulty
                    )
                    if (rolledInjury != null) {
                        val (injTitle, injWeeks) = rolledInjury
                        updatedParticipant = updatedParticipant.copy(
                            injuryName = injTitle,
                            injuryWeeksRemaining = injWeeks,
                            morale = (updatedParticipant.morale - 6L).coerceIn(10L, 100L)
                        )
                        val alert = "INJURY REPORT: ${updatedParticipant.name} suffered a $injTitle in ${segment.segmentType} (Out $injWeeks wks — paid & contract frozen)."
                        backstageEvents.add(alert)
                        injuryReports.add(alert)
                    }
                }

                wrestlerMap[current.id] = updatedParticipant
            }

            // Boost feud heat
            if (activeFeud != null && activeFeud.active) {
                val heatGain = when {
                    result.overallScore >= 85 -> 8L
                    result.overallScore >= 72 -> 5L
                    else -> 2L
                }
                val newHeat = (activeFeud.heat + heatGain).coerceIn(20L, 100L)
                val newIntensity = when {
                    newHeat >= 85L -> "BLOOD_FEUD"
                    newHeat >= 68L -> "HEATED"
                    else -> "WARM"
                }
                feudMap[activeFeud.id] = activeFeud.copy(
                    heat = newHeat,
                    intensity = newIntensity
                )
            }
        }

        // Locker room leadership & toxic influence across active roster
        val leaders = wrestlerMap.values.filter { it.isActiveRoster && it.temperament >= 85L && it.morale >= 75L }
        val toxicStars = wrestlerMap.values.filter { it.isActiveRoster && it.temperament < 48L && it.morale < 52L }
        val lockerRoomShift = when {
            leaders.size >= 2 && toxicStars.isEmpty() -> {
                backstageEvents.add("Locker Room Leadership: ${leaders.first().name} kept morale high backstage (+2 roster morale).")
                2L
            }
            toxicStars.isNotEmpty() -> {
                backstageEvents.add("Backstage Tension: ${toxicStars.first().name}'s frustration soured the locker room (-3 roster morale).")
                -3L
            }
            else -> 0L
        }

        // Recover stamina & hidden fatigue for unbooked active roster, apply locker room shift & contract security
        wrestlerMap.values.filter { it.isActiveRoster }.forEach { w ->
            val wasBooked = w.id in bookedWrestlerIds
            val staminaRecovery = if (!wasBooked) 20L else 0L
            val fatigueRecovery = if (!wasBooked) -18L else 0L
            val benchMoraleHit = if (!wasBooked && !w.isInjured && w.pushEnum == PushLevel.MAIN_EVENT && w.temperament < 60L) {
                if (w.isWrittenContract) {
                    backstageEvents.add("Left Off Card: Written main eventer ${w.name} was unhappy missing tonight's show.")
                    -3L
                } else {
                    backstageEvents.add("Missed Payday: Verbal star ${w.name} sat out tonight and missed an appearance fee.")
                    -5L
                }
            } else 0L
            val writtenSecurityFloor = if (w.isWrittenContract && w.morale < 65L && difficulty.ordinal < GameDifficulty.EXPERT.ordinal) 1L else 0L
            val updatedMorale = (w.morale + lockerRoomShift + benchMoraleHit + writtenSecurityFloor).coerceIn(10L, 100L)
            val nextReleaseRequested = when {
                !w.releaseRequested && w.isWrittenContract && !w.isInjured && updatedMorale <= difficulty.releaseMoraleThreshold -> {
                    backstageEvents.add("RELEASE REQUEST: Unhappy ${w.name} (Morale $updatedMorale) formally requested an immediate release!")
                    true
                }
                w.releaseRequested && updatedMorale >= 68L -> {
                    backstageEvents.add("Morale Restored: ${w.name} withdrew their release request.")
                    false
                }
                else -> w.releaseRequested
            }

            wrestlerMap[w.id] = w.copy(
                stamina = (w.stamina + staminaRecovery).coerceIn(15L, 100L),
                fatigue = (w.fatigue + fatigueRecovery).coerceIn(0L, 100L),
                morale = updatedMorale,
                releaseRequested = nextReleaseRequested
            )
        }

        feudMap.values.filter { it.active }.forEach { f ->
            feudMap[f.id] = f.copy(weeksActive = f.weeksActive + 1L)
        }

        // Weighted show score (Opener 15%, Main Event 35%, Midcard 50%)
        val overallShowRating = if (segmentResults.isEmpty()) {
            0
        } else if (segmentResults.size == 1) {
            segmentResults.first().overallScore
        } else {
            val mainIdx = segments.sortedBy { it.orderIndex }.indexOfLast { it.mainEvent }
                .let { if (it >= 0) it else segmentResults.lastIndex }
            val mainScore = segmentResults[mainIdx].overallScore
            val openerScore = segmentResults.first().overallScore
            val others = segmentResults.filterIndexed { index, _ -> index != 0 && index != mainIdx }
            val midAvg = if (others.isNotEmpty()) others.map { it.overallScore }.average() else ((mainScore + openerScore) / 2.0)
            ((openerScore * 0.15) + (midAvg * 0.50) + (mainScore * 0.35)).roundToInt().coerceIn(10, 100)
        }

        val crowdAvg = segmentResults.map { it.crowdScore }.average().takeIf { !it.isNaN() }?.roundToInt() ?: 0
        val matchAvg = segmentResults.map { it.matchScore }.average().takeIf { !it.isNaN() }?.roundToInt() ?: 0

        val expectedRating = ((save.prestige * 0.88).roundToInt() + difficulty.expectedRatingOffset).coerceAtMost(96)
        val ratingDiff = overallShowRating - expectedRating
        val missSlope = if (ratingDiff < 0 && difficulty != GameDifficulty.BEGINNER) 0.032 else 0.025
        val pleBonus = if (isPle) (0.18 - (difficulty.ordinal * 0.025)).coerceAtLeast(0.06) else 0.0
        val tvDelta = ((ratingDiff * missSlope) + pleBonus).coerceIn(-0.55, 0.55)
        val newTvRating = (save.tvRating + tvDelta).coerceIn(0.40, 6.50)
        val roundedTv = (newTvRating * 100.0).roundToInt() / 100.0

        val currentWeekBooking = arenaBookings.firstOrNull { it.weekNumber == save.week }
        val venueOutcome = BusinessAndRivalsEngine.calculateVenueAndAttendance(
            save = save,
            overallShowRating = overallShowRating,
            bookedBookingForWeek = currentWeekBooking
        )
        venueOutcome.venueHeadlineNote?.let { backstageEvents.add(it) }

        val sponsorOutcome = BusinessAndRivalsEngine.processSponsorsForShow(sponsors)
        backstageEvents.addAll(sponsorOutcome.sponsorNotes)

        val merchOutcome = BusinessAndRivalsEngine.calculatePerWrestlerMerch(
            wrestlers = wrestlerMap,
            bookedWrestlerIds = bookedWrestlerIds,
            winnerIds = winnerIds,
            titles = titleMap.values,
            attendance = venueOutcome.attendance,
            isPle = isPle,
            sponsorMerchBoostPercent = sponsorOutcome.totalMerchBoostPercent,
            revenueMultiplier = difficulty.revenueMultiplier
        )
        merchOutcome.updatedWrestlers.forEach { (id, updated) -> wrestlerMap[id] = updated }

        val activeRoster = wrestlerMap.values.filter { it.isActiveRoster }
        val talentPayroll = activeRoster.sumOf { w ->
            w.effectiveWeeklyPay(w.id in bookedWrestlerIds)
        }
        val baseProduction = if (isPle) 350_000L else 120_000L
        val productionCost = (baseProduction * difficulty.overheadMultiplier).roundToLong()
        val payrollCost = talentPayroll + productionCost
        val gateRevenue = venueOutcome.gateRevenue
        val merchRevenue = merchOutcome.totalMerchRevenue
        val sponsorRevenue = sponsorOutcome.totalSponsorPayout
        val netProfit = gateRevenue + merchRevenue + sponsorRevenue - payrollCost

        val selloutBonus = if (venueOutcome.attendance >= (venueOutcome.arenaCapacity * 0.96).roundToInt() && overallShowRating >= (80 + difficulty.expectedRatingOffset / 2)) 1L else 0L
        val prestigeShift = (difficulty.expectedRatingOffset / 2)
        val prestigeDelta = when {
            overallShowRating >= (88 + prestigeShift).coerceAtMost(96) -> 2L
            overallShowRating >= (78 + prestigeShift).coerceAtMost(90) -> 1L
            overallShowRating < (58 + prestigeShift) -> -2L
            overallShowRating < (68 + prestigeShift) -> -1L
            else -> 0L
        } + selloutBonus
        val newPrestige = (save.prestige + prestigeDelta).coerceIn(25L, 100L)

        val nextWeek = save.week + 1L
        val preset = ModernRosters.presets.firstOrNull { it.shortName == save.shortName } ?: ModernRosters.presets.first()
        val (nextShowName, nextIsPle) = ModernRosters.showNameForWeek(preset, nextWeek)

        val nextWeekBooking = arenaBookings.firstOrNull { it.weekNumber == nextWeek }
        val nextDefaultArena = WorldArenasAndSponsorsData.defaultArenaForTier(save.defaultVenueTierEnum, save.shortName)
        val nextArenaId = nextWeekBooking?.arenaId ?: nextDefaultArena.id
        val nextArenaName = nextWeekBooking?.arenaName ?: nextDefaultArena.name
        val nextArenaCity = nextWeekBooking?.let { "${it.city}, ${it.country}" } ?: "${nextDefaultArena.city}, ${nextDefaultArena.country}"
        val nextArenaCap = nextWeekBooking?.capacity ?: nextDefaultArena.capacity.toLong()
        val nextArenaTier = nextWeekBooking?.tier ?: nextDefaultArena.tier.name

        val contractOutcome = ContinentalClassicEngine.evaluateWrittenContractExpirations(
            wrestlers = wrestlerMap,
            titles = titleMap,
            contractTargets = contractTargets,
            rivals = rivals,
            completedWeek = save.week,
            nextWeek = nextWeek,
            supportsWrittenContracts = save.supportsWrittenContracts,
            difficulty = difficulty
        )
        contractOutcome.updatedWrestlers.forEach { (id, updatedW) -> wrestlerMap[id] = updatedW }
        contractOutcome.updatedTitles.forEach { (id, updatedT) -> titleMap[id] = updatedT }
        backstageEvents.addAll(contractOutcome.events)

        val newlyCreatedC2Knockouts = mutableListOf<ContinentalClassicMatch>()
        tournamentMap.values.forEach { t ->
            val currentTourMatches = c2MatchMap.values.filter { it.tournamentId == t.id }
            val semis = ContinentalClassicEngine.generateKnockoutSemifinalsIfReady(
                tournament = t,
                matches = currentTourMatches,
                scheduledWeek = nextWeek
            )
            semis.forEach { m ->
                c2MatchMap[m.id] = m
                newlyCreatedC2Knockouts.add(m)
            }
            val finalMatch = ContinentalClassicEngine.generateFinalIfReady(
                tournament = t,
                matches = c2MatchMap.values.toList(),
                scheduledWeek = nextWeek
            )
            if (finalMatch != null) {
                c2MatchMap[finalMatch.id] = finalMatch
                newlyCreatedC2Knockouts.add(finalMatch)
            }
        }
        if (newlyCreatedC2Knockouts.isNotEmpty()) {
            val stageTxt = if (newlyCreatedC2Knockouts.any { it.stage == "FINAL" }) "Final" else "Semifinals"
            backstageEvents.add("Continental Classic Update: $stageTxt bracket locked in for Week $nextWeek!")
        }

        val existingTargetNames = (contractTargets.map { it.name.lowercase() } +
            wrestlerMap.values.filter { it.isActiveRoster }.map { it.name.lowercase() }).toSet()

        val rivalsOutcome = BusinessAndRivalsEngine.simulateRivalPromotions(
            rivals = rivals,
            freeAgents = wrestlerMap.values.filter { !it.isActiveRoster },
            currentWeek = save.week,
            playerShortName = save.shortName,
            playerCash = save.cash,
            existingTargetNames = existingTargetNames,
            difficulty = difficulty
        )

        val newlyAddedFreeAgents = mutableListOf<Wrestler>()
        val existingNamesLower = wrestlerMap.values.map { it.name.lowercase() }.toMutableSet()
        rivalsOutcome.releasedFromBankruptcy.forEach { released ->
            if (released.name.lowercase() !in existingNamesLower) {
                wrestlerMap[released.id] = released
                newlyAddedFreeAgents.add(released)
                existingNamesLower.add(released.name.lowercase())
            }
        }

        val headline = when {
            overallShowRating >= 90 -> "Instant classic at ${venueOutcome.arenaName}! Fans call ${save.nextShowName} an all-time great."
            overallShowRating >= 80 -> "Strong show at ${venueOutcome.arenaName}! ${save.nextShowName} surges in buzz and TV viewership."
            overallShowRating >= 68 -> "Solid outing at ${venueOutcome.arenaName}, keeping storylines moving forward."
            else -> "Rough night at ${venueOutcome.arenaName} — fans wanted higher-stakes drama in the main event."
        }

        val updatedSave = save.copy(
            week = nextWeek,
            cash = save.cash + netProfit,
            prestige = newPrestige,
            tvRating = roundedTv,
            nextShowName = nextShowName,
            pleWeek = nextIsPle,
            lastShowRating = overallShowRating.toLong(),
            nextShowTicketPrice = 0L, // Reset one-off override back to baseline
            selectedArenaId = nextArenaId,
            selectedArenaName = nextArenaName,
            selectedArenaCity = nextArenaCity,
            selectedArenaCapacity = nextArenaCap,
            selectedArenaTier = nextArenaTier,
            mediaBuzz = (save.mediaBuzz / 2L).coerceAtLeast(0L)
        )

        val report = ShowSimulationReport(
            showName = save.nextShowName,
            week = save.week,
            pleShow = isPle,
            overallRating = overallShowRating,
            crowdScore = crowdAvg,
            matchScore = matchAvg,
            tvRating = roundedTv,
            tvDelta = (tvDelta * 100.0).roundToInt() / 100.0,
            attendance = venueOutcome.attendance,
            gateRevenue = gateRevenue,
            merchRevenue = merchRevenue,
            payrollCost = payrollCost,
            netProfit = netProfit,
            headline = headline,
            segmentResults = segmentResults,
            backstageEvents = backstageEvents.distinct().take(8),
            ticketPriceUsed = venueOutcome.ticketPriceUsed,
            arenaUsed = "${venueOutcome.arenaName} (${venueOutcome.arenaCity})",
            sponsorRevenue = sponsorRevenue,
            topMerchSellers = merchOutcome.topMerchSellers,
            rivalHeadlines = rivalsOutcome.rivalHeadlines,
            injuryReports = injuryReports.distinct()
        )

        val autoQueueNextWeekC2 = c2MatchMap.values
            .filter { !it.completed && !it.queuedOnCard && it.scheduledWeek == nextWeek }
            .sortedWith(compareBy<ContinentalClassicMatch> { it.roundNumber }.thenBy { it.stage })
            .take(10)

        return SimulationOutcome(
            report = report,
            updatedSave = updatedSave,
            updatedWrestlers = wrestlerMap.values.toList(),
            updatedTitles = titleMap.values.toList(),
            updatedFeuds = feudMap.values.toList(),
            updatedRivals = rivalsOutcome.updatedRivals,
            updatedSponsors = sponsorOutcome.updatedSponsors,
            poachedFreeAgentIds = rivalsOutcome.poachedFreeAgentIds,
            completedC2Matches = completedC2Matches,
            newlyCreatedC2Matches = newlyCreatedC2Knockouts,
            updatedTournaments = updatedTournaments.distinctBy { it.id },
            updatedContractTargets = contractOutcome.updatedTargets,
            newlyJoinedWrestlers = (contractOutcome.newlyJoinedWrestlers + newlyAddedFreeAgents).distinctBy { it.id },
            newlyCreatedContractTargets = rivalsOutcome.releasedNonCompetes,
            autoQueueNextWeekC2Matches = autoQueueNextWeekC2
        )
    }

    fun matchInjuryProbability(
        segmentType: String,
        wrestler: Wrestler,
        durationMinutes: Long = 15L,
        difficulty: GameDifficulty = GameDifficulty.BEGINNER
    ): Double = matchInjuryProbability(segmentType, wrestler.fatigue, wrestler.stamina, durationMinutes, difficulty)

    fun matchInjuryProbability(
        segmentType: String,
        fatigue: Long,
        stamina: Long,
        durationMinutes: Long,
        difficulty: GameDifficulty = GameDifficulty.BEGINNER
    ): Double {
        val base = when (segmentType) {
            "Blood & Guts", "Texas Death Match", "Anarchy in the Arena", "Stadium Stampede" -> 0.145
            "Ladder Match", "Steel Cage Match", "No DQ Street Fight", "30-Min Iron Man" -> 0.065
            "Triple Threat", "Fatal 4-Way", "Trios Tornado Tag" -> 0.032
            else -> if (isBattleRoyale(segmentType)) 0.008 else 0.015
        }
        val wearMod = if (fatigue >= 65L) 0.05 else if (fatigue >= 45L) 0.02 else 0.0
        val staminaMod = if (stamina < 45L) 0.04 else 0.0
        val lengthMod = if (durationMinutes >= 24L && !isBattleRoyale(segmentType)) 0.025 else 0.0
        return ((base + wearMod + staminaMod + lengthMod) * difficulty.injuryMultiplier).coerceIn(0.005, 0.42)
    }

    internal fun maybeRollPostMatchInjury(
        segmentType: String,
        wrestler: Wrestler,
        durationMinutes: Long,
        difficulty: GameDifficulty = GameDifficulty.BEGINNER,
        roll: Double = Random.nextDouble()
    ): Pair<String, Long>? {
        val prob = matchInjuryProbability(segmentType, wrestler.fatigue, wrestler.stamina, durationMinutes, difficulty)
        if (roll >= prob) return null

        val highViolence = segmentType in listOf(
            "Blood & Guts", "Texas Death Match", "Anarchy in the Arena", "Stadium Stampede",
            "Ladder Match", "Steel Cage Match", "No DQ Street Fight"
        )
        val severityRoll = Random.nextInt(100) + if (highViolence) 22 else 0
        return when {
            severityRoll >= 106 -> "ACL / Meniscus Tear" to Random.nextLong(24L, 35L)
            severityRoll >= 92 -> "Torn Pectoral Muscle" to Random.nextLong(16L, 25L)
            severityRoll >= 76 -> "Torn Labrum" to Random.nextLong(12L, 19L)
            severityRoll >= 56 -> "Separated Shoulder" to Random.nextLong(5L, 9L)
            severityRoll >= 38 -> "MCL Knee Sprain" to Random.nextLong(6L, 10L)
            severityRoll >= 22 -> "Broken Orbital / Nose" to Random.nextLong(4L, 7L)
            else -> "Concussion Protocol" to Random.nextLong(2L, 5L)
        }
    }

    private fun findMatchingFeud(segment: CardSegment, feuds: List<Feud>): Feud? {
        if (segment.feudId.isNotBlank()) {
            feuds.firstOrNull { it.id == segment.feudId }?.let { return it }
        }
        val ids = segment.participantIds.toSet()
        return feuds.firstOrNull { it.active && it.wrestlerAId in ids && it.wrestlerBId in ids }
    }

    private fun evaluateSegment(
        segment: CardSegment,
        participants: List<Wrestler>,
        style: PromotionStyle,
        isPle: Boolean,
        feud: Feud?,
        title: Championship?,
        backstageEvents: MutableList<String>
    ): SegmentResult {
        val notes = mutableListOf<String>()
        if (participants.isEmpty()) {
            return SegmentResult(
                segmentId = segment.id,
                title = segment.segmentType,
                kind = segment.kindEnum,
                overallScore = 50,
                crowdScore = 50,
                matchScore = 50,
                starRating = 2.5,
                winnerName = segment.winnerName,
                titleChangeSummary = null,
                roadAgentNotes = listOf("Local enhancement talent filled the slot.")
            )
        }

        val isBattleRoyale = segment.kindEnum == SegmentKind.MATCH && isBattleRoyale(segment.segmentType)
        val isTrios = segment.kindEnum == SegmentKind.MATCH && isTriosMatch(segment.segmentType)
        val statPool = if (isBattleRoyale && participants.size > 8) {
            participants.sortedByDescending { it.overness }.take(8)
        } else {
            participants
        }

        val avgOver = statPool.map { it.overness }.average()
        val avgCharisma = statPool.map { it.charisma }.average()
        val avgBrawl = statPool.map { it.brawl }.average()
        val avgSpeed = statPool.map { it.speed }.average()
        val avgTech = statPool.map { it.technical }.average()
        val avgMorale = statPool.map { it.morale }.average()
        val minStamina = statPool.minOf { it.stamina }
        val maxFatigue = statPool.maxOf { it.fatigue }

        val hasFaceAndHeel = participants.any { it.dispositionEnum == Disposition.FACE } &&
            participants.any { it.dispositionEnum == Disposition.HEEL }

        // Crowd Score
        var crowd = (avgOver * 0.72) + (avgCharisma * 0.28)
        if (segment.kindEnum == SegmentKind.MATCH) {
            if (hasFaceAndHeel) {
                crowd += 5.0
            } else if (participants.size >= 2 && style == PromotionStyle.SPORTS_ENTERTAINMENT) {
                crowd -= 4.0
                notes.add("The crowd wasn't sure who to cheer with matching alignments.")
            }
        }
        if (feud != null) {
            crowd += (feud.heat / 7.5)
            notes.add("Hot '${feud.title}' rivalry added serious crowd heat!")
        }
        if (title != null) {
            crowd += (title.prestige / 18.0)
            notes.add("${title.shortName} stakes elevated the atmosphere.")
        }
        if (isPle) crowd += 4.5
        if (segment.mainEvent) crowd += 3.0

        // Morale & Temperament influence
        val unmotivated = statPool.firstOrNull { it.morale < 48L && it.temperament < 55L }
        val lockerLeader = statPool.firstOrNull { it.temperament >= 88L && it.morale >= 80L }

        // Match / Segment Quality
        var quality = if (segment.kindEnum == SegmentKind.ANGLE) {
            var angleQ = (avgCharisma * 0.70) + (avgOver * 0.30) + when (segment.segmentType) {
                "Mystery Challenge", "Backstage Brawl" -> 5.0
                "Contract Signing" -> 4.0
                else -> 2.0
            }
            if (lockerLeader != null) angleQ += 2.5
            angleQ
        } else {
            val styleQuality = when (style) {
                PromotionStyle.SPORTS_ENTERTAINMENT -> (avgBrawl * 0.36) + (avgSpeed * 0.32) + (avgTech * 0.32)
                PromotionStyle.WORKRATE_HYBRID -> (avgSpeed * 0.42) + (avgTech * 0.38) + (avgBrawl * 0.20)
                PromotionStyle.STRONG_STYLE -> (avgBrawl * 0.42) + (avgTech * 0.42) + (avgSpeed * 0.16)
            }
            var q = styleQuality
            when (segment.segmentType) {
                "Steel Cage Match", "No DQ Street Fight" -> q += (avgBrawl - 70.0) * 0.25 + 4.0
                "Ladder Match" -> q += (avgSpeed - 70.0) * 0.28 + 4.5
                "30-Min Iron Man" -> q += (avgTech - 70.0) * 0.30 + 3.0
                "Triple Threat", "Fatal 4-Way" -> q += 3.0
                "Trios Match", "6-Person Trios Tag", "Trios Tornado Tag" -> {
                    q += (avgSpeed - 68.0) * 0.22 + 3.5 + if (participants.size == 6) 2.5 else 0.0
                    if (participants.size == 6) crowd += 2.0
                    notes.add("Rapid-fire trios tags kept the pace blistering from bell to bell.")
                }
                "Battle Royale", "Over-the-Top Battle Royale" -> {
                    crowd += 6.5 + (participants.size / 10.0).coerceAtMost(3.5)
                    q += 3.0 + if (participants.size >= 15) 2.0 else 0.0
                    notes.add("${participants.size}-competitor over-the-top chaos kept the arena on its feet!")
                }
                "Casino Battle Royale" -> {
                    crowd += 7.5 + (participants.size / 10.0).coerceAtMost(3.5)
                    q += 3.5 + if (participants.size >= 15) 2.5 else 0.0
                    notes.add("Suit-draw staggered entrances fueled nonstop Casino Battle Royale eliminations!")
                }
                "Royal Rumble" -> {
                    crowd += 9.0 + (participants.size / 10.0).coerceAtMost(4.5)
                    q += 4.5 + if (participants.size >= 25) 3.0 else if (participants.size >= 15) 1.5 else 0.0
                    notes.add("Countdown buzzer drama and surprise eliminations made this Royal Rumble electric!")
                }
                "Anarchy in the Arena" -> {
                    crowd += 6.5
                    q += (avgBrawl - 68.0) * 0.26 + 5.0
                    notes.add("Wild arena-wide chaos erupted through the concourse!")
                }
                "Stadium Stampede" -> {
                    crowd += 7.0
                    q += (avgCharisma - 68.0) * 0.20 + (avgSpeed - 68.0) * 0.18 + 5.5
                    notes.add("Cinematic stadium-scale stunts delivered unforgettable spectacle!")
                }
                "Blood & Guts" -> {
                    crowd += 6.0
                    q += (avgBrawl - 68.0) * 0.30 + 6.0 + if (feud != null) 2.5 else 0.0
                    notes.add("Brutal double-ring steel warfare pushed every faction member to the brink.")
                }
                "Texas Death Match" -> {
                    crowd += 5.0
                    q += (avgBrawl - 68.0) * 0.32 + 5.5 + if (feud != null) 2.0 else 0.0
                    notes.add("Punishing last-man-standing brutality settled scores the hard way.")
                }
            }

            // Pairwise & Tag-Team Chemistry calculation (skipped for 10-30 star Battle Royales)
            val isTag = segment.segmentType.contains("Tag", ignoreCase = true) ||
                isTrios ||
                segment.segmentType in listOf("Blood & Guts", "Anarchy in the Arena", "Stadium Stampede")
            if (participants.size >= 2 && !isBattleRoyale) {
                val pairScores = mutableListOf<Int>()
                for (i in 0 until participants.size) {
                    for (j in i + 1 until participants.size) {
                        pairScores.add(computePairwiseChemistry(participants[i], participants[j], isTag))
                    }
                }
                val chemMod = pairScores.average()
                q += chemMod
                when {
                    isTag && chemMod >= 6.0 -> notes.add("Electric unit chemistry! Crisp double-teams lifted the bout.")
                    !isTag && chemMod >= 4.5 -> notes.add("Great in-ring chemistry — their styles clicked naturally.")
                    isTag && chemMod <= -3.5 -> notes.add("Awkward unit chemistry slowed the match rhythm.")
                    !isTag && chemMod <= -2.5 -> notes.add("They lacked in-ring chemistry and missed a few transitions.")
                }
            }

            // Morale & Hidden Temperament modifier
            if (avgMorale >= 85.0) {
                q += 3.0
            } else if (unmotivated != null) {
                q -= 6.0
                notes.add("${unmotivated.name} seemed distracted and unmotivated in the ring.")
                backstageEvents.add("Motivation Dip: ${unmotivated.name}'s low morale showed during ${segment.segmentType}.")
            }

            val isC2Bout = ContinentalClassicEngine.extractC2MatchId(segment.aiNotes) != null
            when (segment.finishEnum) {
                FinishType.CLEAN_PIN, FinishType.SUBMISSION -> q += 3.5
                FinishType.ELIMINATION -> {
                    q += 3.5
                    if (isBattleRoyale) {
                        notes.add("Dramatic final over-the-top-rope elimination sealed the win!")
                    }
                }
                FinishType.DRAW -> {
                    if (isC2Bout) {
                        q += 2.5
                        crowd += 3.0
                        notes.add("20-Minute Time Limit Draw! Both Continental Classic competitors earn 1 point.")
                    } else {
                        notes.add("Time limit expired in a deadlock.")
                    }
                }
                FinishType.DQ, FinishType.INTERFERENCE -> {
                    q -= if (isC2Bout) 8.0 else 3.5
                    notes.add(
                        if (isC2Bout) "Strict Continental Classic rules forbid interference!"
                        else "A dusty finish protected the loser but frustrated purists."
                    )
                }
                else -> {}
            }

            // Hidden Fatigue & Stamina penalties
            if (minStamina < 55L && segment.durationMinutes >= 15L) {
                q -= 6.0
                notes.add("Fatigue showed down the stretch due to low stamina.")
            }
            if (maxFatigue >= 65L) {
                val fatiguePenalty = ((maxFatigue - 55L) / 4.0).coerceIn(3.0, 11.0)
                q -= fatiguePenalty
                val tiredStar = statPool.maxByOrNull { it.fatigue }?.name ?: "Talent"
                notes.add("Hidden wear-and-tear weighed on $tiredStar's timing.")
            }
            q
        }

        val variance = Random.nextDouble(-2.0, 3.0)
        val finalCrowd = (crowd + variance).roundToInt().coerceIn(25, 100)
        val finalQuality = (quality + variance).roundToInt().coerceIn(25, 100)

        val overall = if (segment.kindEnum == SegmentKind.ANGLE) {
            ((finalCrowd * 0.65) + (finalQuality * 0.35)).roundToInt().coerceIn(25, 100)
        } else {
            val crowdWeight = when (style) {
                PromotionStyle.SPORTS_ENTERTAINMENT -> 0.58
                PromotionStyle.WORKRATE_HYBRID -> 0.44
                PromotionStyle.STRONG_STYLE -> 0.40
            }
            ((finalCrowd * crowdWeight) + (finalQuality * (1.0 - crowdWeight))).roundToInt().coerceIn(25, 100)
        }

        val stars = ((overall / 20.0) * 2.0).roundToInt() / 2.0
        if (overall >= 88) {
            notes.add("Show-stealer! Fans chanted 'This is awesome' throughout.")
        } else if (notes.isEmpty()) {
            notes.add("Solid work from ${statPool.joinToString(" & ") { it.name }}.")
        }

        val titleLabel = buildString {
            when {
                isBattleRoyale || participants.size > 6 -> append("${participants.size}-Star ${segment.segmentType}")
                isTrios && participants.size == 6 -> {
                    val t1 = participants.take(3).joinToString(", ") { it.name }
                    val t2 = participants.drop(3).joinToString(", ") { it.name }
                    append("$t1 vs. $t2")
                }
                else -> append(
                    participants.joinToString(
                        if (segment.kindEnum == SegmentKind.MATCH) " vs. " else " & "
                    ) { it.name }
                )
            }
            if (title != null) append(" • ${title.shortName}")
        }

        return SegmentResult(
            segmentId = segment.id,
            title = titleLabel,
            kind = segment.kindEnum,
            overallScore = overall,
            crowdScore = finalCrowd,
            matchScore = finalQuality,
            starRating = stars.coerceIn(0.5, 5.0),
            winnerName = segment.winnerName,
            titleChangeSummary = null,
            roadAgentNotes = notes
        )
    }
}

data class SimulationOutcome(
    val report: ShowSimulationReport,
    val updatedSave: PromotionSave,
    val updatedWrestlers: List<Wrestler>,
    val updatedTitles: List<Championship>,
    val updatedFeuds: List<Feud>,
    val updatedRivals: List<RivalPromotion> = emptyList(),
    val updatedSponsors: List<SponsorDeal> = emptyList(),
    val poachedFreeAgentIds: List<String> = emptyList(),
    val completedC2Matches: List<ContinentalClassicMatch> = emptyList(),
    val newlyCreatedC2Matches: List<ContinentalClassicMatch> = emptyList(),
    val updatedTournaments: List<ContinentalClassicTournament> = emptyList(),
    val updatedContractTargets: List<ExpiringContractTarget> = emptyList(),
    val newlyJoinedWrestlers: List<Wrestler> = emptyList(),
    val newlyCreatedContractTargets: List<ExpiringContractTarget> = emptyList(),
    val autoQueueNextWeekC2Matches: List<ContinentalClassicMatch> = emptyList()
)
