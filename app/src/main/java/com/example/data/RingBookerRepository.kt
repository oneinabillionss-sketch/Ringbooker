package com.example.data

import com.example.engine.BusinessAndRivalsEngine
import com.example.engine.ContinentalClassicEngine
import com.example.engine.SimulationOutcome
import com.example.engine.SponsorRenewalEvaluation
import com.example.model.AiCardProposal
import com.example.model.ArenaBooking
import com.example.model.ArenaTier
import com.example.model.CardSegment
import com.example.model.Championship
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
import com.example.model.SegmentKind
import com.example.model.ShowHistory
import com.example.model.SponsorDeal
import com.example.model.WorldArena
import com.example.model.Wrestler
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.WriteBatch
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class RingBookerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val editorRepository = DatabaseEditorRepository(db, auth)
    private val officeRepository = OfficeRepository(db, auth)
    private val tournamentRepository = TournamentAndContractRepository(db, auth)

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun saveDoc(uid: String, saveId: String) =
        db.collection("users").document(uid).collection("saves").document(saveId)

    private fun <T> observeSubcollection(
        uid: String,
        path: String,
        query: Query,
        mapper: (List<DocumentSnapshot>) -> List<T>
    ): Flow<List<T>> = flow {
        emitAll(
            query.snapshots()
                .map { snapshot -> mapper(snapshot.documents) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSaves(userId: String): Flow<List<PromotionSave>> {
        val path = "users/$userId/saves"
        val query = db.collection("users").document(userId).collection("saves")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(PromotionSave::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
        }
    }

    fun observeWrestlers(userId: String, saveId: String): Flow<List<Wrestler>> {
        val path = "users/$userId/saves/$saveId/wrestlers"
        val query = saveDoc(userId, saveId).collection("wrestlers")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(Wrestler::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedWith(compareBy<Wrestler> { it.pushEnum.sortOrder }.thenByDescending { it.overness })
        }
    }

    fun observeTitles(userId: String, saveId: String): Flow<List<Championship>> {
        val path = "users/$userId/saves/$saveId/titles"
        val query = saveDoc(userId, saveId).collection("titles")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(Championship::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedByDescending { it.prestige }
        }
    }

    fun observeFeuds(userId: String, saveId: String): Flow<List<Feud>> {
        val path = "users/$userId/saves/$saveId/feuds"
        val query = saveDoc(userId, saveId).collection("feuds")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(Feud::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedByDescending { it.heat }
        }
    }

    fun observeCardSegments(userId: String, saveId: String): Flow<List<CardSegment>> {
        val path = "users/$userId/saves/$saveId/card_segments"
        val query = saveDoc(userId, saveId).collection("card_segments")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(CardSegment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedBy { it.orderIndex }
        }
    }

    fun observeShowHistory(userId: String, saveId: String): Flow<List<ShowHistory>> {
        val path = "users/$userId/saves/$saveId/shows"
        val query = saveDoc(userId, saveId).collection("shows")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(ShowHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedByDescending { it.week }
        }
    }

    fun observeRivals(userId: String, saveId: String): Flow<List<RivalPromotion>> =
        officeRepository.observeRivals(userId, saveId)

    fun observeSponsors(userId: String, saveId: String): Flow<List<SponsorDeal>> =
        officeRepository.observeSponsors(userId, saveId)

    fun observeArenaBookings(userId: String, saveId: String): Flow<List<ArenaBooking>> =
        officeRepository.observeArenaBookings(userId, saveId)

    fun observePressConferences(userId: String, saveId: String): Flow<List<PressConferenceRecord>> =
        officeRepository.observePressConferences(userId, saveId)

    fun observeTournaments(userId: String, saveId: String): Flow<List<ContinentalClassicTournament>> =
        tournamentRepository.observeTournaments(userId, saveId)

    fun observeTournamentMatches(userId: String, saveId: String): Flow<List<ContinentalClassicMatch>> =
        tournamentRepository.observeTournamentMatches(userId, saveId)

    fun observeContractTargets(userId: String, saveId: String): Flow<List<ExpiringContractTarget>> =
        tournamentRepository.observeContractTargets(userId, saveId)

    suspend fun createCareerFromPreset(
        presetId: String,
        aiAggressiveness: Int = 65,
        difficulty: GameDifficulty = GameDifficulty.BEGINNER
    ): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves"
        return try {
            val uid = requireUserId()
            val bundle = ModernRosters.buildSeededCareer(presetId, uid, aiAggressiveness, difficulty)
            val saveRef = db.collection("users").document(uid).collection("saves").document()
            val saveId = saveRef.id
            path = saveRef.path

            val writes = buildList {
                add(saveRef to bundle.save.toCreateMap())
                bundle.wrestlers.forEach { w ->
                    val docId = w.id.ifBlank { saveRef.collection("wrestlers").document().id }
                    add(saveRef.collection("wrestlers").document(docId) to w.toCreateMap())
                }
                bundle.titles.forEach { t ->
                    val docId = t.id.ifBlank { saveRef.collection("titles").document().id }
                    add(saveRef.collection("titles").document(docId) to t.toCreateMap())
                }
                bundle.feuds.forEach { f ->
                    val docId = f.id.ifBlank { saveRef.collection("feuds").document().id }
                    add(saveRef.collection("feuds").document(docId) to f.toCreateMap())
                }
                bundle.rivals.forEach { r ->
                    val docId = r.id.ifBlank { r.presetId.ifBlank { saveRef.collection("rivals").document().id } }
                    add(saveRef.collection("rivals").document(docId) to r.toCreateMap())
                }
                bundle.sponsors.forEach { sp ->
                    val docId = sp.id.ifBlank { saveRef.collection("sponsors").document().id }
                    add(saveRef.collection("sponsors").document(docId) to sp.toCreateMap())
                }
                bundle.initialArenaBooking?.let { booking ->
                    add(saveRef.collection("arena_bookings").document("week_${booking.weekNumber}") to booking.toCreateMap())
                }
                bundle.contractTargets.forEach { target ->
                    val docId = target.id.ifBlank { saveRef.collection("contract_targets").document().id }
                    add(saveRef.collection("contract_targets").document(docId) to target.toCreateMap())
                }
            }
            writes.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (docRef, payload) -> batch.set(docRef, payload) }
                batch.commit().await()
            }
            Result.success(saveId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addCardSegment(saveId: String, segment: CardSegment): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/card_segments"
        return try {
            val uid = requireUserId()
            require(saveId.isNotBlank())
            val docRef = saveDoc(uid, saveId).collection("card_segments").document()
            path = docRef.path
            docRef.set(segment.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeCardSegment(saveId: String, segmentId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/card_segments/$segmentId"
        return try {
            val uid = requireUserId()
            require(saveId.isNotBlank() && segmentId.isNotBlank())
            val docRef = saveDoc(uid, saveId).collection("card_segments").document(segmentId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun replaceCardWithAiProposal(
        saveId: String,
        proposal: AiCardProposal,
        existingSegmentIds: List<String>,
        wrestlers: List<Wrestler>,
        titles: List<Championship>,
        feuds: List<Feud>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/card_segments"
        return try {
            val uid = requireUserId()
            val segCol = saveDoc(uid, saveId).collection("card_segments")
            val activeWrestlers = wrestlers.filter { it.canCompeteOnShow }
            val batch = db.batch()

            existingSegmentIds.forEach { oldId ->
                if (oldId.isNotBlank()) {
                    batch.delete(segCol.document(oldId))
                }
            }

            proposal.segments.take(8).forEachIndexed { index, prop ->
                val matchedParticipants = prop.participantNames.mapNotNull { targetName ->
                    activeWrestlers.firstOrNull { it.name.equals(targetName, ignoreCase = true) }
                        ?: activeWrestlers.firstOrNull {
                            it.name.contains(targetName, ignoreCase = true) ||
                                targetName.contains(it.name, ignoreCase = true)
                        }
                }.distinctBy { it.id }.take(30)

                val winner = if (prop.kind == SegmentKind.MATCH) {
                    matchedParticipants.firstOrNull { it.name.equals(prop.winnerName, ignoreCase = true) }
                        ?: matchedParticipants.firstOrNull()
                } else null

                val matchedTitle = if (prop.titleName.isNotBlank()) {
                    titles.firstOrNull {
                        it.name.equals(prop.titleName, ignoreCase = true) ||
                            it.shortName.equals(prop.titleName, ignoreCase = true) ||
                            it.name.contains(prop.titleName, ignoreCase = true)
                    }
                } else null

                val participantIdSet = matchedParticipants.map { it.id }.toSet()
                val matchedFeud = feuds.firstOrNull {
                    it.active && it.wrestlerAId in participantIdSet && it.wrestlerBId in participantIdSet
                }

                val isLast = index == proposal.segments.take(8).lastIndex
                val seg = CardSegment(
                    orderIndex = index.toLong(),
                    kind = prop.kind.name,
                    segmentType = prop.segmentType.take(60).ifBlank {
                        if (prop.kind == SegmentKind.MATCH) "Singles Match" else "In-Ring Promo"
                    },
                    participantIds = matchedParticipants.map { it.id },
                    participantNames = matchedParticipants.map { it.name },
                    winnerId = winner?.id.orEmpty(),
                    winnerName = winner?.name.orEmpty(),
                    finishType = if (prop.kind == SegmentKind.MATCH) prop.finishType.name else FinishType.PROMO.name,
                    titleId = matchedTitle?.id.orEmpty(),
                    titleName = matchedTitle?.shortName.orEmpty(),
                    feudId = matchedFeud?.id.orEmpty(),
                    durationMinutes = prop.durationMinutes.toLong().coerceIn(3L, 45L),
                    mainEvent = prop.mainEvent || isLast,
                    aiNotes = prop.rationale.take(300)
                )
                val newDoc = segCol.document()
                batch.set(newDoc, seg.toCreateMap())
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun commitShowOutcome(
        saveId: String,
        outcome: SimulationOutcome,
        segmentIdsToClear: List<String>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, saveId)
            path = saveRef.path
            val ops = mutableListOf<(WriteBatch) -> Unit>()

            val s = outcome.updatedSave
            ops.add { batch ->
                batch.update(
                    saveRef,
                    mapOf(
                        "week" to s.week,
                        "cash" to s.cash,
                        "prestige" to s.prestige,
                        "tvRating" to s.tvRating,
                        "nextShowName" to s.nextShowName,
                        "pleWeek" to s.pleWeek,
                        "lastShowRating" to s.lastShowRating,
                        "nextShowTicketPrice" to s.nextShowTicketPrice,
                        "selectedArenaId" to s.selectedArenaId,
                        "selectedArenaName" to s.selectedArenaName,
                        "selectedArenaCity" to s.selectedArenaCity,
                        "selectedArenaCapacity" to s.selectedArenaCapacity,
                        "selectedArenaTier" to s.selectedArenaTier,
                        "mediaBuzz" to s.mediaBuzz,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            outcome.updatedWrestlers.forEach { w ->
                if (w.id.isNotBlank()) {
                    val ref = saveRef.collection("wrestlers").document(w.id)
                    ops.add { batch ->
                        batch.update(
                            ref,
                            mapOf(
                                "promotionStatus" to w.promotionStatus,
                                "contractType" to w.contractType,
                                "brandStatus" to w.brandStatus,
                                "contractExpiryWeek" to w.contractExpiryWeek,
                                "overness" to w.overness,
                                "stamina" to w.stamina,
                                "morale" to w.morale,
                                "fatigue" to w.fatigue,
                                "wins" to w.wins,
                                "losses" to w.losses,
                                "weeklyMerchSales" to w.weeklyMerchSales,
                                "totalMerchSales" to w.totalMerchSales,
                                "injuryName" to w.injuryName.take(80),
                                "injuryWeeksRemaining" to w.injuryWeeksRemaining.coerceIn(0L, 104L),
                                "releaseRequested" to w.releaseRequested,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            outcome.newlyJoinedWrestlers.forEach { newW ->
                if (newW.id.isNotBlank()) {
                    val cleanId = BusinessAndRivalsEngine.sanitizeDocId(newW.id)
                    val ref = saveRef.collection("wrestlers").document(cleanId)
                    ops.add { batch -> batch.set(ref, newW.copy(id = cleanId).toCreateMap()) }
                }
            }

            outcome.newlyCreatedContractTargets.forEach { newTarget ->
                if (newTarget.id.isNotBlank()) {
                    val cleanId = BusinessAndRivalsEngine.sanitizeDocId(newTarget.id)
                    val ref = saveRef.collection("contract_targets").document(cleanId)
                    ops.add { batch -> batch.set(ref, newTarget.copy(id = cleanId).toCreateMap()) }
                }
            }

            outcome.updatedTitles.forEach { t ->
                if (t.id.isNotBlank()) {
                    val ref = saveRef.collection("titles").document(t.id)
                    ops.add { batch ->
                        batch.update(
                            ref,
                            mapOf(
                                "prestige" to t.prestige,
                                "holderId" to t.holderId,
                                "holderName" to t.holderName,
                                "defenses" to t.defenses,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            outcome.updatedFeuds.forEach { f ->
                if (f.id.isNotBlank()) {
                    val ref = saveRef.collection("feuds").document(f.id)
                    ops.add { batch ->
                        batch.update(
                            ref,
                            mapOf(
                                "heat" to f.heat,
                                "weeksActive" to f.weeksActive,
                                "intensity" to f.intensity,
                                "active" to f.active,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            outcome.updatedRivals.forEach { r ->
                if (r.id.isNotBlank()) {
                    val ref = saveRef.collection("rivals").document(r.id)
                    ops.add { batch ->
                        batch.update(
                            ref,
                            mapOf(
                                "prestige" to r.prestige,
                                "tvRating" to r.tvRating,
                                "cash" to r.cash,
                                "aggressiveness" to r.aggressiveness,
                                "lastShowName" to r.lastShowName.take(80),
                                "lastShowRating" to r.lastShowRating,
                                "topChampion" to r.topChampion,
                                "recentHeadline" to r.recentHeadline.take(200),
                                "weeklyRevenue" to r.weeklyRevenue.coerceAtLeast(0L),
                                "weeklyExpenses" to r.weeklyExpenses.coerceAtLeast(0L),
                                "lastNetProfit" to r.lastNetProfit,
                                "consecutiveLossWeeks" to r.consecutiveLossWeeks.coerceAtLeast(0L),
                                "financialStatus" to r.financialStatus,
                                "buyoutTargetPromotion" to r.buyoutTargetPromotion.take(16),
                                "buyoutAskingPrice" to r.buyoutAskingPrice.coerceAtLeast(0L),
                                "ownedByPromotion" to r.ownedByPromotion.take(16),
                                "partneredWithAew" to r.partneredWithAew,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            outcome.updatedSponsors.forEach { sp ->
                if (sp.id.isNotBlank()) {
                    val ref = saveRef.collection("sponsors").document(sp.id)
                    ops.add { batch ->
                        batch.update(
                            ref,
                            mapOf(
                                "weeksRemaining" to sp.weeksRemaining,
                                "status" to sp.status,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            outcome.poachedFreeAgentIds.distinct().forEach { faId ->
                if (faId.isNotBlank()) {
                    val ref = saveRef.collection("wrestlers").document(faId)
                    ops.add { batch -> batch.delete(ref) }
                }
            }

            val report = outcome.report
            val showHistory = ShowHistory(
                showName = report.showName.take(80),
                week = report.week,
                pleShow = report.pleShow,
                overallRating = report.overallRating.toLong(),
                crowdScore = report.crowdScore.toLong(),
                matchScore = report.matchScore.toLong(),
                tvRating = report.tvRating,
                attendance = report.attendance.toLong(),
                netProfit = report.netProfit,
                headline = report.headline.take(200),
                segmentSummaries = report.segmentResults.take(12).map { seg ->
                    val winTxt = if (seg.winnerName.isNotBlank()) " • Winner: ${seg.winnerName}" else ""
                    "${seg.title} (${seg.overallScore}% / ${seg.starRating}★)$winTxt"
                },
                backstageEvents = report.backstageEvents.take(10)
            )
            val showRef = saveRef.collection("shows").document("week_${report.week}")
            ops.add { batch -> batch.set(showRef, showHistory.toCreateMap()) }

            outcome.completedC2Matches.forEach { cm ->
                if (cm.id.isNotBlank()) {
                    val ref = saveRef.collection("tournament_matches").document(cm.id)
                    ops.add { batch ->
                        batch.update(
                            ref,
                            mapOf(
                                "completed" to true,
                                "actualWinnerId" to cm.actualWinnerId,
                                "actualWinnerName" to cm.actualWinnerName.take(60),
                                "actualFinish" to cm.actualFinish,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            outcome.newlyCreatedC2Matches.forEach { nm ->
                if (nm.id.isNotBlank()) {
                    val ref = saveRef.collection("tournament_matches").document(nm.id)
                    ops.add { batch -> batch.set(ref, nm.toCreateMap()) }
                }
            }

            outcome.updatedTournaments.forEach { ut ->
                if (ut.id.isNotBlank()) {
                    val ref = saveRef.collection("tournaments").document(ut.id)
                    ops.add { batch ->
                        batch.update(
                            ref,
                            mapOf(
                                "status" to ut.status,
                                "championId" to ut.championId,
                                "championName" to ut.championName.take(60),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            outcome.updatedContractTargets.forEach { target ->
                if (target.id.isNotBlank()) {
                    val ref = saveRef.collection("contract_targets").document(target.id)
                    ops.add { batch ->
                        batch.update(
                            ref,
                            mapOf(
                                "expiryWeek" to target.expiryWeek.coerceAtLeast(1L),
                                "status" to target.status,
                                "offeredContractType" to target.offeredContractType,
                                "offeredTermWeeks" to target.offeredTermWeeks,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            segmentIdsToClear.forEach { segId ->
                if (segId.isNotBlank()) {
                    val segRef = saveRef.collection("card_segments").document(segId)
                    ops.add { batch -> batch.delete(segRef) }
                }
            }

            // Auto-queue any advance-booked C2 matches scheduled for the upcoming week
            val nextWeekC2Matches = outcome.autoQueueNextWeekC2Matches
            nextWeekC2Matches.forEachIndexed { idx, c2Match ->
                val seg = ContinentalClassicEngine.buildCardSegmentForC2Match(
                    match = c2Match,
                    orderIndex = idx.toLong(),
                    titles = outcome.updatedTitles,
                    isMainEvent = c2Match.stage == "FINAL"
                )
                val segRef = saveRef.collection("card_segments").document()
                val matchRef = saveRef.collection("tournament_matches").document(c2Match.id)
                ops.add { batch ->
                    batch.set(segRef, seg.toCreateMap())
                    batch.update(
                        matchRef,
                        mapOf(
                            "queuedOnCard" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            ops.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { op -> op(batch) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWrestlerBooking(
        saveId: String,
        wrestlerId: String,
        disposition: Disposition,
        push: PushLevel
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers/$wrestlerId"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId).collection("wrestlers").document(wrestlerId)
            path = ref.path
            ref.update(
                mapOf(
                    "disposition" to disposition.name,
                    "push" to push.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun signFreeAgent(
        saveId: String,
        promotionShortName: String,
        currentWeek: Long,
        wrestler: Wrestler,
        contractType: ContractType,
        signingBonus: Long,
        currentCash: Long
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers/${wrestler.id}"
        return try {
            val uid = requireUserId()
            val resolvedContract = if (contractType == ContractType.WRITTEN && promotionShortName !in setOf("WWE", "AEW", "NXT")) {
                ContractType.VERBAL
            } else {
                contractType
            }
            val expiryWeek = if (resolvedContract == ContractType.WRITTEN) currentWeek + 48L else 0L
            val saveRef = saveDoc(uid, saveId)
            val wrestlerRef = saveRef.collection("wrestlers").document(wrestler.id)
            path = wrestlerRef.path
            val batch = db.batch()
            batch.update(
                wrestlerRef,
                mapOf(
                    "promotionStatus" to "ACTIVE",
                    "brandStatus" to "MAIN",
                    "contractType" to resolvedContract.name,
                    "contractExpiryWeek" to expiryWeek,
                    "morale" to if (resolvedContract == ContractType.WRITTEN) 95L else 90L,
                    "fatigue" to 8L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                saveRef,
                mapOf(
                    "cash" to (currentCash - signingBonus),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWrestlerContract(
        saveId: String,
        promotionShortName: String,
        currentWeek: Long,
        wrestler: Wrestler,
        targetContractType: ContractType,
        signingFee: Long,
        currentCash: Long
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers/${wrestler.id}"
        return try {
            if (targetContractType == ContractType.WRITTEN && promotionShortName !in setOf("WWE", "AEW", "NXT")) {
                return Result.failure(IllegalArgumentException("Written contracts are exclusive to WWE/NXT and AEW."))
            }
            val uid = requireUserId()
            val saveRef = saveDoc(uid, saveId)
            val wrestlerRef = saveRef.collection("wrestlers").document(wrestler.id)
            path = wrestlerRef.path
            val moraleDelta = if (targetContractType == ContractType.WRITTEN) 8L else -4L
            val expiryWeek = if (targetContractType == ContractType.WRITTEN) currentWeek + 48L else 0L
            val batch = db.batch()
            batch.update(
                wrestlerRef,
                mapOf(
                    "contractType" to targetContractType.name,
                    "contractExpiryWeek" to expiryWeek,
                    "morale" to (wrestler.morale + moraleDelta).coerceIn(10L, 100L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (signingFee > 0L) {
                batch.update(
                    saveRef,
                    mapOf(
                        "cash" to (currentCash - signingFee),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun releaseWrestler(saveId: String, wrestlerId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers/$wrestlerId"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId).collection("wrestlers").document(wrestlerId)
            path = ref.path
            ref.update(
                mapOf(
                    "promotionStatus" to "FREE_AGENT",
                    "contractType" to ContractType.VERBAL.name,
                    "contractExpiryWeek" to 0L,
                    "morale" to 60L,
                    "releaseRequested" to false,
                    "partnerPromotion" to "",
                    "partnershipDealType" to "NONE",
                    "injuryName" to "",
                    "injuryWeeksRemaining" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun denyReleaseRequest(saveId: String, wrestler: Wrestler): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers/${wrestler.id}"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId).collection("wrestlers").document(wrestler.id)
            path = ref.path
            ref.update(
                mapOf(
                    "releaseRequested" to false,
                    "morale" to (wrestler.morale - 4L).coerceIn(10L, 100L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createFeud(
        saveId: String,
        title: String,
        wrestlerA: Wrestler,
        wrestlerB: Wrestler
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/feuds"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Feud title cannot be empty" }
            val ref = saveDoc(uid, saveId).collection("feuds").document()
            path = ref.path
            val feud = Feud(
                title = cleanTitle,
                wrestlerAId = wrestlerA.id,
                wrestlerAName = wrestlerA.name,
                wrestlerBId = wrestlerB.id,
                wrestlerBName = wrestlerB.name,
                heat = 68L,
                weeksActive = 1L,
                intensity = "WARM",
                active = true
            )
            ref.set(feud.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFeudActive(saveId: String, feudId: String, active: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/feuds/$feudId"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId).collection("feuds").document(feudId)
            path = ref.path
            ref.update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun grantRestWeek(saveId: String, wrestler: Wrestler): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers/${wrestler.id}"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId).collection("wrestlers").document(wrestler.id)
            path = ref.path
            val nextMorale = (wrestler.morale + 6L).coerceAtMost(100L)
            ref.update(
                buildMap {
                    put("fatigue", (wrestler.fatigue - 25L).coerceAtLeast(0L))
                    put("stamina", (wrestler.stamina + 15L).coerceAtMost(100L))
                    put("morale", nextMorale)
                    if (nextMorale >= 60L) put("releaseRequested", false)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun giveMoraleBonus(
        saveId: String,
        wrestler: Wrestler,
        bonusAmount: Long,
        currentCash: Long
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers/${wrestler.id}"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, saveId)
            val wrestlerRef = saveRef.collection("wrestlers").document(wrestler.id)
            path = wrestlerRef.path
            val nextMorale = (wrestler.morale + 15L).coerceAtMost(100L)
            val batch = db.batch()
            batch.update(
                wrestlerRef,
                buildMap {
                    put("morale", nextMorale)
                    if (nextMorale >= 60L) put("releaseRequested", false)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
            )
            batch.update(
                saveRef,
                mapOf(
                    "cash" to (currentCash - bonusAmount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCareer(saveId: String): Result<Unit> =
        editorRepository.deleteCareer(saveId)

    suspend fun saveWrestlerToDatabase(
        saveId: String,
        promotionShortName: String,
        wrestler: Wrestler,
        isNew: Boolean
    ): Result<Unit> = editorRepository.saveWrestler(saveId, promotionShortName, wrestler, isNew)

    suspend fun deleteWrestlerFromDatabase(saveId: String, wrestlerId: String): Result<Unit> =
        editorRepository.deleteWrestler(saveId, wrestlerId)

    suspend fun saveTitleToDatabase(
        saveId: String,
        title: Championship,
        isNew: Boolean
    ): Result<Unit> = editorRepository.saveTitle(saveId, title, isNew)

    suspend fun deleteTitleFromDatabase(saveId: String, titleId: String): Result<Unit> =
        editorRepository.deleteTitle(saveId, titleId)

    suspend fun updatePromotionDatabase(save: PromotionSave): Result<Unit> =
        editorRepository.updatePromotion(save)

    suspend fun updateWrestlerBrandStatus(saveId: String, wrestler: Wrestler, targetBrandStatus: String): Result<Unit> =
        officeRepository.updateWrestlerBrandStatus(saveId, wrestler, targetBrandStatus)

    suspend fun updateRivalAggressiveness(saveId: String, rivalId: String, aggressiveness: Long): Result<Unit> =
        officeRepository.updateRivalAggressiveness(saveId, rivalId, aggressiveness)

    suspend fun setAllRivalsAggressiveness(saveId: String, rivalIds: List<String>, aggressiveness: Long): Result<Unit> =
        officeRepository.setAllRivalsAggressiveness(saveId, rivalIds, aggressiveness)

    suspend fun updateCareerDifficulty(
        saveId: String,
        difficulty: GameDifficulty,
        rivalIds: List<String>,
        syncAggressiveness: Boolean = true
    ): Result<Unit> = officeRepository.updateCareerDifficulty(saveId, difficulty, rivalIds, syncAggressiveness)

    suspend fun signSponsorDeal(save: PromotionSave, sponsor: SponsorDeal): Result<Unit> =
        officeRepository.signSponsorDeal(save, sponsor)

    suspend fun renewSponsorDeal(
        save: PromotionSave,
        sponsor: SponsorDeal,
        evaluation: SponsorRenewalEvaluation
    ): Result<Unit> = officeRepository.renewSponsorDeal(save, sponsor, evaluation)

    suspend fun switchSponsorEarly(
        save: PromotionSave,
        expiringSponsor: SponsorDeal,
        newSponsor: SponsorDeal
    ): Result<Unit> = officeRepository.switchSponsorEarly(save, expiringSponsor, newSponsor)

    suspend fun dropSponsorDeal(saveId: String, sponsorId: String): Result<Unit> =
        officeRepository.dropSponsorDeal(saveId, sponsorId)

    suspend fun scoutSponsorDeals(
        saveId: String,
        promotionPrestige: Long,
        promotionExposure: Long,
        existingIds: Set<String>
    ): Result<Unit> = officeRepository.scoutSponsorDeals(saveId, promotionPrestige, promotionExposure, existingIds)

    suspend fun updateTicketPricing(saveId: String, newPrice: Long, applyToAllShows: Boolean): Result<Unit> =
        officeRepository.updateTicketPricing(saveId, newPrice, applyToAllShows)

    suspend fun setDefaultVenueTier(save: PromotionSave, tier: ArenaTier, hasCurrentWeekReservation: Boolean): Result<Unit> =
        officeRepository.setDefaultVenueTier(save, tier, hasCurrentWeekReservation)

    suspend fun reserveArenaForWeek(save: PromotionSave, targetWeek: Long, arena: WorldArena, tierOverride: ArenaTier? = null): Result<Unit> =
        officeRepository.reserveArenaForWeek(save, targetWeek, arena, tierOverride)

    suspend fun recordPressConference(
        save: PromotionSave,
        activeRoster: List<Wrestler>,
        record: PressConferenceRecord,
        tvMomentumDelta: Double
    ): Result<Unit> = officeRepository.recordPressConference(save, activeRoster, record, tvMomentumDelta)

    suspend fun updateBookingVision(saveId: String, vision: String): Result<Unit> =
        officeRepository.updateBookingVision(saveId, vision)

    suspend fun toggleAewPartnership(
        saveId: String,
        rival: RivalPromotion,
        partnered: Boolean,
        existingWrestlers: List<Wrestler>
    ): Result<Unit> = officeRepository.toggleAewPartnership(saveId, rival, partnered, existingWrestlers)

    suspend fun signPartnerTalent(
        save: PromotionSave,
        partnerRival: RivalPromotion,
        partnerWrestler: Wrestler,
        dealType: String,
        existingWrestlers: List<Wrestler>
    ): Result<Unit> = officeRepository.signPartnerTalent(save, partnerRival, partnerWrestler, dealType, existingWrestlers)

    suspend fun sendAewTalentToPartner(
        save: PromotionSave,
        partnerRival: RivalPromotion,
        wrestler: Wrestler
    ): Result<Long> = officeRepository.sendAewTalentToPartner(save, partnerRival, wrestler)

    suspend fun acceptRivalBuyout(
        save: PromotionSave,
        rival: RivalPromotion,
        existingWrestlers: List<Wrestler>
    ): Result<Int> = officeRepository.acceptRivalBuyout(save, rival, existingWrestlers)

    suspend fun declineRivalBuyout(saveId: String, rival: RivalPromotion): Result<Unit> =
        officeRepository.declineRivalBuyout(saveId, rival)

    suspend fun createContinentalClassic(
        saveId: String,
        tournament: ContinentalClassicTournament,
        matches: List<ContinentalClassicMatch>
    ): Result<Unit> = tournamentRepository.createContinentalClassic(saveId, tournament, matches)

    suspend fun updateC2MatchPlan(
        saveId: String,
        matchId: String,
        scheduledWeek: Long,
        preselectedWinnerId: String,
        preselectedWinnerName: String,
        preselectedFinish: FinishType
    ): Result<Unit> = tournamentRepository.updateC2MatchPlan(
        saveId, matchId, scheduledWeek, preselectedWinnerId, preselectedWinnerName, preselectedFinish
    )

    suspend fun queueC2MatchesToCard(
        saveId: String,
        matchesToQueue: List<ContinentalClassicMatch>,
        existingSegmentCount: Int,
        titles: List<Championship>
    ): Result<Int> = tournamentRepository.queueC2MatchesToCard(saveId, matchesToQueue, existingSegmentCount, titles)

    suspend fun createKnockoutMatches(
        saveId: String,
        matches: List<ContinentalClassicMatch>
    ): Result<Unit> = tournamentRepository.createKnockoutMatches(saveId, matches)

    suspend fun extendWrittenContract(
        save: PromotionSave,
        wrestler: Wrestler,
        extraWeeks: Long,
        signingFee: Long,
        newSalary: Long = wrestler.salary,
        newPush: PushLevel = wrestler.pushEnum
    ): Result<Long> = tournamentRepository.extendWrittenContract(
        save = save,
        wrestler = wrestler,
        extraWeeks = extraWeeks,
        signingFee = signingFee,
        newSalary = newSalary,
        newPush = newPush
    )

    suspend fun preSignExpiringTarget(
        save: PromotionSave,
        target: ExpiringContractTarget,
        existingWrestlers: List<Wrestler>,
        contractType: ContractType,
        termWeeks: Long,
        signingBonus: Long,
        offeredSalary: Long = target.salary,
        promisedPush: PushLevel = PushLevel.fromRaw(target.push)
    ): Result<Boolean> = tournamentRepository.preSignExpiringTarget(
        save = save,
        target = target,
        existingWrestlers = existingWrestlers,
        contractType = contractType,
        termWeeks = termWeeks,
        signingBonus = signingBonus,
        offeredSalary = offeredSalary,
        promisedPush = promisedPush
    )
}
