package com.example.data

import com.example.engine.BusinessAndRivalsEngine
import com.example.engine.SponsorRenewalEvaluation
import com.example.model.ArenaBooking
import com.example.model.ArenaTier
import com.example.model.GameDifficulty
import com.example.model.PressConferenceRecord
import com.example.model.PromotionSave
import com.example.model.RivalPromotion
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
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt

/**
 * Handles Firestore reads/writes for Front Office operations:
 * NXT call-ups, rival AI aggressiveness, sponsors, ticket pricing, worldwide arenas, and press conferences.
 */
class OfficeRepository(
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

    fun observeRivals(userId: String, saveId: String): Flow<List<RivalPromotion>> {
        val path = "users/$userId/saves/$saveId/rivals"
        val query = saveDoc(userId, saveId).collection("rivals")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(RivalPromotion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedByDescending { it.tvRating }
        }
    }

    fun observeSponsors(userId: String, saveId: String): Flow<List<SponsorDeal>> {
        val path = "users/$userId/saves/$saveId/sponsors"
        val query = saveDoc(userId, saveId).collection("sponsors")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(SponsorDeal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedWith(
                compareByDescending<SponsorDeal> { it.isActive }
                    .thenByDescending { it.isAvailable }
                    .thenByDescending { it.advertiserPrestige }
            )
        }
    }

    fun observeArenaBookings(userId: String, saveId: String): Flow<List<ArenaBooking>> {
        val path = "users/$userId/saves/$saveId/arena_bookings"
        val query = saveDoc(userId, saveId).collection("arena_bookings")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(ArenaBooking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedBy { it.weekNumber }
        }
    }

    fun observePressConferences(userId: String, saveId: String): Flow<List<PressConferenceRecord>> {
        val path = "users/$userId/saves/$saveId/press_conferences"
        val query = saveDoc(userId, saveId).collection("press_conferences")
        return observeSubcollection(userId, path, query) { docs ->
            docs.mapNotNull {
                it.toObject(PressConferenceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.sortedWith(
                compareByDescending<PressConferenceRecord> { it.week }
                    .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
        }
    }

    suspend fun updateWrestlerBrandStatus(
        saveId: String,
        wrestler: Wrestler,
        targetBrandStatus: String
    ): Result<Unit> {
        val normalized = if (targetBrandStatus == "NXT") "NXT" else "MAIN"
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers/${wrestler.id}"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId).collection("wrestlers").document(wrestler.id)
            path = ref.path
            val moraleBoost = if (normalized == "MAIN") 8L else -4L
            ref.update(
                mapOf(
                    "brandStatus" to normalized,
                    "morale" to (wrestler.morale + moraleBoost).coerceIn(15L, 100L),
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

    suspend fun updateRivalAggressiveness(
        saveId: String,
        rivalId: String,
        aggressiveness: Long
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/rivals/$rivalId"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId).collection("rivals").document(rivalId)
            path = ref.path
            ref.update(
                mapOf(
                    "aggressiveness" to aggressiveness.coerceIn(0L, 100L),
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

    suspend fun setAllRivalsAggressiveness(
        saveId: String,
        rivalIds: List<String>,
        aggressiveness: Long
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/rivals"
        return try {
            val uid = requireUserId()
            val cleanLevel = aggressiveness.coerceIn(0L, 100L)
            val col = saveDoc(uid, saveId).collection("rivals")
            path = col.path
            rivalIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id ->
                    if (id.isNotBlank()) {
                        batch.update(
                            col.document(id),
                            mapOf(
                                "aggressiveness" to cleanLevel,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCareerDifficulty(
        saveId: String,
        difficulty: GameDifficulty,
        rivalIds: List<String>,
        syncAggressiveness: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, saveId)
            path = saveRef.path
            saveRef.update(
                mapOf(
                    "difficulty" to difficulty.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (syncAggressiveness && rivalIds.isNotEmpty()) {
                val targetAggr = difficulty.defaultAggressiveness.toLong().coerceIn(0L, 100L)
                val col = saveRef.collection("rivals")
                rivalIds.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { id ->
                        if (id.isNotBlank()) {
                            batch.update(
                                col.document(id),
                                mapOf(
                                    "aggressiveness" to targetAggr,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                    batch.commit().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun signSponsorDeal(
        save: PromotionSave,
        sponsor: SponsorDeal
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/sponsors/${sponsor.id}"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            val sponsorRef = saveRef.collection("sponsors").document(sponsor.id)
            path = sponsorRef.path
            val batch = db.batch()
            batch.update(
                sponsorRef,
                mapOf(
                    "status" to "ACTIVE",
                    "weeksRemaining" to SponsorDeal.TERM_WEEKS,
                    "signedAtPrestige" to save.prestige.coerceIn(0L, 100L),
                    "signedAtExposure" to save.exposureLevel.coerceIn(0L, 100L),
                    "renewalStatus" to "NONE",
                    "lastEvaluatedWeek" to save.week.coerceAtLeast(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                saveRef,
                mapOf(
                    "cash" to (save.cash + sponsor.signingBonus),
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

    suspend fun renewSponsorDeal(
        save: PromotionSave,
        sponsor: SponsorDeal,
        evaluation: SponsorRenewalEvaluation
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/sponsors/${sponsor.id}"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            val sponsorRef = saveRef.collection("sponsors").document(sponsor.id)
            path = sponsorRef.path
            val batch = db.batch()
            if (!evaluation.allowed) {
                batch.update(
                    sponsorRef,
                    mapOf(
                        "renewalStatus" to "REFUSED",
                        "lastEvaluatedWeek" to save.week.coerceAtLeast(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val extendedWeeks = (sponsor.weeksRemaining + SponsorDeal.TERM_WEEKS).coerceIn(1L, 52L)
                batch.update(
                    sponsorRef,
                    mapOf(
                        "weeksRemaining" to extendedWeeks,
                        "weeklyPayout" to evaluation.newWeeklyPayout.coerceAtLeast(0L),
                        "signingBonus" to evaluation.renewalBonus.coerceAtLeast(0L),
                        "signedAtPrestige" to save.prestige.coerceIn(0L, 100L),
                        "signedAtExposure" to save.exposureLevel.coerceIn(0L, 100L),
                        "renewalStatus" to "RENEWED",
                        "lastEvaluatedWeek" to save.week.coerceAtLeast(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (evaluation.renewalBonus > 0L) {
                    batch.update(
                        saveRef,
                        mapOf(
                            "cash" to (save.cash + evaluation.renewalBonus),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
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

    suspend fun switchSponsorEarly(
        save: PromotionSave,
        expiringSponsor: SponsorDeal,
        newSponsor: SponsorDeal
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/sponsors"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            val oldRef = saveRef.collection("sponsors").document(expiringSponsor.id)
            val newRef = saveRef.collection("sponsors").document(newSponsor.id)
            path = newRef.path
            val batch = db.batch()
            batch.update(
                oldRef,
                mapOf(
                    "status" to "EXPIRED",
                    "weeksRemaining" to 0L,
                    "renewalStatus" to "NONE",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                newRef,
                mapOf(
                    "status" to "ACTIVE",
                    "weeksRemaining" to SponsorDeal.TERM_WEEKS,
                    "signedAtPrestige" to save.prestige.coerceIn(0L, 100L),
                    "signedAtExposure" to save.exposureLevel.coerceIn(0L, 100L),
                    "renewalStatus" to "NONE",
                    "lastEvaluatedWeek" to save.week.coerceAtLeast(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                saveRef,
                mapOf(
                    "cash" to (save.cash + newSponsor.signingBonus),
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

    suspend fun dropSponsorDeal(saveId: String, sponsorId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/sponsors/$sponsorId"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId).collection("sponsors").document(sponsorId)
            path = ref.path
            ref.update(
                mapOf(
                    "status" to "EXPIRED",
                    "weeksRemaining" to 0L,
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

    suspend fun scoutSponsorDeals(
        saveId: String,
        promotionPrestige: Long,
        promotionExposure: Long,
        existingIds: Set<String>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/sponsors"
        return try {
            val uid = requireUserId()
            val col = saveDoc(uid, saveId).collection("sponsors")
            path = col.path
            val freshDeals = WorldArenasAndSponsorsData.generateFreshSponsorOffers(
                promotionPrestige = promotionPrestige,
                existingIds = existingIds,
                promotionExposure = promotionExposure
            )
            val batch = db.batch()
            freshDeals.forEach { deal ->
                batch.set(col.document(deal.id), deal.toCreateMap())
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

    suspend fun updateTicketPricing(
        saveId: String,
        newPrice: Long,
        applyToAllShows: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId"
        return try {
            val uid = requireUserId()
            val cleanPrice = newPrice.coerceIn(10L, 500L)
            val saveRef = saveDoc(uid, saveId)
            path = saveRef.path
            val payload = if (applyToAllShows) {
                mapOf(
                    "baseTicketPrice" to cleanPrice,
                    "nextShowTicketPrice" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "nextShowTicketPrice" to cleanPrice,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            saveRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setDefaultVenueTier(
        save: PromotionSave,
        tier: ArenaTier,
        hasCurrentWeekReservation: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            path = saveRef.path
            val payload = mutableMapOf<String, Any>(
                "defaultVenueTier" to tier.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!hasCurrentWeekReservation) {
                val fallback = WorldArenasAndSponsorsData.defaultArenaForTier(tier, save.shortName)
                payload["selectedArenaId"] = fallback.id
                payload["selectedArenaName"] = fallback.name.take(100)
                payload["selectedArenaCity"] = "${fallback.city}, ${fallback.country}".take(100)
                payload["selectedArenaCapacity"] = fallback.capacity.toLong().coerceIn(100L, 120_000L)
                payload["selectedArenaTier"] = tier.name
            }
            saveRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun reserveArenaForWeek(
        save: PromotionSave,
        targetWeek: Long,
        arena: WorldArena,
        tierOverride: ArenaTier? = null
    ): Result<Unit> {
        val bookingId = "week_$targetWeek"
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/arena_bookings/$bookingId"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            val bookingRef = saveRef.collection("arena_bookings").document(bookingId)
            path = bookingRef.path
            val effectiveTier = tierOverride ?: arena.tier
            val existing = bookingRef.get().await().exists()

            val batch = db.batch()
            if (existing) {
                batch.update(
                    bookingRef,
                    mapOf(
                        "arenaId" to arena.id,
                        "arenaName" to arena.name.take(100),
                        "city" to arena.city.take(60),
                        "country" to arena.country.take(60),
                        "tier" to effectiveTier.name,
                        "capacity" to arena.capacity.toLong().coerceIn(100L, 120_000L),
                        "rentalCost" to arena.rentalCost.coerceAtLeast(0L),
                        "prestigeBonus" to arena.prestigeBonus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val booking = ArenaBooking(
                    weekNumber = targetWeek.coerceAtLeast(1L),
                    arenaId = arena.id,
                    arenaName = arena.name.take(100),
                    city = arena.city.take(60),
                    country = arena.country.take(60),
                    tier = effectiveTier.name,
                    capacity = arena.capacity.toLong().coerceIn(100L, 120_000L),
                    rentalCost = arena.rentalCost.coerceAtLeast(0L),
                    prestigeBonus = arena.prestigeBonus
                )
                batch.set(bookingRef, booking.toCreateMap())
            }

            batch.update(
                saveRef,
                buildMap {
                    put("cash", save.cash - arena.rentalCost.coerceAtLeast(0L))
                    if (targetWeek == save.week) {
                        put("selectedArenaId", arena.id)
                        put("selectedArenaName", arena.name.take(100))
                        put("selectedArenaCity", "${arena.city}, ${arena.country}".take(100))
                        put("selectedArenaCapacity", arena.capacity.toLong().coerceIn(100L, 120_000L))
                        put("selectedArenaTier", effectiveTier.name)
                    }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordPressConference(
        save: PromotionSave,
        activeRoster: List<Wrestler>,
        record: PressConferenceRecord,
        tvMomentumDelta: Double
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/press_conferences"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            val pressRef = saveRef.collection("press_conferences").document()
            path = pressRef.path

            val newPrestige = (save.prestige + record.prestigeDelta).coerceIn(20L, 100L)
            val newTv = (((save.tvRating + tvMomentumDelta).coerceIn(0.40, 6.50)) * 100.0).roundToInt() / 100.0
            val newBuzz = (save.mediaBuzz + record.ticketBuzzDelta).coerceIn(-50L, 100L)

            val batch = db.batch()
            batch.set(pressRef, record.toCreateMap())
            batch.update(
                saveRef,
                mapOf(
                    "prestige" to newPrestige,
                    "tvRating" to newTv,
                    "mediaBuzz" to newBuzz,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (record.moraleDelta != 0L) {
                activeRoster.filter { it.canCompeteOnShow }.take(15).forEach { w ->
                    if (w.id.isNotBlank()) {
                        batch.update(
                            saveRef.collection("wrestlers").document(w.id),
                            mapOf(
                                "morale" to (w.morale + record.moraleDelta).coerceIn(15L, 100L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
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

    suspend fun updateBookingVision(saveId: String, vision: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId"
        return try {
            val uid = requireUserId()
            val ref = saveDoc(uid, saveId)
            path = ref.path
            ref.update(
                mapOf(
                    "bookingVision" to vision.trim().take(800),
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

    suspend fun toggleAewPartnership(
        saveId: String,
        rival: RivalPromotion,
        partnered: Boolean,
        existingWrestlers: List<Wrestler>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/rivals/${rival.id}"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, saveId)
            val rivalRef = saveRef.collection("rivals").document(rival.id)
            path = rivalRef.path
            val batch = db.batch()
            val note = if (partnered) {
                "Forbidden Door: AEW and ${rival.shortName} formed a talent-exchange alliance!"
            } else {
                "AEW and ${rival.shortName} concluded their Forbidden Door working agreement."
            }
            batch.update(
                rivalRef,
                mapOf(
                    "partneredWithAew" to partnered,
                    "recentHeadline" to note.take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (!partnered) {
                existingWrestlers
                    .filter { it.isActiveRoster && it.partnerPromotion.equals(rival.shortName, ignoreCase = true) && it.isPerAppearancePartner }
                    .forEach { loan ->
                        if (loan.id.isNotBlank()) {
                            batch.delete(saveRef.collection("wrestlers").document(loan.id))
                        }
                    }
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

    suspend fun signPartnerTalent(
        save: PromotionSave,
        partnerRival: RivalPromotion,
        partnerWrestler: Wrestler,
        dealType: String,
        existingWrestlers: List<Wrestler>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/wrestlers"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            val isDual = dealType == "DUAL_CONTRACT"
            val docId = BusinessAndRivalsEngine.sanitizeDocId("partner_${partnerRival.presetId}_${partnerWrestler.id}")
            val wrestlerRef = saveRef.collection("wrestlers").document(docId)
            path = wrestlerRef.path

            val duplicate = existingWrestlers.firstOrNull {
                it.isActiveRoster && it.name.equals(partnerWrestler.name, ignoreCase = true)
            }
            if (duplicate != null) {
                return Result.failure(IllegalStateException("${partnerWrestler.name} is already active on your roster."))
            }

            val signingFee = if (isDual) ((partnerWrestler.salary * 60L) / 100L).coerceAtLeast(4_000L) else 0L
            val newStar = partnerWrestler.copy(
                id = docId,
                promotionStatus = "ACTIVE",
                contractType = if (isDual) com.example.model.ContractType.WRITTEN.name else com.example.model.ContractType.VERBAL.name,
                contractExpiryWeek = if (isDual) save.week + 48L else 0L,
                brandStatus = "MAIN",
                morale = 88L,
                fatigue = 10L,
                partnerPromotion = partnerRival.shortName.take(20),
                partnershipDealType = if (isDual) "DUAL_CONTRACT" else "PER_APPEARANCE"
            )

            val batch = db.batch()
            batch.set(wrestlerRef, newStar.toCreateMap())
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
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendAewTalentToPartner(
        save: PromotionSave,
        partnerRival: RivalPromotion,
        wrestler: Wrestler
    ): Result<Long> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/wrestlers/${wrestler.id}"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            val wrestlerRef = saveRef.collection("wrestlers").document(wrestler.id)
            val rivalRef = saveRef.collection("rivals").document(partnerRival.id)
            path = wrestlerRef.path

            val feeEarned = ((wrestler.overness * 550L) + 10_000L).coerceIn(15_000L, 75_000L)
            val newTv = (((partnerRival.tvRating + 0.03).coerceIn(0.35, 6.50)) * 100.0).roundToInt() / 100.0

            val batch = db.batch()
            batch.update(
                saveRef,
                mapOf(
                    "cash" to (save.cash + feeEarned),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                wrestlerRef,
                mapOf(
                    "overness" to (wrestler.overness + 1L).coerceIn(10L, 100L),
                    "morale" to (wrestler.morale + 4L).coerceIn(10L, 100L),
                    "fatigue" to (wrestler.fatigue + 8L).coerceIn(0L, 100L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                rivalRef,
                mapOf(
                    "tvRating" to newTv,
                    "recentHeadline" to "Forbidden Door: ${save.shortName}'s ${wrestler.name} headlined for ${partnerRival.shortName}!".take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(feeEarned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptRivalBuyout(
        save: PromotionSave,
        rival: RivalPromotion,
        existingWrestlers: List<Wrestler>
    ): Result<Int> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}/rivals/${rival.id}"
        return try {
            val uid = requireUserId()
            val saveRef = saveDoc(uid, save.id)
            val rivalRef = saveRef.collection("rivals").document(rival.id)
            path = rivalRef.path

            val existingNames = existingWrestlers.map { it.name.lowercase() }.toSet()
            val acquiredStars = ModernRosters.rosterForPreset(rival.presetId)
                .filter { it.name.lowercase() !in existingNames }
                .sortedByDescending { it.overness }
                .take(4)
                .map { star ->
                    star.copy(
                        id = BusinessAndRivalsEngine.sanitizeDocId("buyout_${rival.presetId}_${star.id}"),
                        promotionStatus = "ACTIVE",
                        contractType = if (save.supportsWrittenContracts) {
                            com.example.model.ContractType.WRITTEN.name
                        } else {
                            com.example.model.ContractType.VERBAL.name
                        },
                        contractExpiryWeek = if (save.supportsWrittenContracts) save.week + 48L else 0L,
                        brandStatus = "MAIN",
                        morale = 80L,
                        fatigue = 10L
                    )
                }

            val batch = db.batch()
            batch.update(
                saveRef,
                mapOf(
                    "cash" to (save.cash - rival.buyoutAskingPrice),
                    "prestige" to (save.prestige + 2L).coerceIn(20L, 100L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                rivalRef,
                mapOf(
                    "financialStatus" to "ACQUIRED",
                    "ownedByPromotion" to save.shortName.take(16),
                    "buyoutTargetPromotion" to "",
                    "buyoutAskingPrice" to 0L,
                    "partneredWithAew" to false,
                    "recentHeadline" to "${save.shortName} completed an acquisition buyout of ${rival.name}!".take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            acquiredStars.forEach { star ->
                batch.set(saveRef.collection("wrestlers").document(star.id), star.toCreateMap())
            }
            batch.commit().await()
            Result.success(acquiredStars.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun declineRivalBuyout(saveId: String, rival: RivalPromotion): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/rivals/${rival.id}"
        return try {
            val uid = requireUserId()
            val rivalRef = saveDoc(uid, saveId).collection("rivals").document(rival.id)
            path = rivalRef.path
            rivalRef.update(
                mapOf(
                    "buyoutTargetPromotion" to "",
                    "buyoutAskingPrice" to 0L,
                    "recentHeadline" to "${rival.shortName}'s buyout pitch was rejected — bankruptcy risk rising.".take(200),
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
}
