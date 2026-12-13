package com.example

import com.example.data.DatabaseEditorRepository
import com.example.model.Championship
import com.example.model.ContractType
import com.example.model.PromotionSave
import com.example.model.Wrestler
import org.junit.Assert.assertEquals
import org.junit.Test

class DatabaseEditorTest {

    @Test
    fun sanitizeWrestler_enforcesWrittenContractExclusivelyForWweAndAewActiveRoster() {
        val raw = Wrestler(
            id = "w1",
            name = "  Bryan Danielson  ",
            promotionStatus = "ACTIVE",
            contractType = ContractType.WRITTEN.name,
            overness = 120L,
            brawl = -5L,
            salary = 50_000_000L
        )

        val aewClean = DatabaseEditorRepository.sanitizeWrestlerForRules(raw, "AEW")
        assertEquals("Bryan Danielson", aewClean.name)
        assertEquals(ContractType.WRITTEN.name, aewClean.contractType)
        assertEquals(100L, aewClean.overness)
        assertEquals(0L, aewClean.brawl)
        assertEquals(10_000_000L, aewClean.salary)

        val wweClean = DatabaseEditorRepository.sanitizeWrestlerForRules(raw, "WWE")
        assertEquals(ContractType.WRITTEN.name, wweClean.contractType)

        val nxtClean = DatabaseEditorRepository.sanitizeWrestlerForRules(raw, "NXT")
        assertEquals(ContractType.WRITTEN.name, nxtClean.contractType)

        val njpwClean = DatabaseEditorRepository.sanitizeWrestlerForRules(raw, "NJPW")
        assertEquals(ContractType.VERBAL.name, njpwClean.contractType)

        val freeAgentClean = DatabaseEditorRepository.sanitizeWrestlerForRules(
            raw.copy(promotionStatus = "FREE_AGENT"),
            "WWE"
        )
        assertEquals(ContractType.VERBAL.name, freeAgentClean.contractType)
    }

    @Test
    fun sanitizeWrestler_fallsBackWhenNameIsBlank() {
        val clean = DatabaseEditorRepository.sanitizeWrestlerForRules(
            Wrestler(name = "   "),
            "AEW"
        )
        assertEquals("Custom Wrestler", clean.name)
    }

    @Test
    fun sanitizeTitle_clampsPrestigeAndNormalizesVacantHolder() {
        val clean = DatabaseEditorRepository.sanitizeTitleForRules(
            Championship(
                id = "t1",
                name = "   ",
                shortName = "",
                tier = "INVALID_TIER",
                prestige = 140L,
                holderId = "old_id",
                holderName = "  ",
                defenses = -3L
            )
        )
        assertEquals("Custom Championship", clean.name)
        assertEquals("Custom Championship".take(20), clean.shortName)
        assertEquals("MIDCARD", clean.tier)
        assertEquals(100L, clean.prestige)
        assertEquals("Vacant", clean.holderName)
        assertEquals("", clean.holderId)
        assertEquals(0L, clean.defenses)
    }

    @Test
    fun sanitizePromotion_clampsFieldsAndDefaultsBlankStrings() {
        val clean = DatabaseEditorRepository.sanitizePromotionForRules(
            PromotionSave(
                id = "s1",
                promotionName = "   ",
                shortName = " ",
                style = "UNKNOWN",
                week = 0L,
                prestige = 150L,
                tvRating = 35.0,
                tvNetwork = "",
                nextShowName = "",
                lastShowRating = -10L
            )
        )
        assertEquals("Custom Promotion", clean.promotionName)
        assertEquals("CUSTOM", clean.shortName)
        assertEquals("SPORTS_ENTERTAINMENT", clean.style)
        assertEquals(1L, clean.week)
        assertEquals(100L, clean.prestige)
        assertEquals(20.0, clean.tvRating, 0.001)
        assertEquals("Streaming Network", clean.tvNetwork)
        assertEquals("CUSTOM Weekly #1", clean.nextShowName)
        assertEquals(0L, clean.lastShowRating)
    }
}
