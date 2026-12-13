package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ArenaTier(
    val label: String,
    val capacityRange: String,
    val ticketDemandFactor: Double
) {
    CLUB("Club / Ballroom", "1,200 - 3,000", 0.90),
    THEATER("Theater / Hall", "3,500 - 9,500", 1.00),
    ARENA("Major Arena", "11,000 - 21,000", 1.12),
    STADIUM("Stadium / Dome", "45,000 - 85,000", 1.25);

    companion object {
        fun fromRaw(raw: String): ArenaTier =
            entries.firstOrNull { it.name == raw } ?: ARENA
    }
}

data class WorldArena(
    val id: String,
    val name: String,
    val city: String,
    val country: String,
    val tier: ArenaTier,
    val capacity: Int,
    val rentalCost: Long,
    val prestigeBonus: Long,
    val minPrestige: Long
)

@Keep
@IgnoreExtraProperties
data class RivalPromotion(
    @DocumentId val id: String = "",
    val presetId: String = "",
    val name: String = "",
    val shortName: String = "",
    val circuit: String = "",
    val style: String = PromotionStyle.SPORTS_ENTERTAINMENT.name,
    val prestige: Long = 72L,
    val tvRating: Double = 1.25,
    val cash: Long = 2_500_000L,
    val aggressiveness: Long = 65L, // 0..100 competitiveness meter
    val lastShowName: String = "",
    val lastShowRating: Long = 0L,
    val topChampion: String = "",
    val recentHeadline: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val aggressivenessLabel: String
        get() = when {
            aggressiveness >= 80L -> "Cutthroat"
            aggressiveness >= 55L -> "Competitive"
            aggressiveness >= 30L -> "Steady"
            else -> "Passive"
        }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "presetId" to presetId,
        "name" to name,
        "shortName" to shortName,
        "circuit" to circuit,
        "style" to style,
        "prestige" to prestige,
        "tvRating" to tvRating,
        "cash" to cash,
        "aggressiveness" to aggressiveness,
        "lastShowName" to lastShowName,
        "lastShowRating" to lastShowRating,
        "topChampion" to topChampion,
        "recentHeadline" to recentHeadline,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SponsorDeal(
    @DocumentId val id: String = "",
    val brandName: String = "",
    val category: String = "",
    val advertiserPrestige: Long = 50L,
    val minPromotionPrestige: Long = 40L,
    val weeklyPayout: Long = 50_000L,
    val signingBonus: Long = 100_000L,
    val merchBoostPercent: Long = 10L,
    val weeksRemaining: Long = 8L,
    val status: String = "AVAILABLE", // AVAILABLE, ACTIVE, EXPIRED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isActive: Boolean get() = status == "ACTIVE"
    val isAvailable: Boolean get() = status == "AVAILABLE"

    val prestigeTierLabel: String
        get() = when {
            advertiserPrestige >= 85L -> "Blue-Chip Global"
            advertiserPrestige >= 65L -> "National Brand"
            else -> "Regional / Indie"
        }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "brandName" to brandName,
        "category" to category,
        "advertiserPrestige" to advertiserPrestige,
        "minPromotionPrestige" to minPromotionPrestige,
        "weeklyPayout" to weeklyPayout,
        "signingBonus" to signingBonus,
        "merchBoostPercent" to merchBoostPercent,
        "weeksRemaining" to weeksRemaining,
        "status" to status,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ArenaBooking(
    @DocumentId val id: String = "",
    val weekNumber: Long = 1L,
    val arenaId: String = "",
    val arenaName: String = "",
    val city: String = "",
    val country: String = "",
    val tier: String = ArenaTier.ARENA.name,
    val capacity: Long = 15_000L,
    val rentalCost: Long = 150_000L,
    val prestigeBonus: Long = 8L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val tierEnum: ArenaTier get() = ArenaTier.fromRaw(tier)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "weekNumber" to weekNumber,
        "arenaId" to arenaId,
        "arenaName" to arenaName,
        "city" to city,
        "country" to country,
        "tier" to tier,
        "capacity" to capacity,
        "rentalCost" to rentalCost,
        "prestigeBonus" to prestigeBonus,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PressConferenceRecord(
    @DocumentId val id: String = "",
    val week: Long = 1L,
    val showName: String = "",
    val reporterOutlet: String = "",
    val question: String = "",
    val userResponse: String = "",
    val headline: String = "",
    val mediaReaction: String = "",
    val prestigeDelta: Long = 0L,
    val moraleDelta: Long = 0L,
    val ticketBuzzDelta: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "week" to week,
        "showName" to showName,
        "reporterOutlet" to reporterOutlet,
        "question" to question,
        "userResponse" to userResponse,
        "headline" to headline,
        "mediaReaction" to mediaReaction,
        "prestigeDelta" to prestigeDelta,
        "moraleDelta" to moraleDelta,
        "ticketBuzzDelta" to ticketBuzzDelta,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

// Transient UI / Engine models
data class PressQuestionPrompt(
    val reporterName: String,
    val reporterOutlet: String,
    val tone: String,
    val question: String
)

data class PressEvaluationOutcome(
    val headline: String,
    val mediaReaction: String,
    val prestigeDelta: Int,
    val moraleDelta: Int,
    val ticketBuzzDelta: Int,
    val tvMomentumDelta: Double
)

data class WrestlerMerchEntry(
    val wrestlerId: String,
    val wrestlerName: String,
    val amount: Long
)
