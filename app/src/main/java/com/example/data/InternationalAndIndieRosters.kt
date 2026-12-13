package com.example.data

import com.example.model.Championship
import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.Feud
import com.example.model.PushLevel
import com.example.model.Wrestler

internal object InternationalAndIndieRosters {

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
        temperament: Int = 80,
        fatigue: Int = 13,
        tagChemistry: Int = 78,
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

    // --- REVPRO (UK) ---
    fun buildRevProRoster(): List<Wrestler> = listOf(
        w("rp_mills", "Connor Mills", "British Heavyweight Ace", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Undisputed British Champion", "Millshot", 86, 88, 86, 84, 83, 18_000L, 84, 14, 86),
        w("rp_jacobs", "Luke Jacobs", "The Heavyweight", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Hard-Hitting Young Guns Ace", "Lariat", 92, 81, 88, 85, 84, 19_000L, 90, 15, 92),
        w("rp_oku", "Michael Oku", "The OJMO", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Heart-and-Soul UK Flyer", "Half Crab", 77, 91, 89, 88, 85, 20_000L, 93, 16, 88),
        w("rp_khai", "Cameron Khai", "Cruiserweight Star", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Undisputed Cruiserweight Champ", "450 Splash", 74, 95, 84, 81, 78, 14_000L, 89, 12, 85),
        w("rp_joshua", "Jay Joshua", "Powerhouse Striker", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Relentless UK Bruiser", "Running Uppercut", 90, 77, 83, 81, 78, 14_000L, 85, 13, 83),
        w("rp_kanji", "Kanji", "British Women's Ace", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Undisputed Women's Champ", "Shooting Star", 78, 89, 86, 84, 80, 15_000L, 92, 12, 87),
        w("rp_rhio", "Rhio", "Queen of the North", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Two-Brand UK Main Eventer", "Package Piledriver", 84, 81, 84, 83, 79, 14_000L, 91, 13, 85),
        w("rp_falcon", "Alexxis Falcon", "Fearless Falcon", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Aggressive UK Challenger", "Falcon Arrow", 80, 84, 82, 81, 75, 12_000L, 84, 11, 84),
        w("rp_buzzard", "Leyton Buzzard", "Scottish Daredevil", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Fearless High-Flyer", "450 Splash", 76, 93, 83, 80, 76, 13_000L, 88, 12, 85),
        w("rp_gale", "JJ Gale", "The Starboy", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Breakout British Technician", "Springboard Cutter", 75, 90, 86, 82, 76, 13_000L, 91, 11, 85),
        w("rp_cpf", "CPF", "Black & Shilling", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Crisp British Tag Collective", "Double Enzuigiri", 77, 92, 85, 81, 77, 15_000L, 92, 12, 95)
    )

    fun buildRevProTitles(): List<Championship> = listOf(
        Championship("rp_heavy", "RevPro British Heavyweight Title", "British Heavyweight", "WORLD", 81L, "rp_mills", "Connor Mills", 3L),
        Championship("rp_womens", "RevPro British Women's Title", "British Women's", "WOMENS", 76L, "rp_kanji", "Kanji", 4L),
        Championship("rp_cruiser", "RevPro Cruiserweight Title", "British Cruiser", "MIDCARD", 75L, "rp_khai", "Cameron Khai", 2L),
        Championship("rp_tag", "RevPro British Tag Team Title", "British Tag Team", "TAG", 76L, "rp_cpf", "CPF", 2L)
    )

    fun buildRevProFeuds(): List<Feud> = listOf(
        Feud("rp_f1", "Soul of British Wrestling", "rp_mills", "Connor Mills", "rp_oku", "Michael Oku", 84L, 4L, "BLOOD_FEUD", true),
        Feud("rp_f2", "Hard Hitters Clash", "rp_jacobs", "Luke Jacobs", "rp_joshua", "Jay Joshua", 79L, 3L, "HEATED", true),
        Feud("rp_f3", "Crown of British Women", "rp_kanji", "Kanji", "rp_falcon", "Alexxis Falcon", 76L, 2L, "WARM", true)
    )

    // --- PROGRESS WRESTLING (UK) ---
    fun buildProgressRoster(): List<Wrestler> = listOf(
        w("prog_dereiss", "Man Like DeReiss", "The 0121 Hero", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Electric Birmingham Crowd Ace", "450 Splash", 79, 92, 82, 91, 82, 16_000L, 92, 13, 87),
        w("prog_trivet", "Spike Trivet", "Bastard Sovereign", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Arrogant Aristocrat Villain", "Birthright", 83, 76, 84, 92, 81, 16_000L, 76, 12, 82),
        w("prog_crowley", "Charles Crowley", "Showman of Chaos", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Theatrical Ringmaster", "Twisted Reality", 78, 81, 80, 91, 79, 14_000L, 82, 11, 84),
        w("prog_munny", "Gene Munny", "Big Wavy", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Hard-Hitting Cult Favorite", "Ainsley Lariat", 88, 72, 79, 88, 78, 13_000L, 93, 13, 86),
        w("prog_bullit", "Bullit", "Atlas Heavyweight", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Towering Power Striker", "Spinning Spinebuster", 91, 74, 78, 82, 77, 13_000L, 84, 12, 83),
        w("prog_lykos1", "Kid Lykos", "Lykos Gym Boss", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Masked Wolf Strategist", "Brainbuster", 76, 93, 86, 86, 80, 15_000L, 88, 14, 97, "prog_lykosgym", "Kid Lykos II"),
        w("prog_rhio", "Rhio", "PROGRESS Women's Ace", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Hard-Hitting Northern Champ", "Package Piledriver", 84, 81, 84, 83, 80, 15_000L, 91, 13, 86),
        w("prog_myla", "Myla Grace", "Irish Firecracker", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "High-Energy Striking Flyer", "Shining Wizard", 76, 87, 81, 83, 75, 11_000L, 91, 10, 84),
        w("prog_nina", "Nina Samuels", "The Star", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Stage-Spotlight Diva", "Ushigoroshi", 79, 80, 82, 88, 78, 13_000L, 82, 11, 84),
        w("prog_lykosgym", "Lykos Gym", "Kid Lykos I & II", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Masked Wolf Pack Duo", "Double Brainbuster", 78, 92, 85, 85, 78, 15_000L, 90, 12, 97, "prog_lykos1", "Kid Lykos")
    )

    fun buildProgressTitles(): List<Championship> = listOf(
        Championship("prog_world", "PROGRESS World Championship", "PROGRESS World", "WORLD", 78L, "prog_dereiss", "Man Like DeReiss", 3L),
        Championship("prog_womens", "PROGRESS Women's Championship", "PROGRESS Women's", "WOMENS", 76L, "prog_rhio", "Rhio", 4L),
        Championship("prog_atlas", "PROGRESS Atlas Championship", "Atlas Title", "MIDCARD", 74L, "prog_bullit", "Bullit", 2L),
        Championship("prog_tag", "PROGRESS Tag Team Championship", "PROGRESS Tag", "TAG", 74L, "prog_lykosgym", "Lykos Gym", 3L)
    )

    fun buildProgressFeuds(): List<Feud> = listOf(
        Feud("prog_f1", "0121 vs. Aristocracy", "prog_dereiss", "Man Like DeReiss", "prog_trivet", "Spike Trivet", 82L, 3L, "HEATED", true),
        Feud("prog_f2", "Spotlight vs. The North", "prog_rhio", "Rhio", "prog_nina", "Nina Samuels", 78L, 2L, "WARM", true),
        Feud("prog_f3", "Wolf vs. Ringmaster", "prog_lykos1", "Kid Lykos", "prog_crowley", "Charles Crowley", 76L, 2L, "WARM", true)
    )

    // --- wXw (GERMANY) ---
    fun buildWxwRoster(): List<Wrestler> = listOf(
        w("wxw_ahura", "Ahura", "Unified World Ruler", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Explosive German Heel Ace", "Persian Storm", 84, 88, 85, 88, 81, 15_000L, 81, 13, 85),
        w("wxw_roman", "Laurance Roman", "European Sovereign", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "wXw European Champion", "Roman Spear", 87, 81, 86, 85, 80, 15_000L, 86, 12, 86),
        w("wxw_tihanyi", "Peter Tihanyi", "Hungarian Phenom", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Relentless European Flyer", "Slingshot Cutter", 77, 94, 87, 84, 80, 15_000L, 92, 14, 87),
        w("wxw_blum", "Elijah Blum", "Next-Gen Technician", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Breakout German Mat Star", "Tiger Suplex", 80, 86, 89, 81, 77, 13_000L, 93, 11, 86),
        w("wxw_dreissker", "Robert Dreissker", "The Avalanche", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Austrian Heavyweight Coach", "Dreissker Bomb", 92, 68, 82, 83, 78, 14_000L, 95, 13, 89),
        w("wxw_tischer", "Axel Tischer", "Axeman", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Veteran German Strong-Style", "Death Valley Bomb", 88, 76, 86, 83, 79, 15_000L, 92, 13, 86),
        w("wxw_duke", "Alex Duke", "Shotgun Ace", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Cocky Shotgun Champion", "Duke Driver", 81, 85, 82, 83, 75, 12_000L, 84, 11, 84),
        w("wxw_rotation", "Rott & Flott / Rotation", "Skyline Speed", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Masked German High-Flyer", "Victory Over Gravity", 72, 95, 81, 81, 74, 11_000L, 90, 11, 85),
        w("wxw_hash", "Chihiro Hashimoto", "Strongest Woman Alive", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Powerhouse World Champion", "Albright Suplex", 95, 76, 91, 84, 84, 21_000L, 94, 13, 89),
        w("wxw_vaughan", "Anita Vaughan", "Irish Emerald Striker", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Hard-Hitting European Star", "Emerald Cutter", 82, 84, 84, 82, 76, 13_000L, 91, 11, 88),
        w("wxw_greedysouls", "Greedy Souls", "Danny Jones & White", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "World Tag Team Champions", "Soul Crusher", 88, 79, 84, 81, 77, 15_000L, 88, 12, 96)
    )

    fun buildWxwTitles(): List<Championship> = listOf(
        Championship("wxw_unified", "wXw Unified World Championship", "wXw Unified", "WORLD", 77L, "wxw_ahura", "Ahura", 3L),
        Championship("wxw_euro", "wXw European Championship", "wXw European", "MIDCARD", 75L, "wxw_roman", "Laurance Roman", 4L),
        Championship("wxw_womens", "wXw Women's World Championship", "wXw Women's", "WOMENS", 75L, "wxw_hash", "Chihiro Hashimoto", 3L),
        Championship("wxw_tag", "wXw World Tag Team Championship", "wXw World Tag", "TAG", 74L, "wxw_greedysouls", "Greedy Souls", 4L)
    )

    fun buildWxwFeuds(): List<Feud> = listOf(
        Feud("wxw_f1", "16 Carat Gold Rivalry", "wxw_ahura", "Ahura", "wxw_tihanyi", "Peter Tihanyi", 80L, 3L, "HEATED", true),
        Feud("wxw_f2", "European Supremacy", "wxw_roman", "Laurance Roman", "wxw_blum", "Elijah Blum", 77L, 2L, "WARM", true),
        Feud("wxw_f3", "Veteran Pride", "wxw_tischer", "Axel Tischer", "wxw_duke", "Alex Duke", 74L, 2L, "WARM", true)
    )

    // --- CMLL (MEXICO) ---
    fun buildCmllRoster(): List<Wrestler> = listOf(
        w("cmll_mistico", "Místico", "El Rey de Plata y Oro", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Arena México Megastar", "La Mística", 79, 94, 92, 95, 94, 34_000L, 89, 18, 90, "cmll_dorada", "Máscara Dorada"),
        w("cmll_dorada", "Máscara Dorada", "El Joven Maravilla", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Gravity-Defying Phenom", "Shooting Star", 73, 98, 88, 86, 85, 24_000L, 91, 14, 91, "cmll_mistico", "Místico"),
        w("cmll_hechicero", "Hechicero", "El Alquimista", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Master of Lucha Llaves", "Conjurador", 85, 81, 97, 86, 86, 26_000L, 90, 14, 86),
        w("cmll_soberano", "Soberano Jr.", "El Lujo de la Lucha", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Arrogant High-Flying Rudo", "Tornillo Driver", 78, 93, 86, 87, 82, 20_000L, 76, 12, 84),
        w("cmll_templario", "Templario", "El Guerrero León", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive Técnico Ace", "El Templo", 84, 89, 87, 82, 82, 20_000L, 88, 15, 85),
        w("cmll_volador", "Volador Jr.", "El Depredador", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Veteran Air King", "Canadian Destroyer", 79, 91, 86, 85, 84, 23_000L, 83, 17, 87),
        w("cmll_ultimo", "Último Guerrero", "Otro Nivel", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Rudo Locker Room General", "Guerrero Special", 87, 75, 89, 86, 84, 24_000L, 78, 14, 92, "cmll_gran", "Gran Guerrero"),
        w("cmll_gran", "Gran Guerrero", "Heavyweight Hermanito", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Guerreros Powerhouse", "Powerbomb", 90, 74, 82, 79, 79, 19_000L, 82, 12, 92, "cmll_ultimo", "Último Guerrero"),
        w("cmll_zeuxis", "Zeuxis", "Puerto Rican Power", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Dominant Amazonas Champ", "Spanish Fly", 84, 83, 84, 83, 81, 18_000L, 85, 12, 84),
        w("cmll_catalina", "La Catalina", "La Diva del Ring", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Fan-Favorite Technical Flyer", "La Valagueza", 77, 88, 83, 86, 79, 16_000L, 90, 10, 85),
        w("cmll_titan", "Titán", "El Inmortal", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Incomparable Junior Flyer", "Llave Inmortal", 75, 94, 88, 81, 80, 18_000L, 93, 14, 88),
        w("cmll_chavez", "Hermanos Chávez", "Ángel & Niebla", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "World Tag Team Legends", "La Campana / Mecedora", 81, 86, 87, 81, 79, 19_000L, 86, 13, 97)
    )

    fun buildCmllTitles(): List<Championship> = listOf(
        Championship("cmll_heavy", "CMLL World Heavyweight Championship", "CMLL Heavyweight", "WORLD", 82L, "cmll_gran", "Gran Guerrero", 5L),
        Championship("cmll_womens", "CMLL World Women's Championship", "CMLL Women's", "WOMENS", 80L, "cmll_zeuxis", "Zeuxis", 3L),
        Championship("cmll_welter", "CMLL World Welterweight Championship", "CMLL Welter", "MIDCARD", 78L, "cmll_dorada", "Máscara Dorada", 4L),
        Championship("cmll_tag", "CMLL World Tag Team Championship", "CMLL World Tag", "TAG", 79L, "cmll_chavez", "Hermanos Chávez", 8L)
    )

    fun buildCmllFeuds(): List<Feud> = listOf(
        Feud("cmll_f1", "Plata y Oro vs. Alquimista", "cmll_mistico", "Místico", "cmll_hechicero", "Hechicero", 87L, 4L, "BLOOD_FEUD", true),
        Feud("cmll_f2", "Aire vs. Lujo", "cmll_dorada", "Máscara Dorada", "cmll_soberano", "Soberano Jr.", 80L, 3L, "HEATED", true),
        Feud("cmll_f3", "Reinado de las Amazonas", "cmll_zeuxis", "Zeuxis", "cmll_catalina", "La Catalina", 76L, 2L, "WARM", true)
    )

    // --- AAA (MEXICO) ---
    fun buildAaaRoster(): List<Wrestler> = listOf(
        w("aaa_alberto", "Alberto El Patrón", "Pride of Mexico", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Controversial Mega Headliner", "Cross Armbreaker", 83, 76, 85, 88, 86, 30_000L, 48, 14, 76),
        w("aaa_vikingo", "El Hijo del Vikingo", "Aerial Phenomenon", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Gravity-Defying Mega Star", "Cuerno del Vikingo", 74, 99, 83, 86, 86, 26_000L, 88, 18, 87),
        w("aaa_fenix", "Rey Fénix", "King of the Ropes", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "World Cruiserweight Icon", "Black Fire Driver", 76, 98, 84, 85, 86, 28_000L, 84, 16, 94),
        w("aaa_psycho", "Psycho Clown", "Totalmente Payaso", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Triplemanía Mainstay Icon", "La Casita", 86, 77, 78, 93, 88, 25_000L, 90, 15, 88),
        w("aaa_laparka", "La Parka", "Skeleton Showstopper", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Latin American Champion", "Parka Driver", 81, 86, 79, 91, 84, 21_000L, 91, 13, 86),
        w("aaa_laredo", "Laredo Kid", "Laredo Fly", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "High-Speed Luchador", "Laredo Fly", 74, 94, 83, 82, 80, 18_000L, 92, 13, 88),
        w("aaa_pagano", "Pagano", "Noa Noa Style", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Hardcore Deathmatch Clown", "Noa Noa Driver", 91, 74, 71, 89, 83, 19_000L, 84, 18, 85),
        w("aaa_octagon", "Octagón Jr.", "Master of Eight Angles", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Crisp Aerial Técnico", "Octagon Driver", 75, 93, 84, 80, 77, 15_000L, 91, 12, 85),
        w("aaa_flammer", "Flammer", "Toxic Queen", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Las Tóxicas Reina Leader", "Flammer Driver", 82, 84, 82, 85, 79, 16_000L, 84, 12, 86),
        w("aaa_faby", "Faby Apache", "La Maestra", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Veteran Technical Luchadora", "German Suplex", 84, 79, 89, 83, 78, 15_000L, 92, 12, 86),
        w("aaa_wagners", "Wagner Brothers", "El Hijo & Galeno", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "World Tag Team Champions", "Wagner Driver", 89, 80, 82, 85, 81, 22_000L, 86, 13, 96)
    )

    fun buildAaaTitles(): List<Championship> = listOf(
        Championship("aaa_mega", "AAA Mega Championship", "AAA Mega Title", "WORLD", 83L, "aaa_alberto", "Alberto El Patrón", 3L),
        Championship("aaa_latin", "AAA Latin American Championship", "Latin American", "MIDCARD", 77L, "aaa_laparka", "La Parka", 3L),
        Championship("aaa_reina", "AAA Reina de Reinas Title", "Reina de Reinas", "WOMENS", 77L, "aaa_flammer", "Flammer", 4L),
        Championship("aaa_tag", "AAA World Tag Team Championship", "AAA World Tag", "TAG", 76L, "aaa_wagners", "Wagner Brothers", 3L)
    )

    fun buildAaaFeuds(): List<Feud> = listOf(
        Feud("aaa_f1", "Pride vs. Phenomenon", "aaa_alberto", "Alberto El Patrón", "aaa_vikingo", "El Hijo del Vikingo", 85L, 4L, "BLOOD_FEUD", true),
        Feud("aaa_f2", "Circus of Blood", "aaa_psycho", "Psycho Clown", "aaa_pagano", "Pagano", 80L, 3L, "HEATED", true),
        Feud("aaa_f3", "Las Tóxicas vs. La Maestra", "aaa_flammer", "Flammer", "aaa_faby", "Faby Apache", 76L, 2L, "WARM", true)
    )

    // --- GCW (USA INDIE) ---
    fun buildGcwRoster(): List<Wrestler> = listOf(
        w("gcw_effy", "Effy", "Daddy", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Face of the Indies", "Under the Rainbow", 82, 77, 76, 92, 82, 14_000L, 89, 18, 94, "gcw_allie", "Allie Katch"),
        w("gcw_mance", "Mance Warner", "Ol' Mancer", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "IWTV & Deathmatch Outlaw", "Running Knee", 92, 71, 74, 87, 79, 13_000L, 72, 22, 84),
        w("gcw_cardona", "Matt Cardona", "The Indie God", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Nuclear-Heat Sports Entertainer", "Radio Silence", 79, 75, 77, 92, 84, 18_000L, 54, 10, 82),
        w("gcw_janela", "Joey Janela", "The Bad Boy", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Reckless Outlaw Daredevil", "Package Piledriver", 83, 86, 77, 86, 80, 14_000L, 71, 21, 86),
        w("gcw_gage", "Nick Gage", "MDK All Day", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Deathmatch Cult Icon", "Chokebreaker", 94, 66, 68, 91, 83, 15_000L, 58, 25, 82),
        w("gcw_tremont", "Matt Tremont", "The Bulldozer", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Ultraviolent Cult Legend", "DVD Through Glass", 93, 64, 67, 83, 76, 11_000L, 92, 24, 84),
        w("gcw_allie", "Allie Katch", "Queen of the Indies", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Brawler & Bussy Heartbeat", "Piledriver", 81, 77, 78, 84, 76, 11_000L, 88, 15, 94, "gcw_effy", "Effy"),
        w("gcw_itoh", "Maki Itoh", "Cutest in the World", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Foul-Mouthed Idol Brawler", "Itoh Deluxe", 77, 76, 78, 93, 80, 13_000L, 85, 12, 87),
        w("gcw_gringo", "Gringo Loco", "The Base God", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Heavyweight Lucha High-Flyer", "Base Bomb", 81, 93, 81, 82, 76, 10_000L, 91, 16, 90),
        w("gcw_price", "Alec Price", "Prize City Original", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Relentless New England Flyer", "Surprise Kick", 76, 92, 82, 80, 73, 9_500L, 88, 14, 85),
        w("gcw_blake", "Blake Christian", "All Heart", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Cocky Indie Speedster", "Air Raid Crash", 75, 95, 83, 79, 77, 12_000L, 66, 15, 83),
        w("gcw_vif", "Violence Is Forever", "Garrini & Ku", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Hard-Hitting Shoot Tag Duo", "Chasing the Dragon", 89, 79, 91, 77, 74, 11_000L, 90, 14, 97)
    )

    fun buildGcwTitles(): List<Championship> = listOf(
        Championship("gcw_world", "GCW World Championship", "GCW World", "WORLD", 74L, "gcw_effy", "Effy", 3L),
        Championship("gcw_jcw", "JCW Championship", "JCW Title", "WOMENS", 69L, "gcw_itoh", "Maki Itoh", 2L),
        Championship("gcw_uv", "GCW Ultraviolent Championship", "Ultraviolent", "MIDCARD", 70L, "gcw_tremont", "Matt Tremont", 4L),
        Championship("gcw_tag", "GCW Tag Team Championship", "GCW Tag Team", "TAG", 71L, "gcw_vif", "Violence Is Forever", 5L)
    )

    fun buildGcwFeuds(): List<Feud> = listOf(
        Feud("gcw_f1", "Indie Soul vs. Indie God", "gcw_effy", "Effy", "gcw_cardona", "Matt Cardona", 85L, 4L, "BLOOD_FEUD", true),
        Feud("gcw_f2", "Outlaw Bloodbath", "gcw_gage", "Nick Gage", "gcw_mance", "Mance Warner", 83L, 3L, "HEATED", true),
        Feud("gcw_f3", "Bad Boy vs. All Heart", "gcw_janela", "Joey Janela", "gcw_blake", "Blake Christian", 76L, 2L, "WARM", true)
    )

    // --- MLW (USA UNDERGROUND) ---
    fun buildMlwRoster(): List<Wrestler> = listOf(
        w("mlw_riddle", "Matt Riddle", "The Original Bro", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Barefoot MMA Striker", "Bro Derek", 86, 84, 90, 88, 84, 24_000L, 56, 14, 84),
        w("mlw_krugger", "Mads Krule Krügger", "Contra Warlord", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Masked Heavyweight Monster", "Baklei Slam", 94, 69, 75, 82, 79, 17_000L, 82, 12, 86),
        w("mlw_dijak", "Donovan Dijak", "Feast Your Eyes", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Towering Hybrid Brawler", "Feast Your Eyes", 90, 83, 83, 84, 81, 20_000L, 79, 13, 82),
        w("mlw_kenta", "KENTA", "Go 2 Sleep Legend", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Sarcastic Strong-Style Icon", "Go 2 Sleep", 88, 79, 89, 88, 83, 22_000L, 76, 16, 84),
        w("mlw_kojima", "Satoshi Kojima", "Bread Club Leader", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Lariat Machine Veteran", "Western Lariat", 89, 71, 82, 86, 80, 18_000L, 96, 14, 92, "mlw_cozymax", "CozyMAX"),
        w("mlw_hammer", "Alex Hammerstone", "Your Boy Hammer", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Powerhouse Franchise Star", "Nightmare Pendulum", 91, 74, 81, 83, 80, 19_000L, 84, 12, 82),
        w("mlw_lawlor", "Tom Lawlor", "Filthy", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Shoot-Style MMA Showman", "NKOTB", 84, 76, 91, 86, 77, 15_000L, 88, 11, 84),
        w("mlw_justice", "Matthew Justice", "Trash-Can Rebel", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Fearless Hardcore Bruiser", "Chair Splash", 89, 77, 72, 81, 75, 13_000L, 86, 19, 85),
        w("mlw_delmi", "Delmi Exo", "The Godmother", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Technical Featherweight Ace", "Delmi Driver", 78, 83, 86, 81, 76, 14_000L, 90, 10, 84),
        w("mlw_janai", "Janai Kai", "Kick Demon", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Tae Kwon Do Striker", "Dragon Kick", 86, 84, 82, 79, 75, 13_000L, 83, 11, 81),
        w("mlw_cozymax", "CozyMAX", "Kojima & Okumura", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Global Veteran Tag Force", "Double Lariat", 85, 76, 84, 82, 76, 16_000L, 94, 12, 94, "mlw_kojima", "Satoshi Kojima"),
        w("mlw_contra", "Contra Unit", "Kwon & Krügger", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Militant Tag Invaders", "Red Dawn Strike", 87, 77, 79, 80, 74, 15_000L, 78, 11, 92)
    )

    fun buildMlwTitles(): List<Championship> = listOf(
        Championship("mlw_world", "MLW World Heavyweight Championship", "MLW World", "WORLD", 75L, "mlw_riddle", "Matt Riddle", 2L),
        Championship("mlw_womens", "MLW Featherweight Championship", "MLW Featherweight", "WOMENS", 72L, "mlw_delmi", "Delmi Exo", 3L),
        Championship("mlw_nat", "MLW National Openweight Championship", "National Openweight", "MIDCARD", 71L, "mlw_justice", "Matthew Justice", 2L),
        Championship("mlw_tag", "MLW World Tag Team Championship", "MLW World Tag", "TAG", 71L, "mlw_cozymax", "CozyMAX", 2L)
    )

    fun buildMlwFeuds(): List<Feud> = listOf(
        Feud("mlw_f1", "Bro vs. Contra Warlord", "mlw_riddle", "Matt Riddle", "mlw_krugger", "Mads Krule Krügger", 80L, 3L, "HEATED", true),
        Feud("mlw_f2", "Heavyweight Reckoning", "mlw_hammer", "Alex Hammerstone", "mlw_dijak", "Donovan Dijak", 78L, 2L, "WARM", true),
        Feud("mlw_f3", "Kick Demon vs. Godmother", "mlw_delmi", "Delmi Exo", "mlw_janai", "Janai Kai", 74L, 2L, "WARM", true)
    )

    // --- MAPLE LEAF PRO WRESTLING (CANADA) ---
    fun buildMlpRoster(): List<Wrestler> = listOf(
        w("mlp_josh", "Josh Alexander", "Walking Weapon", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "MLP Canadian Champion", "C4 Spike", 88, 78, 95, 81, 84, 24_000L, 90, 14, 87),
        w("mlp_pco", "PCO", "Not Human", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "French-Canadian Monster", "PCOsault", 91, 72, 71, 88, 81, 18_000L, 88, 17, 82),
        w("mlp_takeshita", "Konosuke Takeshita", "The Alpha", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Touring Global Power Striker", "Raging Fire", 91, 87, 88, 81, 85, 29_000L, 86, 15, 86),
        w("mlp_bailey", "Mike Bailey", "Speedball", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Montreal Martial Arts Star", "Ultima Weapon", 80, 96, 87, 83, 82, 20_000L, 94, 14, 89),
        w("mlp_maclin", "Steve Maclin", "Mayhem For All", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Relentless Tactical Brawler", "KIA", 88, 77, 81, 83, 78, 17_000L, 87, 12, 84),
        w("mlp_priscilla", "Priscilla Kelly", "Hell's Favorite", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "MLP Women's Canadian Champ", "Osteen", 79, 80, 81, 86, 79, 16_000L, 83, 11, 84),
        w("mlp_kylie", "Kylie Rae", "Smiley Kylie", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Beloved Technical Challenger", "Crossface", 75, 84, 85, 86, 78, 14_000L, 85, 10, 85),
        w("mlp_gyv", "Grizzled Young Vets", "Gibson & Drake", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "MLP Canadian Tag Champs", "Ticket to Mayhem", 85, 79, 89, 87, 80, 18_000L, 87, 12, 97),
        w("mlp_goodbros", "The Good Brothers", "Gallows & Anderson", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Veteran Heavyweight Tag Duo", "Magic Killer", 87, 68, 76, 85, 79, 19_000L, 82, 13, 95),
        w("mlp_rohan", "Rohan Raja", "The Desi Hitman", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "NXT UK / Canadian Powerhouse", "Sidewinder Slam", 85, 77, 82, 81, 74, 12_000L, 88, 10, 83)
    )

    fun buildMlpTitles(): List<Championship> = listOf(
        Championship("mlp_can", "MLP Canadian Championship", "MLP Canadian", "WORLD", 77L, "mlp_josh", "Josh Alexander", 3L),
        Championship("mlp_womens", "MLP Women's Canadian Title", "MLP Women's", "WOMENS", 74L, "mlp_priscilla", "Priscilla Kelly", 2L),
        Championship("mlp_tag", "MLP Canadian Tag Team Title", "MLP Canadian Tag", "TAG", 74L, "mlp_gyv", "Grizzled Young Vets", 3L)
    )

    fun buildMlpFeuds(): List<Feud> = listOf(
        Feud("mlp_f1", "Walking Weapon vs. The Alpha", "mlp_josh", "Josh Alexander", "mlp_takeshita", "Konosuke Takeshita", 83L, 3L, "HEATED", true),
        Feud("mlp_f2", "Montreal Madness", "mlp_pco", "PCO", "mlp_maclin", "Steve Maclin", 77L, 2L, "WARM", true),
        Feud("mlp_f3", "Smiley vs. Hell's Favorite", "mlp_kylie", "Kylie Rae", "mlp_priscilla", "Priscilla Kelly", 75L, 2L, "WARM", true)
    )
}
