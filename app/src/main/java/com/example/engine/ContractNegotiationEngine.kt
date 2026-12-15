package com.example.engine

import com.example.model.CalendarUtils
import com.example.model.ContractType
import com.example.model.ExpiringContractTarget
import com.example.model.GameDifficulty
import com.example.model.PromotionSave
import com.example.model.PushLevel
import com.example.model.RivalPromotion
import com.example.model.Wrestler
import com.example.model.WrestlerAttitude
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class CompetingPromotionOffer(
    val promotionId: String,
    val promotionName: String,
    val promotionShortName: String,
    val promotionPrestige: Long,
    val aggressiveness: Long,
    val contractType: ContractType,
    val offeredWeeklySalary: Long,
    val offeredSigningBonus: Long,
    val promisedPush: PushLevel,
    val termWeeks: Long,
    val pitchSummary: String
)

data class ContractDecisionOutcome(
    val accepted: Boolean,
    val playerScore: Int,
    val rivalThreshold: Int,
    val topCompetingOffer: CompetingPromotionOffer?,
    val headline: String,
    val breakdownNotes: List<String>
)

/**
 * Evaluates written contract extensions (locked until 3 months / 12 weeks before expiration)
 * and competing offers from rival promotions, with Morale as the primary driver alongside
 * hidden attitude and 4 personal priorities (Money, Card Position, Friendships, Loyalty).
 */
object ContractNegotiationEngine {

    fun generateCompetingOffers(
        wrestler: Wrestler,
        save: PromotionSave,
        rivals: List<RivalPromotion>,
        maxOffers: Int = 3
    ): List<CompetingPromotionOffer> {
        if (rivals.isEmpty()) return emptyList()

        val eligibleRivals = rivals
            .filter { !it.shortName.equals(save.shortName, ignoreCase = true) }
            .sortedByDescending { rival ->
                val tierFit = if (wrestler.overness >= 82L) rival.prestige else (100L - abs(wrestler.overness - rival.prestige))
                rival.aggressiveness * 1.4 + tierFit + (rival.cash / 500_000.0).coerceAtMost(25.0)
            }
            .take(maxOffers)

        val difficulty = save.difficultyEnum
        return eligibleRivals.map { rival ->
            val seed = abs((wrestler.id + ":" + rival.shortName).hashCode())
            val supportsWritten = rival.shortName.uppercase() in setOf("WWE", "AEW", "NXT")
            val aggrFactor = (rival.aggressiveness - 50L).coerceIn(-15L, 50L) / 220.0
            val prestigeBoost = if (rival.prestige >= save.prestige) 0.08 else 0.02
            val variance = ((seed % 11) - 3) / 100.0 // -0.03 .. +0.07
            val multiplier = ((1.0 + aggrFactor + prestigeBoost + variance) * difficulty.rivalSalaryBidMultiplier).coerceIn(0.92, 1.85)
            val rawSalary = (wrestler.salary.coerceAtLeast(3_000L) * multiplier)
            val roundedSalary = (((rawSalary / 500.0).roundToLong()) * 500L).coerceAtLeast(3_000L)

            val promisedPush = when {
                wrestler.overness >= (rival.prestige - 4L - (difficulty.ordinal * 2L)) -> PushLevel.MAIN_EVENT
                wrestler.overness >= (76L - difficulty.ordinal * 2L) -> PushLevel.UPPER_MIDCARD
                else -> PushLevel.MIDCARD
            }
            val bonusMultiplier = if (supportsWritten && (rival.aggressiveness >= 75L || difficulty.ordinal >= GameDifficulty.EXPERT.ordinal)) 2L else 1L
            val bonus = (roundedSalary * bonusMultiplier).coerceAtLeast(5_000L)
            val termWeeks = if (supportsWritten) 48L else 0L
            val pitch = buildString {
                append("${promisedPush.label} spot")
                if (roundedSalary > wrestler.salary) {
                    val pct = (((roundedSalary - wrestler.salary).toDouble() / wrestler.salary.coerceAtLeast(1L)) * 100).roundToInt()
                    append(" • +$pct% pay")
                }
                if (!supportsWritten) append(" • Verbal freedom")
            }

            CompetingPromotionOffer(
                promotionId = rival.id,
                promotionName = rival.name,
                promotionShortName = rival.shortName,
                promotionPrestige = rival.prestige,
                aggressiveness = rival.aggressiveness,
                contractType = if (supportsWritten) ContractType.WRITTEN else ContractType.VERBAL,
                offeredWeeklySalary = roundedSalary,
                offeredSigningBonus = bonus,
                promisedPush = promisedPush,
                termWeeks = termWeeks,
                pitchSummary = pitch
            )
        }
    }

    fun evaluateExtensionOffer(
        wrestler: Wrestler,
        save: PromotionSave,
        roster: List<Wrestler>,
        competingOffers: List<CompetingPromotionOffer>,
        offeredWeeklySalary: Long,
        offeredSigningBonus: Long,
        promisedPush: PushLevel,
        termWeeks: Long
    ): ContractDecisionOutcome {
        if (!wrestler.isWrittenContract || wrestler.contractExpiryWeek <= 0L) {
            return ContractDecisionOutcome(
                accepted = false,
                playerScore = 0,
                rivalThreshold = 100,
                topCompetingOffer = competingOffers.firstOrNull(),
                headline = "${wrestler.name} does not have a fixed-term Written contract.",
                breakdownNotes = listOf("Convert to a Written deal first to set a contract term.")
            )
        }
        if (!wrestler.isInNegotiationWindow(save.week)) {
            val opensWeek = (wrestler.contractExpiryWeek - CalendarUtils.NEGOTIATION_WINDOW_WEEKS).coerceAtLeast(1L)
            return ContractDecisionOutcome(
                accepted = false,
                playerScore = 0,
                rivalThreshold = 100,
                topCompetingOffer = null,
                headline = "Extension window locked until Week $opensWeek.",
                breakdownNotes = listOf(
                    "Written extensions only unlock 3 months (12 weeks) before expiration (currently ${wrestler.weeksUntilExpiry(save.week)} wks remaining)."
                )
            )
        }

        val notes = mutableListOf<String>()
        val attitude = wrestler.attitudeEnum

        // 1. Morale is the #1 primary driver of extension willingness
        val moraleAnchor = (wrestler.morale * 0.65) + when {
            wrestler.morale >= 82L -> 16.0
            wrestler.morale >= 68L -> 8.0
            wrestler.morale >= 55L -> -2.0
            wrestler.morale >= 42L -> -14.0
            else -> -26.0
        }
        val egoMoralePenalty = if (attitude == WrestlerAttitude.EGO_DRIVEN && wrestler.morale < 65L) -10.0 else 0.0
        val proMoraleBonus = if (attitude == WrestlerAttitude.PROFESSIONAL && wrestler.morale >= 65L) 5.0 else 0.0

        notes.add(
            when {
                wrestler.morale >= 80L -> "Morale (${wrestler.morale}/100): Very happy in the locker room and eager to stay."
                wrestler.morale >= 64L -> "Morale (${wrestler.morale}/100): Content, though rival bids still catch their eye."
                wrestler.morale >= 50L -> "Morale (${wrestler.morale}/100): Luke-warm — will demand strong money or a push upgrade."
                else -> "Morale (${wrestler.morale}/100): Unhappy backstage — major flight risk to rival promotions!"
            }
        )

        // 2. Priority multipliers scaled by hidden attitude
        var moneyWeight = (wrestler.moneyPriority / 55.0).coerceIn(0.4, 2.0)
        var cardWeight = (wrestler.cardPositionPriority / 55.0).coerceIn(0.4, 2.0)
        var friendWeight = (wrestler.friendshipPriority / 55.0).coerceIn(0.4, 2.0)
        var loyaltyWeight = (wrestler.loyaltyPriority / 55.0).coerceIn(0.4, 2.0)

        when (attitude) {
            WrestlerAttitude.MERCENARY -> {
                moneyWeight *= 1.45
                loyaltyWeight *= 0.60
            }
            WrestlerAttitude.AMBITIOUS -> cardWeight *= 1.40
            WrestlerAttitude.LOYALIST -> {
                loyaltyWeight *= 1.45
                friendWeight *= 1.25
            }
            WrestlerAttitude.EGO_DRIVEN -> {
                cardWeight *= 1.35
                loyaltyWeight *= 0.65
            }
            WrestlerAttitude.PROFESSIONAL -> Unit
        }

        // 3. Money comparison (player annualized offer vs current pay & richest rival offer)
        val safeTerm = termWeeks.coerceAtLeast(12L)
        val playerAnnualValue = offeredWeeklySalary + (offeredSigningBonus / safeTerm)
        val topSalaryRival = competingOffers.maxByOrNull {
            it.offeredWeeklySalary + (it.offeredSigningBonus / it.termWeeks.coerceAtLeast(12L))
        }
        val rivalBenchmarkPay = topSalaryRival?.let {
            it.offeredWeeklySalary + (it.offeredSigningBonus / it.termWeeks.coerceAtLeast(12L))
        } ?: wrestler.salary.coerceAtLeast(3_000L)
        val moneyPctVsMarket = ((playerAnnualValue - rivalBenchmarkPay).toDouble() / rivalBenchmarkPay.coerceAtLeast(1L)) * 100.0
        val moneyVsCurrentPct = ((playerAnnualValue - wrestler.salary).toDouble() / wrestler.salary.coerceAtLeast(1L)) * 100.0
        val moneyDelta = ((moneyPctVsMarket * 0.45) + (moneyVsCurrentPct * 0.25)).coerceIn(-20.0, 22.0) * moneyWeight

        if (topSalaryRival != null && moneyPctVsMarket < -6.0) {
            notes.add("${topSalaryRival.promotionShortName} offered stronger money (${formatMoneyShort(topSalaryRival.offeredWeeklySalary)}/wk).")
        } else if (moneyVsCurrentPct >= 10.0) {
            notes.add("Strong raise & bonus package impressed at the negotiating table.")
        }

        // 4. Card Position comparison
        val expectedOrder = when {
            wrestler.overness >= 85L -> 0 // Main Event
            wrestler.overness >= 75L -> 1 // Upper Midcard
            else -> 2
        }
        val pushSatisfaction = (expectedOrder - promisedPush.sortOrder) * 5.5
        val bestRivalPushOrder = competingOffers.minOfOrNull { it.promisedPush.sortOrder } ?: promisedPush.sortOrder
        val pushVsRival = (bestRivalPushOrder - promisedPush.sortOrder) * 4.5
        val cardDelta = (pushSatisfaction + pushVsRival).coerceIn(-16.0, 16.0) * cardWeight

        if (promisedPush.sortOrder < wrestler.pushEnum.sortOrder) {
            notes.add("Promised ${promisedPush.label} push upgrade boosts creative appeal.")
        } else if (promisedPush.sortOrder > expectedOrder) {
            notes.add("Feels under-booked at ${promisedPush.label} for a ${wrestler.overness}-OVR star.")
        }

        // 5. Friendships (tag partner + locker room allies)
        val hasActivePartner = wrestler.tagPartnerId.isNotBlank() &&
            roster.any { it.id == wrestler.tagPartnerId && it.isActiveRoster }
        val lockerLeaders = roster.count { it.id != wrestler.id && it.isActiveRoster && it.temperament >= 84L && it.morale >= 72L }
        val friendRaw = (if (hasActivePartner) 8.5 else 0.0) + (lockerLeaders.coerceAtMost(4) * 1.3)
        val friendDelta = friendRaw * friendWeight
        if (hasActivePartner && wrestler.friendshipPriority >= 65L) {
            notes.add("Close friendship with tag partner ${wrestler.tagPartnerName.ifBlank { "ally" }} favors staying.")
        }

        // 6. Loyalty (home promotion prestige & tenure wins)
        val prestigeTerm = ((save.prestige - 65L) * 0.22).coerceIn(-3.0, 8.0)
        val tenureTerm = (wrestler.wins.coerceAtMost(15L) * 0.4)
        val loyaltyDelta = (4.0 + prestigeTerm + tenureTerm).coerceIn(1.0, 14.0) * loyaltyWeight
        if (wrestler.loyaltyPriority >= 72L || attitude == WrestlerAttitude.LOYALIST) {
            notes.add("Strong promotion loyalty leans toward re-signing with ${save.shortName}.")
        }

        val playerScore = (moraleAnchor + egoMoralePenalty + proMoraleBonus + moneyDelta + cardDelta + friendDelta + loyaltyDelta).roundToInt()

        // Evaluate competing rival packages using the same personal criteria
        val scoredRivals = competingOffers.map { offer ->
            val rTerm = offer.termWeeks.coerceAtLeast(12L)
            val rAnnual = offer.offeredWeeklySalary + (offer.offeredSigningBonus / rTerm)
            val rMoneyPct = ((rAnnual - playerAnnualValue).toDouble() / playerAnnualValue.coerceAtLeast(1L)) * 100.0
            val rMoney = (rMoneyPct * 0.55).coerceIn(-16.0, 22.0) * moneyWeight
            val rCard = ((expectedOrder - offer.promisedPush.sortOrder) * 5.0 + (promisedPush.sortOrder - offer.promisedPush.sortOrder) * 4.0)
                .coerceIn(-12.0, 18.0) * cardWeight
            val unhappinessPull = ((70L - wrestler.morale) * 0.65).coerceIn(-14.0, 28.0)
            val rivalPrestigePull = ((offer.promotionPrestige - save.prestige) * 0.25).coerceIn(-6.0, 10.0)
            val rTotal = (50.0 + unhappinessPull + rivalPrestigePull + rMoney + rCard).roundToInt()
            offer to rTotal
        }
        val bestRivalEntry = scoredRivals.maxByOrNull { it.second }
        val diffBonus = save.difficultyEnum.contractThresholdBonus
        val rivalThreshold = maxOf(54 + diffBonus, (bestRivalEntry?.second ?: 54) + (diffBonus / 2))
        val accepted = playerScore >= rivalThreshold

        val headline = if (accepted) {
            if (wrestler.morale >= 75L) {
                "${wrestler.name} happily re-signs! Strong morale sealed the deal."
            } else {
                "${wrestler.name} accepts your improved package over rival interest!"
            }
        } else {
            val topRival = bestRivalEntry?.first
            when {
                wrestler.morale < 55L && topRival != null ->
                    "${wrestler.name} declined — low morale (${wrestler.morale}) and ${topRival.promotionShortName}'s offer won out."
                wrestler.morale < 55L ->
                    "${wrestler.name} declined — boost morale first (Rest/Bonus) or raise your offer."
                topRival != null ->
                    "${wrestler.name} rejected — ${topRival.promotionShortName} (${formatMoneyShort(topRival.offeredWeeklySalary)}/wk, ${topRival.promisedPush.label}) edged your offer."
                else ->
                    "${wrestler.name} wants stronger salary, bonus, or card position to extend."
            }
        }

        return ContractDecisionOutcome(
            accepted = accepted,
            playerScore = playerScore,
            rivalThreshold = rivalThreshold,
            topCompetingOffer = bestRivalEntry?.first,
            headline = headline,
            breakdownNotes = notes
        )
    }

    /**
     * Evaluates a player's Pre-Sign offer for a rival promotion's expiring star using
     * the target's morale at their current company, hidden attitude, and 4 priorities.
     */
    fun evaluateRivalTargetOffer(
        target: ExpiringContractTarget,
        save: PromotionSave,
        rivals: List<RivalPromotion>,
        offeredContractType: ContractType,
        offeredWeeklySalary: Long,
        offeredSigningBonus: Long,
        promisedPush: PushLevel,
        termWeeks: Long
    ): ContractDecisionOutcome {
        if (!target.canNegotiate(save.week)) {
            return ContractDecisionOutcome(
                accepted = false,
                playerScore = 0,
                rivalThreshold = 100,
                topCompetingOffer = null,
                headline = "${target.name}'s negotiation window opens 12 weeks before Week ${target.expiryWeek}.",
                breakdownNotes = emptyList()
            )
        }

        if (target.isNonCompeteNotice && offeredContractType != ContractType.WRITTEN) {
            return ContractDecisionOutcome(
                accepted = false,
                playerScore = 0,
                rivalThreshold = 100,
                topCompetingOffer = null,
                headline = "90-day non-compete active: ${target.name} requires a Written deal in principle.",
                breakdownNotes = listOf(
                    "Released by ${target.currentPromotion} (${target.weeksRemaining(save.week)} wks left). Talent cannot appear anywhere during their 90-day notice and may only agree to a Written deal starting after Week ${target.expiryWeek}."
                )
            )
        }

        val currentPromo = rivals.firstOrNull { it.shortName.equals(target.currentPromotion, ignoreCase = true) }
        val currentPromoPrestige = currentPromo?.prestige ?: 84L
        val notes = mutableListOf<String>()
        val attitude = target.attitudeEnum

        val wanderlustFromMorale = if (target.isNonCompeteNotice) {
            notes.add("Serving 90-day non-compete after ${target.currentPromotion} release — looking to agree in principle for Week ${target.expiryWeek + 1} onward.")
            14.0
        } else {
            notes.add(
                when {
                    target.morale < 58L -> "Current ${target.currentPromotion} Morale (${target.morale}): Restless and actively looking to jump."
                    target.morale >= 78L -> "Current ${target.currentPromotion} Morale (${target.morale}): Happy there — requires an aggressive pitch."
                    else -> "Current ${target.currentPromotion} Morale (${target.morale}): Open to hearing competing offers."
                }
            )
            ((72L - target.morale) * 0.70).coerceIn(-18.0, 26.0)
        }

        var moneyWeight = (target.moneyPriority / 55.0).coerceIn(0.4, 2.0)
        var cardWeight = (target.cardPositionPriority / 55.0).coerceIn(0.4, 2.0)
        var loyaltyWeight = (target.loyaltyPriority / 55.0).coerceIn(0.4, 2.0)
        when (attitude) {
            WrestlerAttitude.MERCENARY -> {
                moneyWeight *= 1.45
                loyaltyWeight *= 0.6
            }
            WrestlerAttitude.AMBITIOUS -> cardWeight *= 1.4
            WrestlerAttitude.LOYALIST -> loyaltyWeight *= 1.45
            WrestlerAttitude.EGO_DRIVEN -> cardWeight *= 1.35
            WrestlerAttitude.PROFESSIONAL -> Unit
        }

        val safeTerm = termWeeks.coerceAtLeast(12L)
        val playerAnnual = offeredWeeklySalary + (offeredSigningBonus / safeTerm)
        val raisePct = ((playerAnnual - target.salary).toDouble() / target.salary.coerceAtLeast(1L)) * 100.0
        val moneyTerm = (raisePct * 0.55).coerceIn(-18.0, 28.0) * moneyWeight
        if (raisePct >= 12.0) notes.add("Lucrative pay raise attracts strong interest.")

        val currentPushOrder = PushLevel.fromRaw(target.push).sortOrder
        val pushTerm = ((currentPushOrder - promisedPush.sortOrder) * 7.5 +
            if (promisedPush == PushLevel.MAIN_EVENT) 4.0 else 0.0).coerceIn(-14.0, 20.0) * cardWeight
        if (promisedPush.sortOrder < currentPushOrder) {
            notes.add("Promised jump to ${promisedPush.label} beats current spot.")
        }

        val writtenSecurity = if (offeredContractType == ContractType.WRITTEN) 8.0 else -8.0
        val prestigeDelta = ((save.prestige - currentPromoPrestige) * 0.30).coerceIn(-10.0, 10.0)
        val homeLoyaltyDrag = if (target.isNonCompeteNotice) 0.0 else (10.0 * loyaltyWeight) + (target.friendshipPriority / 12.0)

        val playerScore = (58.0 + wanderlustFromMorale + moneyTerm + pushTerm + writtenSecurity + prestigeDelta).roundToInt()
        val threshold = (56.0 + homeLoyaltyDrag + (save.difficultyEnum.contractThresholdBonus * 0.75)).roundToInt()
        val accepted = playerScore >= threshold

        val headline = if (accepted) {
            if (target.isNonCompeteNotice) {
                "${target.name} signed a Written deal in principle to join ${save.shortName} after Week ${target.expiryWeek}!"
            } else {
                "${target.name} agreed to jump from ${target.currentPromotion} to ${save.shortName}!"
            }
        } else {
            "${target.name} turned down the ${if (target.isNonCompeteNotice) "deal in principle" else "pre-offer"} — increase pay, signing bonus, or push."
        }

        return ContractDecisionOutcome(
            accepted = accepted,
            playerScore = playerScore,
            rivalThreshold = threshold,
            topCompetingOffer = null,
            headline = headline,
            breakdownNotes = notes
        )
    }

    private fun formatMoneyShort(amount: Long): String = when {
        amount >= 1_000_000L -> "$${String.format("%.1f", amount / 1_000_000.0)}M"
        amount >= 1_000L -> "$${amount / 1_000L}K"
        else -> "$$amount"
    }
}
