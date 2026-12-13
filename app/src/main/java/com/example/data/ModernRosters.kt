package com.example.data

import com.example.model.ArenaBooking
import com.example.model.Championship
import com.example.model.ContractType
import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.ExpiringContractTarget
import com.example.model.Feud
import com.example.model.PromotionSave
import com.example.model.PromotionStyle
import com.example.model.PushLevel
import com.example.model.RivalPromotion
import com.example.model.SponsorDeal
import com.example.model.Wrestler
import com.example.model.WrestlerAttitude
import kotlin.math.abs

enum class PromotionCircuit(val label: String) {
    ALL("All"),
    MAJOR_TV("Major TV"),
    JAPAN_PURO("Japan & Joshi"),
    UK_EUROPE("UK & Europe"),
    LUCHA_INDIE("Lucha & Indies")
}

data class PromotionPreset(
    val id: String,
    val name: String,
    val shortName: String,
    val circuit: PromotionCircuit,
    val style: PromotionStyle,
    val tagline: String,
    val cash: Long,
    val prestige: Long,
    val tvRating: Double,
    val tvNetwork: String,
    val weeklyShowName: String,
    val pleNames: List<String>,
    val difficultyLabel: String,
    val featuredTitlesSummary: String
) {
    val supportsWrittenContracts: Boolean get() = id == "wwe" || id == "aew" || id == "nxt"
}

data class SeededCareerBundle(
    val save: PromotionSave,
    val wrestlers: List<Wrestler>,
    val titles: List<Championship>,
    val feuds: List<Feud>,
    val rivals: List<RivalPromotion> = emptyList(),
    val sponsors: List<SponsorDeal> = emptyList(),
    val initialArenaBooking: ArenaBooking? = null,
    val contractTargets: List<ExpiringContractTarget> = emptyList()
)

object ModernRosters {

    val presets = listOf(
        PromotionPreset(
            id = "wwe",
            name = "World Wrestling Entertainment",
            shortName = "WWE",
            circuit = PromotionCircuit.MAJOR_TV,
            style = PromotionStyle.SPORTS_ENTERTAINMENT,
            tagline = "Global sports-entertainment powerhouse built on WrestleMania spectacles, mega-stars, and blockbuster drama.",
            cash = 14_000_000L,
            prestige = 94L,
            tvRating = 3.15,
            tvNetwork = "Netflix / USA Network",
            weeklyShowName = "Monday Night RAW",
            pleNames = listOf("Royal Rumble", "Elimination Chamber", "WrestleMania", "Backlash", "Money in the Bank", "SummerSlam", "Survivor Series"),
            difficultyLabel = "Juggernaut",
            featuredTitlesSummary = "Undisputed WWE • World Heavyweight • IC • US • Women's"
        ),
        PromotionPreset(
            id = "aew",
            name = "All Elite Wrestling",
            shortName = "AEW",
            circuit = PromotionCircuit.MAJOR_TV,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "Workrate-driven challenger brand known for 5-star PPV classics, faction warfare, and cross-promotional dream bouts.",
            cash = 9_000_000L,
            prestige = 86L,
            tvRating = 2.15,
            tvNetwork = "TBS / TNT & Max",
            weeklyShowName = "AEW Dynamite",
            pleNames = listOf("Revolution", "Dynasty", "Double or Nothing", "Forbidden Door", "All In", "All Out", "Full Gear", "Worlds End"),
            difficultyLabel = "Challenger",
            featuredTitlesSummary = "AEW World • International • TNT • National • Women's"
        ),
        PromotionPreset(
            id = "nxt",
            name = "WWE NXT",
            shortName = "NXT",
            circuit = PromotionCircuit.MAJOR_TV,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "Fast-paced developmental powerhouse showcasing hunger, elite women's wrestling, and tomorrow's headliners.",
            cash = 4_500_000L,
            prestige = 78L,
            tvRating = 1.65,
            tvNetwork = "The CW Network",
            weeklyShowName = "NXT Live",
            pleNames = listOf("Vengeance Day", "Stand & Deliver", "Battleground", "Heatwave", "No Mercy", "Halloween Havoc", "Deadline"),
            difficultyLabel = "Rising Brand",
            featuredTitlesSummary = "NXT Title • NXT Women's • North American • NXT Tag"
        ),
        PromotionPreset(
            id = "tna",
            name = "TNA Wrestling",
            shortName = "TNA",
            circuit = PromotionCircuit.MAJOR_TV,
            style = PromotionStyle.SPORTS_ENTERTAINMENT,
            tagline = "Resurgent North American institution famed for the X Division, Knockouts excellence, and viral crossovers.",
            cash = 2_800_000L,
            prestige = 74L,
            tvRating = 1.15,
            tvNetwork = "AXS TV / TNA+",
            weeklyShowName = "TNA iMPACT!",
            pleNames = listOf("Genesis", "Rebellion", "Slammiversary", "Emergence", "Victory Road", "Bound For Glory", "Turning Point"),
            difficultyLabel = "Resurgent",
            featuredTitlesSummary = "TNA World • Knockouts World • X Division • World Tag"
        ),
        PromotionPreset(
            id = "njpw",
            name = "New Japan Pro-Wrestling",
            shortName = "NJPW",
            circuit = PromotionCircuit.JAPAN_PURO,
            style = PromotionStyle.STRONG_STYLE,
            tagline = "The King of Sports in Tokyo, prized for hard-hitting Strong Style battles, tournament prestige, and IWGP gold.",
            cash = 5_200_000L,
            prestige = 84L,
            tvRating = 1.55,
            tvNetwork = "NJPW World / TV Asahi",
            weeklyShowName = "New Japan Road",
            pleNames = listOf("Wrestle Kingdom", "The New Beginning", "Sakura Genesis", "Wrestling Dontaku", "Dominion", "G1 Climax Finals", "King of Pro-Wrestling"),
            difficultyLabel = "King of Sports",
            featuredTitlesSummary = "IWGP World • IWGP Global • IWGP Women's • IWGP Tag"
        ),
        PromotionPreset(
            id = "stardom",
            name = "World Wonder Ring Stardom",
            shortName = "STARDOM",
            circuit = PromotionCircuit.JAPAN_PURO,
            style = PromotionStyle.STRONG_STYLE,
            tagline = "Japan's premier joshi promotion uniting fierce striking, high-speed spectacle, and faction rivalries.",
            cash = 2_400_000L,
            prestige = 77L,
            tvRating = 1.10,
            tvNetwork = "Stardom World / Samurai TV",
            weeklyShowName = "Stardom New Blood",
            pleNames = listOf("All Star Grand Queendom", "Flashing Champions", "5★STAR GP Finals", "Dream Queendom", "Supreme Fight"),
            difficultyLabel = "Joshi Ace",
            featuredTitlesSummary = "World of Stardom • Wonder of Stardom • High Speed"
        ),
        PromotionPreset(
            id = "noah",
            name = "Pro Wrestling NOAH",
            shortName = "NOAH",
            circuit = PromotionCircuit.JAPAN_PURO,
            style = PromotionStyle.STRONG_STYLE,
            tagline = "Storied emerald-mat heavyweight brand combining crisp King's Road spirit, bold crossovers, and GHC prestige.",
            cash = 3_100_000L,
            prestige = 78L,
            tvRating = 1.25,
            tvNetwork = "Wrestle Universe / ABEMA",
            weeklyShowName = "NOAH Sunny Voyage",
            pleNames = listOf("The New Year", "Cross Over", "Majestic", "N-1 Victory Finals", "Destination", "Star Navigation"),
            difficultyLabel = "Emerald Ark",
            featuredTitlesSummary = "GHC Heavyweight • GHC National • GHC Women's • GHC Tag"
        ),
        PromotionPreset(
            id = "ajpw",
            name = "All Japan Pro Wrestling",
            shortName = "AJPW",
            circuit = PromotionCircuit.JAPAN_PURO,
            style = PromotionStyle.STRONG_STYLE,
            tagline = "Historic King's Road powerhouse anchored by the Triple Crown, towering lariats, and Champion Carnival drama.",
            cash = 2_300_000L,
            prestige = 75L,
            tvRating = 1.05,
            tvNetwork = "AJPW.tv / GAORA Sports",
            weeklyShowName = "AJPW Excite Series",
            pleNames = listOf("New Year Giant Series", "Champion Carnival Finals", "Royal Road Finals", "Oudou Tournament", "All Japan Mania"),
            difficultyLabel = "King's Road",
            featuredTitlesSummary = "Triple Crown • World Junior • AJPW World Tag"
        ),
        PromotionPreset(
            id = "ddt",
            name = "DDT Pro-Wrestling",
            shortName = "DDT",
            circuit = PromotionCircuit.JAPAN_PURO,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "Tokyo's wildly inventive promotion mixing blistering Korakuen main events with comedy chaos and hardcore flair.",
            cash = 1_900_000L,
            prestige = 72L,
            tvRating = 0.95,
            tvNetwork = "Wrestle Universe",
            weeklyShowName = "DDT Live! MajiManji",
            pleNames = listOf("Judgement", "Wrestle Peter Pan", "King of DDT", "God Bless DDT", "Never Mind"),
            difficultyLabel = "Dramatic Dream",
            featuredTitlesSummary = "KO-D Openweight • DDT Extreme • Ironman • KO-D Tag"
        ),
        PromotionPreset(
            id = "dragongate",
            name = "Dragongate Japan Pro-Wrestling",
            shortName = "DRAGONGATE",
            circuit = PromotionCircuit.JAPAN_PURO,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "Kobe's hyper-athletic lucharesu machine built around blistering unit warfare and Open the Dream Gate classics.",
            cash = 2_100_000L,
            prestige = 74L,
            tvRating = 1.00,
            tvNetwork = "Dragongate Network / GAORA",
            weeklyShowName = "Dragongate Truth Gate",
            pleNames = listOf("Dead or Alive", "Kobe World Pro-Wrestling Festival", "Dangerous Gate", "Gate of Destiny", "Final Gate"),
            difficultyLabel = "Lucharesu",
            featuredTitlesSummary = "Open the Dream Gate • Brave Gate • Twin Gate"
        ),
        PromotionPreset(
            id = "tjpw",
            name = "Tokyo Joshi Pro-Wrestling",
            shortName = "TJPW",
            circuit = PromotionCircuit.JAPAN_PURO,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "Beloved joshi showcase blending idol charisma, crisp Princess title bouts, and infectious Korakuen Hall energy.",
            cash = 1_450_000L,
            prestige = 70L,
            tvRating = 0.85,
            tvNetwork = "Wrestle Universe",
            weeklyShowName = "TJPW City Circuit",
            pleNames = listOf("Grand Princess", "Wrestle Princess", "Summer Sun Princess", "Tokyo Princess Cup"),
            difficultyLabel = "Princess Joshi",
            featuredTitlesSummary = "Princess of Princess • Intl Princess • Princess Tag"
        ),
        PromotionPreset(
            id = "revpro",
            name = "Revolution Pro Wrestling",
            shortName = "RevPro",
            circuit = PromotionCircuit.UK_EUROPE,
            style = PromotionStyle.STRONG_STYLE,
            tagline = "Britain's premier super-indie flagship hosting York Hall wars, global forbidden-door talent, and British Heavyweight gold.",
            cash = 1_650_000L,
            prestige = 73L,
            tvRating = 0.90,
            tvNetwork = "RevPro OnDemand",
            weeklyShowName = "RevPro Live in London",
            pleNames = listOf("High Stakes", "Epic Encounter", "Summer Sizzler", "Anniversary Show", "Uprising"),
            difficultyLabel = "British Flagship",
            featuredTitlesSummary = "British Heavyweight • British Women's • Cruiser • Tag"
        ),
        PromotionPreset(
            id = "progress",
            name = "PROGRESS Wrestling",
            shortName = "PROGRESS",
            circuit = PromotionCircuit.UK_EUROPE,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "Punk-spirited British institution at the Electric Ballroom powered by roaring chapters, grit, and breakout stars.",
            cash = 1_300_000L,
            prestige = 69L,
            tvRating = 0.80,
            tvNetwork = "DEMAND PROGRESS+",
            weeklyShowName = "PROGRESS Chapter",
            pleNames = listOf("Super Strong Style 16", "Unboxing", "Natural Progression", "Chapter Finale"),
            difficultyLabel = "Ballroom Punk",
            featuredTitlesSummary = "PROGRESS World • PROGRESS Women's • Atlas • Tag"
        ),
        PromotionPreset(
            id = "wxw",
            name = "Westside Xtreme Wrestling",
            shortName = "wXw",
            circuit = PromotionCircuit.UK_EUROPE,
            style = PromotionStyle.STRONG_STYLE,
            tagline = "Continental Europe's standard-bearer in Oberhausen, famous for 16 Carat Gold and ferocious catch-style action.",
            cash = 1_250_000L,
            prestige = 69L,
            tvRating = 0.78,
            tvNetwork = "wXwNOW / TrillerTV+",
            weeklyShowName = "wXw We Love Wrestling",
            pleNames = listOf("16 Carat Gold", "Shortcut to the Top", "World Tag Team Festival", "Anniversary"),
            difficultyLabel = "Euro Standard",
            featuredTitlesSummary = "wXw Unified World • European • Women's • World Tag"
        ),
        PromotionPreset(
            id = "cmll",
            name = "Consejo Mundial de Lucha Libre",
            shortName = "CMLL",
            circuit = PromotionCircuit.LUCHA_INDIE,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "The world's oldest promotion inside Arena México, anchored by timeless masks, technical llaves, and flyers.",
            cash = 2_600_000L,
            prestige = 75L,
            tvRating = 1.30,
            tvNetwork = "CMLL Informa / YouTube",
            weeklyShowName = "Viernes Espectacular",
            pleNames = listOf("Homenaje a Dos Leyendas", "Juicio Final", "Grand Prix Internacional", "CMLL Aniversario", "Sin Piedad"),
            difficultyLabel = "Lucha Heritage",
            featuredTitlesSummary = "CMLL Heavyweight • CMLL Women's • Welter • World Tag"
        ),
        PromotionPreset(
            id = "aaa",
            name = "Lucha Libre AAA Worldwide",
            shortName = "AAA",
            circuit = PromotionCircuit.LUCHA_INDIE,
            style = PromotionStyle.SPORTS_ENTERTAINMENT,
            tagline = "High-octane Mexican spectacle packed with Triplemanía pageantry, daring aerialists, and chaotic mask rivalries.",
            cash = 2_500_000L,
            prestige = 74L,
            tvRating = 1.25,
            tvNetwork = "Space / Max México",
            weeklyShowName = "AAA Sin Límite",
            pleNames = listOf("Rey de Reyes", "Triplemanía", "Verano de Escándalo", "Héroes Inmortales", "Guerra de Titanes"),
            difficultyLabel = "Triplemanía",
            featuredTitlesSummary = "AAA Mega • Latin American • Reina de Reinas • Tag"
        ),
        PromotionPreset(
            id = "roh",
            name = "Ring of Honor",
            shortName = "ROH",
            circuit = PromotionCircuit.LUCHA_INDIE,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "The proving ground of Pure Rules grappling, enduring title reigns, and hard-fought honor.",
            cash = 2_200_000L,
            prestige = 72L,
            tvRating = 0.95,
            tvNetwork = "HonorClub",
            weeklyShowName = "ROH on HonorClub",
            pleNames = listOf("Supercard of Honor", "Death Before Dishonor", "Glory By Honor", "Final Battle"),
            difficultyLabel = "Pure Honor",
            featuredTitlesSummary = "ROH World • ROH Women's • ROH Pure • World Tag"
        ),
        PromotionPreset(
            id = "gcw",
            name = "Game Changer Wrestling",
            shortName = "GCW",
            circuit = PromotionCircuit.LUCHA_INDIE,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "Punk-rock outlaw indie flagship blending cult deathmatch brawls, viral chaos, and fearless indie flyers.",
            cash = 950_000L,
            prestige = 66L,
            tvRating = 0.75,
            tvNetwork = "TrillerTV+",
            weeklyShowName = "GCW Fight Night",
            pleNames = listOf("Spring Break", "Tournament of Survival", "Homecoming", "Nick Gage Invitational", "The Wrld on GCW"),
            difficultyLabel = "Outlaw Indie",
            featuredTitlesSummary = "GCW World • JCW Title • Ultraviolent • GCW Tag"
        ),
        PromotionPreset(
            id = "mlw",
            name = "Major League Wrestling",
            shortName = "MLW",
            circuit = PromotionCircuit.LUCHA_INDIE,
            style = PromotionStyle.STRONG_STYLE,
            tagline = "Hybrid underground showcase mixing shoot-style grit, international legends, and Battle RIOT surprises.",
            cash = 1_400_000L,
            prestige = 68L,
            tvRating = 0.82,
            tvNetwork = "beIN Sports / YouTube",
            weeklyShowName = "MLW Fusion",
            pleNames = listOf("SuperFight", "Intimidation Games", "Battle RIOT", "War Chamber", "Kings of Colosseum"),
            difficultyLabel = "Underground",
            featuredTitlesSummary = "MLW World • Featherweight • National Openweight"
        ),
        PromotionPreset(
            id = "mlp",
            name = "Maple Leaf Pro Wrestling",
            shortName = "MLP",
            circuit = PromotionCircuit.LUCHA_INDIE,
            style = PromotionStyle.WORKRATE_HYBRID,
            tagline = "Revived Canadian powerhouse uniting Maple Leaf Gardens heritage with top North American and international talent.",
            cash = 1_750_000L,
            prestige = 71L,
            tvRating = 0.88,
            tvNetwork = "TrillerTV / Maple Leaf+",
            weeklyShowName = "MLP Northern Rising",
            pleNames = listOf("Forged in Excellence", "Mayhem", "Northern Rising", "Maple Leaf Classic"),
            difficultyLabel = "Canadian Revival",
            featuredTitlesSummary = "MLP Canadian • MLP Women's • MLP Canadian Tag"
        )
    )

    fun showNameForWeek(preset: PromotionPreset, week: Long): Pair<String, Boolean> {
        val isPle = week % 4L == 0L
        return if (isPle) {
            val pleIndex = ((week / 4L) - 1L).coerceAtLeast(0L).toInt()
            val pleBase = preset.pleNames[pleIndex % preset.pleNames.size]
            val cycle = pleIndex / preset.pleNames.size
            val suffix = if (cycle > 0) " ${cycle + 1}" else ""
            "$pleBase$suffix" to true
        } else {
            "${preset.weeklyShowName} #$week" to false
        }
    }

    fun buildSeededCareer(
        presetId: String,
        userId: String,
        aiAggressiveness: Int = 65
    ): SeededCareerBundle {
        val preset = presets.firstOrNull { it.id == presetId } ?: presets.first()
        val (firstShowName, firstPle) = showNameForWeek(preset, 1L)
        val defaultArena = WorldArenasAndSponsorsData.defaultArenaForPromotion(preset.shortName, preset.prestige)
        val baselineTicket = when {
            preset.prestige >= 88L -> 75L
            preset.prestige >= 76L -> 55L
            else -> 38L
        }

        val save = PromotionSave(
            userId = userId,
            promotionName = preset.name,
            shortName = preset.shortName,
            style = preset.style.name,
            tagline = preset.tagline,
            week = 1L,
            cash = preset.cash,
            prestige = preset.prestige,
            tvRating = preset.tvRating,
            tvNetwork = preset.tvNetwork,
            nextShowName = firstShowName,
            pleWeek = firstPle,
            lastShowRating = 0L,
            baseTicketPrice = baselineTicket,
            nextShowTicketPrice = 0L,
            defaultVenueTier = defaultArena.tier.name,
            selectedArenaId = defaultArena.id,
            selectedArenaName = defaultArena.name,
            selectedArenaCity = "${defaultArena.city}, ${defaultArena.country}",
            selectedArenaCapacity = defaultArena.capacity.toLong(),
            selectedArenaTier = defaultArena.tier.name,
            mediaBuzz = 0L
        )

        val rawActiveRoster = when (preset.id) {
            "wwe" -> MajorPromotionRosters.buildWweRoster() + MajorPromotionRosters.buildWweNxtPool()
            "aew" -> MajorPromotionRosters.buildAewRoster()
            "nxt" -> MajorPromotionRosters.buildNxtRoster()
            "tna" -> MajorPromotionRosters.buildTnaRoster()
            "roh" -> MajorPromotionRosters.buildRohRoster()
            "njpw" -> JapanPromotionRosters.buildNjpwRoster()
            "stardom" -> JapanPromotionRosters.buildStardomRoster()
            "noah" -> JapanPromotionRosters.buildNoahRoster()
            "ajpw" -> JapanPromotionRosters.buildAjpwRoster()
            "ddt" -> JapanPromotionRosters.buildDdtRoster()
            "dragongate" -> JapanPromotionRosters.buildDragongateRoster()
            "tjpw" -> JapanPromotionRosters.buildTjpwRoster()
            "revpro" -> InternationalAndIndieRosters.buildRevProRoster()
            "progress" -> InternationalAndIndieRosters.buildProgressRoster()
            "wxw" -> InternationalAndIndieRosters.buildWxwRoster()
            "cmll" -> InternationalAndIndieRosters.buildCmllRoster()
            "aaa" -> InternationalAndIndieRosters.buildAaaRoster()
            "gcw" -> InternationalAndIndieRosters.buildGcwRoster()
            "mlw" -> InternationalAndIndieRosters.buildMlwRoster()
            "mlp" -> InternationalAndIndieRosters.buildMlpRoster()
            else -> MajorPromotionRosters.buildWweRoster() + MajorPromotionRosters.buildWweNxtPool()
        }

        // WWE, NXT (under WWE), and AEW feature guaranteed Written contracts with staggered expiration dates;
        // all other promotions use Verbal deals.
        val defaultActiveContract = if (preset.supportsWrittenContracts) {
            ContractType.WRITTEN.name
        } else {
            ContractType.VERBAL.name
        }
        val activeRoster = rawActiveRoster.mapIndexed { idx, wrestler ->
            val expiry = if (preset.supportsWrittenContracts) {
                if (idx % 10 == 2) 8L + (idx % 5) else 14L + ((idx * 7L) % 88L)
            } else {
                0L
            }
            wrestler.copy(
                contractType = defaultActiveContract,
                contractExpiryWeek = expiry
            )
        }

        val activeNamesLower = activeRoster.map { it.name.lowercase() }.toSet()
        val rawFreeAgents = IndieFreeAgentsPool.buildFreeAgents()
            .filter { it.name.lowercase() !in activeNamesLower }
        val combinedIds = (activeRoster + rawFreeAgents).map { it.id }.toSet()
        val freeAgents = rawFreeAgents.map { agent ->
            val cleanPartner = agent.tagPartnerId.isNotBlank() && agent.tagPartnerId !in combinedIds
            agent.copy(
                contractType = ContractType.VERBAL.name,
                tagPartnerId = if (cleanPartner) "" else agent.tagPartnerId,
                tagPartnerName = if (cleanPartner) "" else agent.tagPartnerName
            )
        }

        val titles = when (preset.id) {
            "wwe" -> MajorPromotionRosters.buildWweTitles()
            "aew" -> MajorPromotionRosters.buildAewTitles()
            "nxt" -> MajorPromotionRosters.buildNxtTitles()
            "tna" -> MajorPromotionRosters.buildTnaTitles()
            "roh" -> MajorPromotionRosters.buildRohTitles()
            "njpw" -> JapanPromotionRosters.buildNjpwTitles()
            "stardom" -> JapanPromotionRosters.buildStardomTitles()
            "noah" -> JapanPromotionRosters.buildNoahTitles()
            "ajpw" -> JapanPromotionRosters.buildAjpwTitles()
            "ddt" -> JapanPromotionRosters.buildDdtTitles()
            "dragongate" -> JapanPromotionRosters.buildDragongateTitles()
            "tjpw" -> JapanPromotionRosters.buildTjpwTitles()
            "revpro" -> InternationalAndIndieRosters.buildRevProTitles()
            "progress" -> InternationalAndIndieRosters.buildProgressTitles()
            "wxw" -> InternationalAndIndieRosters.buildWxwTitles()
            "cmll" -> InternationalAndIndieRosters.buildCmllTitles()
            "aaa" -> InternationalAndIndieRosters.buildAaaTitles()
            "gcw" -> InternationalAndIndieRosters.buildGcwTitles()
            "mlw" -> InternationalAndIndieRosters.buildMlwTitles()
            "mlp" -> InternationalAndIndieRosters.buildMlpTitles()
            else -> MajorPromotionRosters.buildWweTitles()
        }

        val feuds = when (preset.id) {
            "wwe" -> MajorPromotionRosters.buildWweFeuds()
            "aew" -> MajorPromotionRosters.buildAewFeuds()
            "nxt" -> MajorPromotionRosters.buildNxtFeuds()
            "tna" -> MajorPromotionRosters.buildTnaFeuds()
            "roh" -> MajorPromotionRosters.buildRohFeuds()
            "njpw" -> JapanPromotionRosters.buildNjpwFeuds()
            "stardom" -> JapanPromotionRosters.buildStardomFeuds()
            "noah" -> JapanPromotionRosters.buildNoahFeuds()
            "ajpw" -> JapanPromotionRosters.buildAjpwFeuds()
            "ddt" -> JapanPromotionRosters.buildDdtFeuds()
            "dragongate" -> JapanPromotionRosters.buildDragongateFeuds()
            "tjpw" -> JapanPromotionRosters.buildTjpwFeuds()
            "revpro" -> InternationalAndIndieRosters.buildRevProFeuds()
            "progress" -> InternationalAndIndieRosters.buildProgressFeuds()
            "wxw" -> InternationalAndIndieRosters.buildWxwFeuds()
            "cmll" -> InternationalAndIndieRosters.buildCmllFeuds()
            "aaa" -> InternationalAndIndieRosters.buildAaaFeuds()
            "gcw" -> InternationalAndIndieRosters.buildGcwFeuds()
            "mlw" -> InternationalAndIndieRosters.buildMlwFeuds()
            "mlp" -> InternationalAndIndieRosters.buildMlpFeuds()
            else -> MajorPromotionRosters.buildWweFeuds()
        }

        val clampedBaseline = aiAggressiveness.coerceIn(10, 100)
        val rivals = presets.filter { it.id != preset.id }.map { rivalPreset ->
            val personalityOffset = when (rivalPreset.id) {
                "wwe", "aew" -> 14
                "njpw", "tna", "cmll", "aaa" -> 6
                "nxt", "noah", "stardom", "revpro", "gcw" -> 0
                else -> -8
            }
            val aggr = (clampedBaseline + personalityOffset).coerceIn(10, 100).toLong()
            val rivalTitles = when (rivalPreset.id) {
                "wwe" -> MajorPromotionRosters.buildWweTitles()
                "aew" -> MajorPromotionRosters.buildAewTitles()
                "nxt" -> MajorPromotionRosters.buildNxtTitles()
                "tna" -> MajorPromotionRosters.buildTnaTitles()
                "roh" -> MajorPromotionRosters.buildRohTitles()
                "njpw" -> JapanPromotionRosters.buildNjpwTitles()
                "stardom" -> JapanPromotionRosters.buildStardomTitles()
                "noah" -> JapanPromotionRosters.buildNoahTitles()
                "ajpw" -> JapanPromotionRosters.buildAjpwTitles()
                "ddt" -> JapanPromotionRosters.buildDdtTitles()
                "dragongate" -> JapanPromotionRosters.buildDragongateTitles()
                "tjpw" -> JapanPromotionRosters.buildTjpwTitles()
                "revpro" -> InternationalAndIndieRosters.buildRevProTitles()
                "progress" -> InternationalAndIndieRosters.buildProgressTitles()
                "wxw" -> InternationalAndIndieRosters.buildWxwTitles()
                "cmll" -> InternationalAndIndieRosters.buildCmllTitles()
                "aaa" -> InternationalAndIndieRosters.buildAaaTitles()
                "gcw" -> InternationalAndIndieRosters.buildGcwTitles()
                "mlw" -> InternationalAndIndieRosters.buildMlwTitles()
                else -> InternationalAndIndieRosters.buildMlpTitles()
            }
            val topChamp = rivalTitles.firstOrNull()?.holderName?.ifBlank { "Vacant" } ?: "Vacant"
            RivalPromotion(
                id = "rival_${rivalPreset.id}",
                presetId = rivalPreset.id,
                name = rivalPreset.name,
                shortName = rivalPreset.shortName,
                circuit = rivalPreset.circuit.label,
                style = rivalPreset.style.name,
                prestige = rivalPreset.prestige,
                tvRating = rivalPreset.tvRating,
                cash = rivalPreset.cash,
                aggressiveness = aggr,
                lastShowName = "${rivalPreset.weeklyShowName} #1",
                lastShowRating = (rivalPreset.prestige - 4L).coerceIn(45L, 92L),
                topChampion = topChamp,
                recentHeadline = "${rivalPreset.shortName} opens the season led by $topChamp."
            )
        }

        val initialArenaBooking = ArenaBooking(
            id = "week_1",
            weekNumber = 1L,
            arenaId = defaultArena.id,
            arenaName = defaultArena.name,
            city = defaultArena.city,
            country = defaultArena.country,
            tier = defaultArena.tier.name,
            capacity = defaultArena.capacity.toLong(),
            rentalCost = 0L,
            prestigeBonus = defaultArena.prestigeBonus
        )

        val rivalContractTargets = buildRivalContractTargets(
            presetId = preset.id,
            activeNamesLower = activeNamesLower
        )

        return SeededCareerBundle(
            save = save,
            wrestlers = activeRoster + freeAgents,
            titles = titles,
            feuds = feuds,
            rivals = rivals,
            sponsors = WorldArenasAndSponsorsData.buildInitialSponsors(),
            initialArenaBooking = initialArenaBooking,
            contractTargets = rivalContractTargets
        )
    }

    private fun buildRivalContractTargets(
        presetId: String,
        activeNamesLower: Set<String>
    ): List<ExpiringContractTarget> {
        val wwePool = (MajorPromotionRosters.buildWweRoster() + MajorPromotionRosters.buildWweNxtPool())
            .filter { it.name.lowercase() !in activeNamesLower }
            .distinctBy { it.name.lowercase() }
            .sortedByDescending { it.overness }
            .map { it to "WWE" }

        val aewPool = MajorPromotionRosters.buildAewRoster()
            .filter { it.name.lowercase() !in activeNamesLower }
            .distinctBy { it.name.lowercase() }
            .sortedByDescending { it.overness }
            .map { it to "AEW" }

        val selected = when (presetId) {
            "wwe", "nxt" -> aewPool.take(16)
            "aew" -> wwePool.take(16)
            else -> (wwePool.take(8) + aewPool.take(8)).sortedByDescending { it.first.overness }
        }

        return selected.mapIndexed { idx, (w, promoShort) ->
            val expiryWeek = if (idx < 5) {
                6L + idx.toLong()
            } else {
                14L + ((idx - 5).toLong() * 3L)
            }
            ExpiringContractTarget(
                id = "target_${w.id}",
                wrestlerId = w.id,
                name = w.name,
                nickname = w.nickname,
                currentPromotion = promoShort,
                disposition = w.disposition,
                push = w.push,
                division = w.division,
                gimmick = w.gimmick,
                finisher = w.finisher,
                brawl = w.brawl,
                speed = w.speed,
                technical = w.technical,
                charisma = w.charisma,
                overness = w.overness,
                salary = w.salary,
                morale = (52L + (abs(w.name.hashCode()) % 34)).coerceIn(45L, 88L),
                temperament = w.temperament,
                attitude = w.attitude,
                moneyPriority = w.moneyPriority,
                cardPositionPriority = w.cardPositionPriority,
                friendshipPriority = w.friendshipPriority,
                loyaltyPriority = w.loyaltyPriority,
                expiryWeek = expiryWeek,
                status = "AVAILABLE",
                offeredContractType = ContractType.WRITTEN.name,
                offeredTermWeeks = 48L
            )
        }
    }

    internal fun createWrestler(
        id: String,
        name: String,
        nickname: String,
        disp: Disposition,
        push: PushLevel,
        div: DivisionType,
        gimmick: String,
        finisher: String,
        brawl: Int,
        speed: Int,
        tech: Int,
        charisma: Int,
        over: Int,
        salary: Long,
        status: String = "ACTIVE",
        temperament: Int = 76,
        fatigue: Int = 12,
        tagChemistry: Int = 74,
        tagPartnerId: String = "",
        tagPartnerName: String = "",
        contractType: ContractType = ContractType.VERBAL
    ): Wrestler {
        val seed = abs(name.hashCode())
        val resolvedAttitude = when {
            temperament < 52 -> WrestlerAttitude.EGO_DRIVEN
            tagPartnerId.isNotBlank() && seed % 3 == 0 -> WrestlerAttitude.LOYALIST
            push == PushLevel.MAIN_EVENT && seed % 3 == 1 -> WrestlerAttitude.AMBITIOUS
            seed % 5 == 0 -> WrestlerAttitude.MERCENARY
            seed % 4 == 0 -> WrestlerAttitude.LOYALIST
            else -> WrestlerAttitude.PROFESSIONAL
        }
        val moneyP = (52 + (seed % 38) + if (resolvedAttitude == WrestlerAttitude.MERCENARY) 12 else 0).coerceIn(25, 98).toLong()
        val cardP = (54 + ((seed / 3) % 36) + if (push == PushLevel.MAIN_EVENT || resolvedAttitude == WrestlerAttitude.AMBITIOUS) 10 else 0).coerceIn(25, 98).toLong()
        val friendP = (45 + ((seed / 5) % 40) + if (tagPartnerId.isNotBlank()) 18 else 0).coerceIn(20, 98).toLong()
        val loyaltyP = (46 + ((seed / 7) % 40) + if (resolvedAttitude == WrestlerAttitude.LOYALIST) 16 else if (resolvedAttitude == WrestlerAttitude.MERCENARY) -15 else 0).coerceIn(15, 98).toLong()

        return Wrestler(
            id = id,
            name = name,
            nickname = nickname,
            promotionStatus = status,
            contractType = contractType.name,
            disposition = disp.name,
            push = push.name,
            division = div.name,
            gimmick = gimmick,
            finisher = finisher,
            brawl = brawl.toLong(),
            speed = speed.toLong(),
            technical = tech.toLong(),
            charisma = charisma.toLong(),
            overness = over.toLong(),
            stamina = 92L,
            morale = 84L,
            temperament = temperament.toLong(),
            fatigue = fatigue.toLong(),
            tagChemistry = tagChemistry.toLong(),
            attitude = resolvedAttitude.name,
            moneyPriority = moneyP,
            cardPositionPriority = cardP,
            friendshipPriority = friendP,
            loyaltyPriority = loyaltyP,
            salary = salary,
            wins = (over / 10).toLong(),
            losses = ((100 - over) / 15).toLong(),
            tagPartnerId = tagPartnerId,
            tagPartnerName = tagPartnerName
        )
    }
}
