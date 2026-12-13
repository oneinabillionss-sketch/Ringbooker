package com.example.ui

import com.example.model.AiCardProposal
import com.example.model.ArenaBooking
import com.example.model.CardSegment
import com.example.model.Championship
import com.example.model.ContinentalClassicMatch
import com.example.model.ContinentalClassicTournament
import com.example.model.ExpiringContractTarget
import com.example.model.Feud
import com.example.model.PressConferenceRecord
import com.example.model.PressEvaluationOutcome
import com.example.model.PressQuestionPrompt
import com.example.model.PromotionSave
import com.example.model.RivalPromotion
import com.example.model.ShowHistory
import com.example.model.SponsorDeal
import com.example.model.Wrestler

sealed interface SavesUiState {
    data object Loading : SavesUiState
    data class Success(val saves: List<PromotionSave>) : SavesUiState
    data class Error(val message: String) : SavesUiState
}

sealed interface AiProposalUiState {
    data object Idle : AiProposalUiState
    data object Loading : AiProposalUiState
    data class Success(val proposal: AiCardProposal) : AiProposalUiState
    data class Error(val message: String) : AiProposalUiState
}

sealed interface PressConferenceUiState {
    data object Idle : PressConferenceUiState
    data object GeneratingQuestions : PressConferenceUiState
    data class InSession(
        val questions: List<PressQuestionPrompt>,
        val currentIndex: Int,
        val completedRecords: List<PressConferenceRecord> = emptyList(),
        val latestEvaluation: PressEvaluationOutcome? = null,
        val isEvaluating: Boolean = false,
        val errorMessage: String? = null
    ) : PressConferenceUiState
    data class Completed(val records: List<PressConferenceRecord>) : PressConferenceUiState
    data class Error(val message: String) : PressConferenceUiState
}

data class ActiveCareerData(
    val save: PromotionSave? = null,
    val wrestlers: List<Wrestler> = emptyList(),
    val titles: List<Championship> = emptyList(),
    val feuds: List<Feud> = emptyList(),
    val cardSegments: List<CardSegment> = emptyList(),
    val showHistory: List<ShowHistory> = emptyList(),
    val rivals: List<RivalPromotion> = emptyList(),
    val sponsors: List<SponsorDeal> = emptyList(),
    val arenaBookings: List<ArenaBooking> = emptyList(),
    val pressConferences: List<PressConferenceRecord> = emptyList(),
    val tournaments: List<ContinentalClassicTournament> = emptyList(),
    val tournamentMatches: List<ContinentalClassicMatch> = emptyList(),
    val contractTargets: List<ExpiringContractTarget> = emptyList()
)
