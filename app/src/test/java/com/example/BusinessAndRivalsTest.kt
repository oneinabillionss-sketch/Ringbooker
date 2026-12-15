package com.example

import com.example.data.ModernRosters
import com.example.data.WorldArenasAndSponsorsData
import com.example.engine.BusinessAndRivalsEngine
import com.example.engine.ShowSimulatorEngine
import com.example.model.ArenaBooking
import com.example.model.ArenaTier
import com.example.model.CardSegment
import com.example.model.ContractType
import com.example.model.GameDifficulty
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

    @Test
    fun aewForbiddenDoorPartnershipsAndPartnerPaySplitWorkAsExpected() {
        val aewBundle = ModernRosters.buildSeededCareer("aew", "u1", aiAggressiveness = 65)
        val njpw = aewBundle.rivals.first { it.presetId == "njpw" }
        val wwe = aewBundle.rivals.first { it.presetId == "wwe" }
        assertTrue(njpw.partneredWithAew)
        assertFalse(wwe.partneredWithAew)

        val perAppGuest = Wrestler(
            id = "guest_1",
            name = "Hiroshi Tanahashi",
            promotionStatus = "ACTIVE",
            contractType = ContractType.VERBAL.name,
            salary = 20_000L,
            partnerPromotion = "NJPW",
            partnershipDealType = "PER_APPEARANCE"
        )
        assertEquals(0L, perAppGuest.effectiveWeeklyPay(bookedOnShow = false))
        assertEquals(23_000L, perAppGuest.effectiveWeeklyPay(bookedOnShow = true))

        val dualStar = Wrestler(
            id = "dual_1",
            name = "Konosuke Takeshita",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            salary = 30_000L,
            partnerPromotion = "DDT",
            partnershipDealType = "DUAL_CONTRACT"
        )
        assertEquals(18_000L, dualStar.effectiveWeeklyPay(bookedOnShow = false))
        assertEquals(18_000L, dualStar.effectiveWeeklyPay(bookedOnShow = true))
    }

    @Test
    fun distressedRivalsApproachWweOrAewForBuyoutOrDeclareBankruptcy() {
        val strugglingForPlayer = com.example.model.RivalPromotion(
            id = "gcw",
            presetId = "gcw",
            name = "Game Changer Wrestling",
            shortName = "GCW",
            prestige = 52L,
            tvRating = 0.35,
            cash = 5_000L,
            aggressiveness = 95L,
            consecutiveLossWeeks = 3L,
            financialStatus = "STRUGGLING",
            partneredWithAew = true
        )
        val insolventForSale = com.example.model.RivalPromotion(
            id = "mlw",
            presetId = "mlw",
            name = "Major League Wrestling",
            shortName = "MLW",
            prestige = 50L,
            tvRating = 0.35,
            cash = 2_000L,
            aggressiveness = 95L,
            consecutiveLossWeeks = 4L,
            financialStatus = "FOR_SALE",
            buyoutTargetPromotion = "WWE",
            buyoutAskingPrice = 12_000_000L
        )
        val richWwe = com.example.model.RivalPromotion(
            id = "wwe",
            presetId = "wwe",
            name = "WWE",
            shortName = "WWE",
            prestige = 94L,
            tvRating = 3.2,
            cash = 20_000_000L,
            aggressiveness = 85L
        )

        val sim = BusinessAndRivalsEngine.simulateRivalPromotions(
            rivals = listOf(strugglingForPlayer, insolventForSale, richWwe),
            freeAgents = emptyList(),
            currentWeek = 5L,
            playerShortName = "AEW",
            playerCash = 10_000_000L
        )

        val updatedGcw = sim.updatedRivals.first { it.id == "gcw" }
        assertTrue(updatedGcw.financialStatus == "FOR_SALE" || updatedGcw.isBankrupt)
        if (updatedGcw.financialStatus == "FOR_SALE") {
            assertEquals("AEW", updatedGcw.buyoutTargetPromotion)
        }

        val updatedMlw = sim.updatedRivals.first { it.id == "mlw" }
        assertEquals("BANKRUPT", updatedMlw.financialStatus)
        assertTrue("Bankrupt promotion should release stars to free agency", sim.releasedFromBankruptcy.isNotEmpty())
    }

    @Test
    fun sponsorsEnforceMaxFiveCapExposureCriteriaSixMonthTermAndNinetyDayRenewalRules() {
        assertEquals(5, SponsorDeal.MAX_ACTIVE_SPONSORS)
        assertEquals(24L, SponsorDeal.TERM_WEEKS)
        assertEquals(12L, SponsorDeal.RENEWAL_WINDOW_WEEKS)

        // Exposure level too low blocks signing even with high cash
        val lowExposureSave = PromotionSave(prestige = 80L, tvRating = 1.0, mediaBuzz = 0L)
        val highExposureSponsor = SponsorDeal(
            id = "sp_bluechip",
            brandName = "Volt Apparel",
            minPromotionPrestige = 70L,
            minExposureLevel = 75L,
            weeklyPayout = 140_000L,
            weeksRemaining = SponsorDeal.TERM_WEEKS,
            signedAtPrestige = 78L,
            signedAtExposure = 76L,
            status = "ACTIVE"
        )
        val exposureBlock = BusinessAndRivalsEngine.canSignNewSponsor(
            activeCount = 2,
            save = lowExposureSave,
            sponsor = highExposureSponsor
        )
        assertTrue(exposureBlock != null && exposureBlock.contains("Exposure"))

        // Max 5 cap blocks normal signing, but allows replacing an expiring deal inside 90-day window
        val strongSave = PromotionSave(prestige = 88L, tvRating = 2.8, mediaBuzz = 20L)
        val capBlock = BusinessAndRivalsEngine.canSignNewSponsor(
            activeCount = SponsorDeal.MAX_ACTIVE_SPONSORS,
            save = strongSave,
            sponsor = highExposureSponsor
        )
        assertTrue(capBlock != null && capBlock.contains("Maximum 5"))

        val outsideWindowDeal = highExposureSponsor.copy(weeksRemaining = 18L)
        val earlySwitchBlocked = BusinessAndRivalsEngine.canSignNewSponsor(
            activeCount = SponsorDeal.MAX_ACTIVE_SPONSORS,
            save = strongSave,
            sponsor = highExposureSponsor,
            replacingExpiring = outsideWindowDeal
        )
        assertTrue(earlySwitchBlocked != null && earlySwitchBlocked.contains("90 days"))

        val insideWindowDeal = highExposureSponsor.copy(weeksRemaining = 10L)
        val earlySwitchAllowed = BusinessAndRivalsEngine.canSignNewSponsor(
            activeCount = SponsorDeal.MAX_ACTIVE_SPONSORS,
            save = strongSave,
            sponsor = highExposureSponsor,
            replacingExpiring = insideWindowDeal
        )
        assertEquals(null, earlySwitchAllowed)

        // Renewal evaluations: LOCKED outside 12w, HIGHER on growth, SAME on flat/slight dip, REFUSED on sharp drop
        val lockedEval = BusinessAndRivalsEngine.evaluateSponsorRenewal(strongSave, outsideWindowDeal)
        assertFalse(lockedEval.allowed)
        assertEquals("LOCKED", lockedEval.tier)

        val growthEval = BusinessAndRivalsEngine.evaluateSponsorRenewal(strongSave, insideWindowDeal)
        assertTrue(growthEval.allowed)
        assertEquals("HIGHER", growthEval.tier)
        assertTrue(growthEval.newWeeklyPayout > insideWindowDeal.weeklyPayout)

        val slightDipSave = PromotionSave(prestige = 76L, tvRating = 2.1, mediaBuzz = 0L)
        val steadyEval = BusinessAndRivalsEngine.evaluateSponsorRenewal(slightDipSave, insideWindowDeal)
        assertTrue(steadyEval.allowed)
        assertEquals("SAME", steadyEval.tier)
        assertEquals(insideWindowDeal.weeklyPayout, steadyEval.newWeeklyPayout)

        val collapsedSave = PromotionSave(prestige = 45L, tvRating = 0.6, mediaBuzz = -10L)
        val refusedEval = BusinessAndRivalsEngine.evaluateSponsorRenewal(collapsedSave, insideWindowDeal)
        assertFalse(refusedEval.allowed)
        assertEquals("REFUSED", refusedEval.tier)
    }

    @Test
    fun difficultyTiersScaleShowEconomySponsorsAndRivalAiFromBeginnerToDiabolical() {
        val tiers = GameDifficulty.entries
        assertEquals(listOf("BEGINNER", "EASY", "INTERMEDIATE", "EXPERT", "DIABOLICAL"), tiers.map { it.name })
        assertEquals("Current AI", GameDifficulty.BEGINNER.badge)

        // Monotonic progression across all 5 difficulty tiers
        for (i in 0 until tiers.lastIndex) {
            val easier = tiers[i]
            val harder = tiers[i + 1]
            assertTrue(harder.expectedRatingOffset > easier.expectedRatingOffset)
            assertTrue(harder.revenueMultiplier < easier.revenueMultiplier)
            assertTrue(harder.overheadMultiplier > easier.overheadMultiplier)
            assertTrue(harder.injuryMultiplier > easier.injuryMultiplier)
            assertTrue(harder.rivalScoreBonus > easier.rivalScoreBonus)
            assertTrue(harder.rivalRevenueMultiplier > easier.rivalRevenueMultiplier)
            assertTrue(harder.contractThresholdBonus > easier.contractThresholdBonus)
            assertTrue(harder.poachChancePercent > easier.poachChancePercent)
        }

        val bundle = ModernRosters.buildSeededCareer(
            presetId = "aew",
            userId = "u1",
            aiAggressiveness = GameDifficulty.DIABOLICAL.defaultAggressiveness,
            difficulty = GameDifficulty.DIABOLICAL
        )
        assertEquals(GameDifficulty.DIABOLICAL.name, bundle.save.difficulty)
        assertEquals(GameDifficulty.DIABOLICAL, bundle.save.difficultyEnum)

        val active = bundle.wrestlers.filter { it.canCompeteOnShow }.take(2)
        val segment = CardSegment(
            id = "seg_diff",
            orderIndex = 0L,
            kind = SegmentKind.MATCH.name,
            segmentType = "Singles Match",
            participantIds = active.map { it.id },
            participantNames = active.map { it.name },
            winnerId = active.first().id,
            winnerName = active.first().name,
            durationMinutes = 18L,
            mainEvent = true
        )

        val beginnerOutcome = ShowSimulatorEngine.simulateShow(
            save = bundle.save.copy(difficulty = GameDifficulty.BEGINNER.name),
            segments = listOf(segment),
            wrestlers = bundle.wrestlers,
            titles = bundle.titles,
            feuds = bundle.feuds,
            rivals = bundle.rivals
        )
        val diabolicalOutcome = ShowSimulatorEngine.simulateShow(
            save = bundle.save.copy(difficulty = GameDifficulty.DIABOLICAL.name),
            segments = listOf(segment),
            wrestlers = bundle.wrestlers,
            titles = bundle.titles,
            feuds = bundle.feuds,
            rivals = bundle.rivals
        )

        assertTrue("Diabolical gate/merch revenue should be tighter than Beginner", diabolicalOutcome.report.gateRevenue < beginnerOutcome.report.gateRevenue)
        assertTrue("Diabolical production overhead should raise payroll cost", diabolicalOutcome.report.payrollCost > beginnerOutcome.report.payrollCost)
        assertTrue("Diabolical net profit should be meaningfully lower than Beginner", diabolicalOutcome.report.netProfit < beginnerOutcome.report.netProfit)

        val rivalSimBeginner = BusinessAndRivalsEngine.simulateRivalPromotions(
            rivals = bundle.rivals,
            freeAgents = bundle.wrestlers.filter { !it.isActiveRoster },
            currentWeek = 2L,
            difficulty = GameDifficulty.BEGINNER
        )
        val rivalSimDiabolical = BusinessAndRivalsEngine.simulateRivalPromotions(
            rivals = bundle.rivals,
            freeAgents = bundle.wrestlers.filter { !it.isActiveRoster },
            currentWeek = 2L,
            difficulty = GameDifficulty.DIABOLICAL
        )
        assertTrue(
            "Diabolical AI rivals should post higher average show ratings than Beginner",
            rivalSimDiabolical.updatedRivals.map { it.lastShowRating }.average() >
                rivalSimBeginner.updatedRivals.map { it.lastShowRating }.average()
        )
        assertTrue(
            "Diabolical AI rivals should generate stronger weekly revenues than Beginner",
            rivalSimDiabolical.updatedRivals.sumOf { it.weeklyRevenue } >
                rivalSimBeginner.updatedRivals.sumOf { it.weeklyRevenue }
        )

        // Sponsor dip tolerance is stricter on Diabolical than Beginner
        val slightlyDippedSave = PromotionSave(prestige = 76L, tvRating = 1.9, mediaBuzz = 0L, difficulty = GameDifficulty.DIABOLICAL.name)
        val existingSponsor = SponsorDeal(
            id = "sp_strict",
            brandName = "Volt Apparel",
            weeklyPayout = 100_000L,
            weeksRemaining = 8L,
            signedAtPrestige = 80L,
            signedAtExposure = 72L,
            status = "ACTIVE"
        )
        val beginnerRenewal = BusinessAndRivalsEngine.evaluateSponsorRenewal(
            save = slightlyDippedSave.copy(difficulty = GameDifficulty.BEGINNER.name),
            sponsor = existingSponsor
        )
        val diabolicalRenewal = BusinessAndRivalsEngine.evaluateSponsorRenewal(
            save = slightlyDippedSave,
            sponsor = existingSponsor
        )
        assertTrue(beginnerRenewal.allowed)
        assertFalse("Sharp prestige/exposure drop on Diabolical should be refused or stricter", diabolicalRenewal.allowed)
    }
}


