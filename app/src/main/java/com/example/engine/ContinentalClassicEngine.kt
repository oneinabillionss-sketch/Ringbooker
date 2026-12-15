package com.example.engine

import com.example.model.C2StandingRow
import com.example.model.CalendarUtils
import com.example.model.CardSegment
import com.example.model.Championship
import com.example.model.ContinentalClassicMatch
import com.example.model.ContinentalClassicTournament
import com.example.model.ContractType
import com.example.model.DivisionType
import com.example.model.ExpiringContractTarget
import com.example.model.FinishType
import com.example.model.GameDifficulty
import com.example.model.RivalPromotion
import com.example.model.SegmentKind
import com.example.model.Wrestler
import kotlin.random.Random

data class C2MatchExtraction(
    val matchId: String
)

data class ContractExpirationOutcome(
    val updatedWrestlers: Map<String, Wrestler>,
    val updatedTitles: Map<String, Championship>,
    val updatedTargets: List<ExpiringContractTarget>,
    val newlyJoinedWrestlers: List<Wrestler>,
    val events: List<String>
)

object ContinentalClassicEngine {

    private val C2_TAG_REGEX = Regex("""C2:([^\s•]+)""")

    fun extractC2MatchId(aiNotes: String): String? =
        C2_TAG_REGEX.find(aiNotes)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }

    /**
     * Picks 12 top active main-roster contenders split into 6 Blue League + 6 Gold League entrants.
     */
    fun pickDefaultEntrants(
        wrestlers: List<Wrestler>,
        division: String = "MENS"
    ): Pair<List<Wrestler>, List<Wrestler>> {
        val pool = if (division == "WOMENS") {
            wrestlers
                .filter { it.canCompeteOnShow && it.divisionEnum == DivisionType.WOMENS }
                .sortedByDescending { it.overallPower * 2 + it.overness.toInt() }
        } else {
            wrestlers
                .filter { it.canCompeteOnShow && it.divisionEnum != DivisionType.WOMENS }
                .sortedByDescending { it.overallPower * 2 + it.overness.toInt() }
                .ifEmpty {
                    wrestlers.filter { it.canCompeteOnShow }.sortedByDescending { it.overallPower }
                }
        }
        val chosen = pool.take(12)
        val blue = mutableListOf<Wrestler>()
        val gold = mutableListOf<Wrestler>()
        chosen.forEachIndexed { index, wrestler ->
            if (index % 2 == 0) blue.add(wrestler) else gold.add(wrestler)
        }
        return blue to gold
    }

    fun activeWomensTournament(tournaments: List<ContinentalClassicTournament>): ContinentalClassicTournament? =
        tournaments.firstOrNull { it.isWomensDivision && it.status != "COMPLETE" }

    fun womensCooldownRemainingWeeks(
        tournaments: List<ContinentalClassicTournament>,
        currentWeek: Long
    ): Long {
        if (activeWomensTournament(tournaments) != null) return 0L
        val latestWomens = tournaments
            .filter { it.isWomensDivision }
            .maxByOrNull { it.startWeek }
            ?: return 0L
        val unlockWeek = latestWomens.startWeek + CalendarUtils.WOMENS_C2_COOLDOWN_WEEKS
        return (unlockWeek - currentWeek).coerceAtLeast(0L)
    }

    fun canStartWomensTournament(
        tournaments: List<ContinentalClassicTournament>,
        currentWeek: Long
    ): Boolean = activeWomensTournament(tournaments) == null &&
        womensCooldownRemainingWeeks(tournaments, currentWeek) == 0L

    /**
     * Generates a Men's (November) or Women's (year-round, 1 per 52 weeks) Continental Classic
     * with 6 Blue League & 6 Gold League entrants and all 30 true round-robin matches.
     */
    fun createTournamentAndSchedule(
        year: Long,
        blueEntrants: List<Wrestler>,
        goldEntrants: List<Wrestler>,
        currentWeek: Long,
        division: String = "MENS"
    ): Pair<ContinentalClassicTournament, List<ContinentalClassicMatch>> {
        val blue6 = blueEntrants.distinctBy { it.id }.take(6)
        val gold6 = goldEntrants.distinctBy { it.id }.filter { g -> blue6.none { it.id == g.id } }.take(6)
        require(blue6.size == 6 && gold6.size == 6) {
            "Continental Classic requires 6 Blue League and 6 Gold League wrestlers."
        }

        val isWomens = division == "WOMENS"
        val startWeek = if (isWomens) currentWeek.coerceAtLeast(1L) else CalendarUtils.novemberStartWeekForYear(year)
        val tournamentId = if (isWomens) "c2_womens_w$startWeek" else "c2_y$year"
        val status = if (isWomens || currentWeek in startWeek..(startWeek + 4L)) "IN_PROGRESS" else "PLANNED"

        val tournament = ContinentalClassicTournament(
            id = tournamentId,
            year = year,
            division = if (isWomens) "WOMENS" else "MENS",
            status = status,
            startWeek = startWeek,
            blueEntrantIds = blue6.map { it.id },
            blueEntrantNames = blue6.map { it.name },
            goldEntrantIds = gold6.map { it.id },
            goldEntrantNames = gold6.map { it.name },
            championId = "",
            championName = ""
        )

        val blueMatches = generateRoundRobinMatches(
            tournamentId = tournamentId,
            year = year,
            stage = "BLUE",
            entrants = blue6,
            startWeek = startWeek
        )
        val goldMatches = generateRoundRobinMatches(
            tournamentId = tournamentId,
            year = year,
            stage = "GOLD",
            entrants = gold6,
            startWeek = startWeek
        )

        return tournament to (blueMatches + goldMatches)
    }

    /**
     * Standard 6-participant circle (Berger) pairing: every wrestler faces every other wrestler once across 5 rounds.
     * Rounds 1..5 map onto November weeks (startWeek + 0..3) and can be freely rescheduled by the player.
     */
    private fun generateRoundRobinMatches(
        tournamentId: String,
        year: Long,
        stage: String,
        entrants: List<Wrestler>,
        startWeek: Long
    ): List<ContinentalClassicMatch> {
        val fixed = entrants[0]
        val rotating = entrants.drop(1).toMutableList() // 5 elements
        val matches = mutableListOf<ContinentalClassicMatch>()

        for (round in 1..5) {
            val circle = listOf(fixed) + rotating
            val scheduledWeek = when (round) {
                1 -> startWeek
                2 -> startWeek + 1L
                3 -> if (stage == "BLUE") startWeek + 1L else startWeek + 2L
                4 -> startWeek + 2L
                else -> startWeek + 3L
            }
            val pairs = listOf(
                circle[0] to circle[5],
                circle[1] to circle[4],
                circle[2] to circle[3]
            )
            pairs.forEachIndexed { idx, (a, b) ->
                matches.add(
                    ContinentalClassicMatch(
                        id = "${tournamentId}_${stage.lowercase()}_r${round}_m${idx + 1}",
                        tournamentId = tournamentId,
                        year = year,
                        stage = stage,
                        roundNumber = round.toLong(),
                        scheduledWeek = scheduledWeek,
                        wrestlerAId = a.id,
                        wrestlerAName = a.name,
                        wrestlerBId = b.id,
                        wrestlerBName = b.name,
                        preselectedWinnerId = "",
                        preselectedWinnerName = "",
                        preselectedFinish = FinishType.CLEAN_PIN.name,
                        queuedOnCard = false,
                        completed = false
                    )
                )
            }
            // Rotate clockwise (last moves to index 0)
            val last = rotating.removeAt(rotating.lastIndex)
            rotating.add(0, last)
        }
        return matches
    }

    /**
     * Computes true AEW Continental Classic standings (Win = 3 pts, Time Limit Draw = 1 pt, Loss = 0 pts),
     * breaking ties by wins, head-to-head winner, and fewest losses.
     */
    fun computeLeagueStandings(
        tournament: ContinentalClassicTournament,
        matches: List<ContinentalClassicMatch>,
        league: String
    ): List<C2StandingRow> {
        val ids = if (league == "BLUE") tournament.blueEntrantIds else tournament.goldEntrantIds
        val names = if (league == "BLUE") tournament.blueEntrantNames else tournament.goldEntrantNames
        val leagueMatches = matches.filter { it.tournamentId == tournament.id && it.stage == league && it.completed }

        val rows = ids.mapIndexed { idx, id ->
            val name = names.getOrNull(idx) ?: id
            var wins = 0
            var draws = 0
            var losses = 0
            leagueMatches.filter { it.wrestlerAId == id || it.wrestlerBId == id }.forEach { m ->
                when {
                    m.actualFinish == FinishType.DRAW.name || m.actualWinnerId.isBlank() -> draws++
                    m.actualWinnerId == id -> wins++
                    else -> losses++
                }
            }
            C2StandingRow(
                wrestlerId = id,
                wrestlerName = name,
                league = league,
                wins = wins,
                draws = draws,
                losses = losses,
                points = (wins * 3) + draws,
                matchesPlayed = wins + draws + losses
            )
        }

        return rows.sortedWith { r1, r2 ->
            if (r1.points != r2.points) return@sortedWith r2.points.compareTo(r1.points)
            if (r1.wins != r2.wins) return@sortedWith r2.wins.compareTo(r1.wins)
            val h2h = leagueMatches.firstOrNull {
                (it.wrestlerAId == r1.wrestlerId && it.wrestlerBId == r2.wrestlerId) ||
                    (it.wrestlerAId == r2.wrestlerId && it.wrestlerBId == r1.wrestlerId)
            }
            if (h2h != null && h2h.actualFinish != FinishType.DRAW.name && h2h.actualWinnerId.isNotBlank()) {
                return@sortedWith if (h2h.actualWinnerId == r1.wrestlerId) -1 else 1
            }
            if (r1.losses != r2.losses) return@sortedWith r1.losses.compareTo(r2.losses)
            r1.wrestlerName.compareTo(r2.wrestlerName)
        }
    }

    /**
     * Generates Semifinals (Blue #1 vs Gold #2, Gold #1 vs Blue #2) once all 30 league matches are complete.
     */
    fun generateKnockoutSemifinalsIfReady(
        tournament: ContinentalClassicTournament,
        matches: List<ContinentalClassicMatch>,
        scheduledWeek: Long
    ): List<ContinentalClassicMatch> {
        val tourMatches = matches.filter { it.tournamentId == tournament.id }
        val leagueMatches = tourMatches.filter { it.isLeagueStage }
        if (leagueMatches.size < 30 || leagueMatches.any { !it.completed }) return emptyList()
        if (tourMatches.any { it.stage == "SEMIFINAL_1" || it.stage == "SEMIFINAL_2" }) return emptyList()

        val blueStandings = computeLeagueStandings(tournament, tourMatches, "BLUE")
        val goldStandings = computeLeagueStandings(tournament, tourMatches, "GOLD")
        if (blueStandings.size < 2 || goldStandings.size < 2) return emptyList()

        val blue1 = blueStandings[0]
        val blue2 = blueStandings[1]
        val gold1 = goldStandings[0]
        val gold2 = goldStandings[1]

        return listOf(
            ContinentalClassicMatch(
                id = "${tournament.id}_semi_1",
                tournamentId = tournament.id,
                year = tournament.year,
                stage = "SEMIFINAL_1",
                roundNumber = 6L,
                scheduledWeek = scheduledWeek,
                wrestlerAId = blue1.wrestlerId,
                wrestlerAName = blue1.wrestlerName,
                wrestlerBId = gold2.wrestlerId,
                wrestlerBName = gold2.wrestlerName,
                preselectedFinish = FinishType.CLEAN_PIN.name
            ),
            ContinentalClassicMatch(
                id = "${tournament.id}_semi_2",
                tournamentId = tournament.id,
                year = tournament.year,
                stage = "SEMIFINAL_2",
                roundNumber = 6L,
                scheduledWeek = scheduledWeek,
                wrestlerAId = gold1.wrestlerId,
                wrestlerAName = gold1.wrestlerName,
                wrestlerBId = blue2.wrestlerId,
                wrestlerBName = blue2.wrestlerName,
                preselectedFinish = FinishType.CLEAN_PIN.name
            )
        )
    }

    /**
     * Generates the Championship Final once both Semifinals are complete.
     */
    fun generateFinalIfReady(
        tournament: ContinentalClassicTournament,
        matches: List<ContinentalClassicMatch>,
        scheduledWeek: Long
    ): ContinentalClassicMatch? {
        val tourMatches = matches.filter { it.tournamentId == tournament.id }
        if (tourMatches.any { it.stage == "FINAL" }) return null
        val semi1 = tourMatches.firstOrNull { it.stage == "SEMIFINAL_1" && it.completed } ?: return null
        val semi2 = tourMatches.firstOrNull { it.stage == "SEMIFINAL_2" && it.completed } ?: return null

        val winner1Id = semi1.actualWinnerId.ifBlank { semi1.wrestlerAId }
        val winner1Name = semi1.actualWinnerName.ifBlank { semi1.wrestlerAName }
        val winner2Id = semi2.actualWinnerId.ifBlank { semi2.wrestlerAId }
        val winner2Name = semi2.actualWinnerName.ifBlank { semi2.wrestlerAName }

        return ContinentalClassicMatch(
            id = "${tournament.id}_final",
            tournamentId = tournament.id,
            year = tournament.year,
            stage = "FINAL",
            roundNumber = 7L,
            scheduledWeek = scheduledWeek,
            wrestlerAId = winner1Id,
            wrestlerAName = winner1Name,
            wrestlerBId = winner2Id,
            wrestlerBName = winner2Name,
            preselectedFinish = FinishType.CLEAN_PIN.name
        )
    }

    fun buildCardSegmentForC2Match(
        match: ContinentalClassicMatch,
        orderIndex: Long,
        titles: List<Championship>,
        isMainEvent: Boolean = false,
        tournamentDivision: String = "MENS"
    ): CardSegment {
        val isWomens = tournamentDivision == "WOMENS" || match.tournamentId.contains("womens", ignoreCase = true)
        val targetTitle = if (match.stage == "FINAL") {
            if (isWomens) {
                titles.firstOrNull { it.tier == "WOMENS" }
            } else {
                titles.firstOrNull { it.name.contains("Continental", ignoreCase = true) || it.shortName.contains("Continental", ignoreCase = true) }
            }
        } else null

        val cleanFinish = FinishType.fromRaw(match.preselectedFinish).let {
            if (it in listOf(FinishType.DQ, FinishType.INTERFERENCE, FinishType.PROMO)) FinishType.CLEAN_PIN else it
        }
        val effectiveWinnerId = if (cleanFinish == FinishType.DRAW) {
            ""
        } else {
            match.preselectedWinnerId.ifBlank { match.wrestlerAId }
        }
        val effectiveWinnerName = if (cleanFinish == FinishType.DRAW) {
            "Time Limit Draw"
        } else {
            match.preselectedWinnerName.ifBlank { match.wrestlerAName }
        }

        return CardSegment(
            orderIndex = orderIndex.coerceIn(0L, 20L),
            kind = SegmentKind.MATCH.name,
            segmentType = "Singles Match",
            participantIds = listOf(match.wrestlerAId, match.wrestlerBId),
            participantNames = listOf(match.wrestlerAName, match.wrestlerBName),
            winnerId = effectiveWinnerId,
            winnerName = effectiveWinnerName,
            finishType = cleanFinish.name,
            titleId = targetTitle?.id.orEmpty(),
            titleName = targetTitle?.shortName.orEmpty(),
            feudId = "",
            durationMinutes = if (match.stage == "FINAL") 24L else 18L,
            mainEvent = isMainEvent || match.stage == "FINAL",
            aiNotes = "C2:${match.id} • ${match.stageLabel} • 20-Min Limit / No Interference"
        )
    }

    fun evaluateWrittenContractExpirations(
        wrestlers: Map<String, Wrestler>,
        titles: Map<String, Championship>,
        contractTargets: List<ExpiringContractTarget>,
        rivals: List<RivalPromotion>,
        completedWeek: Long,
        nextWeek: Long,
        supportsWrittenContracts: Boolean,
        difficulty: GameDifficulty = GameDifficulty.BEGINNER
    ): ContractExpirationOutcome {
        val updatedWrestlers = wrestlers.toMutableMap()
        val updatedTitles = titles.toMutableMap()
        val events = mutableListOf<String>()
        val maxRivalAggr = rivals.maxOfOrNull { it.aggressiveness } ?: 60L

        // 1. Check active player Written contracts for open 3-month window or expiration (never expire injured talent while frozen)
        var windowAlerts = 0
        val dummySave = com.example.model.PromotionSave(shortName = "PLAYER", prestige = 85L, difficulty = difficulty.name)
        updatedWrestlers.values.filter { it.isActiveRoster && it.isWrittenContract && it.contractExpiryWeek > 0L && !it.isInjured }.forEach { w ->
            if (w.contractExpiryWeek <= completedWeek) {
                val topOffer = ContractNegotiationEngine.generateCompetingOffers(w, dummySave, rivals, maxOffers = 1).firstOrNull()
                val effectiveAggr = maxOf(maxRivalAggr, difficulty.defaultAggressiveness.toLong())
                val poachedByRival = rivals.isNotEmpty() &&
                    effectiveAggr >= 70L &&
                    (w.overness >= 78L || w.morale < 62L || difficulty.ordinal >= GameDifficulty.EXPERT.ordinal) &&
                    Random.nextInt(100) < difficulty.poachChancePercent
                updatedWrestlers[w.id] = w.copy(
                    promotionStatus = "FREE_AGENT",
                    contractType = ContractType.VERBAL.name,
                    contractExpiryWeek = 0L,
                    brandStatus = "MAIN",
                    morale = 65L,
                    salary = if (poachedByRival && difficulty.ordinal >= GameDifficulty.INTERMEDIATE.ordinal) {
                        ((w.salary * 1.15).toLong() / 500L) * 500L
                    } else {
                        w.salary
                    }
                )
                updatedTitles.values.filter { it.holderId == w.id }.forEach { t ->
                    updatedTitles[t.id] = t.copy(holderId = "", holderName = "Vacant", defenses = 0L)
                }
                if (poachedByRival && topOffer != null) {
                    events.add("Contract Expired: ${w.name}'s Written deal ended and ${topOffer.promotionShortName} immediately entered aggressive talks!")
                } else if (poachedByRival) {
                    events.add("Contract Expired: ${w.name}'s Written contract expired and rival scouts immediately entered bidding!")
                } else {
                    events.add("Contract Expired: ${w.name} departed the active roster to Free Agency after their Written deal ended.")
                }
            } else if (w.isInNegotiationWindow(nextWeek) && windowAlerts < 2) {
                val left = w.weeksUntilExpiry(nextWeek)
                events.add("Contract Window Open: ${w.name}'s Written deal expires in $left wks — 3-month negotiation window is open!")
                windowAlerts++
            }
        }

        // 2. Check rival ExpiringContractTarget deals (pre-signed arrivals or rival renewals)
        val newlyJoined = mutableListOf<Wrestler>()
        val updatedTargets = contractTargets.map { target ->
            when {
                target.status == "PRE_SIGNED" && target.expiryWeek <= completedWeek -> {
                    val useWritten = supportsWrittenContracts && target.offeredContractType == ContractType.WRITTEN.name
                    val newExpiry = if (useWritten) nextWeek + target.offeredTermWeeks.coerceAtLeast(24L) else 0L
                    val debutWrestler = Wrestler(
                        id = target.wrestlerId.ifBlank { "signed_${target.id}" },
                        name = target.name,
                        nickname = target.nickname,
                        promotionStatus = "ACTIVE",
                        contractType = if (useWritten) ContractType.WRITTEN.name else ContractType.VERBAL.name,
                        disposition = target.disposition,
                        push = target.push,
                        division = target.division,
                        gimmick = target.gimmick,
                        finisher = target.finisher,
                        brawl = target.brawl,
                        speed = target.speed,
                        technical = target.technical,
                        charisma = target.charisma,
                        overness = target.overness,
                        stamina = 95L,
                        morale = 92L,
                        temperament = target.temperament,
                        fatigue = 5L,
                        tagChemistry = 78L,
                        attitude = target.attitude,
                        moneyPriority = target.moneyPriority,
                        cardPositionPriority = target.cardPositionPriority,
                        friendshipPriority = target.friendshipPriority,
                        loyaltyPriority = target.loyaltyPriority,
                        salary = target.salary,
                        brandStatus = "MAIN",
                        contractExpiryWeek = newExpiry
                    )
                    // Avoid duplicate name if an agent already existed
                    val existingByName = updatedWrestlers.values.firstOrNull { it.name.equals(target.name, ignoreCase = true) }
                    if (existingByName != null) {
                        val merged = existingByName.copy(
                            promotionStatus = "ACTIVE",
                            contractType = debutWrestler.contractType,
                            brandStatus = "MAIN",
                            morale = 92L,
                            fatigue = 5L,
                            temperament = target.temperament,
                            attitude = target.attitude,
                            moneyPriority = target.moneyPriority,
                            cardPositionPriority = target.cardPositionPriority,
                            friendshipPriority = target.friendshipPriority,
                            loyaltyPriority = target.loyaltyPriority,
                            salary = target.salary,
                            push = target.push,
                            contractExpiryWeek = newExpiry
                        )
                        updatedWrestlers[merged.id] = merged
                    } else {
                        updatedWrestlers[debutWrestler.id] = debutWrestler
                        newlyJoined.add(debutWrestler)
                    }
                    events.add("Blockbuster Debut: ${target.name}'s ${target.currentPromotion} contract expired — now active on your roster!")
                    target.copy(status = "JOINED_PLAYER")
                }
                target.status == "NON_COMPETE" && target.expiryWeek <= completedWeek -> {
                    val existingByName = updatedWrestlers.values.firstOrNull { it.name.equals(target.name, ignoreCase = true) }
                    if (existingByName == null) {
                        val faWrestler = Wrestler(
                            id = target.wrestlerId.ifBlank { "nc_fa_${target.id}" },
                            name = target.name,
                            nickname = target.nickname,
                            promotionStatus = "FREE_AGENT",
                            contractType = ContractType.VERBAL.name,
                            disposition = target.disposition,
                            push = target.push,
                            division = target.division,
                            gimmick = target.gimmick,
                            finisher = target.finisher,
                            brawl = target.brawl,
                            speed = target.speed,
                            technical = target.technical,
                            charisma = target.charisma,
                            overness = target.overness,
                            stamina = 95L,
                            morale = 68L,
                            temperament = target.temperament,
                            fatigue = 5L,
                            tagChemistry = 78L,
                            attitude = target.attitude,
                            moneyPriority = target.moneyPriority,
                            cardPositionPriority = target.cardPositionPriority,
                            friendshipPriority = target.friendshipPriority,
                            loyaltyPriority = target.loyaltyPriority,
                            salary = target.salary,
                            brandStatus = "MAIN",
                            contractExpiryWeek = 0L
                        )
                        updatedWrestlers[faWrestler.id] = faWrestler
                        newlyJoined.add(faWrestler)
                    }
                    events.add("90-Day Clause Cleared: ${target.name} completed their ${target.currentPromotion} non-compete and entered Free Agency!")
                    target.copy(status = "CLEARED_FREE_AGENT")
                }
                target.status == "AVAILABLE" && target.expiryWeek <= completedWeek -> {
                    target.copy(
                        status = "RENEWED_BY_RIVAL",
                        expiryWeek = nextWeek + 48L
                    )
                }
                else -> target
            }
        }

        return ContractExpirationOutcome(
            updatedWrestlers = updatedWrestlers,
            updatedTitles = updatedTitles,
            updatedTargets = updatedTargets,
            newlyJoinedWrestlers = newlyJoined,
            events = events
        )
    }
}
