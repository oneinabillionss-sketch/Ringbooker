package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BookingAssistantRepository
import com.example.data.RingBookerRepository
import com.example.engine.BusinessAndRivalsEngine
import com.example.engine.ContinentalClassicEngine
import com.example.engine.ContractDecisionOutcome
import com.example.engine.ContractNegotiationEngine
import com.example.engine.ShowSimulatorEngine
import com.example.model.AiCardProposal
import com.example.model.AiProposedSegment
import com.example.model.ArenaBooking
import com.example.model.ArenaTier
import com.example.model.CalendarUtils
import com.example.model.CardSegment
import com.example.model.Championship
import com.example.model.ChatMessage
import com.example.model.ContinentalClassicMatch
import com.example.model.ContinentalClassicTournament
import com.example.model.ContractType
import com.example.model.Disposition
import com.example.model.ExpiringContractTarget
import com.example.model.Feud
import com.example.model.FinishType
import com.example.model.GameDifficulty
import com.example.model.PressConferenceRecord
import com.example.model.PromotionSave
import com.example.model.PushLevel
import com.example.model.RivalPromotion
import com.example.model.ShowSimulationReport
import com.example.model.SponsorDeal
import com.example.model.WorldArena
import com.example.model.Wrestler
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "RingBookerVM"
private const val STOP_TIMEOUT_MS = 5000L

private data class OfficeCareerSlice(
    val rivals: List<RivalPromotion> = emptyList(),
    val sponsors: List<SponsorDeal> = emptyList(),
    val arenaBookings: List<ArenaBooking> = emptyList(),
    val pressConferences: List<PressConferenceRecord> = emptyList(),
    val tournaments: List<ContinentalClassicTournament> = emptyList(),
    val tournamentMatches: List<ContinentalClassicMatch> = emptyList(),
    val contractTargets: List<ExpiringContractTarget> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class RingBookerViewModel(
    private val repository: RingBookerRepository,
    private val aiRepository: BookingAssistantRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedSaveId = MutableStateFlow<String?>(null)

    private fun unwrapFirestoreError(error: Throwable, fallbackMsg: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallbackMsg, rootError)
        return rootError.localizedMessage ?: fallbackMsg
    }

    val savesState: StateFlow<SavesUiState> = repository.observeSaves(currentUserId)
        .map<List<PromotionSave>, SavesUiState> { list ->
            if (_selectedSaveId.value == null && list.isNotEmpty()) {
                _selectedSaveId.value = list.first().id
            } else if (_selectedSaveId.value != null && list.none { it.id == _selectedSaveId.value }) {
                _selectedSaveId.value = list.firstOrNull()?.id
            }
            SavesUiState.Success(list)
        }
        .catch { error ->
            emit(SavesUiState.Error(unwrapFirestoreError(error, "Failed to load promotion saves")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = SavesUiState.Loading
        )

    private val activeSaveFlow = combine(savesState, _selectedSaveId) { state, selectedId ->
        when (state) {
            is SavesUiState.Success -> state.saves.firstOrNull { it.id == selectedId } ?: state.saves.firstOrNull()
            else -> null
        }
    }

    val careerData: StateFlow<ActiveCareerData> = activeSaveFlow
        .flatMapLatest { save ->
            if (save == null || save.id.isBlank()) {
                flowOf(ActiveCareerData())
            } else {
                val coreFlow = combine(
                    repository.observeWrestlers(currentUserId, save.id),
                    repository.observeTitles(currentUserId, save.id),
                    repository.observeFeuds(currentUserId, save.id),
                    repository.observeCardSegments(currentUserId, save.id),
                    repository.observeShowHistory(currentUserId, save.id)
                ) { wrestlers, titles, feuds, segments, shows ->
                    ActiveCareerData(
                        save = save,
                        wrestlers = wrestlers,
                        titles = titles,
                        feuds = feuds,
                        cardSegments = segments,
                        showHistory = shows
                    )
                }
                val officeFlow = combine(
                    repository.observeRivals(currentUserId, save.id),
                    repository.observeSponsors(currentUserId, save.id),
                    repository.observeArenaBookings(currentUserId, save.id),
                    repository.observePressConferences(currentUserId, save.id)
                ) { rivals, sponsors, bookings, press ->
                    OfficeCareerSlice(rivals, sponsors, bookings, press)
                }
                val tourContractFlow = combine(
                    repository.observeTournaments(currentUserId, save.id),
                    repository.observeTournamentMatches(currentUserId, save.id),
                    repository.observeContractTargets(currentUserId, save.id)
                ) { tournaments, matches, targets ->
                    Triple(tournaments, matches, targets)
                }
                combine(coreFlow, officeFlow, tourContractFlow) { core, office, tc ->
                    core.copy(
                        rivals = office.rivals,
                        sponsors = office.sponsors,
                        arenaBookings = office.arenaBookings,
                        pressConferences = office.pressConferences,
                        tournaments = tc.first,
                        tournamentMatches = tc.second,
                        contractTargets = tc.third
                    )
                }.catch { error ->
                    val msg = unwrapFirestoreError(error, "Failed to sync active career data")
                    _statusBanner.value = msg
                    emit(ActiveCareerData(save = save))
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = ActiveCareerData()
        )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _latestShowReport = MutableStateFlow<ShowSimulationReport?>(null)
    val latestShowReport: StateFlow<ShowSimulationReport?> = _latestShowReport.asStateFlow()

    private val _aiProposalState = MutableStateFlow<AiProposalUiState>(AiProposalUiState.Idle)
    val aiProposalState: StateFlow<AiProposalUiState> = _aiProposalState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatStreaming = MutableStateFlow(false)
    val isChatStreaming: StateFlow<Boolean> = _isChatStreaming.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _pressState = MutableStateFlow<PressConferenceUiState>(PressConferenceUiState.Idle)
    val pressState: StateFlow<PressConferenceUiState> = _pressState.asStateFlow()

    private val chatHistory = mutableListOf<Content>()

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun dismissShowReport() {
        _latestShowReport.value = null
    }

    fun dismissAiProposal() {
        _aiProposalState.value = AiProposalUiState.Idle
    }

    fun dismissPressConference() {
        _pressState.value = PressConferenceUiState.Idle
    }

    fun selectCareer(saveId: String) {
        _selectedSaveId.value = saveId
        chatHistory.clear()
        _chatMessages.value = emptyList()
        _aiProposalState.value = AiProposalUiState.Idle
        _pressState.value = PressConferenceUiState.Idle
    }

    fun startNewCareer(
        presetId: String,
        aiAggressiveness: Int = 65,
        difficulty: GameDifficulty = GameDifficulty.BEGINNER
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.createCareerFromPreset(presetId, aiAggressiveness, difficulty)
                .onSuccess { newSaveId ->
                    _selectedSaveId.value = newSaveId
                    chatHistory.clear()
                    _chatMessages.value = emptyList()
                    _aiProposalState.value = AiProposalUiState.Idle
                    _pressState.value = PressConferenceUiState.Idle
                    _statusBanner.value = "New promotion launched on ${difficulty.label} (${difficulty.badge}) • 19 AI rivals active (Aggressiveness $aiAggressiveness%)."
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to create promotion career."
                }
            _isBusy.value = false
        }
    }

    fun deleteCareer(saveId: String) {
        if (saveId.isBlank()) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteCareer(saveId)
                .onSuccess {
                    if (_selectedSaveId.value == saveId) {
                        _selectedSaveId.value = null
                        chatHistory.clear()
                        _chatMessages.value = emptyList()
                        _aiProposalState.value = AiProposalUiState.Idle
                    }
                    _statusBanner.value = "Saved career removed."
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to remove saved career."
                }
            _isBusy.value = false
        }
    }

    fun addCardSegment(segment: CardSegment) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.addCardSegment(saveId, segment)
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Could not add segment to card."
                }
            _isBusy.value = false
        }
    }

    fun removeCardSegment(segmentId: String) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.removeCardSegment(saveId, segmentId)
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Could not remove segment."
                }
        }
    }

    fun runShow() {
        val data = careerData.value
        val save = data.save ?: return
        if (data.cardSegments.isEmpty()) {
            _statusBanner.value = "Book at least 1 match or angle before going live!"
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val outcome = ShowSimulatorEngine.simulateShow(
                save = save,
                segments = data.cardSegments,
                wrestlers = data.wrestlers,
                titles = data.titles,
                feuds = data.feuds,
                rivals = data.rivals,
                sponsors = data.sponsors,
                arenaBookings = data.arenaBookings,
                tournaments = data.tournaments,
                tournamentMatches = data.tournamentMatches,
                contractTargets = data.contractTargets
            )
            repository.commitShowOutcome(
                saveId = save.id,
                outcome = outcome,
                segmentIdsToClear = data.cardSegments.map { it.id }
            ).onSuccess {
                _latestShowReport.value = outcome.report
                _aiProposalState.value = AiProposalUiState.Idle
                if (outcome.autoQueueNextWeekC2Matches.isNotEmpty()) {
                    _statusBanner.value = "Show aired! ${outcome.autoQueueNextWeekC2Matches.size} pre-booked Continental Classic bout(s) queued for Week ${outcome.updatedSave.week}."
                }
            }.onFailure { e ->
                _statusBanner.value = e.localizedMessage ?: "Failed to save show results."
            }
            _isBusy.value = false
        }
    }

    fun generateAiCard(creativeDirection: String) {
        val data = careerData.value
        val save = data.save ?: return
        viewModelScope.launch {
            _aiProposalState.value = AiProposalUiState.Loading
            try {
                val proposal = aiRepository.generateCardProposal(
                    save = save,
                    wrestlers = data.wrestlers,
                    titles = data.titles,
                    feuds = data.feuds,
                    creativeDirection = creativeDirection
                )
                _aiProposalState.value = AiProposalUiState.Success(proposal)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI card booking timed out", e)
                _aiProposalState.value = AiProposalUiState.Error("AI Booker timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI card booking failed", e)
                _aiProposalState.value = AiProposalUiState.Error(
                    e.localizedMessage ?: "AI Booker failed to generate a card."
                )
            }
        }
    }

    fun updateBookingVision(vision: String) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.updateBookingVision(saveId, vision)
                .onSuccess {
                    _statusBanner.value = "Overall booking vision saved and synced with AI Creative Director."
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to save booking vision."
                }
        }
    }

    fun applyChatTextToVision(chatText: String) {
        val save = careerData.value.save ?: return
        val condensed = chatText.trim().replace(Regex("\\s+"), " ").take(750)
        if (condensed.isBlank()) return
        updateBookingVision(condensed)
    }

    fun updateAiProposalMetadata(showTheme: String, creativeSummary: String) {
        val current = _aiProposalState.value as? AiProposalUiState.Success ?: return
        _aiProposalState.value = AiProposalUiState.Success(
            current.proposal.copy(
                showTheme = showTheme,
                creativeSummary = creativeSummary
            )
        )
    }

    fun updateAiProposalSegment(index: Int, segment: AiProposedSegment) {
        val current = _aiProposalState.value as? AiProposalUiState.Success ?: return
        if (index !in current.proposal.segments.indices) return
        val updated = current.proposal.segments.toMutableList()
        updated[index] = segment
        val normalized = updated.mapIndexed { i, seg -> seg.copy(mainEvent = i == updated.lastIndex) }
        _aiProposalState.value = AiProposalUiState.Success(current.proposal.copy(segments = normalized))
    }

    fun removeAiProposalSegment(index: Int) {
        val current = _aiProposalState.value as? AiProposalUiState.Success ?: return
        if (index !in current.proposal.segments.indices || current.proposal.segments.size <= 1) return
        val updated = current.proposal.segments.toMutableList()
        updated.removeAt(index)
        val normalized = updated.mapIndexed { i, seg -> seg.copy(mainEvent = i == updated.lastIndex) }
        _aiProposalState.value = AiProposalUiState.Success(current.proposal.copy(segments = normalized))
    }

    fun addAiProposalSegment(segment: AiProposedSegment) {
        val current = _aiProposalState.value as? AiProposalUiState.Success ?: return
        val updated = (current.proposal.segments + segment).take(8)
        val normalized = updated.mapIndexed { i, seg -> seg.copy(mainEvent = i == updated.lastIndex) }
        _aiProposalState.value = AiProposalUiState.Success(current.proposal.copy(segments = normalized))
    }

    fun moveAiProposalSegment(index: Int, delta: Int) {
        val current = _aiProposalState.value as? AiProposalUiState.Success ?: return
        val target = index + delta
        if (index !in current.proposal.segments.indices || target !in current.proposal.segments.indices) return
        val updated = current.proposal.segments.toMutableList()
        val item = updated.removeAt(index)
        updated.add(target, item)
        val normalized = updated.mapIndexed { i, seg -> seg.copy(mainEvent = i == updated.lastIndex) }
        _aiProposalState.value = AiProposalUiState.Success(current.proposal.copy(segments = normalized))
    }

    fun reviseAiProposal(tweakDirection: String) {
        val current = _aiProposalState.value as? AiProposalUiState.Success ?: return
        val data = careerData.value
        val save = data.save ?: return
        val draftSummary = buildString {
            appendLine("Theme: ${current.proposal.showTheme}")
            appendLine("Summary: ${current.proposal.creativeSummary}")
            current.proposal.segments.forEachIndexed { i, seg ->
                appendLine(
                    "${i + 1}. [${seg.kind.name}] ${seg.segmentType}: ${seg.participantNames.joinToString(" vs ")} | Winner: ${seg.winnerName} | Title: ${seg.titleName}"
                )
            }
        }
        viewModelScope.launch {
            _aiProposalState.value = AiProposalUiState.Loading
            try {
                val proposal = aiRepository.generateCardProposal(
                    save = save,
                    wrestlers = data.wrestlers,
                    titles = data.titles,
                    feuds = data.feuds,
                    creativeDirection = tweakDirection,
                    revisionContext = draftSummary
                )
                _aiProposalState.value = AiProposalUiState.Success(proposal)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI card revision timed out", e)
                _aiProposalState.value = AiProposalUiState.Error("AI Booker timed out revising the draft.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI card revision failed", e)
                _aiProposalState.value = AiProposalUiState.Error(
                    e.localizedMessage ?: "AI Booker failed to revise the card."
                )
            }
        }
    }

    fun applyAiProposalToCard(proposal: AiCardProposal) {
        val data = careerData.value
        val save = data.save ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.replaceCardWithAiProposal(
                saveId = save.id,
                proposal = proposal,
                existingSegmentIds = data.cardSegments.map { it.id },
                wrestlers = data.wrestlers,
                titles = data.titles,
                feuds = data.feuds
            ).onSuccess {
                _aiProposalState.value = AiProposalUiState.Idle
                _statusBanner.value = "AI card locked onto tonight's rundown!"
            }.onFailure { e ->
                _statusBanner.value = e.localizedMessage ?: "Failed to apply AI card."
            }
            _isBusy.value = false
        }
    }

    fun sendCreativeChat(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _isChatStreaming.value) return
        val data = careerData.value
        val save = data.save ?: return

        val userMsgId = "u_${System.currentTimeMillis()}"
        val modelMsgId = "m_${System.currentTimeMillis() + 1}"
        _chatError.value = null
        _isChatStreaming.value = true
        _chatMessages.value = _chatMessages.value +
            ChatMessage(id = userMsgId, isUser = true, text = clean) +
            ChatMessage(id = modelMsgId, isUser = false, text = "", isStreaming = true)

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamCreativeReply(
                    save = save,
                    wrestlers = data.wrestlers,
                    titles = data.titles,
                    feuds = data.feuds,
                    history = chatHistory.toList(),
                    userMessage = clean,
                    onPartialText = { partial ->
                        _chatMessages.value = _chatMessages.value.map { msg ->
                            if (msg.id == modelMsgId) msg.copy(text = partial, isStreaming = true) else msg
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    chatHistory.add(content("user") { text(clean) })
                    chatHistory.add(content("model") { text(reply) })
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == modelMsgId) msg.copy(text = reply, isStreaming = false) else msg
                    }
                } else {
                    _chatMessages.value = _chatMessages.value.filterNot { it.id == modelMsgId }
                    _chatError.value = "AI Creative Director returned an empty reply."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Creative chat timed out", e)
                _chatMessages.value = _chatMessages.value.filterNot { it.id == modelMsgId }
                _chatError.value = "Creative Director timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Creative chat failed", e)
                _chatMessages.value = _chatMessages.value.filterNot { it.id == modelMsgId }
                _chatError.value = e.localizedMessage ?: "Failed to reach AI Creative Director."
            } finally {
                _isChatStreaming.value = false
            }
        }
    }

    fun clearChat() {
        chatHistory.clear()
        _chatMessages.value = emptyList()
        _chatError.value = null
    }

    fun updateWrestlerBooking(wrestlerId: String, disposition: Disposition, push: PushLevel) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.updateWrestlerBooking(saveId, wrestlerId, disposition, push)
                .onSuccess { _statusBanner.value = "Roster status updated." }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Failed to update wrestler." }
        }
    }

    fun signingBonusFor(wrestler: Wrestler, contractType: ContractType): Long =
        if (contractType == ContractType.WRITTEN) wrestler.salary * 2L else (wrestler.salary / 2L).coerceAtLeast(1_500L)

    fun signFreeAgent(wrestler: Wrestler, contractType: ContractType = ContractType.VERBAL) {
        val save = careerData.value.save ?: return
        val resolvedType = if (contractType == ContractType.WRITTEN && !save.supportsWrittenContracts) {
            ContractType.VERBAL
        } else {
            contractType
        }
        val signingBonus = signingBonusFor(wrestler, resolvedType)
        if (save.cash < signingBonus) {
            _statusBanner.value = "Insufficient funds! ${resolvedType.label} signing bonus is $$signingBonus."
            return
        }
        viewModelScope.launch {
            repository.signFreeAgent(save.id, save.shortName, save.week, wrestler, resolvedType, signingBonus, save.cash)
                .onSuccess {
                    _statusBanner.value = "SIGNED (${resolvedType.label.uppercase()}): ${wrestler.name} joins ${save.shortName}!"
                }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Signing failed." }
        }
    }

    fun convertWrestlerContract(wrestler: Wrestler, targetType: ContractType) {
        val save = careerData.value.save ?: return
        if (targetType == ContractType.WRITTEN && !save.supportsWrittenContracts) {
            _statusBanner.value = "Written contracts are exclusive to WWE/NXT and AEW."
            return
        }
        if (wrestler.contractTypeEnum == targetType) return
        val fee = if (targetType == ContractType.WRITTEN) wrestler.salary * 2L else 0L
        if (save.cash < fee) {
            _statusBanner.value = "Insufficient funds! Written contract upgrade bonus is $$fee."
            return
        }
        viewModelScope.launch {
            repository.updateWrestlerContract(save.id, save.shortName, save.week, wrestler, targetType, fee, save.cash)
                .onSuccess {
                    _statusBanner.value = "${wrestler.name} is now on a ${targetType.label} contract."
                }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Could not update contract." }
        }
    }

    fun releaseWrestler(wrestler: Wrestler) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.releaseWrestler(saveId, wrestler.id)
                .onSuccess { _statusBanner.value = "${wrestler.name} released immediately to Free Agency." }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Release failed." }
        }
    }

    fun denyReleaseRequest(wrestler: Wrestler) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.denyReleaseRequest(saveId, wrestler)
                .onSuccess { _statusBanner.value = "Denied ${wrestler.name}'s release request (-4 Morale)." }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Could not update release request." }
        }
    }

    fun createFeud(title: String, wrestlerA: Wrestler, wrestlerB: Wrestler) {
        val saveId = careerData.value.save?.id ?: return
        if (wrestlerA.id == wrestlerB.id) {
            _statusBanner.value = "Pick two different wrestlers for a rivalry."
            return
        }
        viewModelScope.launch {
            repository.createFeud(saveId, title, wrestlerA, wrestlerB)
                .onSuccess { _statusBanner.value = "New rivalry ignited: $title" }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Could not start feud." }
        }
    }

    fun toggleFeudActive(feud: Feud) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.toggleFeudActive(saveId, feud.id, !feud.active)
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Could not update feud." }
        }
    }

    fun grantRestWeek(wrestler: Wrestler) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.grantRestWeek(saveId, wrestler)
                .onSuccess {
                    _statusBanner.value = "${wrestler.name} given medical recovery time (ring wear eased, +stamina & +morale)."
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to grant rest week."
                }
        }
    }

    fun giveMoraleBonus(wrestler: Wrestler) {
        val save = careerData.value.save ?: return
        val bonusAmount = 25_000L
        if (save.cash < bonusAmount) {
            _statusBanner.value = "Insufficient funds! Locker room bonus costs $25,000."
            return
        }
        viewModelScope.launch {
            repository.giveMoraleBonus(save.id, wrestler, bonusAmount, save.cash)
                .onSuccess {
                    _statusBanner.value = "Paid $25K bonus to ${wrestler.name} (+15 Morale)."
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to issue bonus."
                }
        }
    }

    fun saveWrestlerToDatabase(wrestler: Wrestler, isNew: Boolean) {
        val save = careerData.value.save ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveWrestlerToDatabase(save.id, save.shortName, wrestler, isNew)
                .onSuccess {
                    _statusBanner.value = if (isNew) {
                        "Added ${wrestler.name} to database."
                    } else {
                        "Updated ${wrestler.name} in database."
                    }
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to save wrestler."
                }
            _isBusy.value = false
        }
    }

    fun deleteWrestlerFromDatabase(wrestler: Wrestler) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteWrestlerFromDatabase(saveId, wrestler.id)
                .onSuccess { _statusBanner.value = "Deleted ${wrestler.name} from database." }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Failed to delete wrestler." }
            _isBusy.value = false
        }
    }

    fun saveTitleToDatabase(title: Championship, isNew: Boolean) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveTitleToDatabase(saveId, title, isNew)
                .onSuccess {
                    _statusBanner.value = if (isNew) {
                        "Added ${title.name} championship."
                    } else {
                        "Updated ${title.name} in database."
                    }
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to save championship."
                }
            _isBusy.value = false
        }
    }

    fun deleteTitleFromDatabase(title: Championship) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteTitleFromDatabase(saveId, title.id)
                .onSuccess { _statusBanner.value = "Deleted ${title.name} from database." }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Failed to delete championship." }
            _isBusy.value = false
        }
    }

    fun updatePromotionDatabase(updatedSave: PromotionSave) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updatePromotionDatabase(updatedSave)
                .onSuccess { _statusBanner.value = "Promotion database updated." }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Failed to update promotion." }
            _isBusy.value = false
        }
    }

    fun callUpFromNxt(wrestler: Wrestler) {
        val save = careerData.value.save ?: return
        viewModelScope.launch {
            repository.updateWrestlerBrandStatus(save.id, wrestler, "MAIN")
                .onSuccess {
                    _statusBanner.value = "CALLED UP: ${wrestler.name} is now cleared to compete on ${save.shortName} shows!"
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Could not call up ${wrestler.name}."
                }
        }
    }

    fun assignToNxt(wrestler: Wrestler) {
        val save = careerData.value.save ?: return
        viewModelScope.launch {
            repository.updateWrestlerBrandStatus(save.id, wrestler, "NXT")
                .onSuccess {
                    _statusBanner.value = "${wrestler.name} assigned to NXT developmental."
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Could not assign ${wrestler.name} to NXT."
                }
        }
    }

    fun updateRivalAggressiveness(rivalId: String, aggressiveness: Long) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.updateRivalAggressiveness(saveId, rivalId, aggressiveness)
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Failed to update rival aggressiveness." }
        }
    }

    fun setAllRivalsAggressiveness(aggressiveness: Long) {
        val data = careerData.value
        val saveId = data.save?.id ?: return
        val rivalIds = data.rivals.map { it.id }.filter { it.isNotBlank() }
        if (rivalIds.isEmpty()) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.setAllRivalsAggressiveness(saveId, rivalIds, aggressiveness)
                .onSuccess {
                    _statusBanner.value = "Set all ${rivalIds.size} computer rivals to $aggressiveness% aggressiveness."
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to update rival aggressiveness."
                }
            _isBusy.value = false
        }
    }

    fun updateCareerDifficulty(difficulty: GameDifficulty, syncAggressiveness: Boolean = true) {
        val data = careerData.value
        val save = data.save ?: return
        val rivalIds = data.rivals.filter { it.isOperational && it.id.isNotBlank() }.map { it.id }
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateCareerDifficulty(save.id, difficulty, rivalIds, syncAggressiveness)
                .onSuccess {
                    _statusBanner.value = if (syncAggressiveness) {
                        "Difficulty set to ${difficulty.label} (${difficulty.badge}) • Operational rivals tuned to ${difficulty.defaultAggressiveness}% aggressiveness."
                    } else {
                        "Difficulty set to ${difficulty.label} (${difficulty.badge})."
                    }
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to update difficulty."
                }
            _isBusy.value = false
        }
    }

    fun signSponsorDeal(sponsor: SponsorDeal) {
        val data = careerData.value
        val save = data.save ?: return
        if (!sponsor.isAvailable) return
        val activeCount = data.sponsors.count { it.isActive }
        val blockReason = BusinessAndRivalsEngine.canSignNewSponsor(
            activeCount = activeCount,
            save = save,
            sponsor = sponsor
        )
        if (blockReason != null) {
            _statusBanner.value = blockReason
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.signSponsorDeal(save, sponsor)
                .onSuccess {
                    _statusBanner.value = "SPONSOR SIGNED (6-Mo / 24w): ${sponsor.brandName} (+$${sponsor.signingBonus} bonus, +$${sponsor.weeklyPayout}/wk)!"
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to sign sponsor deal."
                }
            _isBusy.value = false
        }
    }

    fun renewSponsorDeal(sponsor: SponsorDeal) {
        val save = careerData.value.save ?: return
        val eval = BusinessAndRivalsEngine.evaluateSponsorRenewal(save, sponsor)
        if (eval.tier == "LOCKED") {
            _statusBanner.value = eval.reason
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.renewSponsorDeal(save, sponsor, eval)
                .onSuccess {
                    _statusBanner.value = when (eval.tier) {
                        "HIGHER" -> "RENEWED AT RAISE: ${sponsor.brandName} upgraded to $${eval.newWeeklyPayout}/wk (+24w)!"
                        "SAME" -> "RENEWED AT SAME RATE: ${sponsor.brandName} extended 24 weeks at $${eval.newWeeklyPayout}/wk."
                        else -> eval.reason
                    }
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to evaluate sponsor renewal."
                }
            _isBusy.value = false
        }
    }

    fun switchSponsorEarly(expiringSponsor: SponsorDeal, newSponsor: SponsorDeal) {
        val data = careerData.value
        val save = data.save ?: return
        val activeCount = data.sponsors.count { it.isActive }
        val blockReason = BusinessAndRivalsEngine.canSignNewSponsor(
            activeCount = activeCount,
            save = save,
            sponsor = newSponsor,
            replacingExpiring = expiringSponsor
        )
        if (blockReason != null) {
            _statusBanner.value = blockReason
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.switchSponsorEarly(save, expiringSponsor, newSponsor)
                .onSuccess {
                    _statusBanner.value = "EARLY SPONSOR SWITCH: Ended ${expiringSponsor.brandName} & signed ${newSponsor.brandName} (24w)!"
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to switch sponsor deal."
                }
            _isBusy.value = false
        }
    }

    fun dropSponsorDeal(sponsor: SponsorDeal) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.dropSponsorDeal(saveId, sponsor.id)
                .onSuccess { _statusBanner.value = "Ended sponsorship with ${sponsor.brandName}." }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Failed to end sponsorship." }
        }
    }

    fun scoutSponsorDeals() {
        val data = careerData.value
        val save = data.save ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.scoutSponsorDeals(
                saveId = save.id,
                promotionPrestige = save.prestige,
                promotionExposure = save.exposureLevel,
                existingIds = data.sponsors.map { it.id }.toSet()
            )
                .onSuccess { _statusBanner.value = "New 6-month advertiser offers arrived in Front Office." }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Failed to scout sponsors." }
            _isBusy.value = false
        }
    }

    fun updateTicketPricing(newPrice: Long, applyToAllShows: Boolean) {
        val save = careerData.value.save ?: return
        viewModelScope.launch {
            repository.updateTicketPricing(save.id, newPrice, applyToAllShows)
                .onSuccess {
                    _statusBanner.value = if (applyToAllShows) {
                        "Baseline ticket price set to $$newPrice for all future shows."
                    } else {
                        "Next show ticket price overridden to $$newPrice (reverts to $${save.baseTicketPrice} after tonight)."
                    }
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to update ticket price."
                }
        }
    }

    fun setDefaultVenueTier(tier: ArenaTier) {
        val data = careerData.value
        val save = data.save ?: return
        val hasCurrentBooking = data.arenaBookings.any { it.weekNumber == save.week }
        viewModelScope.launch {
            repository.setDefaultVenueTier(save, tier, hasCurrentBooking)
                .onSuccess {
                    _statusBanner.value = "Default venue tier set to ${tier.label}."
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to update default venue tier."
                }
        }
    }

    fun reserveArenaForWeek(targetWeek: Long, arena: WorldArena, tierOverride: ArenaTier? = null) {
        val save = careerData.value.save ?: return
        if (save.prestige < arena.minPrestige) {
            _statusBanner.value = "${arena.name} requires Prestige ${arena.minPrestige}+ (currently ${save.prestige})."
            return
        }
        if (save.cash < arena.rentalCost) {
            _statusBanner.value = "Insufficient funds! ${arena.name} reservation fee is $${arena.rentalCost}."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.reserveArenaForWeek(save, targetWeek, arena, tierOverride)
                .onSuccess {
                    val effectiveTier = tierOverride ?: arena.tier
                    _statusBanner.value = "BOOKED WEEK $targetWeek: ${arena.name} (${arena.city}) • ${effectiveTier.label} (${arena.capacity} cap)"
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to reserve arena."
                }
            _isBusy.value = false
        }
    }

    fun startPressConference() {
        val data = careerData.value
        val save = data.save ?: return
        viewModelScope.launch {
            _pressState.value = PressConferenceUiState.GeneratingQuestions
            try {
                val questions = aiRepository.generatePressQuestions(
                    save = save,
                    wrestlers = data.wrestlers,
                    titles = data.titles,
                    feuds = data.feuds,
                    rivals = data.rivals
                )
                if (questions.isEmpty()) {
                    _pressState.value = PressConferenceUiState.Error("Media scrum had no questions ready.")
                } else {
                    _pressState.value = PressConferenceUiState.InSession(
                        questions = questions,
                        currentIndex = 0
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _pressState.value = PressConferenceUiState.Error("Press scrum timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Press conference start failed", e)
                _pressState.value = PressConferenceUiState.Error(e.localizedMessage ?: "Could not convene press scrum.")
            }
        }
    }

    fun submitPressAnswer(answerText: String) {
        val cleanAnswer = answerText.trim()
        if (cleanAnswer.isEmpty()) return
        val session = _pressState.value as? PressConferenceUiState.InSession ?: return
        if (session.isEvaluating) return
        val data = careerData.value
        val save = data.save ?: return
        val currentQuestion = session.questions.getOrNull(session.currentIndex) ?: return

        viewModelScope.launch {
            _pressState.value = session.copy(isEvaluating = true, errorMessage = null)
            try {
                val eval = aiRepository.evaluatePressResponse(
                    save = save,
                    question = currentQuestion,
                    userAnswer = cleanAnswer
                )
                val record = PressConferenceRecord(
                    week = save.week,
                    showName = save.nextShowName.take(80),
                    reporterOutlet = "${currentQuestion.reporterName} (${currentQuestion.reporterOutlet})".take(80),
                    question = currentQuestion.question.take(500),
                    userResponse = cleanAnswer.take(1000),
                    headline = eval.headline.take(200),
                    mediaReaction = eval.mediaReaction.take(500),
                    prestigeDelta = eval.prestigeDelta.toLong(),
                    moraleDelta = eval.moraleDelta.toLong(),
                    ticketBuzzDelta = eval.ticketBuzzDelta.toLong()
                )
                repository.recordPressConference(
                    save = save,
                    activeRoster = data.wrestlers,
                    record = record,
                    tvMomentumDelta = eval.tvMomentumDelta
                ).onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Press reaction saved locally only."
                }
                val updatedRecords = session.completedRecords + record
                _pressState.value = session.copy(
                    completedRecords = updatedRecords,
                    latestEvaluation = eval,
                    isEvaluating = false,
                    errorMessage = null
                )
            } catch (e: TimeoutCancellationException) {
                _pressState.value = session.copy(isEvaluating = false, errorMessage = "Media reaction timed out. Try submitting again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Press answer eval failed", e)
                _pressState.value = session.copy(
                    isEvaluating = false,
                    errorMessage = e.localizedMessage ?: "Failed to evaluate press response."
                )
            }
        }
    }

    fun advancePressQuestion() {
        val session = _pressState.value as? PressConferenceUiState.InSession ?: return
        val nextIdx = session.currentIndex + 1
        _pressState.value = if (nextIdx >= session.questions.size) {
            PressConferenceUiState.Completed(session.completedRecords)
        } else {
            session.copy(
                currentIndex = nextIdx,
                latestEvaluation = null,
                isEvaluating = false,
                errorMessage = null
            )
        }
    }

    fun launchContinentalClassic(
        division: String = "MENS",
        blueEntrants: List<Wrestler>? = null,
        goldEntrants: List<Wrestler>? = null
    ) {
        val data = careerData.value
        val save = data.save ?: return
        val divKey = if (division.equals("WOMENS", ignoreCase = true)) "WOMENS" else "MENS"
        val targetYear = if (divKey == "WOMENS") {
            CalendarUtils.seasonYear(save.week)
        } else {
            CalendarUtils.nextOrActiveNovemberYear(save.week)
        }

        if (divKey == "WOMENS") {
            if (!ContinentalClassicEngine.canStartWomensTournament(data.tournaments, save.week)) {
                val activeWomens = ContinentalClassicEngine.activeWomensTournament(data.tournaments)
                val remaining = ContinentalClassicEngine.womensCooldownRemainingWeeks(data.tournaments, save.week)
                _statusBanner.value = if (activeWomens != null) {
                    "A Women's Continental Classic is already in progress."
                } else {
                    "Women's Continental Classic can only run once every 52 weeks ($remaining week(s) remaining)."
                }
                return
            }
        } else {
            if (data.tournaments.any { !it.isWomensDivision && it.year == targetYear }) {
                _statusBanner.value = "Year $targetYear Men's Continental Classic bracket is already active/planned."
                return
            }
        }

        val (pickedBlue, pickedGold) = if (blueEntrants != null && goldEntrants != null && blueEntrants.size == 6 && goldEntrants.size == 6) {
            blueEntrants to goldEntrants
        } else {
            ContinentalClassicEngine.pickDefaultEntrants(data.wrestlers, divKey)
        }
        if (pickedBlue.size < 6 || pickedGold.size < 6) {
            val divLabel = if (divKey == "WOMENS") "Women's" else "Men's"
            _statusBanner.value = "Need at least 12 active $divLabel division wrestlers to launch the Continental Classic."
            return
        }
        val (tournament, matches) = ContinentalClassicEngine.createTournamentAndSchedule(
            year = targetYear,
            blueEntrants = pickedBlue,
            goldEntrants = pickedGold,
            currentWeek = save.week,
            division = divKey
        )
        viewModelScope.launch {
            _isBusy.value = true
            repository.createContinentalClassic(save.id, tournament, matches)
                .onSuccess {
                    _statusBanner.value = if (divKey == "WOMENS") {
                        "Women's Continental Classic launched starting Week ${tournament.startWeek} (1 per 52 weeks)!"
                    } else {
                        "Men's Continental Classic Year $targetYear scheduled for November (Weeks ${tournament.startWeek}–${tournament.startWeek + 3})!"
                    }
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to create Continental Classic."
                }
            _isBusy.value = false
        }
    }

    fun updateC2MatchPlan(
        matchId: String,
        scheduledWeek: Long,
        preselectedWinnerId: String,
        preselectedWinnerName: String,
        preselectedFinish: FinishType
    ) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.updateC2MatchPlan(
                saveId = saveId,
                matchId = matchId,
                scheduledWeek = scheduledWeek,
                preselectedWinnerId = preselectedWinnerId,
                preselectedWinnerName = preselectedWinnerName,
                preselectedFinish = preselectedFinish
            ).onSuccess {
                _statusBanner.value = "Saved advance C2 booking for Week $scheduledWeek."
            }.onFailure { e ->
                _statusBanner.value = e.localizedMessage ?: "Could not update tournament bout."
            }
        }
    }

    fun queueC2MatchesForWeek(targetWeek: Long? = null) {
        val data = careerData.value
        val save = data.save ?: return
        val weekToQueue = targetWeek ?: save.week
        val eligible = data.tournamentMatches.filter {
            !it.completed && !it.queuedOnCard && (targetWeek == null && it.scheduledWeek <= save.week || it.scheduledWeek == weekToQueue)
        }
        if (eligible.isEmpty()) {
            _statusBanner.value = "No unqueued Continental Classic bouts scheduled for Week $weekToQueue."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.queueC2MatchesToCard(
                saveId = save.id,
                matchesToQueue = eligible,
                existingSegmentCount = data.cardSegments.size,
                titles = data.titles
            ).onSuccess { added ->
                _statusBanner.value = "Added $added Continental Classic match(es) to tonight's Show Card!"
            }.onFailure { e ->
                _statusBanner.value = e.localizedMessage ?: "Failed to queue Continental Classic matches."
            }
            _isBusy.value = false
        }
    }

    fun generateNextC2KnockoutRound(tournament: ContinentalClassicTournament) {
        val data = careerData.value
        val save = data.save ?: return
        val semis = ContinentalClassicEngine.generateKnockoutSemifinalsIfReady(
            tournament = tournament,
            matches = data.tournamentMatches,
            scheduledWeek = save.week
        )
        val finalMatch = if (semis.isEmpty()) {
            ContinentalClassicEngine.generateFinalIfReady(
                tournament = tournament,
                matches = data.tournamentMatches,
                scheduledWeek = save.week
            )
        } else null
        val toCreate = semis.ifEmpty { listOfNotNull(finalMatch) }
        if (toCreate.isEmpty()) {
            _statusBanner.value = "Finish the current league/semifinal bouts first to unlock the next round."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.createKnockoutMatches(save.id, toCreate)
                .onSuccess {
                    val label = if (toCreate.any { it.stage == "FINAL" }) "Final" else "Semifinals"
                    _statusBanner.value = "Continental Classic $label generated!"
                }
                .onFailure { e -> _statusBanner.value = e.localizedMessage ?: "Failed to advance bracket." }
            _isBusy.value = false
        }
    }

    fun extendWrittenContract(
        wrestler: Wrestler,
        extraWeeks: Long,
        offeredSalary: Long = wrestler.salary,
        signingBonus: Long = (wrestler.salary * (extraWeeks / 24L).coerceAtLeast(1L)).coerceAtLeast(10_000L),
        promisedPush: PushLevel = wrestler.pushEnum,
        onResult: (ContractDecisionOutcome) -> Unit = {}
    ) {
        val data = careerData.value
        val save = data.save ?: return
        if (!save.supportsWrittenContracts) {
            _statusBanner.value = "Written contract renewals apply only to WWE/NXT and AEW."
            return
        }
        if (!wrestler.isInNegotiationWindow(save.week)) {
            val opensWeek = (wrestler.contractExpiryWeek - CalendarUtils.NEGOTIATION_WINDOW_WEEKS).coerceAtLeast(1L)
            val lockedOutcome = ContractDecisionOutcome(
                accepted = false,
                playerScore = 0,
                rivalThreshold = 100,
                topCompetingOffer = null,
                headline = "${wrestler.name}'s extension unlocks 3 months (12 weeks) before expiry (Week $opensWeek).",
                breakdownNotes = listOf("Currently ${wrestler.weeksUntilExpiry(save.week)} weeks left on existing Written deal.")
            )
            _statusBanner.value = lockedOutcome.headline
            onResult(lockedOutcome)
            return
        }
        if (save.cash < signingBonus) {
            _statusBanner.value = "Insufficient funds! Renewal signing bonus is $$signingBonus."
            return
        }
        val competingOffers = ContractNegotiationEngine.generateCompetingOffers(
            wrestler = wrestler,
            save = save,
            rivals = data.rivals
        )
        val decision = ContractNegotiationEngine.evaluateExtensionOffer(
            wrestler = wrestler,
            save = save,
            roster = data.wrestlers,
            competingOffers = competingOffers,
            offeredWeeklySalary = offeredSalary,
            offeredSigningBonus = signingBonus,
            promisedPush = promisedPush,
            termWeeks = extraWeeks
        )
        if (!decision.accepted) {
            _statusBanner.value = decision.headline
            onResult(decision)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.extendWrittenContract(
                save = save,
                wrestler = wrestler,
                extraWeeks = extraWeeks,
                signingFee = signingBonus,
                newSalary = offeredSalary,
                newPush = promisedPush
            )
                .onSuccess { newExp ->
                    _statusBanner.value = "EXTENDED: ${wrestler.name} re-signed through Week $newExp! (${decision.headline})"
                    onResult(decision)
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to extend contract."
                }
            _isBusy.value = false
        }
    }

    fun preSignExpiringTarget(
        target: ExpiringContractTarget,
        contractType: ContractType,
        termWeeks: Long = 48L,
        offeredSalary: Long = target.salary,
        signingBonus: Long = if (contractType == ContractType.WRITTEN) target.salary * 2L else target.salary,
        promisedPush: PushLevel = PushLevel.fromRaw(target.push),
        onResult: (ContractDecisionOutcome) -> Unit = {}
    ) {
        val data = careerData.value
        val save = data.save ?: return
        if (!target.canNegotiate(save.week)) {
            _statusBanner.value = "${target.name}'s contract negotiation window opens 12 weeks (3 months) before Week ${target.expiryWeek}."
            return
        }
        if (target.isNonCompeteNotice && !save.supportsWrittenContracts) {
            _statusBanner.value = "90-day non-compete talent only accept Written deals in principle (available to WWE/NXT & AEW)."
            return
        }
        val resolvedType = when {
            target.isNonCompeteNotice -> ContractType.WRITTEN
            contractType == ContractType.WRITTEN && save.supportsWrittenContracts -> ContractType.WRITTEN
            else -> ContractType.VERBAL
        }
        if (save.cash < signingBonus) {
            _statusBanner.value = "Insufficient funds! Signing bonus is $$signingBonus."
            return
        }
        val decision = ContractNegotiationEngine.evaluateRivalTargetOffer(
            target = target,
            save = save,
            rivals = data.rivals,
            offeredContractType = resolvedType,
            offeredWeeklySalary = offeredSalary,
            offeredSigningBonus = signingBonus,
            promisedPush = promisedPush,
            termWeeks = termWeeks
        )
        if (!decision.accepted) {
            _statusBanner.value = decision.headline
            onResult(decision)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.preSignExpiringTarget(
                save = save,
                target = target,
                existingWrestlers = data.wrestlers,
                contractType = resolvedType,
                termWeeks = termWeeks,
                signingBonus = signingBonus,
                offeredSalary = offeredSalary,
                promisedPush = promisedPush
            ).onSuccess { joinedNow ->
                _statusBanner.value = if (joinedNow) {
                    "DEBUT SIGNED: ${target.name} joined your active roster immediately!"
                } else {
                    "PRE-SIGNED: ${target.name} will jump from ${target.currentPromotion} after Week ${target.expiryWeek}!"
                }
                onResult(decision)
            }.onFailure { e ->
                _statusBanner.value = e.localizedMessage ?: "Negotiation failed."
            }
            _isBusy.value = false
        }
    }

    fun toggleAewPartnership(rival: RivalPromotion, partnered: Boolean) {
        val data = careerData.value
        val save = data.save ?: return
        if (!save.shortName.equals("AEW", ignoreCase = true)) {
            _statusBanner.value = "Forbidden Door partner alliances are managed exclusively by AEW."
            return
        }
        if (rival.shortName in setOf("WWE", "NXT") || !rival.isOperational) {
            _statusBanner.value = "${rival.shortName} is not eligible for an AEW Forbidden Door partnership."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.toggleAewPartnership(save.id, rival, partnered, data.wrestlers)
                .onSuccess {
                    _statusBanner.value = if (partnered) {
                        "Forbidden Door alliance formed with ${rival.shortName}!"
                    } else {
                        "Ended AEW working partnership with ${rival.shortName}."
                    }
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Could not update partnership."
                }
            _isBusy.value = false
        }
    }

    fun signPartnerTalent(partnerRival: RivalPromotion, partnerWrestler: Wrestler, dealType: String) {
        val data = careerData.value
        val save = data.save ?: return
        if (!save.shortName.equals("AEW", ignoreCase = true) || !partnerRival.partneredWithAew) {
            _statusBanner.value = "Form an active AEW partnership with ${partnerRival.shortName} first."
            return
        }
        val isDual = dealType == "DUAL_CONTRACT"
        val signingFee = if (isDual) ((partnerWrestler.salary * 60L) / 100L).coerceAtLeast(4_000L) else 0L
        if (save.cash < signingFee) {
            _statusBanner.value = "Insufficient funds! Dual-contract shared signing fee is $$signingFee."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.signPartnerTalent(save, partnerRival, partnerWrestler, dealType, data.wrestlers)
                .onSuccess {
                    val modeLabel = if (isDual) "Dual Contract (60% payroll split)" else "Per-Appearance Deal"
                    _statusBanner.value = "FORBIDDEN DOOR: ${partnerWrestler.name} (${partnerRival.shortName}) cleared via $modeLabel!"
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to bring in partner talent."
                }
            _isBusy.value = false
        }
    }

    fun sendAewTalentToPartner(partnerRival: RivalPromotion, wrestler: Wrestler) {
        val save = careerData.value.save ?: return
        if (!save.shortName.equals("AEW", ignoreCase = true) || !partnerRival.partneredWithAew) {
            _statusBanner.value = "Active AEW partnership required to loan talent."
            return
        }
        if (wrestler.isInjured) {
            _statusBanner.value = "${wrestler.name} is injured (${wrestler.injuryWeeksRemaining}w) and cannot wrestle abroad."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.sendAewTalentToPartner(save, partnerRival, wrestler)
                .onSuccess { fee ->
                    _statusBanner.value = "EXCURSION: ${wrestler.name} worked ${partnerRival.shortName} (+$${fee / 1000}K fee, +1 Overness)!"
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to send talent to partner."
                }
            _isBusy.value = false
        }
    }

    fun acceptRivalBuyout(rival: RivalPromotion) {
        val data = careerData.value
        val save = data.save ?: return
        if (!rival.isBuyoutOfferFor(save.shortName)) {
            _statusBanner.value = "No active buyout offer from ${rival.shortName} for ${save.shortName}."
            return
        }
        if (save.cash < rival.buyoutAskingPrice) {
            _statusBanner.value = "Insufficient funds! ${rival.shortName} buyout requires $${rival.buyoutAskingPrice}."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.acceptRivalBuyout(save, rival, data.wrestlers)
                .onSuccess { count ->
                    _statusBanner.value = "ACQUISITION COMPLETE: ${save.shortName} bought ${rival.name} and absorbed $count top stars!"
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to complete buyout."
                }
            _isBusy.value = false
        }
    }

    fun declineRivalBuyout(rival: RivalPromotion) {
        val saveId = careerData.value.save?.id ?: return
        viewModelScope.launch {
            repository.declineRivalBuyout(saveId, rival)
                .onSuccess {
                    _statusBanner.value = "Declined buyout pitch from ${rival.shortName}."
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to decline buyout."
                }
        }
    }
}
