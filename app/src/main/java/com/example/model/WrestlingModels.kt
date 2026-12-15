package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.roundToInt

enum class ContractType(val label: String, val summary: String) {
    VERBAL("Verbal", "Pay-per-appearance (paid only when booked)"),
    WRITTEN("Written", "Exclusive guaranteed weekly deal (WWE & AEW only)");

    companion object {
        fun fromRaw(raw: String): ContractType =
            entries.firstOrNull { it.name == raw } ?: VERBAL
    }
}

enum class Disposition(val label: String) {
    FACE("Face"),
    HEEL("Heel");

    companion object {
        fun fromRaw(raw: String): Disposition =
            entries.firstOrNull { it.name == raw } ?: FACE
    }
}

enum class PushLevel(val label: String, val sortOrder: Int) {
    MAIN_EVENT("Main Event", 0),
    UPPER_MIDCARD("Upper Midcard", 1),
    MIDCARD("Midcard", 2),
    OPENER("Opener", 3);

    companion object {
        fun fromRaw(raw: String): PushLevel =
            entries.firstOrNull { it.name == raw } ?: MIDCARD
    }
}

enum class DivisionType(val label: String) {
    HEAVYWEIGHT("Heavyweight"),
    WOMENS("Women's"),
    TAG("Tag Division"),
    TRIOS("Trios Division");

    companion object {
        fun fromRaw(raw: String): DivisionType =
            entries.firstOrNull { it.name == raw } ?: HEAVYWEIGHT
    }
}

enum class PromotionStyle(val label: String, val description: String) {
    SPORTS_ENTERTAINMENT("Sports Entertainment", "Star power, angles, & spectacle"),
    WORKRATE_HYBRID("Modern Workrate", "Fast-paced classics & PPV bangers"),
    STRONG_STYLE("Strong Style", "Hard-hitting strikes & technical grit");

    companion object {
        fun fromRaw(raw: String): PromotionStyle =
            entries.firstOrNull { it.name == raw } ?: SPORTS_ENTERTAINMENT
    }
}

enum class SegmentKind(val label: String) {
    MATCH("Match"),
    ANGLE("Angle");

    companion object {
        fun fromRaw(raw: String): SegmentKind =
            entries.firstOrNull { it.name == raw } ?: MATCH
    }
}

enum class WrestlerAttitude(val label: String, val summary: String) {
    PROFESSIONAL("Professional", "Balanced pro who responds to steady morale and fair terms."),
    AMBITIOUS("Ambitious", "Chases Main Event spotlight, championships, and high prestige."),
    MERCENARY("Mercenary", "Prioritizes maximum weekly pay and signing bonuses."),
    LOYALIST("Loyalist", "Deeply values company loyalty and locker-room friendships."),
    EGO_DRIVEN("Ego-Driven", "High pride — demands top billing and pushes back fast when unhappy.");

    companion object {
        fun fromRaw(raw: String): WrestlerAttitude =
            entries.firstOrNull { it.name == raw } ?: PROFESSIONAL
    }
}

enum class FinishType(val label: String) {
    CLEAN_PIN("Clean Pinfall"),
    SUBMISSION("Submission"),
    ROLL_UP("Flash Roll-Up"),
    DQ("Disqualification"),
    INTERFERENCE("Outside Interference"),
    ELIMINATION("Over-the-Top Elimination"),
    DRAW("Time Limit Draw"),
    PROMO("Promo / Segment");

    companion object {
        fun fromRaw(raw: String): FinishType =
            entries.firstOrNull { it.name == raw } ?: CLEAN_PIN
    }
}

enum class GameDifficulty(
    val label: String,
    val badge: String,
    val summary: String,
    val defaultAggressiveness: Int,
    val expectedRatingOffset: Int,
    val revenueMultiplier: Double,
    val overheadMultiplier: Double,
    val injuryMultiplier: Double,
    val fatigueMultiplier: Double,
    val rivalScoreBonus: Double,
    val rivalRevenueMultiplier: Double,
    val rivalSalaryBidMultiplier: Double,
    val contractThresholdBonus: Int,
    val poachChancePercent: Int,
    val freeAgentPoachBonus: Int,
    val releaseMoraleThreshold: Long,
    val sponsorDipTolerance: Long
) {
    BEGINNER(
        label = "Beginner",
        badge = "Current AI",
        summary = "Original forgiving economy, lenient TV expectations, and light rival poaching.",
        defaultAggressiveness = 65,
        expectedRatingOffset = 0,
        revenueMultiplier = 1.0,
        overheadMultiplier = 1.0,
        injuryMultiplier = 1.0,
        fatigueMultiplier = 1.0,
        rivalScoreBonus = 0.0,
        rivalRevenueMultiplier = 1.0,
        rivalSalaryBidMultiplier = 1.0,
        contractThresholdBonus = 0,
        poachChancePercent = 40,
        freeAgentPoachBonus = 0,
        releaseMoraleThreshold = 38L,
        sponsorDipTolerance = 0L
    ),
    EASY(
        label = "Easy",
        badge = "Tier 2",
        summary = "Slightly higher TV bar (+3%), tighter gate margins, and livelier rival bidding.",
        defaultAggressiveness = 72,
        expectedRatingOffset = 3,
        revenueMultiplier = 0.93,
        overheadMultiplier = 1.08,
        injuryMultiplier = 1.08,
        fatigueMultiplier = 1.06,
        rivalScoreBonus = 2.0,
        rivalRevenueMultiplier = 1.08,
        rivalSalaryBidMultiplier = 1.05,
        contractThresholdBonus = 3,
        poachChancePercent = 50,
        freeAgentPoachBonus = 8,
        releaseMoraleThreshold = 40L,
        sponsorDipTolerance = 1L
    ),
    INTERMEDIATE(
        label = "Intermediate",
        badge = "Tier 3",
        summary = "Balanced war: +6% TV rating bar, +18% show overhead, tougher renewals & real poaching.",
        defaultAggressiveness = 80,
        expectedRatingOffset = 6,
        revenueMultiplier = 0.85,
        overheadMultiplier = 1.18,
        injuryMultiplier = 1.20,
        fatigueMultiplier = 1.14,
        rivalScoreBonus = 4.5,
        rivalRevenueMultiplier = 1.18,
        rivalSalaryBidMultiplier = 1.12,
        contractThresholdBonus = 8,
        poachChancePercent = 62,
        freeAgentPoachBonus = 18,
        releaseMoraleThreshold = 42L,
        sponsorDipTolerance = 2L
    ),
    EXPERT(
        label = "Expert",
        badge = "Tier 4",
        summary = "High-pressure booking: +10% rating bar, +32% overhead, aggressive rival raids & richer bids.",
        defaultAggressiveness = 88,
        expectedRatingOffset = 10,
        revenueMultiplier = 0.76,
        overheadMultiplier = 1.32,
        injuryMultiplier = 1.35,
        fatigueMultiplier = 1.25,
        rivalScoreBonus = 7.0,
        rivalRevenueMultiplier = 1.32,
        rivalSalaryBidMultiplier = 1.20,
        contractThresholdBonus = 14,
        poachChancePercent = 75,
        freeAgentPoachBonus = 32,
        releaseMoraleThreshold = 45L,
        sponsorDipTolerance = 4L
    ),
    DIABOLICAL(
        label = "Diabolical",
        badge = "Tier 5",
        summary = "Cutthroat warzone: +14% rating bar, +48% overhead, ruthless AI poaching, strict sponsors & heavy wear.",
        defaultAggressiveness = 96,
        expectedRatingOffset = 14,
        revenueMultiplier = 0.66,
        overheadMultiplier = 1.48,
        injuryMultiplier = 1.55,
        fatigueMultiplier = 1.38,
        rivalScoreBonus = 10.0,
        rivalRevenueMultiplier = 1.50,
        rivalSalaryBidMultiplier = 1.30,
        contractThresholdBonus = 20,
        poachChancePercent = 88,
        freeAgentPoachBonus = 48,
        releaseMoraleThreshold = 48L,
        sponsorDipTolerance = 5L
    );

    companion object {
        fun fromRaw(raw: String): GameDifficulty =
            entries.firstOrNull { it.name == raw } ?: BEGINNER
    }
}

@Keep
@IgnoreExtraProperties
data class PromotionSave(
    @DocumentId val id: String = "",
    val userId: String = "",
    val promotionName: String = "",
    val shortName: String = "",
    val style: String = PromotionStyle.SPORTS_ENTERTAINMENT.name,
    val tagline: String = "",
    val week: Long = 1L,
    val cash: Long = 5_000_000L,
    val prestige: Long = 75L,
    val tvRating: Double = 2.10,
    val tvNetwork: String = "",
    val nextShowName: String = "",
    val pleWeek: Boolean = false,
    val lastShowRating: Long = 0L,
    val baseTicketPrice: Long = 55L,
    val nextShowTicketPrice: Long = 0L, // 0 = use baseTicketPrice; > 0 = one-show override
    val defaultVenueTier: String = ArenaTier.ARENA.name,
    val selectedArenaId: String = "",
    val selectedArenaName: String = "",
    val selectedArenaCity: String = "",
    val selectedArenaCapacity: Long = 15_000L,
    val selectedArenaTier: String = ArenaTier.ARENA.name,
    val mediaBuzz: Long = 0L,
    val bookingVision: String = "",
    val difficulty: String = GameDifficulty.BEGINNER.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val styleEnum: PromotionStyle get() = PromotionStyle.fromRaw(style)
    val difficultyEnum: GameDifficulty get() = GameDifficulty.fromRaw(difficulty)
    val supportsWrittenContracts: Boolean get() = shortName == "WWE" || shortName == "AEW" || shortName == "NXT"
    val usesPleTerminology: Boolean get() = shortName.equals("WWE", ignoreCase = true) || shortName.equals("NXT", ignoreCase = true)
    val majorEventLabel: String get() = if (usesPleTerminology) "PREMIUM LIVE EVENT" else "PAY-PER-VIEW"
    val majorEventShortLabel: String get() = if (usesPleTerminology) "PLE" else "PPV"
    val effectiveTicketPrice: Long get() = if (nextShowTicketPrice > 0L) nextShowTicketPrice else baseTicketPrice
    val defaultVenueTierEnum: ArenaTier get() = ArenaTier.fromRaw(defaultVenueTier)
    val selectedArenaTierEnum: ArenaTier get() = ArenaTier.fromRaw(selectedArenaTier)
    val exposureLevel: Long
        get() = ((tvRating * 22.0) + (prestige * 0.35) + (mediaBuzz.coerceAtLeast(0L) * 0.25))
            .roundToInt().toLong().coerceIn(10L, 100L)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "promotionName" to promotionName,
        "shortName" to shortName,
        "style" to style,
        "tagline" to tagline,
        "week" to week,
        "cash" to cash,
        "prestige" to prestige,
        "tvRating" to tvRating,
        "tvNetwork" to tvNetwork,
        "nextShowName" to nextShowName,
        "pleWeek" to pleWeek,
        "lastShowRating" to lastShowRating,
        "baseTicketPrice" to baseTicketPrice,
        "nextShowTicketPrice" to nextShowTicketPrice,
        "defaultVenueTier" to defaultVenueTier,
        "selectedArenaId" to selectedArenaId,
        "selectedArenaName" to selectedArenaName,
        "selectedArenaCity" to selectedArenaCity,
        "selectedArenaCapacity" to selectedArenaCapacity,
        "selectedArenaTier" to selectedArenaTier,
        "mediaBuzz" to mediaBuzz,
        "bookingVision" to bookingVision.take(800),
        "difficulty" to difficultyEnum.name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class Wrestler(
    @DocumentId val id: String = "",
    val name: String = "",
    val nickname: String = "",
    val promotionStatus: String = "ACTIVE", // ACTIVE or FREE_AGENT
    val contractType: String = ContractType.VERBAL.name, // VERBAL or WRITTEN
    val disposition: String = Disposition.FACE.name,
    val push: String = PushLevel.MIDCARD.name,
    val division: String = DivisionType.HEAVYWEIGHT.name,
    val gimmick: String = "",
    val finisher: String = "",
    val brawl: Long = 70L,
    val speed: Long = 70L,
    val technical: Long = 70L,
    val charisma: Long = 70L,
    val overness: Long = 65L,
    val stamina: Long = 90L,
    val morale: Long = 80L,
    val temperament: Long = 75L, // Hidden backstage temperament (0..100)
    val fatigue: Long = 10L, // Hidden cumulative ring fatigue (0..100)
    val tagChemistry: Long = 72L, // Hidden tag-team chemistry aptitude (0..100)
    val attitude: String = WrestlerAttitude.PROFESSIONAL.name, // Hidden backstage/contract attitude
    val moneyPriority: Long = 65L, // Hidden contract weight: money (0..100)
    val cardPositionPriority: Long = 70L, // Hidden contract weight: card position/push (0..100)
    val friendshipPriority: Long = 60L, // Hidden contract weight: friendships/tag allies (0..100)
    val loyaltyPriority: Long = 65L, // Hidden contract weight: promotion loyalty (0..100)
    val salary: Long = 5_000L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val tagPartnerId: String = "",
    val tagPartnerName: String = "",
    val brandStatus: String = "MAIN", // MAIN or NXT
    val weeklyMerchSales: Long = 0L,
    val totalMerchSales: Long = 0L,
    val contractExpiryWeek: Long = 0L, // 0 for Verbal; target week number for Written contracts
    val injuryName: String = "",
    val injuryWeeksRemaining: Long = 0L,
    val partnerPromotion: String = "", // e.g. NJPW, CMLL, STARDOM for AEW Forbidden Door talent
    val partnershipDealType: String = "NONE", // NONE, PER_APPEARANCE, DUAL_CONTRACT
    val releaseRequested: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val contractTypeEnum: ContractType get() = ContractType.fromRaw(contractType)
    val dispositionEnum: Disposition get() = Disposition.fromRaw(disposition)
    val pushEnum: PushLevel get() = PushLevel.fromRaw(push)
    val divisionEnum: DivisionType get() = DivisionType.fromRaw(division)
    val attitudeEnum: WrestlerAttitude get() = WrestlerAttitude.fromRaw(attitude)
    val isActiveRoster: Boolean get() = promotionStatus == "ACTIVE"
    val isNxtTalent: Boolean get() = isActiveRoster && brandStatus == "NXT"
    val isInjured: Boolean get() = injuryWeeksRemaining > 0L
    val isPartnerTalent: Boolean get() = partnerPromotion.isNotBlank() && partnershipDealType != "NONE"
    val isPerAppearancePartner: Boolean get() = partnershipDealType == "PER_APPEARANCE"
    val isDualContractPartner: Boolean get() = partnershipDealType == "DUAL_CONTRACT"
    val canCompeteOnShow: Boolean get() = isActiveRoster && brandStatus != "NXT" && !isInjured
    val isWrittenContract: Boolean get() = contractTypeEnum == ContractType.WRITTEN
    val overallPower: Int get() = ((brawl + speed + technical + charisma + overness) / 5L).toInt()

    fun effectiveWeeklyPay(bookedOnShow: Boolean): Long = when {
        !isActiveRoster -> 0L
        isPerAppearancePartner -> if (bookedOnShow) ((salary * 115L) / 100L).coerceAtLeast(5_000L) else 0L
        isDualContractPartner -> ((salary * 60L) / 100L).coerceAtLeast(4_000L)
        isInjured -> salary
        isWrittenContract -> salary
        bookedOnShow -> salary
        else -> 0L
    }

    fun weeksUntilExpiry(currentWeek: Long): Long =
        if (isActiveRoster && isWrittenContract && contractExpiryWeek > 0L) {
            (contractExpiryWeek - currentWeek).coerceAtLeast(0L)
        } else 0L

    fun isInNegotiationWindow(currentWeek: Long): Boolean =
        isActiveRoster && isWrittenContract && contractExpiryWeek > 0L && (contractExpiryWeek - currentWeek) <= 12L

    val backstageVibeLabel: String
        get() = when {
            morale < 45L && temperament < 55L -> "Volatile"
            morale < 55L -> "Unhappy"
            temperament >= 85L && morale >= 75L -> "Locker Room Leader"
            temperament < 45L -> "Ego-Driven"
            else -> "Steady Pro"
        }

    val fatigueAlertLabel: String
        get() = when {
            isInjured -> "Out ${injuryWeeksRemaining}w"
            fatigue >= 75L -> "Burned Out"
            fatigue >= 50L -> "Heavy Wear"
            fatigue >= 30L -> "Active"
            else -> "Fresh"
        }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "name" to name,
        "nickname" to nickname,
        "promotionStatus" to promotionStatus,
        "contractType" to contractType,
        "disposition" to disposition,
        "push" to push,
        "division" to division,
        "gimmick" to gimmick,
        "finisher" to finisher,
        "brawl" to brawl,
        "speed" to speed,
        "technical" to technical,
        "charisma" to charisma,
        "overness" to overness,
        "stamina" to stamina,
        "morale" to morale,
        "temperament" to temperament,
        "fatigue" to fatigue,
        "tagChemistry" to tagChemistry,
        "attitude" to attitude,
        "moneyPriority" to moneyPriority,
        "cardPositionPriority" to cardPositionPriority,
        "friendshipPriority" to friendshipPriority,
        "loyaltyPriority" to loyaltyPriority,
        "salary" to salary,
        "wins" to wins,
        "losses" to losses,
        "tagPartnerId" to tagPartnerId,
        "tagPartnerName" to tagPartnerName,
        "brandStatus" to brandStatus,
        "weeklyMerchSales" to weeklyMerchSales,
        "totalMerchSales" to totalMerchSales,
        "contractExpiryWeek" to contractExpiryWeek,
        "injuryName" to injuryName.take(80),
        "injuryWeeksRemaining" to injuryWeeksRemaining.coerceIn(0L, 104L),
        "partnerPromotion" to partnerPromotion.take(20),
        "partnershipDealType" to partnershipDealType,
        "releaseRequested" to releaseRequested,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class Championship(
    @DocumentId val id: String = "",
    val name: String = "",
    val shortName: String = "",
    val tier: String = "WORLD", // WORLD, WOMENS, MIDCARD, TAG
    val prestige: Long = 80L,
    val holderId: String = "",
    val holderName: String = "Vacant",
    val defenses: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "name" to name,
        "shortName" to shortName,
        "tier" to tier,
        "prestige" to prestige,
        "holderId" to holderId,
        "holderName" to holderName,
        "defenses" to defenses,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class Feud(
    @DocumentId val id: String = "",
    val title: String = "",
    val wrestlerAId: String = "",
    val wrestlerAName: String = "",
    val wrestlerBId: String = "",
    val wrestlerBName: String = "",
    val heat: Long = 65L,
    val weeksActive: Long = 1L,
    val intensity: String = "WARM", // WARM, HEATED, BLOOD_FEUD
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "title" to title,
        "wrestlerAId" to wrestlerAId,
        "wrestlerAName" to wrestlerAName,
        "wrestlerBId" to wrestlerBId,
        "wrestlerBName" to wrestlerBName,
        "heat" to heat,
        "weeksActive" to weeksActive,
        "intensity" to intensity,
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CardSegment(
    @DocumentId val id: String = "",
    val orderIndex: Long = 0L,
    val kind: String = SegmentKind.MATCH.name,
    val segmentType: String = "Singles Match",
    val participantIds: List<String> = emptyList(),
    val participantNames: List<String> = emptyList(),
    val winnerId: String = "",
    val winnerName: String = "",
    val finishType: String = FinishType.CLEAN_PIN.name,
    val titleId: String = "",
    val titleName: String = "",
    val feudId: String = "",
    val durationMinutes: Long = 12L,
    val mainEvent: Boolean = false,
    val aiNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val kindEnum: SegmentKind get() = SegmentKind.fromRaw(kind)
    val finishEnum: FinishType get() = FinishType.fromRaw(finishType)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "orderIndex" to orderIndex,
        "kind" to kind,
        "segmentType" to segmentType,
        "participantIds" to participantIds.take(30),
        "participantNames" to participantNames.take(30),
        "winnerId" to winnerId,
        "winnerName" to winnerName,
        "finishType" to finishType,
        "titleId" to titleId,
        "titleName" to titleName,
        "feudId" to feudId,
        "durationMinutes" to durationMinutes.coerceIn(1L, 60L),
        "mainEvent" to mainEvent,
        "aiNotes" to aiNotes.take(300),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ShowHistory(
    @DocumentId val id: String = "",
    val showName: String = "",
    val week: Long = 1L,
    val pleShow: Boolean = false,
    val overallRating: Long = 0L,
    val crowdScore: Long = 0L,
    val matchScore: Long = 0L,
    val tvRating: Double = 0.0,
    val attendance: Long = 0L,
    val netProfit: Long = 0L,
    val headline: String = "",
    val segmentSummaries: List<String> = emptyList(),
    val backstageEvents: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "showName" to showName,
        "week" to week,
        "pleShow" to pleShow,
        "overallRating" to overallRating,
        "crowdScore" to crowdScore,
        "matchScore" to matchScore,
        "tvRating" to tvRating,
        "attendance" to attendance,
        "netProfit" to netProfit,
        "headline" to headline.take(200),
        "segmentSummaries" to segmentSummaries.take(12),
        "backstageEvents" to backstageEvents.take(10),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

// Simulation & AI transient models (non-Firestore)
data class SegmentResult(
    val segmentId: String,
    val title: String,
    val kind: SegmentKind,
    val overallScore: Int,
    val crowdScore: Int,
    val matchScore: Int,
    val starRating: Double,
    val winnerName: String,
    val titleChangeSummary: String?,
    val roadAgentNotes: List<String>
)

data class ShowSimulationReport(
    val showName: String,
    val week: Long,
    val pleShow: Boolean,
    val overallRating: Int,
    val crowdScore: Int,
    val matchScore: Int,
    val tvRating: Double,
    val tvDelta: Double,
    val attendance: Int,
    val gateRevenue: Long,
    val merchRevenue: Long,
    val payrollCost: Long,
    val netProfit: Long,
    val headline: String,
    val segmentResults: List<SegmentResult>,
    val backstageEvents: List<String> = emptyList(),
    val ticketPriceUsed: Long = 55L,
    val arenaUsed: String = "",
    val sponsorRevenue: Long = 0L,
    val topMerchSellers: List<WrestlerMerchEntry> = emptyList(),
    val rivalHeadlines: List<String> = emptyList(),
    val injuryReports: List<String> = emptyList()
)

data class AiProposedSegment(
    val kind: SegmentKind,
    val segmentType: String,
    val participantNames: List<String>,
    val winnerName: String,
    val finishType: FinishType,
    val titleName: String,
    val durationMinutes: Int,
    val mainEvent: Boolean,
    val rationale: String
)

data class AiCardProposal(
    val showTheme: String,
    val creativeSummary: String,
    val segments: List<AiProposedSegment>
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)
