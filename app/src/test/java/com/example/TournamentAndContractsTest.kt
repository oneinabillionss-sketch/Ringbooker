package com.example

import com.example.data.ModernRosters
import com.example.engine.ContinentalClassicEngine
import com.example.engine.ContractNegotiationEngine
import com.example.engine.ShowSimulatorEngine
import com.example.model.CalendarUtils
import com.example.model.CardSegment
import com.example.model.ContractType
import com.example.model.DivisionType
import com.example.model.ExpiringContractTarget
import com.example.model.FinishType
import com.example.model.GameDifficulty
import com.example.model.PromotionSave
import com.example.model.PushLevel
import com.example.model.RivalPromotion
import com.example.model.SegmentKind
import com.example.model.Wrestler
import com.example.model.WrestlerAttitude
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TournamentAndContractsTest {

    @Test
    fun `AEW includes Trios division wrestlers and TRIOS championship tier`() {
        val aewBundle = ModernRosters.buildSeededCareer("aew", "user_1", aiAggressiveness = 70)
        val triosWrestlers = aewBundle.wrestlers.filter { it.isActiveRoster && it.divisionEnum == DivisionType.TRIOS }
        val triosTitle = aewBundle.titles.firstOrNull { it.id == "aew_trios" }

        assertTrue("AEW should have at least 6 active TRIOS division wrestlers", triosWrestlers.size >= 6)
        assertNotNull("AEW World Trios Championship should exist", triosTitle)
        assertEquals("TRIOS", triosTitle?.tier)
    }

    @Test
    fun `matchTypes include Trios and AEW specialty brutal match types and simulate cleanly`() {
        val expected = listOf(
            "Trios Match",
            "6-Person Trios Tag",
            "Trios Tornado Tag",
            "Anarchy in the Arena",
            "Stadium Stampede",
            "Blood & Guts",
            "Texas Death Match"
        )
        expected.forEach { format ->
            assertTrue("Missing match type: $format", format in ShowSimulatorEngine.matchTypes)
        }

        val bundle = ModernRosters.buildSeededCareer("aew", "user_1", aiAggressiveness = 65)
        val active = bundle.wrestlers.filter { it.canCompeteOnShow }.take(6)
        val seg1 = CardSegment(
            id = "seg_trios",
            orderIndex = 0,
            kind = SegmentKind.MATCH.name,
            segmentType = "Trios Match",
            participantIds = active.map { it.id },
            participantNames = active.map { it.name },
            winnerId = active.first().id,
            winnerName = active.first().name,
            finishType = FinishType.CLEAN_PIN.name,
            durationMinutes = 18L,
            mainEvent = false
        )
        val seg2 = CardSegment(
            id = "seg_anarchy",
            orderIndex = 1,
            kind = SegmentKind.MATCH.name,
            segmentType = "Anarchy in the Arena",
            participantIds = active.take(4).map { it.id },
            participantNames = active.take(4).map { it.name },
            winnerId = active[1].id,
            winnerName = active[1].name,
            finishType = FinishType.SUBMISSION.name,
            durationMinutes = 26L,
            mainEvent = true
        )

        val outcome = ShowSimulatorEngine.simulateShow(
            save = bundle.save,
            segments = listOf(seg1, seg2),
            wrestlers = bundle.wrestlers,
            titles = bundle.titles,
            feuds = bundle.feuds
        )
        assertEquals(2, outcome.report.segmentResults.size)
        assertTrue(outcome.report.overallRating in 1..100)
    }

    @Test
    fun `CalendarUtils maps weeks 41 to 44 to November every season`() {
        assertEquals(11, CalendarUtils.monthNumber(41L))
        assertEquals("November", CalendarUtils.monthName(41L))
        assertTrue(CalendarUtils.isNovember(41L))
        assertTrue(CalendarUtils.isNovember(44L))
        assertFalse(CalendarUtils.isNovember(40L))
        assertFalse(CalendarUtils.isNovember(45L))
        assertEquals(89L, CalendarUtils.novemberStartWeekForYear(2L))
        assertTrue(CalendarUtils.isNovember(89L))
    }

    @Test
    fun `Continental Classic builds 12-star 30-match schedule, tracks points and draws, and advances knockouts`() {
        val bundle = ModernRosters.buildSeededCareer("aew", "user_1", aiAggressiveness = 65)
        val (blue, gold) = ContinentalClassicEngine.pickDefaultEntrants(bundle.wrestlers)
        assertEquals(6, blue.size)
        assertEquals(6, gold.size)

        val (tournament, matches) = ContinentalClassicEngine.createTournamentAndSchedule(
            year = 1L,
            blueEntrants = blue,
            goldEntrants = gold,
            currentWeek = 1L
        )
        assertEquals("PLANNED", tournament.status)
        assertEquals(41L, tournament.startWeek)
        assertEquals(30, matches.size)
        assertEquals(15, matches.count { it.stage == "BLUE" })
        assertEquals(15, matches.count { it.stage == "GOLD" })

        // Verify each entrant has exactly 5 scheduled league matches
        (blue + gold).forEach { w ->
            val count = matches.count { it.wrestlerAId == w.id || it.wrestlerBId == w.id }
            assertEquals("Entrant ${w.name} should have 5 league matches", 5, count)
        }

        // Advance-plan a Time Limit Draw and a preselected winner, simulate on a show, and check standings
        val blueM1 = matches.first { it.stage == "BLUE" }.copy(
            preselectedWinnerId = "",
            preselectedWinnerName = "",
            preselectedFinish = FinishType.DRAW.name
        )
        val goldM1 = matches.first { it.stage == "GOLD" }.let { m ->
            m.copy(
                preselectedWinnerId = m.wrestlerAId,
                preselectedWinnerName = m.wrestlerAName,
                preselectedFinish = FinishType.CLEAN_PIN.name
            )
        }
        val allMatches = matches.map {
            when (it.id) {
                blueM1.id -> blueM1
                goldM1.id -> goldM1
                else -> it
            }
        }
        val segBlue = ContinentalClassicEngine.buildCardSegmentForC2Match(blueM1, 0L, bundle.titles)
        val segGold = ContinentalClassicEngine.buildCardSegmentForC2Match(goldM1, 1L, bundle.titles)

        val novSave = bundle.save.copy(week = 41L)
        val outcome = ShowSimulatorEngine.simulateShow(
            save = novSave,
            segments = listOf(segBlue, segGold),
            wrestlers = bundle.wrestlers,
            titles = bundle.titles,
            feuds = bundle.feuds,
            tournaments = listOf(tournament),
            tournamentMatches = allMatches
        )

        val mergedMatches = allMatches.map { m ->
            outcome.completedC2Matches.firstOrNull { it.id == m.id } ?: m
        }
        val blueStandings = ContinentalClassicEngine.computeLeagueStandings(tournament, mergedMatches, "BLUE")
        val goldStandings = ContinentalClassicEngine.computeLeagueStandings(tournament, mergedMatches, "GOLD")

        // Time-limit draw gives 1 pt to both A and B
        assertEquals(1, blueStandings.first { it.wrestlerId == blueM1.wrestlerAId }.points)
        assertEquals(1, blueStandings.first { it.wrestlerId == blueM1.wrestlerBId }.points)

        // Win gives 3 pts to winner and 0 to loser
        assertEquals(3, goldStandings.first { it.wrestlerId == goldM1.wrestlerAId }.points)
        assertEquals(0, goldStandings.first { it.wrestlerId == goldM1.wrestlerBId }.points)

        // Complete all remaining league matches and verify Semifinals generation
        val completedAllLeague = mergedMatches.map { m ->
            if (m.completed) m else m.copy(
                completed = true,
                actualWinnerId = m.wrestlerAId,
                actualWinnerName = m.wrestlerAName,
                actualFinish = FinishType.CLEAN_PIN.name
            )
        }
        val semis = ContinentalClassicEngine.generateKnockoutSemifinalsIfReady(tournament, completedAllLeague, 44L)
        assertEquals(2, semis.size)
        assertEquals("SEMIFINAL_1", semis[0].stage)
        assertEquals("SEMIFINAL_2", semis[1].stage)
    }

    @Test
    fun `AEW uses PPV terminology while WWE and NXT use PLE`() {
        val aew = PromotionSave(shortName = "AEW")
        val wwe = PromotionSave(shortName = "WWE")
        val nxt = PromotionSave(shortName = "NXT")

        assertEquals("PAY-PER-VIEW", aew.majorEventLabel)
        assertEquals("PPV", aew.majorEventShortLabel)
        assertEquals("PREMIUM LIVE EVENT", wwe.majorEventLabel)
        assertEquals("PLE", wwe.majorEventShortLabel)
        assertEquals("PLE", nxt.majorEventShortLabel)
    }

    @Test
    fun `written contracts enforce expiration and 3-month negotiation window`() {
        val target = ExpiringContractTarget(
            id = "target_demo",
            wrestlerId = "r_demo",
            name = "Demo Star",
            currentPromotion = "WWE",
            salary = 30_000L,
            expiryWeek = 20L,
            status = "PRE_SIGNED",
            offeredContractType = ContractType.WRITTEN.name,
            offeredTermWeeks = 48L
        )
        // Before 12-week window (week 7 -> 13 weeks left) cannot negotiate even if AVAILABLE
        val availTarget = target.copy(status = "AVAILABLE")
        assertFalse(availTarget.canNegotiate(currentWeek = 7L))
        // Inside 12-week window (week 8 -> 12 weeks left) free to negotiate with anyone
        assertTrue(availTarget.canNegotiate(currentWeek = 8L))

        val ownStar = Wrestler(
            id = "own_star",
            name = "Own Star",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            contractExpiryWeek = 15L
        )
        assertFalse(ownStar.isInNegotiationWindow(currentWeek = 2L))
        assertTrue(ownStar.isInNegotiationWindow(currentWeek = 3L))

        // When week reaches expiryWeek (e.g. week 20 advancing to 21), PRE_SIGNED target debuts and expired own star becomes FREE_AGENT
        val expOutcome = ContinentalClassicEngine.evaluateWrittenContractExpirations(
            wrestlers = mapOf(ownStar.id to ownStar.copy(contractExpiryWeek = 20L)),
            titles = emptyMap(),
            contractTargets = listOf(target),
            rivals = emptyList(),
            completedWeek = 20L,
            nextWeek = 21L,
            supportsWrittenContracts = true
        )
        assertEquals("FREE_AGENT", expOutcome.updatedWrestlers[ownStar.id]?.promotionStatus)
        assertEquals(ContractType.VERBAL.name, expOutcome.updatedWrestlers[ownStar.id]?.contractType)
        assertEquals(1, expOutcome.newlyJoinedWrestlers.size)
        assertEquals("Demo Star", expOutcome.newlyJoinedWrestlers.first().name)
        assertEquals("ACTIVE", expOutcome.newlyJoinedWrestlers.first().promotionStatus)
        assertEquals(69L, expOutcome.newlyJoinedWrestlers.first().contractExpiryWeek)
        assertEquals("JOINED_PLAYER", expOutcome.updatedTargets.first().status)
    }

    @Test
    fun `trios match awards wins to all 3 members of winning trio and losses to opposing 3`() {
        val bundle = ModernRosters.buildSeededCareer("aew", "user_1", aiAggressiveness = 65)
        val active = bundle.wrestlers.filter { it.canCompeteOnShow }.take(6)
        val trio1 = active.take(3)
        val trio2 = active.drop(3)

        val segTrios = CardSegment(
            id = "seg_trios_team",
            orderIndex = 0,
            kind = SegmentKind.MATCH.name,
            segmentType = "Trios Match",
            participantIds = active.map { it.id },
            participantNames = active.map { it.name },
            winnerId = trio1[1].id,
            winnerName = trio1[1].name,
            finishType = FinishType.CLEAN_PIN.name,
            durationMinutes = 16L,
            mainEvent = false
        )

        val outcome = ShowSimulatorEngine.simulateShow(
            save = bundle.save,
            segments = listOf(segTrios),
            wrestlers = bundle.wrestlers,
            titles = bundle.titles,
            feuds = bundle.feuds
        )
        val byId = outcome.updatedWrestlers.associateBy { it.id }

        trio1.forEach { member ->
            val updated = byId[member.id]!!
            assertEquals("Winning trio member ${member.name} should get +1 win", member.wins + 1L, updated.wins)
            assertEquals(member.losses, updated.losses)
        }
        trio2.forEach { member ->
            val updated = byId[member.id]!!
            assertEquals(member.wins, updated.wins)
            assertEquals("Losing trio member ${member.name} should get +1 loss", member.losses + 1L, updated.losses)
        }
        assertTrue(outcome.report.segmentResults.first().title.contains(" vs. "))
    }

    @Test
    fun `battle royale formats support up to 30 entrants with ELIMINATION finish and no pinfall losses`() {
        val brTypes = listOf(
            "Battle Royale",
            "Over-the-Top Battle Royale",
            "Casino Battle Royale",
            "Royal Rumble"
        )
        brTypes.forEach { format ->
            assertTrue("Missing Battle Royale type: $format", format in ShowSimulatorEngine.matchTypes)
            assertTrue(ShowSimulatorEngine.isBattleRoyale(format))
            assertEquals(30, ShowSimulatorEngine.maxParticipantsFor(format))
        }

        val bundle = ModernRosters.buildSeededCareer("wwe", "user_1", aiAggressiveness = 65)
        val entrants = bundle.wrestlers.filter { it.canCompeteOnShow }.take(25)
        assertTrue("WWE should have >= 25 active wrestlers for Royal Rumble", entrants.size >= 25)

        val winner = entrants.first()
        val rumble = CardSegment(
            id = "seg_rumble",
            orderIndex = 0,
            kind = SegmentKind.MATCH.name,
            segmentType = "Royal Rumble",
            participantIds = entrants.map { it.id },
            participantNames = entrants.map { it.name },
            winnerId = winner.id,
            winnerName = winner.name,
            finishType = FinishType.ELIMINATION.name,
            durationMinutes = 32L,
            mainEvent = true
        )

        val payload = rumble.toCreateMap()
        @Suppress("UNCHECKED_CAST")
        val savedIds = payload["participantIds"] as List<String>
        assertEquals(entrants.size, savedIds.size)

        val outcome = ShowSimulatorEngine.simulateShow(
            save = bundle.save,
            segments = listOf(rumble),
            wrestlers = bundle.wrestlers,
            titles = bundle.titles,
            feuds = bundle.feuds
        )
        val byId = outcome.updatedWrestlers.associateBy { it.id }

        val updatedWinner = byId[winner.id]!!
        assertEquals(winner.wins + 1L, updatedWinner.wins)
        assertTrue(updatedWinner.overness >= winner.overness)

        entrants.drop(1).forEach { eliminated ->
            val updated = byId[eliminated.id]!!
            assertEquals("Eliminated Battle Royale entrants should not get pinfall losses", eliminated.losses, updated.losses)
            if (!updated.isInjured) {
                assertTrue("Uninjured eliminated entrants should not lose morale", updated.morale >= eliminated.morale)
            }
        }
        assertTrue(outcome.report.segmentResults.first().title.startsWith("${entrants.size}-Star Royal Rumble"))
    }

    @Test
    fun `ContractNegotiationEngine locks written extensions until 3 months before expiry`() {
        val save = PromotionSave(shortName = "WWE", prestige = 88L, week = 2L)
        val star = Wrestler(
            id = "w_locked",
            name = "Locked Champion",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            contractExpiryWeek = 20L,
            morale = 95L,
            salary = 35_000L
        )
        val rivals = listOf(RivalPromotion(id = "aew", name = "AEW", shortName = "AEW", prestige = 86L, aggressiveness = 80L))
        val competing = ContractNegotiationEngine.generateCompetingOffers(star, save, rivals)

        val lockedResult = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = star,
            save = save,
            roster = listOf(star),
            competingOffers = competing,
            offeredWeeklySalary = 50_000L,
            offeredSigningBonus = 100_000L,
            promisedPush = PushLevel.MAIN_EVENT,
            termWeeks = 48L
        )
        assertFalse("Extensions must be locked outside 12-week window", lockedResult.accepted)
        assertTrue(lockedResult.headline.contains("Week 8"))

        val unlockedResult = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = star,
            save = save.copy(week = 8L),
            roster = listOf(star),
            competingOffers = competing,
            offeredWeeklySalary = 38_000L,
            offeredSigningBonus = 76_000L,
            promisedPush = PushLevel.MAIN_EVENT,
            termWeeks = 48L
        )
        assertTrue("Extensions must unlock inside 12-week window", unlockedResult.accepted)
    }

    @Test
    fun `ContractNegotiationEngine uses Morale as main driver when weighing competing offers`() {
        val save = PromotionSave(shortName = "AEW", prestige = 85L, week = 10L)
        val rivals = listOf(
            RivalPromotion(id = "wwe", name = "World Wrestling Entertainment", shortName = "WWE", prestige = 90L, aggressiveness = 82L, cash = 20_000_000L),
            RivalPromotion(id = "njpw", name = "New Japan Pro-Wrestling", shortName = "NJPW", prestige = 80L, aggressiveness = 65L, cash = 4_000_000L)
        )
        val baseStar = Wrestler(
            id = "w_morale_test",
            name = "Apex Star",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            contractExpiryWeek = 16L,
            push = PushLevel.UPPER_MIDCARD.name,
            overness = 86L,
            salary = 30_000L,
            attitude = WrestlerAttitude.PROFESSIONAL.name
        )
        val competing = ContractNegotiationEngine.generateCompetingOffers(baseStar, save, rivals)
        assertTrue("Rivals should present competing offers", competing.isNotEmpty())

        val highMoraleOutcome = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = baseStar.copy(morale = 90L),
            save = save,
            roster = listOf(baseStar),
            competingOffers = competing,
            offeredWeeklySalary = 33_000L,
            offeredSigningBonus = 60_000L,
            promisedPush = PushLevel.UPPER_MIDCARD,
            termWeeks = 48L
        )
        val lowMoraleOutcome = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = baseStar.copy(morale = 30L),
            save = save,
            roster = listOf(baseStar),
            competingOffers = competing,
            offeredWeeklySalary = 33_000L,
            offeredSigningBonus = 60_000L,
            promisedPush = PushLevel.UPPER_MIDCARD,
            termWeeks = 48L
        )
        assertTrue("High morale should favor accepting extension", highMoraleOutcome.accepted)
        assertFalse("Very low morale should reject modest offer against aggressive rival bids", lowMoraleOutcome.accepted)
        assertTrue(highMoraleOutcome.playerScore > lowMoraleOutcome.playerScore)
    }

    @Test
    fun `ContractNegotiationEngine weighs hidden attitude and personal priorities`() {
        val save = PromotionSave(shortName = "WWE", prestige = 88L, week = 12L)
        val rivals = listOf(
            RivalPromotion(id = "aew", name = "All Elite Wrestling", shortName = "AEW", prestige = 86L, aggressiveness = 88L, cash = 15_000_000L)
        )
        val partner = Wrestler(
            id = "ally_1",
            name = "Trusted Partner",
            promotionStatus = "ACTIVE",
            temperament = 90L,
            morale = 85L
        )
        val mercenary = Wrestler(
            id = "w_merc",
            name = "Cash Hunter",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            contractExpiryWeek = 18L,
            push = PushLevel.UPPER_MIDCARD.name,
            overness = 88L,
            morale = 64L,
            salary = 30_000L,
            attitude = WrestlerAttitude.MERCENARY.name,
            moneyPriority = 98L,
            cardPositionPriority = 55L,
            friendshipPriority = 20L,
            loyaltyPriority = 15L
        )
        val loyalist = mercenary.copy(
            id = "w_loyal",
            name = "Company Heart",
            attitude = WrestlerAttitude.LOYALIST.name,
            tagPartnerId = partner.id,
            tagPartnerName = partner.name,
            wins = 12L,
            moneyPriority = 30L,
            cardPositionPriority = 55L,
            friendshipPriority = 95L,
            loyaltyPriority = 98L
        )
        val competing = ContractNegotiationEngine.generateCompetingOffers(mercenary, save, rivals)

        val mercLowPay = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = mercenary,
            save = save,
            roster = listOf(mercenary, partner),
            competingOffers = competing,
            offeredWeeklySalary = 27_000L,
            offeredSigningBonus = 0L,
            promisedPush = PushLevel.UPPER_MIDCARD,
            termWeeks = 48L
        )
        val mercBigPay = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = mercenary,
            save = save,
            roster = listOf(mercenary, partner),
            competingOffers = competing,
            offeredWeeklySalary = 52_000L,
            offeredSigningBonus = 150_000L,
            promisedPush = PushLevel.UPPER_MIDCARD,
            termWeeks = 48L
        )
        val loyalSamePay = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = loyalist,
            save = save,
            roster = listOf(loyalist, partner),
            competingOffers = competing,
            offeredWeeklySalary = 27_000L,
            offeredSigningBonus = 0L,
            promisedPush = PushLevel.UPPER_MIDCARD,
            termWeeks = 48L
        )

        assertFalse("Mercenary should walk when underbid by rival", mercLowPay.accepted)
        assertTrue("Mercenary should re-sign when paid above rival market", mercBigPay.accepted)
        assertTrue("Loyalist with tag partner & high loyalty should re-sign on modest offer", loyalSamePay.accepted)
    }

    @Test
    fun `Women's Continental Classic runs any week with a strict 52-week cooldown and supports Women's stipulations`() {
        val bundle = ModernRosters.buildSeededCareer("aew", "u1", aiAggressiveness = 65)
        val (wBlue, wGold) = ContinentalClassicEngine.pickDefaultEntrants(bundle.wrestlers, division = "WOMENS")
        assertEquals(6, wBlue.size)
        assertEquals(6, wGold.size)
        assertTrue((wBlue + wGold).all { it.divisionEnum == DivisionType.WOMENS })

        assertTrue(ContinentalClassicEngine.canStartWomensTournament(emptyList(), currentWeek = 12L))
        val (womensTour, womensMatches) = ContinentalClassicEngine.createTournamentAndSchedule(
            year = 1L,
            blueEntrants = wBlue,
            goldEntrants = wGold,
            currentWeek = 12L,
            division = "WOMENS"
        )
        assertTrue(womensTour.isWomensDivision)
        assertEquals("IN_PROGRESS", womensTour.status)
        assertEquals(12L, womensTour.startWeek)
        assertEquals(30, womensMatches.size)

        val completedTour = womensTour.copy(status = "COMPLETE")
        assertFalse(ContinentalClassicEngine.canStartWomensTournament(listOf(completedTour), currentWeek = 40L))
        assertEquals(24L, ContinentalClassicEngine.womensCooldownRemainingWeeks(listOf(completedTour), currentWeek = 40L))
        assertTrue(ContinentalClassicEngine.canStartWomensTournament(listOf(completedTour), currentWeek = 64L))

        val finalMatch = ContinentalClassicEngine.buildCardSegmentForC2Match(
            match = womensMatches.first().copy(stage = "FINAL"),
            orderIndex = 0L,
            titles = bundle.titles,
            isMainEvent = true
        )
        val womensTitle = bundle.titles.first { it.tier == "WOMENS" }
        assertEquals(womensTitle.id, finalMatch.titleId)

        // Verify Women's Blood & Guts simulation
        val sixWomen = wBlue
        val womensBloodAndGuts = CardSegment(
            id = "w_bg",
            orderIndex = 0L,
            kind = SegmentKind.MATCH.name,
            segmentType = "Blood & Guts",
            participantIds = sixWomen.map { it.id },
            participantNames = sixWomen.map { it.name },
            winnerId = sixWomen.first().id,
            winnerName = sixWomen.first().name,
            finishType = FinishType.SUBMISSION.name,
            durationMinutes = 26L,
            mainEvent = true
        )
        val outcome = ShowSimulatorEngine.simulateShow(
            save = bundle.save,
            segments = listOf(womensBloodAndGuts),
            wrestlers = bundle.wrestlers,
            titles = bundle.titles,
            feuds = bundle.feuds
        )
        assertEquals(1, outcome.report.segmentResults.size)
        assertTrue(outcome.report.overallRating in 1..100)
    }

    @Test
    fun `violent match types carry higher injury risk and injured stars freeze Written contract expiry while still getting paid`() {
        val sampleStar = Wrestler(
            id = "w_inj",
            name = "Darby Allin",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            contractExpiryWeek = 10L,
            salary = 24_000L,
            stamina = 70L,
            fatigue = 60L,
            injuryName = "Rib Contusion",
            injuryWeeksRemaining = 3L
        )
        assertTrue(sampleStar.isInjured)
        assertFalse(sampleStar.canCompeteOnShow)
        assertEquals(24_000L, sampleStar.effectiveWeeklyPay(bookedOnShow = false))

        // Higher violence match probabilities > standard singles match
        val singlesProb = ShowSimulatorEngine.matchInjuryProbability("Singles Match", sampleStar.copy(injuryWeeksRemaining = 0L))
        val bloodAndGutsProb = ShowSimulatorEngine.matchInjuryProbability("Blood & Guts", sampleStar.copy(injuryWeeksRemaining = 0L))
        assertTrue("Blood & Guts must carry higher injury probability than Singles", bloodAndGutsProb > singlesProb * 4.0)

        // Simulating a week decrements injuryWeeksRemaining, freezes Written contractExpiryWeek (+1), and prevents expiration
        val save = PromotionSave(shortName = "AEW", week = 10L, cash = 2_000_000L, prestige = 85L, tvRating = 2.0)
        val healthyA = Wrestler(id = "h1", name = "Healthy A", promotionStatus = "ACTIVE", contractType = ContractType.WRITTEN.name, overness = 85L, salary = 20_000L)
        val healthyB = Wrestler(id = "h2", name = "Healthy B", promotionStatus = "ACTIVE", contractType = ContractType.WRITTEN.name, overness = 84L, salary = 20_000L)
        val seg = CardSegment(
            id = "s1",
            orderIndex = 0L,
            kind = SegmentKind.MATCH.name,
            segmentType = "Singles Match",
            participantIds = listOf(healthyA.id, healthyB.id),
            participantNames = listOf(healthyA.name, healthyB.name),
            winnerId = healthyA.id,
            winnerName = healthyA.name,
            durationMinutes = 14L,
            mainEvent = true
        )
        val outcome = ShowSimulatorEngine.simulateShow(
            save = save,
            segments = listOf(seg),
            wrestlers = listOf(healthyA, healthyB, sampleStar),
            titles = emptyList(),
            feuds = emptyList()
        )
        val updatedInjured = outcome.updatedWrestlers.first { it.id == sampleStar.id }
        assertEquals(2L, updatedInjured.injuryWeeksRemaining)
        assertEquals(11L, updatedInjured.contractExpiryWeek)
        assertEquals("ACTIVE", updatedInjured.promotionStatus)
        assertEquals(64_000L + 120_000L, outcome.report.payrollCost)
    }

    @Test
    fun `unhappy roster talent can request release and 90-day non-compete requires Written deal in principle`() {
        val save = PromotionSave(shortName = "AEW", week = 5L, cash = 5_000_000L, prestige = 86L, tvRating = 2.2)
        val unhappyStar = Wrestler(
            id = "w_unhappy",
            name = "Restless Star",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            contractExpiryWeek = 40L,
            overness = 82L,
            morale = 30L,
            salary = 25_000L,
            temperament = 45L,
            fatigue = 78L
        )
        val bookedA = Wrestler(id = "b1", name = "Booked A", promotionStatus = "ACTIVE", overness = 86L, salary = 20_000L)
        val bookedB = Wrestler(id = "b2", name = "Booked B", promotionStatus = "ACTIVE", overness = 85L, salary = 20_000L)
        val seg = CardSegment(
            id = "seg_main",
            orderIndex = 0L,
            kind = SegmentKind.MATCH.name,
            segmentType = "Singles Match",
            participantIds = listOf(bookedA.id, bookedB.id),
            participantNames = listOf(bookedA.name, bookedB.name),
            winnerId = bookedA.id,
            winnerName = bookedA.name,
            durationMinutes = 16L,
            mainEvent = true
        )

        val simOutcome = ShowSimulatorEngine.simulateShow(
            save = save,
            segments = listOf(seg),
            wrestlers = listOf(bookedA, bookedB, unhappyStar),
            titles = emptyList(),
            feuds = emptyList()
        )
        val postUnhappy = simOutcome.updatedWrestlers.first { it.id == unhappyStar.id }
        assertTrue("Low morale unbooked star should set releaseRequested", postUnhappy.releaseRequested)

        // 90-day non-compete target must require a Written deal in principle and cannot debut early
        val ncTarget = ExpiringContractTarget(
            id = "nc_star",
            wrestlerId = "wwe_nc_star",
            name = "Cut Superstar",
            currentPromotion = "WWE",
            push = PushLevel.UPPER_MIDCARD.name,
            overness = 84L,
            salary = 28_000L,
            expiryWeek = 17L, // 5 + 12 weeks notice
            status = "NON_COMPETE",
            offeredContractType = ContractType.WRITTEN.name,
            offeredTermWeeks = 48L
        )
        assertTrue(ncTarget.isNonCompeteNotice)
        assertTrue(ncTarget.requiresWrittenDealInPrinciple)
        assertTrue(ncTarget.canNegotiate(save.week))

        val verbalRejected = ContractNegotiationEngine.evaluateRivalTargetOffer(
            target = ncTarget,
            save = save,
            rivals = emptyList(),
            offeredContractType = ContractType.VERBAL,
            offeredWeeklySalary = 42_000L,
            offeredSigningBonus = 80_000L,
            promisedPush = PushLevel.MAIN_EVENT,
            termWeeks = 0L
        )
        assertFalse("Verbal deal must be rejected during 90-day non-compete notice", verbalRejected.accepted)
        assertTrue(verbalRejected.headline.contains("Written deal in principle"))

        val writtenAccepted = ContractNegotiationEngine.evaluateRivalTargetOffer(
            target = ncTarget,
            save = save,
            rivals = emptyList(),
            offeredContractType = ContractType.WRITTEN,
            offeredWeeklySalary = 36_000L,
            offeredSigningBonus = 72_000L,
            promisedPush = PushLevel.MAIN_EVENT,
            termWeeks = 48L
        )
        assertTrue("Strong Written deal in principle should be accepted during 90-day notice", writtenAccepted.accepted)

        // Before expiryWeek ends (week 10 -> 11), PRE_SIGNED non-compete star must NOT debut early
        val preSigned = ncTarget.copy(status = "PRE_SIGNED")
        val midOutcome = ContinentalClassicEngine.evaluateWrittenContractExpirations(
            wrestlers = emptyMap(),
            titles = emptyMap(),
            contractTargets = listOf(preSigned),
            rivals = emptyList(),
            completedWeek = 10L,
            nextWeek = 11L,
            supportsWrittenContracts = true
        )
        assertTrue(midOutcome.newlyJoinedWrestlers.isEmpty())
        assertEquals("PRE_SIGNED", midOutcome.updatedTargets.first().status)

        // Unsigned NON_COMPETE enters Free Agency once week 17 concludes (week 17 -> 18)
        val endOutcome = ContinentalClassicEngine.evaluateWrittenContractExpirations(
            wrestlers = emptyMap(),
            titles = emptyMap(),
            contractTargets = listOf(ncTarget),
            rivals = emptyList(),
            completedWeek = 17L,
            nextWeek = 18L,
            supportsWrittenContracts = true
        )
        assertEquals(1, endOutcome.newlyJoinedWrestlers.size)
        assertEquals("FREE_AGENT", endOutcome.newlyJoinedWrestlers.first().promotionStatus)
        assertEquals("CLEARED_FREE_AGENT", endOutcome.updatedTargets.first().status)
    }

    @Test
    fun `higher difficulty raises contract extension bars and match injury probability`() {
        val baseSave = PromotionSave(shortName = "WWE", prestige = 88L, week = 10L)
        val rivals = listOf(
            RivalPromotion(id = "aew", name = "AEW", shortName = "AEW", prestige = 86L, aggressiveness = 80L, cash = 12_000_000L)
        )
        val star = Wrestler(
            id = "w_diff",
            name = "Borderline Star",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            contractExpiryWeek = 16L,
            push = PushLevel.UPPER_MIDCARD.name,
            overness = 82L,
            morale = 78L,
            salary = 30_000L,
            attitude = WrestlerAttitude.PROFESSIONAL.name
        )

        val beginnerOffers = ContractNegotiationEngine.generateCompetingOffers(
            star,
            baseSave.copy(difficulty = GameDifficulty.BEGINNER.name),
            rivals
        )
        val diabolicalOffers = ContractNegotiationEngine.generateCompetingOffers(
            star,
            baseSave.copy(difficulty = GameDifficulty.DIABOLICAL.name),
            rivals
        )
        assertTrue(
            "Diabolical rivals should bid higher weekly salaries than Beginner",
            diabolicalOffers.first().offeredWeeklySalary > beginnerOffers.first().offeredWeeklySalary
        )

        val beginnerDecision = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = star,
            save = baseSave.copy(difficulty = GameDifficulty.BEGINNER.name),
            roster = listOf(star),
            competingOffers = beginnerOffers,
            offeredWeeklySalary = 34_000L,
            offeredSigningBonus = 60_000L,
            promisedPush = PushLevel.UPPER_MIDCARD,
            termWeeks = 48L
        )
        val diabolicalDecision = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = star,
            save = baseSave.copy(difficulty = GameDifficulty.DIABOLICAL.name),
            roster = listOf(star),
            competingOffers = diabolicalOffers,
            offeredWeeklySalary = 34_000L,
            offeredSigningBonus = 60_000L,
            promisedPush = PushLevel.UPPER_MIDCARD,
            termWeeks = 48L
        )
        assertTrue(diabolicalDecision.rivalThreshold > beginnerDecision.rivalThreshold)
        assertTrue(beginnerDecision.accepted)
        assertFalse("Modest offer accepted on Beginner should be rejected on Diabolical", diabolicalDecision.accepted)

        val singlesBeginner = ShowSimulatorEngine.matchInjuryProbability("Blood & Guts", star, difficulty = GameDifficulty.BEGINNER)
        val singlesDiabolical = ShowSimulatorEngine.matchInjuryProbability("Blood & Guts", star, difficulty = GameDifficulty.DIABOLICAL)
        assertTrue("Diabolical injury risk must exceed Beginner", singlesDiabolical > singlesBeginner)
    }
}


