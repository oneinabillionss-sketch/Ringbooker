package com.example

import com.example.data.ModernRosters
import com.example.engine.ContinentalClassicEngine
import com.example.engine.ShowSimulatorEngine
import com.example.model.CalendarUtils
import com.example.model.CardSegment
import com.example.model.ContractType
import com.example.model.DivisionType
import com.example.model.ExpiringContractTarget
import com.example.model.FinishType
import com.example.model.PromotionSave
import com.example.model.SegmentKind
import com.example.model.Wrestler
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
}
