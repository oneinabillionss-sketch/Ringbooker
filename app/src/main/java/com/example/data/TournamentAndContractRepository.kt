package com.example.data

import com.example.engine.ContinentalClassicEngine
import com.example.model.Championship
import com.example.model.ContinentalClassicMatch
import com.example.model.ContinentalClassicTournament
import com.example.model.ContractType
import com.example.model.ExpiringContractTarget
import com.example.model.FinishType
import com.example.model.PromotionSave
import com.example.model.PushLevel
import com.example.model.Wrestler
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Manages Continental Classic tournaments, advance-booked tournament cards,
 * written contract renewals, and rival 3-month open-window negotiations.
 */
class TournamentAndContractRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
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

    fun observeTournaments(userId: String, saveId: String): Flow<List<ContinentalClassicTournament>> {
        val path = "users/$userId/saves/$saveId/tournaments"
        val query = saveDoc(userId, saveId).collection("tournaments")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(ContinentalClassicTournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedByDescending { it.year }
        }
    }

    fun observeTournamentMatches(userId: String, saveId: String): Flow<List<ContinentalClassicMatch>> {
        val path = "users/$userId/saves/$saveId/tournament_matches"
        val query = saveDoc(userId, saveId).collection("tournament_matches")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(ContinentalClassicMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedWith(
                compareBy<ContinentalClassicMatch> { it.year }
                    .thenBy { it.scheduledWeek }
                    .thenBy { it.roundNumber }
                    .thenBy { it.stage }
            )
        }
    }

    fun observeContractTargets(userId: String, saveId: String): Flow<List<ExpiringContractTarget>> {
        val path = "users/$userId/saves/$saveId/contract_targets"
        val query = saveDoc(userId, saveId).collection("contract_targets")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(ExpiringContractTarget::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedWith(
                compareBy<ExpiringContractTarget> { it.expiryWeek }
                    .thenByDescending { it.overness }
            )
        }
    }

    suspend fun createContinentalClassic(
        saveId: String,
        tournament: ContinentalClassicTournament,
        matches: List<ContinentalClassicMatch>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/tournaments"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, saveId)
            val tourRef = saveRef.collection("tournaments").document(tournament.id)
            path = tourRef.path

            val writes = buildList {
                add(tourRef to tournament.toCreateMap())
                matches.forEach { m ->
                    val ref = saveRef.collection("tournament_matches").document(m.id)
                    add(ref to m.toCreateMap())
                }
            }
            writes.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (ref, payload) -> batch.set(ref, payload) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateC2MatchPlan(
        saveId: String,
        matchId: String,
        scheduledWeek: Long,
        preselectedWinnerId: String,
        preselectedWinnerName: String,
        preselectedFinish: FinishType
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/tournament_matches/$matchId"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId).collection("tournament_matches").document(matchId)
            path = ref.path
            ref.update(
                mapOf(
                    "scheduledWeek" to scheduledWeek.coerceAtLeast(1L),
                    "preselectedWinnerId" to preselectedWinnerId.take(128),
                    "preselectedWinnerName" to preselectedWinnerName.take(60),
                    "preselectedFinish" to preselectedFinish.name,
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

    suspend fun queueC2MatchesToCard(
        saveId: String,
        matchesToQueue: List<ContinentalClassicMatch>,
        existingSegmentCount: Int,
        titles: List<Championship>
    ): Result<Int> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/card_segments"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, saveId)
            val availableSlots = (20 - existingSegmentCount).coerceAtLeast(0)
            val selected = matchesToQueue.filter { !it.completed && !it.queuedOnCard }.take(availableSlots)
            if (selected.isEmpty()) return Result.success(0)

            val batch = db.batch()
            selected.forEachIndexed { idx, match ->
                val seg = ContinentalClassicEngine.buildCardSegmentForC2Match(
                    match = match,
                    orderIndex = (existingSegmentCount + idx).toLong(),
                    titles = titles,
                    isMainEvent = match.stage == "FINAL"
                )
                batch.set(saveRef.collection("card_segments").document(), seg.toCreateMap())
                batch.update(
                    saveRef.collection("tournament_matches").document(match.id),
                    mapOf(
                        "queuedOnCard" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(selected.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createKnockoutMatches(
        saveId: String,
        matches: List<ContinentalClassicMatch>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/tournament_matches"
        return try {
            if (matches.isEmpty()) return Result.success(Unit)
            val uid = requireUserId()
            val col = saveDoc(uid, saveId).collection("tournament_matches")
            path = col.path
            val batch = db.batch()
            matches.forEach { m ->
                batch.set(col.document(m.id), m.toCreateMap())
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun extendWrittenContract(
        save: PromotionSave,
        wrestler: Wrestler,
        extraWeeks: Long,
        signingFee: Long,
        newSalary: Long = wrestler.salary,
        newPush: PushLevel = wrestler.pushEnum
    ): Result<Long> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/wrestlers/${wrestler.id}"
        return try {
            if (!save.supportsWrittenContracts) {
                return Result.failure(IllegalArgumentException("Written contracts are exclusive to WWE/NXT and AEW."))
            }
            if (!wrestler.isInNegotiationWindow(save.week)) {
                return Result.failure(IllegalStateException("Contract extensions are only available 3 months (12 weeks) before expiry."))
            }
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            val wrestlerRef = saveRef.collection("wrestlers").document(wrestler.id)
            path = wrestlerRef.path
            val anchorWeek = maxOf(save.week, wrestler.contractExpiryWeek)
            val newExpiry = anchorWeek + extraWeeks.coerceAtLeast(12L)

            val batch = db.batch()
            batch.update(
                wrestlerRef,
                mapOf(
                    "contractType" to ContractType.WRITTEN.name,
                    "contractExpiryWeek" to newExpiry,
                    "salary" to newSalary.coerceIn(0L, 10_000_000L),
                    "push" to newPush.name,
                    "morale" to (wrestler.morale + 10L).coerceAtMost(100L),
                    "releaseRequested" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (signingFee > 0L) {
                batch.update(
                    saveRef,
                    mapOf(
                        "cash" to (save.cash - signingFee),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(newExpiry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun preSignExpiringTarget(
        save: PromotionSave,
        target: ExpiringContractTarget,
        existingWrestlers: List<Wrestler>,
        contractType: ContractType,
        termWeeks: Long,
        signingBonus: Long,
        offeredSalary: Long = target.salary,
        promisedPush: PushLevel = PushLevel.fromRaw(target.push)
    ): Result<Boolean> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/contract_targets/${target.id}"
        return try {
            if (!target.canNegotiate(save.week)) {
                return Result.failure(IllegalStateException("Negotiation window opens 3 months (12 weeks) before contract expiration."))
            }
            if (target.isNonCompeteNotice && !(contractType == ContractType.WRITTEN && save.supportsWrittenContracts)) {
                return Result.failure(IllegalStateException("Talent on a 90-day non-compete can only negotiate a Written deal in principle to begin after Week ${target.expiryWeek}."))
            }
            val uid = requireUserId()
            val resolvedType = if (contractType == ContractType.WRITTEN && save.supportsWrittenContracts) {
                ContractType.WRITTEN
            } else {
                ContractType.VERBAL
            }
            val cleanSalary = offeredSalary.coerceIn(0L, 10_000_000L)
            val saveRef = saveDoc(uid, save.id)
            val targetRef = saveRef.collection("contract_targets").document(target.id)
            path = targetRef.path
            val joinsImmediately = if (target.isNonCompeteNotice) {
                target.expiryWeek < save.week
            } else {
                target.expiryWeek <= save.week
            }

            val batch = db.batch()
            batch.update(
                targetRef,
                mapOf(
                    "status" to if (joinsImmediately) "JOINED_PLAYER" else "PRE_SIGNED",
                    "offeredContractType" to resolvedType.name,
                    "offeredTermWeeks" to if (resolvedType == ContractType.WRITTEN) termWeeks.coerceIn(12L, 144L) else 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (joinsImmediately) {
                val newExpiry = if (resolvedType == ContractType.WRITTEN) save.week + termWeeks.coerceAtLeast(24L) else 0L
                val existingByName = existingWrestlers.firstOrNull { it.name.equals(target.name, ignoreCase = true) }
                if (existingByName != null && existingByName.id.isNotBlank()) {
                    batch.update(
                        saveRef.collection("wrestlers").document(existingByName.id),
                        mapOf(
                            "promotionStatus" to "ACTIVE",
                            "brandStatus" to "MAIN",
                            "contractType" to resolvedType.name,
                            "contractExpiryWeek" to newExpiry,
                            "salary" to cleanSalary,
                            "push" to promisedPush.name,
                            "morale" to 92L,
                            "fatigue" to 6L,
                            "temperament" to target.temperament,
                            "attitude" to target.attitude,
                            "moneyPriority" to target.moneyPriority,
                            "cardPositionPriority" to target.cardPositionPriority,
                            "friendshipPriority" to target.friendshipPriority,
                            "loyaltyPriority" to target.loyaltyPriority,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val docId = target.wrestlerId.ifBlank { saveRef.collection("wrestlers").document().id }
                    val newWrestler = Wrestler(
                        id = docId,
                        name = target.name,
                        nickname = target.nickname,
                        promotionStatus = "ACTIVE",
                        contractType = resolvedType.name,
                        disposition = target.disposition,
                        push = promisedPush.name,
                        division = target.division,
                        gimmick = target.gimmick,
                        finisher = target.finisher,
                        brawl = target.brawl,
                        speed = target.speed,
                        technical = target.technical,
                        charisma = target.charisma,
                        overness = target.overness,
                        stamina = 95L,
                        morale = 92L,
                        temperament = target.temperament,
                        fatigue = 6L,
                        tagChemistry = 78L,
                        attitude = target.attitude,
                        moneyPriority = target.moneyPriority,
                        cardPositionPriority = target.cardPositionPriority,
                        friendshipPriority = target.friendshipPriority,
                        loyaltyPriority = target.loyaltyPriority,
                        salary = cleanSalary,
                        brandStatus = "MAIN",
                        contractExpiryWeek = newExpiry
                    )
                    batch.set(saveRef.collection("wrestlers").document(docId), newWrestler.toCreateMap())
                }
            }
            if (signingBonus > 0L) {
                batch.update(
                    saveRef,
                    mapOf(
                        "cash" to (save.cash - signingBonus),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(joinsImmediately)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
