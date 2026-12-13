package com.example

import com.example.data.ModernRosters
import com.example.engine.ShowSimulatorEngine
import com.example.model.CardSegment
import com.example.model.ContractType
import com.example.model.PromotionSave
import com.example.model.SegmentKind
import com.example.model.Wrestler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RosterIntegrityTest {

    private val idRegex = Regex("^[a-zA-Z0-9_\\-]+$")

    @Test
    fun allPresetsRespectFirestoreRulesAndIntegrityBounds() {
        assertEquals(20, ModernRosters.presets.size)

        ModernRosters.presets.forEach { preset ->
            val bundle = ModernRosters.buildSeededCareer(preset.id, "user_test_1")
            val save = bundle.save
            assertTrue("${preset.id} promotionName too long", save.promotionName.length in 1..60)
            assertTrue("${preset.id} shortName invalid", save.shortName.length in 1..12)
            assertTrue("${preset.id} tvNetwork invalid", save.tvNetwork.length in 1..60)
            assertTrue("${preset.id} nextShowName invalid", save.nextShowName.length in 1..80)
            assertTrue("${preset.id} tagline too long", save.tagline.length <= 160)

            val wrestlerIds = bundle.wrestlers.map { it.id }
            assertEquals("Duplicate wrestler IDs in ${preset.id}", wrestlerIds.size, wrestlerIds.toSet().size)
            val wrestlerNamesLower = bundle.wrestlers.map { it.name.lowercase() }
            assertEquals("Duplicate wrestler names in ${preset.id}", wrestlerNamesLower.size, wrestlerNamesLower.toSet().size)
            val wrestlerIdSet = wrestlerIds.toSet()

            val activeCount = bundle.wrestlers.count { it.isActiveRoster }
            val freeAgentCount = bundle.wrestlers.count { !it.isActiveRoster }
            assertTrue("Expected at least 200 free agents in ${preset.id}, got $freeAgentCount", freeAgentCount >= 200)

            // Enforce WWE/NXT & AEW exclusivity for Written contracts and full modern contracted rosters
            if (preset.id == "wwe") {
                assertTrue("Expected full WWE contracted roster (>= 100), got $activeCount", activeCount >= 100)
                val nxtCount = bundle.wrestlers.count { it.isNxtTalent }
                assertTrue("Expected WWE career to include NXT prospects, got $nxtCount", nxtCount >= 10)
            }
            if (preset.id == "aew") {
                assertTrue("Expected full AEW contracted roster (>= 150), got $activeCount", activeCount >= 150)
            }
            if (preset.id == "wwe" || preset.id == "aew" || preset.id == "nxt") {
                assertTrue("${preset.id} should support written contracts", save.supportsWrittenContracts)
                assertTrue(
                    "Active roster in ${preset.id} should start on WRITTEN contracts",
                    bundle.wrestlers.filter { it.isActiveRoster }.all { it.contractTypeEnum == ContractType.WRITTEN }
                )
            } else {
                assertFalse("${preset.id} must not support written contracts", save.supportsWrittenContracts)
                assertEquals(
                    "Non-WWE/AEW promotion ${preset.id} must have zero WRITTEN contracts",
                    0,
                    bundle.wrestlers.count { it.contractTypeEnum == ContractType.WRITTEN }
                )
            }
            assertTrue(
                "All free agents in ${preset.id} must hold VERBAL contracts",
                bundle.wrestlers.filter { !it.isActiveRoster }.all { it.contractTypeEnum == ContractType.VERBAL }
            )
            assertEquals("Expected 19 AI rivals in ${preset.id}", 19, bundle.rivals.size)
            assertTrue("Expected at least 10 sponsor deals in ${preset.id}", bundle.sponsors.size >= 10)
            assertTrue("Expected initial arena booking in ${preset.id}", bundle.initialArenaBooking != null)

            bundle.wrestlers.forEach { w ->
                assertTrue("Invalid wrestler id ${w.id}", idRegex.matches(w.id) && w.id.length <= 128)
                assertTrue("Invalid wrestler name ${w.name}", w.name.length in 1..60)
                assertTrue("Nickname too long ${w.nickname}", w.nickname.length <= 60)
                assertTrue("Gimmick too long ${w.gimmick}", w.gimmick.length <= 60)
                assertTrue("Finisher too long ${w.finisher}", w.finisher.length <= 60)
                assertTrue("tagPartnerName too long ${w.tagPartnerName}", w.tagPartnerName.length <= 60)
                assertTrue("Stats out of bounds for ${w.id}", w.temperament in 0..100 && w.fatigue in 0..100 && w.tagChemistry in 0..100)
                if (w.tagPartnerId.isNotBlank()) {
                    assertTrue(
                        "Dangling tagPartnerId ${w.tagPartnerId} on ${w.id} in ${preset.id}",
                        w.tagPartnerId in wrestlerIdSet
                    )
                }
            }

            val activeIds = bundle.wrestlers.filter { it.isActiveRoster }.map { it.id }.toSet()
            bundle.titles.forEach { t ->
                assertTrue("Invalid title id ${t.id}", idRegex.matches(t.id) && t.id.length <= 128)
                assertTrue("Title name too long ${t.name}", t.name.length in 1..80)
                assertTrue("Title shortName too long ${t.shortName}", t.shortName.length in 1..20)
                assertTrue("Holder missing in active roster: ${t.holderId}", t.holderId in activeIds)
            }

            bundle.feuds.forEach { f ->
                assertTrue("Feud id invalid ${f.id}", idRegex.matches(f.id) && f.id.length <= 128)
                assertTrue("Feud title invalid ${f.title}", f.title.length in 1..80)
                assertTrue("Feud wrestlerA missing ${f.wrestlerAId}", f.wrestlerAId in activeIds)
                assertTrue("Feud wrestlerB missing ${f.wrestlerBId}", f.wrestlerBId in activeIds)
            }
        }
    }

    @Test
    fun verbalContractsOnlyChargePayrollWhenBookedWhileWrittenAreGuaranteed() {
        val save = PromotionSave(
            userId = "u1",
            promotionName = "All Elite Wrestling",
            shortName = "AEW",
            week = 1L,
            cash = 5_000_000L,
            prestige = 85L,
            tvRating = 2.1,
            tvNetwork = "TBS",
            nextShowName = "AEW Dynamite #1",
            pleWeek = false
        )
        val bookedVerbal = Wrestler(
            id = "v_booked",
            name = "Booked Verbal",
            promotionStatus = "ACTIVE",
            contractType = ContractType.VERBAL.name,
            salary = 15_000L
        )
        val unbookedVerbal = Wrestler(
            id = "v_bench",
            name = "Benched Verbal",
            promotionStatus = "ACTIVE",
            contractType = ContractType.VERBAL.name,
            salary = 25_000L
        )
        val unbookedWritten = Wrestler(
            id = "w_bench",
            name = "Benched Written",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            salary = 40_000L
        )
        val segment = CardSegment(
            id = "seg_1",
            orderIndex = 0L,
            kind = SegmentKind.ANGLE.name,
            segmentType = "In-Ring Promo",
            participantIds = listOf(bookedVerbal.id),
            participantNames = listOf(bookedVerbal.name),
            durationMinutes = 10L,
            mainEvent = true
        )

        val outcome = ShowSimulatorEngine.simulateShow(
            save = save,
            segments = listOf(segment),
            wrestlers = listOf(bookedVerbal, unbookedVerbal, unbookedWritten),
            titles = emptyList(),
            feuds = emptyList()
        )

        // Expected payroll: 15_000 (booked verbal) + 0 (unbooked verbal) + 40_000 (unbooked written) + 120_000 (TV production)
        assertEquals(175_000L, outcome.report.payrollCost)
    }
}
