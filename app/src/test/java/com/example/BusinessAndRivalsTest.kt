package com.example

import com.example.data.ModernRosters
import com.example.data.WorldArenasAndSponsorsData
import com.example.engine.BusinessAndRivalsEngine
import com.example.engine.ShowSimulatorEngine
import com.example.model.ArenaBooking
import com.example.model.ArenaTier
import com.example.model.CardSegment
import com.example.model.ContractType
import com.example.model.PromotionSave
import com.example.model.SegmentKind
import com.example.model.SponsorDeal
import com.example.model.Wrestler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessAndRivalsTest {

    @Test
    fun nxtProspectsAreIneligibleUntilCalledUpToMainRoster() {
        val nxtStar = Wrestler(
            id = "wwe_nxt_1",
            name = "Tony D'Angelo",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            brandStatus = "NXT"
        )
        assertTrue(nxtStar.isActiveRoster)
        assertTrue(nxtStar.isNxtTalent)
        assertFalse(nxtStar.canCompeteOnShow)

        val calledUp = nxtStar.copy(brandStatus = "MAIN")
        assertFalse(calledUp.isNxtTalent)
        assertTrue(calledUp.canCompeteOnShow)
    }

    @Test
    fun showSimulationAppliesTicketOverrideResetsItAndPaysPerWrestlerMerchAndSponsors() {
        val save = PromotionSave(
            userId = "u1",
            promotionName = "World Wrestling Entertainment",
            shortName = "WWE",
            week = 1L,
            cash = 5_000_000L,
            prestige = 90L,
            tvRating = 3.0,
            tvNetwork = "Netflix",
            nextShowName = "RAW #1",
            baseTicketPrice = 60L,
            nextShowTicketPrice = 120L,
            selectedArenaId = "arena_msg",
            selectedArenaName = "Madison Square Garden",
            selectedArenaCity = "New York, NY, USA",
            selectedArenaCapacity = 19_500L,
            selectedArenaTier = ArenaTier.ARENA.name
        )
        val starA = Wrestler(
            id = "s1",
            name = "Cody Rhodes",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            overness = 95L,
            charisma = 94L,
            salary = 50_000L,
            brandStatus = "MAIN"
        )
        val starB = Wrestler(
            id = "s2",
            name = "Seth Rollins",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            overness = 92L,
            charisma = 90L,
            salary = 45_000L,
            brandStatus = "MAIN"
        )
        val sponsor = SponsorDeal(
            id = "sp1",
            brandName = "Apex Energy",
            advertiserPrestige = 88L,
            minPromotionPrestige = 70L,
            weeklyPayout = 150_000L,
            signingBonus = 300_000L,
            merchBoostPercent = 20L,
            weeksRemaining = 1L,
            status = "ACTIVE"
        )
        val arenaBooking = ArenaBooking(
            weekNumber = 1L,
            arenaId = "arena_tokyo_dome",
            arenaName = "Tokyo Dome",
            city = "Tokyo",
            country = "Japan",
            tier = ArenaTier.STADIUM.name,
            capacity = 55_000L,
            rentalCost = 620_000L,
            prestigeBonus = 17L
        )
        val segment = CardSegment(
            id = "seg_1",
            orderIndex = 0L,
            kind = SegmentKind.MATCH.name,
            segmentType = "Singles Match",
            participantIds = listOf(starA.id, starB.id),
            participantNames = listOf(starA.name, starB.name),
            winnerId = starA.id,
            winnerName = starA.name,
            durationMinutes = 18L,
            mainEvent = true
        )

        val outcome = ShowSimulatorEngine.simulateShow(
            save = save,
            segments = listOf(segment),
            wrestlers = listOf(starA, starB),
            titles = emptyList(),
            feuds = emptyList(),
            sponsors = listOf(sponsor),
            arenaBookings = listOf(arenaBooking)
        )

        // One-show ticket override used, then reset to 0 for future weeks
        assertEquals(120L, outcome.report.ticketPriceUsed)
        assertEquals(0L, outcome.updatedSave.nextShowTicketPrice)
        assertEquals(60L, outcome.updatedSave.baseTicketPrice)
        assertEquals(60L, outcome.updatedSave.effectiveTicketPrice)

        // Arena used & attendance capped inside booked stadium capacity
        assertTrue(outcome.report.arenaUsed.contains("Tokyo Dome"))
        assertTrue(outcome.report.attendance in 450..55_000)

        // Sponsor paid and expired after 1 week remaining
        assertEquals(150_000L, outcome.report.sponsorRevenue)
        assertEquals("EXPIRED", outcome.updatedSponsors.first().status)
        assertEquals(0L, outcome.updatedSponsors.first().weeksRemaining)

        // Per-wrestler merch calculated and summed accurately
        val updatedA = outcome.updatedWrestlers.first { it.id == starA.id }
        val updatedB = outcome.updatedWrestlers.first { it.id == starB.id }
        assertTrue(updatedA.weeklyMerchSales > 0L)
        assertEquals(updatedA.weeklyMerchSales, updatedA.totalMerchSales)
        assertEquals(updatedA.weeklyMerchSales + updatedB.weeklyMerchSales, outcome.report.merchRevenue)
    }

    @Test
    fun seededRivalsRespectInitialAggressivenessAndRunWeeklySimulation() {
        val highBundle = ModernRosters.buildSeededCareer("aew", "u1", aiAggressiveness = 88)
        val lowBundle = ModernRosters.buildSeededCareer("aew", "u1", aiAggressiveness = 25)
        assertEquals(19, highBundle.rivals.size)
        assertTrue(highBundle.rivals.none { it.presetId == "aew" })
        assertTrue(highBundle.rivals.all { it.aggressiveness in 80L..100L })
        val wweHigh = highBundle.rivals.first { it.presetId == "wwe" }
        val mlwHigh = highBundle.rivals.first { it.presetId == "mlw" }
        assertTrue(wweHigh.aggressiveness > mlwHigh.aggressiveness)
        assertTrue(highBundle.rivals.map { it.aggressiveness }.average() > lowBundle.rivals.map { it.aggressiveness }.average())

        val sim = BusinessAndRivalsEngine.simulateRivalPromotions(
            rivals = highBundle.rivals,
            freeAgents = highBundle.wrestlers.filter { !it.isActiveRoster },
            currentWeek = 1L
        )
        assertEquals(19, sim.updatedRivals.size)
        assertTrue(sim.updatedRivals.all { it.lastShowRating in 38L..98L && it.lastShowName.isNotBlank() })
        assertTrue(WorldArenasAndSponsorsData.worldArenas.size >= 30)
    }
}
