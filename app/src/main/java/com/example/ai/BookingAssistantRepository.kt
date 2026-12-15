package com.example.ai

import android.util.Log
import com.example.model.AiCardProposal
import com.example.model.AiProposedSegment
import com.example.model.Championship
import com.example.model.Feud
import com.example.model.FinishType
import com.example.model.PressEvaluationOutcome
import com.example.model.PressQuestionPrompt
import com.example.model.PromotionSave
import com.example.model.RivalPromotion
import com.example.model.SegmentKind
import com.example.model.Wrestler
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "BookingAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class BookingAssistantRepository {

    private val cardProposalSchema = Schema.obj(
        properties = mapOf(
            "showTheme" to Schema.string(description = "Catchy tagline or theme for the show"),
            "creativeSummary" to Schema.string(description = "2-sentence booker rationale tying feuds and titles together"),
            "segments" to Schema.array(
                description = "Ordered list of 4 to 6 segments from opener to main event",
                items = Schema.obj(
                    properties = mapOf(
                        "kind" to Schema.enumeration(
                            values = listOf("MATCH", "ANGLE"),
                            description = "Whether the segment is a MATCH or an ANGLE"
                        ),
                        "segmentType" to Schema.string(description = "Match stipulation or angle format, e.g. Singles Match, Tag Team Match, Trios Match, 6-Person Trios Tag, Trios Tornado Tag, Battle Royale, Over-the-Top Battle Royale, Casino Battle Royale, Royal Rumble, Anarchy in the Arena, Stadium Stampede, Blood & Guts, Texas Death Match, Steel Cage Match, In-Ring Promo"),
                        "participantNames" to Schema.array(
                            items = Schema.string(),
                            description = "Exact wrestler names from active roster (2 for Singles, 4 for Tag, 6 for Trios/Blood & Guts, 10-30 for Battle Royale/Rumble, 1-3 for angles)"
                        ),
                        "winnerName" to Schema.string(description = "Exact name of the winning wrestler for MATCH segments, or empty string for ANGLE"),
                        "finishType" to Schema.enumeration(
                            values = listOf("CLEAN_PIN", "SUBMISSION", "ROLL_UP", "DQ", "INTERFERENCE", "ELIMINATION", "DRAW", "PROMO"),
                            description = "Match finish or PROMO for angles"
                        ),
                        "titleName" to Schema.string(description = "Exact championship name if on the line, otherwise empty string"),
                        "durationMinutes" to Schema.integer(description = "Segment length in minutes between 5 and 30"),
                        "mainEvent" to Schema.boolean(description = "True only for the final main event segment"),
                        "rationale" to Schema.string(description = "Short road-agent creative note explaining why this works")
                    )
                )
            )
        )
    )

    private val systemPromptText = """
        You are the Head Booker & Creative Director for a modern pro wrestling promotion (inspired by Extreme Warfare Revenge).
        Your job is to craft high-drawing, cohesive wrestling cards, compelling rivalries, smart finishes that protect stars, and crisp backstage advice.
        Always reference ONLY the wrestlers, titles, and feuds provided in the promotion snapshot when booking cards.
        Keep all content PG-13 and sports-entertainment focused.
    """.trimIndent()

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPromptText) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createCardModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPromptText) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = cardProposalSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val pressQuestionsSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                description = "Exactly 3 probing pro wrestling media scrum questions for the booker/promoter",
                items = Schema.obj(
                    properties = mapOf(
                        "reporterName" to Schema.string(description = "Realistic wrestling journalist name"),
                        "reporterOutlet" to Schema.string(description = "Wrestling media outlet e.g. Fightful, Wrestling Observer, Sports Illustrated"),
                        "tone" to Schema.enumeration(
                            values = listOf("CRITICAL", "CURIOUS", "HYPE"),
                            description = "Tone of the reporter's question"
                        ),
                        "question" to Schema.string(description = "Sharp 1-2 sentence press conference question referencing the promotion's stars, rivals, or business")
                    )
                )
            )
        )
    )

    private val pressEvalSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Punchy viral wrestling media headline summarizing the booker's statement"),
            "mediaReaction" to Schema.string(description = "2-sentence summary of how fans, reporters, and the locker room reacted to the answer"),
            "prestigeDelta" to Schema.integer(description = "Promotion prestige change between -4 and +5"),
            "moraleDelta" to Schema.integer(description = "Roster morale change between -5 and +6"),
            "ticketBuzzDelta" to Schema.integer(description = "Next show ticket buzz impact between -10 and +15"),
            "tvMomentumDelta" to Schema.double(description = "TV rating momentum shift between -0.10 and +0.15")
        )
    )

    private fun createJsonModel(modelName: String, level: ThinkingLevel, schema: Schema, maxTokens: Int = 4096): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPromptText) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryCardModel by lazy {
        createCardModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackCardModel by lazy {
        createCardModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryPressQuestionsModel by lazy {
        createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, pressQuestionsSchema, 4096)
    }

    private val fallbackPressQuestionsModel by lazy {
        createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, pressQuestionsSchema, 4096)
    }

    private val primaryPressEvalModel by lazy {
        createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, pressEvalSchema, 4096)
    }

    private val fallbackPressEvalModel by lazy {
        createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, pressEvalSchema, 4096)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun buildContextSnapshot(
        save: PromotionSave,
        wrestlers: List<Wrestler>,
        titles: List<Championship>,
        feuds: List<Feud>
    ): String {
        val activeRoster = wrestlers.filter { it.canCompeteOnShow }
            .sortedByDescending { it.overness }
            .take(28)
            .joinToString("\n") { w ->
                val partnerNote = if (w.tagPartnerName.isNotBlank()) " TagPartner:${w.tagPartnerName}" else ""
                val forbiddenDoor = if (w.isPartnerTalent) " Partner:${w.partnerPromotion}(${w.partnershipDealType})" else ""
                "- ${w.name} (${w.dispositionEnum.label}, ${w.pushEnum.label}, ${w.divisionEnum.label}, ${w.contractTypeEnum.label}) | Over:${w.overness} Char:${w.charisma} Brawl:${w.brawl} Spd:${w.speed} Tech:${w.technical} Stam:${w.stamina} Morale:${w.morale} Vibe:${w.backstageVibeLabel} Wear:${w.fatigueAlertLabel}$partnerNote$forbiddenDoor"
            }

        val injuredList = wrestlers.filter { it.isActiveRoster && it.isInjured }
            .joinToString(", ") { "${it.name} (${it.injuryName}, ${it.injuryWeeksRemaining}w)" }
            .ifBlank { "None" }

        val belts = titles.joinToString("\n") { t ->
            "- ${t.name} (Short: ${t.shortName}, Tier: ${t.tier}): Champion = ${t.holderName}, Prestige = ${t.prestige}"
        }

        val activeFeuds = feuds.filter { it.active }.joinToString("\n") { f ->
            "- '${f.title}': ${f.wrestlerAName} vs ${f.wrestlerBName} (Heat: ${f.heat}/100, Week ${f.weeksActive})"
        }.ifBlank { "None currently active" }

        val contractPolicy = if (save.supportsWrittenContracts) {
            "Written & Verbal Contracts (Written deals paid weekly; Verbal/Per-Appearance deals paid when booked)"
        } else {
            "Verbal Contracts Only (Pay-per-appearance; unbooked verbal talent costs $0 weekly)"
        }

        val visionBlock = save.bookingVision.trim().ifBlank {
            "Build cohesive long-term rivalries, elevate rising stars, protect champions, and showcase both Men's and Women's divisions."
        }

        return """
            PROMOTION: ${save.promotionName} (${save.shortName}) | Style: ${save.styleEnum.label} | TV Network: ${save.tvNetwork}
            OVERALL PROMOTION VISION: $visionBlock
            CONTRACTS: $contractPolicy
            NEXT SHOW: ${save.nextShowName} (Week ${save.week}, ${if (save.pleWeek) "MONTHLY ${save.majorEventLabel}" else "Weekly TV Broadcast"})
            PRESTIGE: ${save.prestige}/100 | TV RATING: ${save.tvRating} | LAST SHOW: ${save.lastShowRating}%
            INJURED / UNAVAILABLE TALENT (DO NOT BOOK): $injuredList
            
            CHAMPIONSHIPS:
            $belts
            
            ACTIVE FEUDS:
            $activeFeuds
            
            ACTIVE ROSTER:
            $activeRoster
        """.trimIndent()
    }

    suspend fun generateCardProposal(
        save: PromotionSave,
        wrestlers: List<Wrestler>,
        titles: List<Championship>,
        feuds: List<Feud>,
        creativeDirection: String,
        revisionContext: String = ""
    ): AiCardProposal {
        val snapshot = buildContextSnapshot(save, wrestlers, titles, feuds)
        val countTarget = if (save.pleWeek) "5 or 6 high-stakes segments (title blowoffs and marquee matches)" else "4 or 5 balanced TV segments (1-2 hot angles + 3-4 matches building feuds)"
        val revisionBlock = if (revisionContext.isNotBlank()) {
            "\nCURRENT DRAFT TO REVISE:\n$revisionContext\nApply the user's requested changes while keeping coherent show flow.\n"
        } else ""

        val prompt = """
            $snapshot

            USER OVERALL VISION (HIGHEST PRIORITY): ${save.bookingVision.ifBlank { "Strong storylines, logical title chases, and protected top stars." }}
            TONIGHT'S CREATIVE DIRECTION: ${creativeDirection.ifBlank { "Follow the Overall Promotion Vision while escalating hot feuds and protecting worn-out or volatile talent." }}
            $revisionBlock
            Task: Book $countTarget for ${save.nextShowName}.
            Rules:
            - Align every segment and winner choice with USER OVERALL VISION and TONIGHT'S CREATIVE DIRECTION.
            - Use exact wrestler names from ACTIVE ROSTER above. NEVER book injured/unavailable wrestlers.
            - All match stipulations (Singles, Tag, Trios Match, 6-Person Trios Tag, Trios Tornado Tag, Blood & Guts, Anarchy in the Arena, Stadium Stampede, Texas Death Match, Steel Cage, Ladder, Battle Royale, Royal Rumble) are open to BOTH Men's and Women's divisions.
            - Use exact title shortName or name from CHAMPIONSHIPS when a title is defended, or "" if non-title.
            - Set mainEvent=true ONLY on the final segment.
            - Balance Face vs Heel matchups and escalate active feuds.
            - Respect morale, backstage vibe, and ring wear: avoid clean losses for Volatile/Ego-Driven stars or heavy-wear talent, and note that hyper-violent stipulations carry higher injury risk.
        """.trimIndent()

        val rawJson = runWithFallback(primaryCardModel, fallbackCardModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI Booker returned an empty card proposal.")
        }

        val json = JSONObject(rawJson)
        val showTheme = json.optString("showTheme", save.nextShowName)
        val creativeSummary = json.optString("creativeSummary", "")
        val segmentsArr = json.getJSONArray("segments")
        val segments = (0 until segmentsArr.length()).map { i ->
            val obj = segmentsArr.getJSONObject(i)
            val pArr = obj.optJSONArray("participantNames")
            val participants = if (pArr != null) {
                (0 until pArr.length()).map { idx -> pArr.getString(idx) }
            } else emptyList()

            val kind = SegmentKind.fromRaw(obj.optString("kind", "MATCH"))
            val finish = FinishType.fromRaw(obj.optString("finishType", if (kind == SegmentKind.ANGLE) "PROMO" else "CLEAN_PIN"))
            AiProposedSegment(
                kind = kind,
                segmentType = obj.optString("segmentType", if (kind == SegmentKind.MATCH) "Singles Match" else "In-Ring Promo"),
                participantNames = participants,
                winnerName = obj.optString("winnerName", ""),
                finishType = finish,
                titleName = obj.optString("titleName", ""),
                durationMinutes = obj.optInt("durationMinutes", 12).coerceIn(4, 45),
                mainEvent = obj.optBoolean("mainEvent", i == segmentsArr.length() - 1),
                rationale = obj.optString("rationale", "")
            )
        }

        return AiCardProposal(
            showTheme = showTheme,
            creativeSummary = creativeSummary,
            segments = segments
        )
    }

    suspend fun streamCreativeReply(
        save: PromotionSave,
        wrestlers: List<Wrestler>,
        titles: List<Championship>,
        feuds: List<Feud>,
        history: List<Content>,
        userMessage: String,
        onPartialText: (String) -> Unit
    ): String {
        val snapshot = buildContextSnapshot(save, wrestlers, titles, feuds)
        val contextualMessage = if (history.isEmpty()) {
            "Current Promotion Context:\n$snapshot\n\nBooker Question:\n$userMessage"
        } else {
            userMessage
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextualMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generatePressQuestions(
        save: PromotionSave,
        wrestlers: List<Wrestler>,
        titles: List<Championship>,
        feuds: List<Feud>,
        rivals: List<RivalPromotion>
    ): List<PressQuestionPrompt> {
        val snapshot = buildContextSnapshot(save, wrestlers, titles, feuds)
        val topRival = rivals.maxByOrNull { it.aggressiveness }
        val rivalLine = topRival?.let {
            "Top Competitive Rival: ${it.shortName} (TV ${it.tvRating}, Aggressiveness ${it.aggressiveness}/100, Recent: ${it.recentHeadline})"
        }.orEmpty()
        val venueLine = "Venue: ${save.selectedArenaName.ifBlank { "Home Arena" }} (${save.selectedArenaCity}), Ticket Price: $${save.effectiveTicketPrice}"

        val prompt = """
            $snapshot
            $venueLine
            $rivalLine

            Task: Act as the wrestling press corps at a live media scrum for ${save.promotionName} (${save.shortName}).
            Generate 3 realistic, specific questions for the Head Booker about recent booking, champions, active feuds, ticket pricing/venue choices, locker room morale, or aggressive rival competition.
        """.trimIndent()

        val rawJson = runWithFallback(primaryPressQuestionsModel, fallbackPressQuestionsModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (rawJson.isBlank()) {
            throw IllegalStateException("Press corps returned an empty response.")
        }
        val json = JSONObject(rawJson)
        val arr = json.getJSONArray("questions")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            PressQuestionPrompt(
                reporterName = obj.optString("reporterName", "Sean Vance"),
                reporterOutlet = obj.optString("reporterOutlet", "Ringside Insider"),
                tone = obj.optString("tone", "CURIOUS"),
                question = obj.optString("question", "What is your vision heading into ${save.nextShowName}?")
            )
        }
    }

    suspend fun evaluatePressResponse(
        save: PromotionSave,
        question: PressQuestionPrompt,
        userAnswer: String
    ): PressEvaluationOutcome {
        val prompt = """
            PROMOTION: ${save.promotionName} (${save.shortName}) | Prestige: ${save.prestige}/100 | TV Rating: ${save.tvRating}
            NEXT SHOW: ${save.nextShowName} at ${save.selectedArenaName} (Ticket: $${save.effectiveTicketPrice})
            REPORTER: ${question.reporterName} (${question.reporterOutlet}, Tone: ${question.tone})
            QUESTION: "${question.question}"
            BOOKER'S OWN WORDS: "$userAnswer"

            Evaluate how the wrestling media, ticket-buying fans, and locker room react to the booker's quote.
            Reward confident, authentic, storyline-savvy, or locker-room-respectful answers with positive prestige, morale, and ticket buzz.
            Penalize rude, dismissive, contradictory, or low-effort nonsense with negative reactions.
        """.trimIndent()

        val rawJson = runWithFallback(primaryPressEvalModel, fallbackPressEvalModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (rawJson.isBlank()) {
            throw IllegalStateException("Media evaluation returned an empty response.")
        }
        val json = JSONObject(rawJson)
        return PressEvaluationOutcome(
            headline = json.optString("headline", "${save.shortName} Booker Addresses Media Scrum").take(140),
            mediaReaction = json.optString("mediaReaction", "Reporters noted the statement heading into the next broadcast.").take(280),
            prestigeDelta = json.optInt("prestigeDelta", 1).coerceIn(-4, 5),
            moraleDelta = json.optInt("moraleDelta", 1).coerceIn(-5, 6),
            ticketBuzzDelta = json.optInt("ticketBuzzDelta", 4).coerceIn(-10, 15),
            tvMomentumDelta = json.optDouble("tvMomentumDelta", 0.03).coerceIn(-0.10, 0.15)
        )
    }
}
