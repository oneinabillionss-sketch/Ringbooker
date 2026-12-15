package com.example.data

import com.example.model.ArenaTier
import com.example.model.Championship
import com.example.model.ContractType
import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.PromotionSave
import com.example.model.PromotionStyle
import com.example.model.PushLevel
import com.example.model.Wrestler
import com.example.model.WrestlerAttitude
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Handles Firestore persistence for the EWR-style Database Editor (wrestlers, titles, promotion)
 * and cascading deletion of saved career files.
 */
class DatabaseEditorRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun saveDoc(uid: String, saveId: String) =
        db.collection("users").document(uid).collection("saves").document(saveId)

    suspend fun deleteCareer(saveId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId"
        return try {
            val uid = requireUserId()
            require(saveId.isNotBlank()) { "Save ID cannot be blank." }
            val saveRef = saveDoc(uid, saveId)
            path = saveRef.path

            val subcollections = listOf(
                "wrestlers",
                "titles",
                "feuds",
                "card_segments",
                "shows",
                "rivals",
                "sponsors",
                "arena_bookings",
                "press_conferences",
                "tournaments",
                "tournament_matches",
                "contract_targets"
            )
            val refsToDelete = mutableListOf<DocumentReference>()
            for (sub in subcollections) {
                val snap = saveRef.collection(sub).get().await()
                snap.documents.forEach { refsToDelete.add(it.reference) }
            }
            refsToDelete.add(saveRef)

            refsToDelete.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { ref -> batch.delete(ref) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveWrestler(
        saveId: String,
        promotionShortName: String,
        wrestler: Wrestler,
        isNew: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers"
        return try {
            val uid = requireUserId()
            require(saveId.isNotBlank()) { "Save ID cannot be blank." }
            val clean = sanitizeWrestlerForRules(wrestler, promotionShortName)
            val col = saveDoc(uid, saveId).collection("wrestlers")

            if (isNew || clean.id.isBlank()) {
                val docRef = col.document()
                path = docRef.path
                docRef.set(clean.toCreateMap()).await()
            } else {
                val docRef = col.document(clean.id)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "name" to clean.name,
                        "nickname" to clean.nickname,
                        "promotionStatus" to clean.promotionStatus,
                        "contractType" to clean.contractType,
                        "disposition" to clean.disposition,
                        "push" to clean.push,
                        "division" to clean.division,
                        "gimmick" to clean.gimmick,
                        "finisher" to clean.finisher,
                        "brawl" to clean.brawl,
                        "speed" to clean.speed,
                        "technical" to clean.technical,
                        "charisma" to clean.charisma,
                        "overness" to clean.overness,
                        "stamina" to clean.stamina,
                        "morale" to clean.morale,
                        "temperament" to clean.temperament,
                        "fatigue" to clean.fatigue,
                        "tagChemistry" to clean.tagChemistry,
                        "attitude" to clean.attitude,
                        "moneyPriority" to clean.moneyPriority,
                        "cardPositionPriority" to clean.cardPositionPriority,
                        "friendshipPriority" to clean.friendshipPriority,
                        "loyaltyPriority" to clean.loyaltyPriority,
                        "salary" to clean.salary,
                        "wins" to clean.wins,
                        "losses" to clean.losses,
                        "tagPartnerId" to clean.tagPartnerId,
                        "tagPartnerName" to clean.tagPartnerName,
                        "brandStatus" to clean.brandStatus,
                        "weeklyMerchSales" to clean.weeklyMerchSales,
                        "totalMerchSales" to clean.totalMerchSales,
                        "contractExpiryWeek" to clean.contractExpiryWeek,
                        "injuryName" to clean.injuryName,
                        "injuryWeeksRemaining" to clean.injuryWeeksRemaining,
                        "partnerPromotion" to clean.partnerPromotion,
                        "partnershipDealType" to clean.partnershipDealType,
                        "releaseRequested" to clean.releaseRequested,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWrestler(saveId: String, wrestlerId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/wrestlers/$wrestlerId"
        return try {
            val uid = requireUserId()
            require(saveId.isNotBlank() && wrestlerId.isNotBlank())
            val docRef = saveDoc(uid, saveId).collection("wrestlers").document(wrestlerId)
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

    suspend fun saveTitle(
        saveId: String,
        title: Championship,
        isNew: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/titles"
        return try {
            val uid = requireUserId()
            require(saveId.isNotBlank())
            val clean = sanitizeTitleForRules(title)
            val col = saveDoc(uid, saveId).collection("titles")

            if (isNew || clean.id.isBlank()) {
                val docRef = col.document()
                path = docRef.path
                docRef.set(clean.toCreateMap()).await()
            } else {
                val docRef = col.document(clean.id)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "name" to clean.name,
                        "shortName" to clean.shortName,
                        "tier" to clean.tier,
                        "prestige" to clean.prestige,
                        "holderId" to clean.holderId,
                        "holderName" to clean.holderName,
                        "defenses" to clean.defenses,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTitle(saveId: String, titleId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$saveId/titles/$titleId"
        return try {
            val uid = requireUserId()
            require(saveId.isNotBlank() && titleId.isNotBlank())
            val docRef = saveDoc(uid, saveId).collection("titles").document(titleId)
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

    suspend fun updatePromotion(save: PromotionSave): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/${save.id}"
        return try {
            val uid = requireUserId()
            require(save.id.isNotBlank())
            val clean = sanitizePromotionForRules(save)
            val saveRef = saveDoc(uid, clean.id)
            path = saveRef.path
            saveRef.update(
                mapOf(
                    "promotionName" to clean.promotionName,
                    "shortName" to clean.shortName,
                    "style" to clean.style,
                    "tagline" to clean.tagline,
                    "cash" to clean.cash,
                    "prestige" to clean.prestige,
                    "tvRating" to clean.tvRating,
                    "tvNetwork" to clean.tvNetwork,
                    "nextShowName" to clean.nextShowName,
                    "pleWeek" to clean.pleWeek,
                    "bookingVision" to clean.bookingVision,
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

    companion object {
        private val VALID_TIERS = setOf("WORLD", "WOMENS", "MIDCARD", "TAG", "TRIOS")

        fun sanitizeWrestlerForRules(wrestler: Wrestler, promotionShortName: String): Wrestler {
            val status = if (wrestler.promotionStatus == "FREE_AGENT") "FREE_AGENT" else "ACTIVE"
            val allowsWritten = promotionShortName.trim().uppercase() in setOf("WWE", "AEW", "NXT") && status == "ACTIVE"
            val contract = if (wrestler.contractTypeEnum == ContractType.WRITTEN && allowsWritten) {
                ContractType.WRITTEN.name
            } else {
                ContractType.VERBAL.name
            }
            val cleanName = wrestler.name.trim().take(60).ifBlank { "Custom Wrestler" }
            val cleanBrand = if (wrestler.brandStatus == "NXT" && status == "ACTIVE") "NXT" else "MAIN"
            return wrestler.copy(
                name = cleanName,
                nickname = wrestler.nickname.trim().take(60),
                promotionStatus = status,
                contractType = contract,
                disposition = Disposition.fromRaw(wrestler.disposition).name,
                push = PushLevel.fromRaw(wrestler.push).name,
                division = DivisionType.fromRaw(wrestler.division).name,
                gimmick = wrestler.gimmick.trim().take(60),
                finisher = wrestler.finisher.trim().take(60),
                brawl = wrestler.brawl.coerceIn(0L, 100L),
                speed = wrestler.speed.coerceIn(0L, 100L),
                technical = wrestler.technical.coerceIn(0L, 100L),
                charisma = wrestler.charisma.coerceIn(0L, 100L),
                overness = wrestler.overness.coerceIn(0L, 100L),
                stamina = wrestler.stamina.coerceIn(0L, 100L),
                morale = wrestler.morale.coerceIn(0L, 100L),
                temperament = wrestler.temperament.coerceIn(0L, 100L),
                fatigue = wrestler.fatigue.coerceIn(0L, 100L),
                tagChemistry = wrestler.tagChemistry.coerceIn(0L, 100L),
                attitude = WrestlerAttitude.fromRaw(wrestler.attitude).name,
                moneyPriority = wrestler.moneyPriority.coerceIn(0L, 100L),
                cardPositionPriority = wrestler.cardPositionPriority.coerceIn(0L, 100L),
                friendshipPriority = wrestler.friendshipPriority.coerceIn(0L, 100L),
                loyaltyPriority = wrestler.loyaltyPriority.coerceIn(0L, 100L),
                salary = wrestler.salary.coerceIn(0L, 10_000_000L),
                wins = wrestler.wins.coerceAtLeast(0L),
                losses = wrestler.losses.coerceAtLeast(0L),
                tagPartnerId = wrestler.tagPartnerId.trim().take(128),
                tagPartnerName = wrestler.tagPartnerName.trim().take(60),
                brandStatus = cleanBrand,
                weeklyMerchSales = wrestler.weeklyMerchSales.coerceAtLeast(0L),
                totalMerchSales = wrestler.totalMerchSales.coerceAtLeast(0L),
                contractExpiryWeek = if (contract == ContractType.WRITTEN.name) wrestler.contractExpiryWeek.coerceAtLeast(0L) else 0L,
                injuryName = wrestler.injuryName.trim().take(80),
                injuryWeeksRemaining = wrestler.injuryWeeksRemaining.coerceIn(0L, 104L),
                partnerPromotion = wrestler.partnerPromotion.trim().take(20),
                partnershipDealType = if (wrestler.partnershipDealType in setOf("NONE", "PER_APPEARANCE", "DUAL_CONTRACT")) {
                    wrestler.partnershipDealType
                } else {
                    "NONE"
                }
            )
        }

        fun sanitizeTitleForRules(title: Championship): Championship {
            val cleanName = title.name.trim().take(80).ifBlank { "Custom Championship" }
            val cleanShort = title.shortName.trim().take(20).ifBlank { cleanName.take(20) }
            val cleanTier = if (title.tier in VALID_TIERS) title.tier else "MIDCARD"
            val cleanHolderName = title.holderName.trim().take(80).ifBlank { "Vacant" }
            val cleanHolderId = if (cleanHolderName == "Vacant") "" else title.holderId.trim().take(128)
            return title.copy(
                name = cleanName,
                shortName = cleanShort,
                tier = cleanTier,
                prestige = title.prestige.coerceIn(0L, 100L),
                holderId = cleanHolderId,
                holderName = cleanHolderName,
                defenses = title.defenses.coerceAtLeast(0L)
            )
        }

        fun sanitizePromotionForRules(save: PromotionSave): PromotionSave {
            val cleanName = save.promotionName.trim().take(60).ifBlank { "Custom Promotion" }
            val cleanShort = save.shortName.trim().take(12).ifBlank { cleanName.take(6).uppercase() }
            val cleanWeek = save.week.coerceIn(1L, 10_000L)
            val cleanNetwork = save.tvNetwork.trim().take(60).ifBlank { "Streaming Network" }
            val cleanShow = save.nextShowName.trim().take(80).ifBlank { "$cleanShort Weekly #$cleanWeek" }
            return save.copy(
                promotionName = cleanName,
                shortName = cleanShort,
                style = PromotionStyle.fromRaw(save.style).name,
                tagline = save.tagline.trim().take(160),
                week = cleanWeek,
                prestige = save.prestige.coerceIn(0L, 100L),
                tvRating = save.tvRating.coerceIn(0.0, 20.0),
                tvNetwork = cleanNetwork,
                nextShowName = cleanShow,
                lastShowRating = save.lastShowRating.coerceIn(0L, 100L),
                baseTicketPrice = save.baseTicketPrice.coerceIn(10L, 500L),
                nextShowTicketPrice = save.nextShowTicketPrice.coerceIn(0L, 500L),
                defaultVenueTier = ArenaTier.fromRaw(save.defaultVenueTier).name,
                mediaBuzz = save.mediaBuzz.coerceIn(-50L, 100L),
                bookingVision = save.bookingVision.trim().take(800)
            )
        }
    }
}
