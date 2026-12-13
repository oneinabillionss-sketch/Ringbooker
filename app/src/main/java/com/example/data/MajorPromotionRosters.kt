package com.example.data

import com.example.model.Championship
import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.Feud
import com.example.model.PushLevel
import com.example.model.Wrestler

internal object MajorPromotionRosters {

    private fun w(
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
        temperament: Int = 76,
        fatigue: Int = 12,
        tagChemistry: Int = 74,
        tagPartnerId: String = "",
        tagPartnerName: String = ""
    ) = ModernRosters.createWrestler(
        id = id,
        name = name,
        nickname = nickname,
        disp = disp,
        push = push,
        div = div,
        gimmick = gimmick,
        finisher = finisher,
        brawl = brawl,
        speed = speed,
        tech = tech,
        charisma = charisma,
        over = over,
        salary = salary,
        status = "ACTIVE",
        temperament = temperament,
        fatigue = fatigue,
        tagChemistry = tagChemistry,
        tagPartnerId = tagPartnerId,
        tagPartnerName = tagPartnerName
    )

    fun buildWweRoster(): List<Wrestler> = WweRosterData.buildRoster()

    fun buildWweTitles(): List<Championship> = WweRosterData.buildTitles()

    fun buildWweFeuds(): List<Feud> = WweRosterData.buildFeuds()

    fun buildAewRoster(): List<Wrestler> = AewRosterData.buildRoster()

    fun buildAewTitles(): List<Championship> = AewRosterData.buildTitles()

    fun buildAewFeuds(): List<Feud> = AewRosterData.buildFeuds()

    fun buildNxtRoster(): List<Wrestler> = listOf(
        w("nxt_oba", "Oba Femi", "The Ruler", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Unstoppable Nigerian Giant", "Fall From Grace", 95, 76, 80, 86, 85, 24_000L, 84, 12, 76),
        w("nxt_trick", "Trick Williams", "Whoop That Trick", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Arena-Rocking Megastar", "Trick Shot", 81, 82, 76, 94, 87, 25_000L, 89, 15, 83, "nxt_jevon", "Je'Von Evans"),
        w("nxt_ethan", "Ethan Page", "All Ego", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Smug Mastermind", "Ego's Edge", 82, 77, 81, 89, 81, 20_000L, 74, 13, 82),
        w("nxt_giulia", "Giulia", "Beautiful Madness", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Hard-Hitting Joshi Ace", "Northern Lights Bomb", 88, 86, 90, 89, 86, 26_000L, 79, 14, 88, "nxt_vaquer", "Stephanie Vaquer"),
        w("nxt_vaquer", "Stephanie Vaquer", "La Primera", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Chilean Mat Assassin", "SVB", 82, 85, 92, 85, 83, 24_000L, 85, 11, 88, "nxt_giulia", "Giulia"),
        w("nxt_roxanne", "Roxanne Perez", "The Prodigy", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Cocky Former Phenom", "Pop Rocks", 72, 86, 86, 83, 82, 21_000L, 68, 15, 80),
        w("nxt_jevon", "Je'Von Evans", "The Young OG", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Boundless High-Flyer", "OG Cutter", 74, 95, 79, 84, 79, 15_000L, 92, 14, 85, "nxt_trick", "Trick Williams"),
        w("nxt_saints", "Ricky Saints", "Absolute Icon", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Flashy Southern Showstopper", "Roshambo", 78, 82, 80, 91, 82, 22_000L, 58, 9, 80),
        w("nxt_grace", "Jordynne Grace", "The Juggernaut", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Musclebound Powerhouse", "Juggernaut Driver", 92, 77, 84, 83, 82, 23_000L, 89, 12, 81),
        w("nxt_tonyd", "Tony D'Angelo", "The Don", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Family Syndicate Boss", "Forget About It", 86, 72, 78, 86, 79, 18_000L, 87, 13, 85),
        w("nxt_lexis", "Lexis King", "The Crown Prince", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Delusional Heritage Heel", "Coronation", 78, 76, 77, 84, 75, 15_000L, 71, 10, 74),
        w("nxt_jaida", "Jaida Parker", "Ms. Parker", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Fearless Street Talker", "Hip-Check Smash", 83, 79, 74, 87, 78, 15_000L, 72, 11, 76),
        w("nxt_fraxiom", "Fraxiom", "Frazer & Axiom", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "Hyper-Speed Tag Duo", "Phoenix Spanish Fly", 75, 97, 86, 80, 81, 21_000L, 91, 16, 98),
        w("nxt_otm", "Hank & Tank", "Honk & Stomp", Disposition.FACE, PushLevel.OPENER, DivisionType.TAG, "Blue-Collar Bruisers", "Collision Course", 85, 72, 71, 78, 72, 12_000L, 90, 9, 90)
    )

    /**
     * Developmental NXT talent signed under WWE Written contracts, available for Call-Up to WWE main-roster shows.
     */
    fun buildWweNxtPool(): List<Wrestler> = listOf(
        w("wwe_nxt_tonyd", "Tony D'Angelo", "The Don", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "NXT Family Syndicate Boss", "Forget About It", 86, 72, 78, 86, 78, 14_000L, 87, 11, 86, "wwe_nxt_stacks", "Channing Lorenzo"),
        w("wwe_nxt_stacks", "Channing Lorenzo", "Stacks", Disposition.FACE, PushLevel.OPENER, DivisionType.TAG, "D'Angelo Family Underboss", "Cement Shoes", 80, 79, 77, 81, 72, 10_000L, 89, 10, 86, "wwe_nxt_tonyd", "Tony D'Angelo"),
        w("wwe_nxt_lexis", "Lexis King", "The Crown Prince", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Legacy Heritage Heel", "Coronation", 78, 76, 77, 84, 75, 13_000L, 73, 10, 75),
        w("wwe_nxt_borne", "Myles Borne", "GQ Mat Tactician", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "No Quarter Catch Standout", "Borne Drop", 79, 80, 86, 77, 73, 10_500L, 92, 10, 88, "wwe_nxt_dempsey", "Charlie Dempsey"),
        w("wwe_nxt_dempsey", "Charlie Dempsey", "Regal Heritage", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Catch-Wrestling Purist", "Regal Stretch", 84, 74, 92, 78, 75, 12_500L, 88, 10, 88, "wwe_nxt_borne", "Myles Borne"),
        w("wwe_nxt_heights", "Tavion Heights", "Olympic Grappler", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Freestyle Suplex Machine", "Belly-to-Belly", 86, 76, 84, 76, 72, 10_000L, 91, 10, 84),
        w("wwe_nxt_thorpe", "Eddy Thorpe", "Wolf of NXT", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Hard-Kicking DJ Striker", "Manifest Destiny", 82, 81, 82, 78, 73, 11_000L, 86, 11, 80),
        w("wwe_nxt_weslee", "Wes Lee", "Cardiac Kid", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "High-Altitude Flyer", "Cardiac Kick", 72, 95, 81, 82, 76, 13_500L, 84, 12, 86),
        w("wwe_nxt_troy", "Jasper Troy", "LFG Titan", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Explosive 300-lb Prospect", "Black Hole Slam", 90, 68, 70, 76, 70, 9_500L, 89, 9, 78),
        w("wwe_nxt_hanktank", "Hank & Tank", "Honk & Stomp", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Blue-Collar NXT Tag Bros", "Collision Course", 85, 72, 71, 79, 73, 12_000L, 92, 10, 92),
        w("wwe_nxt_kelani", "Kelani Jordan", "Gymnastics Phenom", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "High-Flying NXT Prospect", "Split-Legged Moonsault", 73, 91, 81, 81, 76, 12_000L, 93, 10, 84),
        w("wwe_nxt_zaria", "Zaria", "Aussie Destroyer", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Fierce Powerhouse Prospect", "F5 Spear", 91, 77, 78, 82, 77, 13_000L, 90, 11, 84),
        w("wwe_nxt_wren", "Wren Sinclair", "WrenQCC", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Scrappy Catch-Style Joker", "Wren-Around", 74, 83, 83, 85, 73, 10_000L, 93, 9, 86),
        w("wwe_nxt_izzi", "Izzi Dame", "The Culling", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "Towering NXT Enforcer", "Big Boot", 84, 73, 74, 79, 71, 9_800L, 87, 9, 82),
        w("wwe_nxt_thea", "Thea Hail", "Chase U Sparkplug", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Relentless Kimura Specialist", "Kimura Lock", 72, 85, 80, 86, 74, 10_500L, 94, 10, 85),
        w("wwe_nxt_kendal", "Kendal Grey", "NXT Evolve Ace", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Amateur Wrestling Prodigy", "Grey Matter", 78, 82, 87, 77, 71, 9_500L, 93, 9, 84)
    ).map { it.copy(contractType = com.example.model.ContractType.WRITTEN.name, brandStatus = "NXT") }

    fun buildNxtTitles(): List<Championship> = listOf(
        Championship("nxt_title", "NXT Championship", "NXT Title", "WORLD", 82L, "nxt_oba", "Oba Femi", 3L),
        Championship("nxt_womens", "NXT Women's Championship", "NXT Women's", "WOMENS", 81L, "nxt_giulia", "Giulia", 2L),
        Championship("nxt_na", "NXT North American Championship", "North American", "MIDCARD", 76L, "nxt_tonyd", "Tony D'Angelo", 4L),
        Championship("nxt_tag", "NXT Tag Team Championship", "NXT Tag Team", "TAG", 75L, "nxt_fraxiom", "Fraxiom", 6L)
    )

    fun buildNxtFeuds(): List<Feud> = listOf(
        Feud("nxt_f1", "Who Rules NXT?", "nxt_oba", "Oba Femi", "nxt_trick", "Trick Williams", 84L, 3L, "HEATED", true),
        Feud("nxt_f2", "Clash of Prodigies", "nxt_giulia", "Giulia", "nxt_roxanne", "Roxanne Perez", 82L, 4L, "HEATED", true),
        Feud("nxt_f3", "Bouncy vs. Ego", "nxt_jevon", "Je'Von Evans", "nxt_ethan", "Ethan Page", 76L, 2L, "WARM", true)
    )

    fun buildTnaRoster(): List<Wrestler> = listOf(
        w("tna_hendry", "Joe Hendry", "Say His Name", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Viral Crossover Champion", "Standing Ovation", 81, 75, 78, 95, 88, 26_000L, 93, 12, 85),
        w("tna_nemeth", "Nic Nemeth", "The Wanted Man", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Show-Stealing Veteran", "Danger Zone", 79, 86, 86, 87, 85, 28_000L, 86, 15, 89),
        w("tna_moose", "Moose", "The System's Ace", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Explosive NFL Powerhouse", "Lights Out Spear", 92, 81, 76, 84, 83, 24_000L, 77, 14, 82),
        w("tna_josh", "Josh Alexander", "Walking Weapon", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Relentless Mat Machine", "C4 Spike", 87, 77, 94, 79, 82, 23_000L, 88, 16, 86),
        w("tna_santana", "Mike Santana", "Puerto Rican Pitbull", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Gritty Street Brawler", "Spin the Block", 88, 80, 81, 86, 81, 20_000L, 85, 13, 84),
        w("tna_ali", "Mustafa Ali", "President of X Division", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Political Mastermind", "450 Splash", 75, 92, 86, 88, 80, 21_000L, 70, 11, 80),
        w("tna_masha", "Masha Slamovich", "Russian Dynamite", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Ice-Cold Hard Striker", "Snow Plow", 89, 82, 87, 80, 81, 19_000L, 88, 16, 84),
        w("tna_tessa", "Tessa Blanchard", "The Diamond", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Aggressive Legacy Heel", "Buzzsaw DDT", 85, 81, 84, 82, 79, 18_000L, 38, 10, 70),
        w("tna_kaz", "Frankie Kazarian", "King of TNA", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Bitter Territory Veteran", "Fade to Black", 80, 80, 85, 84, 77, 16_000L, 74, 13, 85),
        w("tna_slater", "Leon Slater", "Youngest in Charge", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "UK High-Flying Prodigy", "Swanton 450", 72, 95, 80, 81, 75, 13_000L, 92, 11, 84),
        w("tna_hardys", "The Hardys", "Matt & Jeff Hardy", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "Broken Extreme Icons", "Twist of Fate / Swanton", 81, 78, 76, 91, 86, 29_000L, 82, 22, 98),
        w("tna_rascalz", "The Rascalz", "Wentz & Miguel", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "High-Octane Tag Flyers", "Hot Fire Flame", 74, 93, 81, 82, 76, 16_000L, 88, 12, 95)
    )

    fun buildTnaTitles(): List<Championship> = listOf(
        Championship("tna_world", "TNA World Championship", "TNA World", "WORLD", 81L, "tna_hendry", "Joe Hendry", 3L),
        Championship("tna_ko", "TNA Knockouts World Championship", "Knockouts World", "WOMENS", 79L, "tna_masha", "Masha Slamovich", 4L),
        Championship("tna_x", "TNA X Division Championship", "X Division", "MIDCARD", 78L, "tna_moose", "Moose", 3L),
        Championship("tna_tag", "TNA World Tag Team Championship", "TNA World Tag", "TAG", 74L, "tna_hardys", "The Hardys", 3L)
    )

    fun buildTnaFeuds(): List<Feud> = listOf(
        Feud("tna_f1", "Believe vs. The System", "tna_hendry", "Joe Hendry", "tna_moose", "Moose", 82L, 3L, "HEATED", true),
        Feud("tna_f2", "Wanted vs. Walking Weapon", "tna_nemeth", "Nic Nemeth", "tna_josh", "Josh Alexander", 79L, 4L, "HEATED", true),
        Feud("tna_f3", "Knockouts Turf War", "tna_masha", "Masha Slamovich", "tna_tessa", "Tessa Blanchard", 76L, 2L, "WARM", true)
    )

    fun buildRohRoster(): List<Wrestler> = listOf(
        w("roh_athena", "Athena", "The Forever Champion", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Ruthless Minion Overlord", "O-Face", 88, 86, 86, 90, 86, 26_000L, 86, 15, 87, "roh_billie", "Billie Starkz"),
        w("roh_bandido", "Bandido", "The Most Wanted", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Bionic Lucha Champion", "21-Plex", 79, 95, 85, 86, 84, 24_000L, 90, 14, 88, "roh_komander", "Komander"),
        w("roh_jericho", "Chris Jericho", "The Learning Tree", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Hall of Fame Manipulator", "Judas Effect", 78, 70, 84, 94, 87, 34_000L, 62, 16, 80),
        w("roh_briscoe", "Mark Briscoe", "Sussex County Chicken", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Redneck Kung Fu Legend", "Jay Driller", 92, 81, 82, 91, 84, 24_000L, 95, 18, 92),
        w("roh_komander", "Komander", "Rope-Walking Luchador", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Gravity-Defying Flyer", "Shooting Star", 70, 97, 81, 80, 78, 18_000L, 91, 13, 88, "roh_bandido", "Bandido"),
        w("roh_moriarty", "Lee Moriarty", "TAIGASTYLE", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Pure Rules Specialist", "Border City Stretch", 80, 82, 93, 77, 76, 16_000L, 89, 10, 82),
        w("roh_billie", "Billie Starkz", "Space Jesus", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Rebellious Young Prodigy", "Swanton Bomb", 76, 88, 81, 84, 77, 14_000L, 90, 12, 87, "roh_athena", "Athena"),
        w("roh_aminata", "Queen Aminata", "Guinean Royalty", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Hard-Hitting Headbutt Ace", "Air Raid Crash", 85, 79, 82, 82, 75, 14_000L, 88, 10, 80),
        w("roh_sammy", "Sammy Guevara", "The Spanish God", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "Reckless High-Flyer", "GTH", 76, 91, 79, 82, 79, 20_000L, 64, 14, 90, "roh_dustin", "Dustin Rhodes"),
        w("roh_dustin", "Dustin Rhodes", "The Natural", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Timeless Grizzled Veteran", "Final Reckoning", 84, 71, 86, 86, 80, 21_000L, 94, 15, 90, "roh_sammy", "Sammy Guevara"),
        w("roh_shane", "Shane Taylor", "Baddest Man in Honor", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Heavyweight Knockout Puncher", "Marcus Garvey Driver", 91, 69, 77, 82, 74, 15_000L, 85, 11, 83),
        w("roh_righteous", "The Righteous", "Vincent & Dutch", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Eerie Cult Tag Team", "Orange Sunshine", 83, 74, 76, 85, 74, 14_000L, 86, 9, 93)
    )

    fun buildRohTitles(): List<Championship> = listOf(
        Championship("roh_world", "ROH World Championship", "ROH World", "WORLD", 80L, "roh_bandido", "Bandido", 2L),
        Championship("roh_womens", "ROH Women's World Championship", "ROH Women's", "WOMENS", 79L, "roh_athena", "Athena", 12L),
        Championship("roh_pure", "ROH Pure Championship", "ROH Pure", "MIDCARD", 75L, "roh_moriarty", "Lee Moriarty", 4L),
        Championship("roh_tag", "ROH World Tag Team Championship", "ROH World Tag", "TAG", 74L, "roh_dustin", "Dustin Rhodes", 3L)
    )

    fun buildRohFeuds(): List<Feud> = listOf(
        Feud("roh_f1", "Honor vs. The Learning Tree", "roh_bandido", "Bandido", "roh_jericho", "Chris Jericho", 81L, 3L, "HEATED", true),
        Feud("roh_f2", "Minion Rebellion", "roh_athena", "Athena", "roh_billie", "Billie Starkz", 84L, 5L, "BLOOD_FEUD", true),
        Feud("roh_f3", "Pure Honour Brawl", "roh_briscoe", "Mark Briscoe", "roh_shane", "Shane Taylor", 75L, 2L, "WARM", true)
    )
}
