package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val styleEnum: PromotionStyle get() = PromotionStyle.fromRaw(style)
    val supportsWrittenContracts: Boolean get() = shortName == "WWE" || shortName == "AEW" || shortName == "NXT"
    val usesPleTerminology: Boolean get() = shortName.equals("WWE", ignoreCase = true) || shortName.equals("NXT", ignoreCase = true)
    val majorEventLabel: String get() = if (usesPleTerminology) "PREMIUM LIVE EVENT" else "PAY-PER-VIEW"
    val majorEventShortLabel: String get() = if (usesPleTerminology) "PLE" else "PPV"
    val effectiveTicketPrice: Long get() = if (nextShowTicketPrice > 0L) nextShowTicketPrice else baseTicketPrice
    val defaultVenueTierEnum: ArenaTier get() = ArenaTier.fromRaw(defaultVenueTier)
    val selectedArenaTierEnum: ArenaTier get() = ArenaTier.fromRaw(selectedArenaTier)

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
    val canCompeteOnShow: Boolean get() = isActiveRoster && brandStatus != "NXT"
    val isWrittenContract: Boolean get() = contractTypeEnum == ContractType.WRITTEN
    val overallPower: Int get() = ((brawl + speed + technical + charisma + overness) / 5L).toInt()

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
    val rivalHeadlines: List<String> = emptyList()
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
