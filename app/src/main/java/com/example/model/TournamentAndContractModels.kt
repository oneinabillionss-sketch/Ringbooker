package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

/**
 * 4 weeks per month / 48 weeks per season year so every 4th week aligns cleanly with monthly PPVs/PLEs.
 * Month 11 (November) corresponds to weeks 41..44 in Year 1, 89..92 in Year 2, etc.
 */
object CalendarUtils {
    const val WEEKS_PER_MONTH = 4L
    const val MONTHS_PER_YEAR = 12L
    const val WEEKS_PER_YEAR = WEEKS_PER_MONTH * MONTHS_PER_YEAR // 48
    const val NEGOTIATION_WINDOW_WEEKS = 12L // 3 months = 12 weeks
    const val WOMENS_C2_COOLDOWN_WEEKS = 52L

    private val MONTH_NAMES = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    fun seasonYear(week: Long): Long = ((week.coerceAtLeast(1L) - 1L) / WEEKS_PER_YEAR) + 1L

    fun monthNumber(week: Long): Int =
        ((((week.coerceAtLeast(1L) - 1L) % WEEKS_PER_YEAR) / WEEKS_PER_MONTH).toInt() + 1).coerceIn(1, 12)

    fun monthName(week: Long): String = MONTH_NAMES[monthNumber(week) - 1]

    fun weekOfMonth(week: Long): Int =
        (((week.coerceAtLeast(1L) - 1L) % WEEKS_PER_MONTH).toInt() + 1).coerceIn(1, 4)

    fun isNovember(week: Long): Boolean = monthNumber(week) == 11

    fun formattedDate(week: Long): String =
        "Year ${seasonYear(week)} • ${monthName(week)} Wk ${weekOfMonth(week)}"

    fun novemberStartWeekForYear(year: Long): Long =
        ((year.coerceAtLeast(1L) - 1L) * WEEKS_PER_YEAR) + 41L

    fun nextOrActiveNovemberYear(currentWeek: Long): Long {
        val y = seasonYear(currentWeek)
        val m = monthNumber(currentWeek)
        return if (m <= 11) y else y + 1L
    }
}

@Keep
@IgnoreExtraProperties
data class ContinentalClassicTournament(
    @DocumentId val id: String = "",
    val year: Long = 1L,
    val division: String = "MENS", // MENS or WOMENS
    val status: String = "PLANNED", // PLANNED, IN_PROGRESS, COMPLETE
    val startWeek: Long = 41L,
    val blueEntrantIds: List<String> = emptyList(),
    val blueEntrantNames: List<String> = emptyList(),
    val goldEntrantIds: List<String> = emptyList(),
    val goldEntrantNames: List<String> = emptyList(),
    val championId: String = "",
    val championName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isWomensDivision: Boolean get() = division == "WOMENS"
    val tournamentTitle: String
        get() = if (isWomensDivision) "Women's Continental Classic" else "Continental Classic (Year $year)"

    fun toCreateMap(): Map<String, Any> = mapOf(
        "year" to year,
        "division" to division,
        "status" to status,
        "startWeek" to startWeek,
        "blueEntrantIds" to blueEntrantIds.take(6),
        "blueEntrantNames" to blueEntrantNames.take(6),
        "goldEntrantIds" to goldEntrantIds.take(6),
        "goldEntrantNames" to goldEntrantNames.take(6),
        "championId" to championId,
        "championName" to championName,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ContinentalClassicMatch(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val year: Long = 1L,
    val stage: String = "BLUE", // BLUE, GOLD, SEMIFINAL_1, SEMIFINAL_2, FINAL
    val roundNumber: Long = 1L,
    val scheduledWeek: Long = 41L,
    val wrestlerAId: String = "",
    val wrestlerAName: String = "",
    val wrestlerBId: String = "",
    val wrestlerBName: String = "",
    val preselectedWinnerId: String = "", // empty when preselectedFinish == DRAW or undecided
    val preselectedWinnerName: String = "",
    val preselectedFinish: String = FinishType.CLEAN_PIN.name,
    val queuedOnCard: Boolean = false,
    val completed: Boolean = false,
    val actualWinnerId: String = "",
    val actualWinnerName: String = "",
    val actualFinish: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isLeagueStage: Boolean get() = stage == "BLUE" || stage == "GOLD"
    val stageLabel: String
        get() = when (stage) {
            "BLUE" -> "Blue League • Rd $roundNumber"
            "GOLD" -> "Gold League • Rd $roundNumber"
            "SEMIFINAL_1" -> "Semifinal 1 (Blue #1 vs Gold #2)"
            "SEMIFINAL_2" -> "Semifinal 2 (Gold #1 vs Blue #2)"
            "FINAL" -> "Continental Classic Final"
            else -> stage
        }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "tournamentId" to tournamentId,
        "year" to year,
        "stage" to stage,
        "roundNumber" to roundNumber,
        "scheduledWeek" to scheduledWeek,
        "wrestlerAId" to wrestlerAId,
        "wrestlerAName" to wrestlerAName,
        "wrestlerBId" to wrestlerBId,
        "wrestlerBName" to wrestlerBName,
        "preselectedWinnerId" to preselectedWinnerId,
        "preselectedWinnerName" to preselectedWinnerName,
        "preselectedFinish" to preselectedFinish,
        "queuedOnCard" to queuedOnCard,
        "completed" to completed,
        "actualWinnerId" to actualWinnerId,
        "actualWinnerName" to actualWinnerName,
        "actualFinish" to actualFinish,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ExpiringContractTarget(
    @DocumentId val id: String = "",
    val wrestlerId: String = "",
    val name: String = "",
    val nickname: String = "",
    val currentPromotion: String = "WWE",
    val disposition: String = Disposition.FACE.name,
    val push: String = PushLevel.UPPER_MIDCARD.name,
    val division: String = DivisionType.HEAVYWEIGHT.name,
    val gimmick: String = "",
    val finisher: String = "",
    val brawl: Long = 80L,
    val speed: Long = 80L,
    val technical: Long = 80L,
    val charisma: Long = 80L,
    val overness: Long = 80L,
    val morale: Long = 64L,
    val temperament: Long = 75L,
    val attitude: String = WrestlerAttitude.PROFESSIONAL.name,
    val moneyPriority: Long = 65L,
    val cardPositionPriority: Long = 70L,
    val friendshipPriority: Long = 60L,
    val loyaltyPriority: Long = 65L,
    val salary: Long = 28_000L,
    val expiryWeek: Long = 10L,
    val status: String = "AVAILABLE", // AVAILABLE, NON_COMPETE, CLEARED_FREE_AGENT, PRE_SIGNED, JOINED_PLAYER, RENEWED_BY_RIVAL
    val offeredContractType: String = ContractType.WRITTEN.name,
    val offeredTermWeeks: Long = 48L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val attitudeEnum: WrestlerAttitude get() = WrestlerAttitude.fromRaw(attitude)
    val isNonCompeteNotice: Boolean get() = status == "NON_COMPETE"
    val requiresWrittenDealInPrinciple: Boolean get() = isNonCompeteNotice

    fun canNegotiate(currentWeek: Long): Boolean =
        (status == "AVAILABLE" || status == "NON_COMPETE") &&
            (expiryWeek - currentWeek) <= CalendarUtils.NEGOTIATION_WINDOW_WEEKS

    fun weeksRemaining(currentWeek: Long): Long = (expiryWeek - currentWeek).coerceAtLeast(0L)

    fun weeksUntilWindowOpens(currentWeek: Long): Long =
        ((expiryWeek - CalendarUtils.NEGOTIATION_WINDOW_WEEKS) - currentWeek).coerceAtLeast(0L)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "wrestlerId" to wrestlerId,
        "name" to name,
        "nickname" to nickname,
        "currentPromotion" to currentPromotion,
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
        "morale" to morale,
        "temperament" to temperament,
        "attitude" to attitude,
        "moneyPriority" to moneyPriority,
        "cardPositionPriority" to cardPositionPriority,
        "friendshipPriority" to friendshipPriority,
        "loyaltyPriority" to loyaltyPriority,
        "salary" to salary,
        "expiryWeek" to expiryWeek,
        "status" to status,
        "offeredContractType" to offeredContractType,
        "offeredTermWeeks" to offeredTermWeeks,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

data class C2StandingRow(
    val wrestlerId: String,
    val wrestlerName: String,
    val league: String,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val points: Int,
    val matchesPlayed: Int
)
