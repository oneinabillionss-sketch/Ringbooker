package com.example.data

import com.example.model.Championship
import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.Feud
import com.example.model.PushLevel
import com.example.model.Wrestler

internal object JapanPromotionRosters {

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
        temperament: Int = 82,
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

    // --- NJPW ---
    fun buildNjpwRoster(): List<Wrestler> = listOf(
        w("njpw_goto", "Hirooki Goto", "Fierce Samurai", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Venerated Strong-Style Ace", "GTR", 90, 75, 86, 85, 88, 34_000L, 95, 16, 96, "njpw_bishamon", "YOSHI-HASHI & Ishii"),
        w("njpw_zsj", "Zack Sabre Jr.", "Frontman of TMDK", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Submission Technician", "Zack Driver", 78, 81, 98, 86, 89, 36_000L, 90, 15, 87),
        w("njpw_tsuji", "Yota Tsuji", "Gene Blast", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Explosive Reiwa Musketeer", "Gene Blast Spear", 88, 82, 82, 87, 85, 27_000L, 87, 12, 83),
        w("njpw_shingo", "Shingo Takagi", "The Dragon", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Relentless Pumping Bomber", "Last of the Dragon", 93, 81, 87, 84, 86, 32_000L, 92, 16, 91),
        w("njpw_finlay", "David Finlay", "The Rebel", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Bullet Club War Dogs Boss", "Overkill", 88, 77, 83, 83, 82, 27_000L, 64, 14, 85, "njpw_kidd", "Gabe Kidd"),
        w("njpw_kidd", "Gabe Kidd", "War Ready", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Unhinged Strong-Style Madman", "Madness Piledriver", 93, 75, 81, 87, 82, 22_000L, 46, 16, 86, "njpw_finlay", "David Finlay"),
        w("njpw_hiromu", "Hiromu Takahashi", "Ticking Time Bomb", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Eccentric Junior Ace", "Time Bomb II", 80, 95, 84, 90, 85, 25_000L, 89, 19, 88),
        w("njpw_despy", "El Desperado", "Rogue Luchador", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Masked Submission Striker", "Pinche Loco", 82, 87, 88, 85, 82, 22_000L, 88, 13, 84),
        w("njpw_umino", "Shota Umino", "Roughneck", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Next-Generation Ace", "Death Rider", 83, 82, 83, 82, 79, 21_000L, 86, 14, 82),
        w("njpw_evil", "EVIL", "King of Darkness", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "House of Torture Boss", "Everything is EVIL", 85, 68, 76, 82, 78, 22_000L, 72, 10, 80),
        w("njpw_iwatani", "Mayu Iwatani", "Icon of Joshi", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "IWGP Women's Ace", "Dragon Suplex", 77, 94, 87, 85, 85, 25_000L, 93, 18, 89),
        w("njpw_wardogs", "Connors & Moloney", "Drilla & Clark", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Brutal Gaijin Tag", "Full Clip", 88, 84, 78, 79, 76, 18_000L, 62, 12, 94),
        w("njpw_bishamon", "YOSHI-HASHI & Ishii", "CHAOS Warriors", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Hard-Hitting Tag Veterans", "Shoto / Brainbuster", 89, 74, 86, 78, 79, 21_000L, 94, 13, 95, "njpw_goto", "Hirooki Goto")
    )

    fun buildNjpwTitles(): List<Championship> = listOf(
        Championship("njpw_iwgp", "IWGP World Heavyweight Championship", "IWGP World", "WORLD", 91L, "njpw_goto", "Hirooki Goto", 3L),
        Championship("njpw_global", "IWGP Global Heavyweight Championship", "IWGP Global", "MIDCARD", 82L, "njpw_tsuji", "Yota Tsuji", 2L),
        Championship("njpw_womens", "IWGP Women's Championship", "IWGP Women's", "WOMENS", 82L, "njpw_iwatani", "Mayu Iwatani", 7L),
        Championship("njpw_tag", "IWGP Tag Team Championship", "IWGP Tag Team", "TAG", 77L, "njpw_wardogs", "Connors & Moloney", 2L)
    )

    fun buildNjpwFeuds(): List<Feud> = listOf(
        Feud("njpw_f1", "Strong Style vs. TMDK", "njpw_goto", "Hirooki Goto", "njpw_zsj", "Zack Sabre Jr.", 83L, 3L, "HEATED", true),
        Feud("njpw_f2", "Reiwa Fire vs. War Dogs", "njpw_tsuji", "Yota Tsuji", "njpw_kidd", "Gabe Kidd", 85L, 4L, "BLOOD_FEUD", true),
        Feud("njpw_f3", "Dragon vs. Bullet Club", "njpw_shingo", "Shingo Takagi", "njpw_finlay", "David Finlay", 78L, 2L, "WARM", true)
    )

    // --- STARDOM ---
    fun buildStardomRoster(): List<Wrestler> = listOf(
        w("st_kamitani", "Saya Kamitani", "Phenex Queen", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "H.A.T.E. Dark Phoenix", "Star Crusher", 83, 94, 86, 90, 88, 28_000L, 84, 16, 87),
        w("st_tam", "Tam Nakano", "Cosmic Angel", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Emotional Idol Ace", "Violet Screwdriver", 80, 84, 85, 94, 89, 30_000L, 90, 20, 91, "st_poi", "Natsupoi"),
        w("st_slk", "Starlight Kid", "Sky Tiger", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Masked Neo Genesis Ace", "Star Suplex Hold", 76, 95, 88, 91, 86, 26_000L, 91, 14, 90, "st_azm", "AZM"),
        w("st_syuri", "Syuri", "World-Class Striker", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "God's Eye MMA Empress", "Syu-Sekai", 92, 81, 94, 81, 84, 27_000L, 93, 12, 88),
        w("st_maika", "Maika", "The Empress", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "E neXus V Powerhouse", "Michinoku Driver II", 91, 78, 85, 83, 85, 26_000L, 90, 15, 89, "st_mina", "Mina Shirakawa"),
        w("st_mayu", "Mayu Iwatani", "The Icon", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "STARS Forever Leader", "Two-Stage Dragon", 77, 94, 87, 86, 87, 29_000L, 92, 18, 90),
        w("st_poi", "Natsupoi", "High Speed Fairy", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Sparkling Acrobatic Striker", "Fairial Gift", 74, 93, 84, 87, 82, 21_000L, 91, 12, 92, "st_tam", "Tam Nakano"),
        w("st_anou", "Saori Anou", "Absolute Indomitable", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Ice-Cool Suplex Specialist", "Special Pottering", 82, 82, 88, 84, 81, 20_000L, 86, 13, 86),
        w("st_azm", "AZM", "High Speed Bomb", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Hyper-Fast Veteran Prodigy", "Azumi Sushi", 75, 98, 89, 82, 81, 20_000L, 89, 12, 92, "st_slk", "Starlight Kid"),
        w("st_suzu", "Suzu Suzuki", "Hardcore Prodigy", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Fearless Mi Vida Loca Star", "Tequila Shot", 88, 86, 84, 84, 79, 19_000L, 76, 16, 86),
        w("st_mina", "Mina Shirakawa", "Venus", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Charismatic Figure-Four Ace", "Glamorous Driver", 78, 82, 81, 89, 80, 19_000L, 88, 13, 89, "st_maika", "Maika"),
        w("st_seira", "Mei Seira", "Rocket Speed", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "High Speed Champion", "Nagareboshi", 71, 97, 83, 79, 75, 14_000L, 90, 10, 85),
        w("st_winggori", "wing*gori", "Hanan & Saya Iida", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "STARS Young Tag Champs", "Blockbuster / Iida-bashi", 82, 85, 82, 81, 76, 16_000L, 95, 11, 96),
        w("st_tgp", "Tora & Ruaka", "H.A.T.E. Enforcers", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Brutal Heel Brawler Duo", "Swanton / Freezer Bomb", 88, 72, 74, 80, 74, 15_000L, 68, 10, 92)
    )

    fun buildStardomTitles(): List<Championship> = listOf(
        Championship("st_red", "World of Stardom Championship", "World of Stardom", "WORLD", 88L, "st_kamitani", "Saya Kamitani", 3L),
        Championship("st_white", "Wonder of Stardom Championship", "Wonder of Stardom", "WOMENS", 85L, "st_slk", "Starlight Kid", 2L),
        Championship("st_hs", "High Speed Championship", "High Speed", "MIDCARD", 76L, "st_seira", "Mei Seira", 4L),
        Championship("st_tag", "Goddesses of Stardom Championship", "Goddesses Tag", "TAG", 77L, "st_winggori", "wing*gori", 3L)
    )

    fun buildStardomFeuds(): List<Feud> = listOf(
        Feud("st_f1", "Phoenix vs. Cosmic Idol", "st_kamitani", "Saya Kamitani", "st_tam", "Tam Nakano", 88L, 5L, "BLOOD_FEUD", true),
        Feud("st_f2", "Neo Genesis vs. H.A.T.E.", "st_slk", "Starlight Kid", "st_suzu", "Suzu Suzuki", 80L, 3L, "HEATED", true),
        Feud("st_f3", "Powerhouse Clash", "st_syuri", "Syuri", "st_maika", "Maika", 77L, 2L, "WARM", true)
    )

    // --- PRO WRESTLING NOAH ---
    fun buildNoahRoster(): List<Wrestler> = listOf(
        w("noah_naito", "Tetsuya Naito", "El Ingobernable", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "GHC Heavyweight Conqueror", "Destino", 83, 79, 86, 95, 92, 38_000L, 78, 22, 86),
        w("noah_kiyomiya", "Kaito Kiyomiya", "Supernova", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "NOAH Franchise Emerald Ace", "Skywalking Slam", 83, 87, 89, 84, 86, 28_000L, 92, 16, 88),
        w("noah_kenoh", "Kenoh", "Kongoh Spirit", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Fierce Kickboxer Firebrand", "PFS Diving Stomp", 91, 82, 86, 87, 85, 27_000L, 75, 16, 84),
        w("noah_marufuji", "Naomichi Marufuji", "Genius of the Ark", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "NOAH Pioneer Striker", "Shiranui", 82, 83, 91, 86, 85, 29_000L, 94, 15, 89),
        w("noah_mante", "Luis Mante", "GHC National Star", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Lucha-Strong Crossover Ace", "Verdugo", 84, 89, 84, 83, 80, 21_000L, 88, 12, 86),
        w("noah_fujimura", "Kai Fujimura", "Junior Crown", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive Junior Champion", "Falcon Arrow", 76, 92, 84, 80, 77, 16_000L, 90, 12, 85),
        w("noah_ishikawa", "Shuji Ishikawa", "Giant Strong", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Hardcore Heavyweight Giant", "Giant Slam", 94, 64, 78, 81, 79, 20_000L, 91, 14, 85),
        w("noah_morris", "Jack Morris", "Scottish Stallion", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Team 2000X Enforcer", "Tiger Driver", 86, 79, 82, 82, 79, 19_000L, 84, 12, 86),
        w("noah_daga", "Daga", "El Jefe", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Hard-Nosed Mexican Striker", "Diablo Wings", 82, 86, 86, 80, 77, 17_000L, 77, 12, 85),
        w("noah_mirai", "MIRAI", "Soul Striker", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Marigold / GHC Women's Ace", "Miramare Shock", 88, 80, 84, 83, 81, 20_000L, 92, 13, 86),
        w("noah_ratels", "Passionate RATEL'S", "Soya & Iino", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Powerhouse GHC Tag Champs", "Dando / Spear", 92, 74, 78, 84, 79, 20_000L, 90, 14, 95),
        w("noah_t2kx", "Team 2000X", "Masaoka & YO-HEY", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Chaotic Junior Tag Champs", "Superkick / Tornado", 77, 94, 83, 82, 76, 17_000L, 76, 12, 94)
    )

    fun buildNoahTitles(): List<Championship> = listOf(
        Championship("noah_ghc", "GHC Heavyweight Championship", "GHC Heavyweight", "WORLD", 85L, "noah_naito", "Tetsuya Naito", 3L),
        Championship("noah_nat", "GHC National Championship", "GHC National", "MIDCARD", 77L, "noah_mante", "Luis Mante", 2L),
        Championship("noah_womens", "GHC Women's Championship", "GHC Women's", "WOMENS", 76L, "noah_mirai", "MIRAI", 3L),
        Championship("noah_tag", "GHC Tag Team Championship", "GHC Tag Team", "TAG", 76L, "noah_ratels", "Passionate RATEL'S", 4L)
    )

    fun buildNoahFeuds(): List<Feud> = listOf(
        Feud("noah_f1", "Ark Reclamation", "noah_naito", "Tetsuya Naito", "noah_kiyomiya", "Kaito Kiyomiya", 84L, 3L, "HEATED", true),
        Feud("noah_f2", "Team 2000X Invasion", "noah_kenoh", "Kenoh", "noah_morris", "Jack Morris", 78L, 2L, "WARM", true),
        Feud("noah_f3", "Strong Meets Lucha", "noah_mante", "Luis Mante", "noah_daga", "Daga", 75L, 2L, "WARM", true)
    )

    // --- ALL JAPAN PRO WRESTLING (AJPW) ---
    fun buildAjpwRoster(): List<Wrestler> = listOf(
        w("ajpw_miyahara", "Kento Miyahara", "The Best of the Best", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Charismatic Triple Crown Ace", "Shutdown German", 86, 80, 88, 94, 89, 32_000L, 93, 16, 87),
        w("ajpw_aoyagi", "Yuma Aoyagi", "Rockstar", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Flashy King's Road Star", "The Fool", 84, 84, 86, 87, 84, 24_000L, 90, 14, 90),
        w("ajpw_honda", "Ryuki Honda", "New Era Heavyweight", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Brawny Lariat Brawler", "Final Vent", 90, 75, 79, 82, 80, 19_000L, 84, 13, 85),
        w("ajpw_anzai", "Yuma Anzai", "Golden Rookie Ace", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Youngest Triple Crown Phenom", "Gimlet", 83, 83, 87, 86, 84, 23_000L, 94, 12, 86),
        w("ajpw_ashino", "Shotaro Ashino", "Ankle Lock Machine", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive Suplex Specialist", "Ankle Lock", 86, 76, 92, 80, 79, 19_000L, 89, 12, 85),
        w("ajpw_hayato", "Rising HAYATO", "Punk Junior Idol", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Charismatic High-Flyer", "Sid Vicious", 76, 91, 82, 88, 79, 17_000L, 91, 13, 84),
        w("ajpw_tamura", "Dan Tamura", "Junior Heavyweight Tank", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Powerhouse Junior Champ", "Powerbomb", 86, 83, 82, 79, 77, 16_000L, 90, 11, 85),
        w("ajpw_ayabe", "Ren Ayabe", "2-Meter Giant", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Towering King's Road Striker", "Death Roulette", 88, 73, 79, 78, 76, 15_000L, 89, 10, 84),
        w("ajpw_suwama", "Suwama", "Violent Giant", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Grizzled All Japan Icon", "Backdrop Hold", 93, 66, 81, 83, 81, 23_000L, 82, 16, 84),
        w("ajpw_saito", "Saito Brothers", "Jun & Rei Saito", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "Twin Monster Tag Champs", "Doomsday / Saito", 93, 72, 78, 86, 83, 24_000L, 91, 14, 98),
        w("ajpw_musashi", "MUSASHI & Yoshioka", "All Asia Champs", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Crisp Junior Tag Duo", "Niten Ichiryu / Crash", 79, 90, 87, 79, 77, 17_000L, 91, 12, 95)
    )

    fun buildAjpwTitles(): List<Championship> = listOf(
        Championship("ajpw_tc", "Triple Crown Heavyweight Championship", "Triple Crown", "WORLD", 85L, "ajpw_miyahara", "Kento Miyahara", 4L),
        Championship("ajpw_jr", "AJPW World Junior Championship", "World Junior", "MIDCARD", 76L, "ajpw_tamura", "Dan Tamura", 3L),
        Championship("ajpw_tag", "AJPW World Tag Team Championship", "AJPW World Tag", "TAG", 78L, "ajpw_saito", "Saito Brothers", 5L),
        Championship("ajpw_asia", "All Asia Tag Team Championship", "All Asia Tag", "TAG", 74L, "ajpw_musashi", "MUSASHI & Yoshioka", 3L)
    )

    fun buildAjpwFeuds(): List<Feud> = listOf(
        Feud("ajpw_f1", "King's Road Generational War", "ajpw_miyahara", "Kento Miyahara", "ajpw_anzai", "Yuma Anzai", 82L, 3L, "HEATED", true),
        Feud("ajpw_f2", "Giants vs. Executioners", "ajpw_aoyagi", "Yuma Aoyagi", "ajpw_honda", "Ryuki Honda", 77L, 2L, "WARM", true),
        Feud("ajpw_f3", "Twin Monster Domination", "ajpw_suwama", "Suwama", "ajpw_ashino", "Shotaro Ashino", 74L, 2L, "WARM", true)
    )

    // --- DDT PRO-WRESTLING ---
    fun buildDdtRoster(): List<Wrestler> = listOf(
        w("ddt_mao", "MAO", "Mad & Creative", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "KO-D Openweight Maverick", "Iai Kick", 81, 93, 86, 90, 84, 24_000L, 90, 15, 92, "ddt_ueno", "Yuki Ueno"),
        w("ddt_ueno", "Yuki Ueno", "The37KAMIINA Ace", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Athletic Sauna Poster Boy", "WR", 80, 92, 87, 89, 85, 25_000L, 94, 14, 93, "ddt_mao", "MAO"),
        w("ddt_brookes", "Chris Brookes", "Calamari Drunken King", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Towering UK-Japan Hybrid", "Praying Mantis Bomb", 84, 81, 89, 88, 84, 23_000L, 92, 15, 91),
        w("ddt_higuchi", "Kazusada Higuchi", "Sumo Powerhouse", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Unstoppable Chop Machine", "Brain Claw Slam", 94, 70, 83, 84, 82, 22_000L, 95, 13, 86),
        w("ddt_sasaki", "Daisuke Sasaki", "Charisma of Damnation", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Sneaky DAMNATION T.A Boss", "Cross Facelock", 80, 81, 85, 89, 81, 21_000L, 76, 13, 89),
        w("ddt_katsumata", "Shunma Katsumata", "Sauna & Lego King", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "DDT Extreme Deathmatch Ace", "Totonoe Splash", 82, 86, 77, 86, 78, 17_000L, 93, 18, 90),
        w("ddt_endo", "Tetsuya Endo", "Burning Sky", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Picture-Perfect Shooting Star", "Burning Star Press", 81, 94, 86, 82, 81, 21_000L, 88, 14, 86),
        w("ddt_hirata", "Kazuki Hirata", "Tokyo GO!", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Sunglasses Dance Phenomenon", "Miracle One-Shot", 68, 79, 75, 95, 80, 15_000L, 96, 10, 87),
        w("ddt_saki", "Saki Akai", "Beauty & Strikes", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Model-Turned Kick Specialist", "Quetzalcoatl", 80, 82, 81, 87, 79, 17_000L, 91, 10, 86),
        w("ddt_paleyouth", "paleyouth", "Masada & Koroku", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "KO-D Tag Team Champions", "Triangle / Falcon", 80, 86, 84, 80, 76, 16_000L, 92, 12, 95)
    )

    fun buildDdtTitles(): List<Championship> = listOf(
        Championship("ddt_kod", "KO-D Openweight Championship", "KO-D Openweight", "WORLD", 82L, "ddt_mao", "MAO", 3L),
        Championship("ddt_ext", "DDT Extreme Championship", "DDT Extreme", "MIDCARD", 75L, "ddt_katsumata", "Shunma Katsumata", 4L),
        Championship("ddt_iron", "Ironman Heavymetalweight Title", "Ironman Title", "MIDCARD", 72L, "ddt_hirata", "Kazuki Hirata", 12L),
        Championship("ddt_tag", "KO-D Tag Team Championship", "KO-D Tag Team", "TAG", 76L, "ddt_paleyouth", "paleyouth", 3L)
    )

    fun buildDdtFeuds(): List<Feud> = listOf(
        Feud("ddt_f1", "Sauna Boys Civil Clash", "ddt_mao", "MAO", "ddt_ueno", "Yuki Ueno", 81L, 3L, "HEATED", true),
        Feud("ddt_f2", "Damnation vs. Calamari", "ddt_brookes", "Chris Brookes", "ddt_sasaki", "Daisuke Sasaki", 79L, 4L, "HEATED", true),
        Feud("ddt_f3", "Sumo Force vs. Burning Sky", "ddt_higuchi", "Kazusada Higuchi", "ddt_endo", "Tetsuya Endo", 75L, 2L, "WARM", true)
    )

    // --- DRAGONGATE ---
    fun buildDragongateRoster(): List<Wrestler> = listOf(
        w("dg_kato", "Yoshiki Kato", "Dream Gate Giant", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Explosive New-Gen Champion", "Cadillac", 90, 83, 84, 85, 84, 24_000L, 86, 14, 85),
        w("dg_shun", "Shun Skywalker", "Masked Psychopath", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Z-Brats Mastermind", "SSW", 84, 92, 87, 90, 86, 26_000L, 68, 15, 86),
        w("dg_yamato", "YAMATO", "Omnipotent Ace", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "PARADOX Veteran Ace", "Galleria", 83, 85, 92, 89, 86, 27_000L, 90, 14, 91),
        w("dg_yoshioka", "Yuki Yoshioka", "Frog Splash Prince", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "D'Courage High-Flying Ace", "Frog Splash", 79, 95, 86, 84, 83, 21_000L, 92, 13, 88),
        w("dg_kikuta", "Madoka Kikuta", "Rolling Hip Master", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Hard-Hitting Lariat Star", "Rolling Lariat", 91, 82, 83, 83, 82, 20_000L, 90, 12, 87),
        w("dg_minoura", "Kota Minoura", "Gold Class Villain", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Cold Golden Striker", "Golden Rose", 85, 84, 85, 84, 80, 19_000L, 84, 12, 85),
        w("dg_benk", "Ben-K", "Spear Tank", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive Powerhouse", "Ben-K Bomb", 92, 79, 81, 84, 80, 19_000L, 91, 13, 86),
        w("dg_homare", "Homare", "Brave Gate Prodigy", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Fearless Young Flyer", "High-Angle Rana", 73, 96, 82, 80, 75, 14_000L, 88, 11, 85),
        w("dg_dragonkid", "Dragon Kid", "Master of the Hurricanrana", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Timeless Lucharesu Icon", "Bible", 72, 95, 88, 86, 82, 20_000L, 95, 12, 91),
        w("dg_paradox", "KAGETORA & Susumu", "PARADOX Twin Gate", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Twin Gate Veteran Champs", "Jumbo No Kachi", 84, 86, 90, 81, 79, 19_000L, 94, 12, 97)
    )

    fun buildDragongateTitles(): List<Championship> = listOf(
        Championship("dg_dream", "Open the Dream Gate Championship", "Dream Gate", "WORLD", 83L, "dg_kato", "Yoshiki Kato", 3L),
        Championship("dg_brave", "Open the Brave Gate Championship", "Brave Gate", "MIDCARD", 76L, "dg_homare", "Homare", 2L),
        Championship("dg_twin", "Open the Twin Gate Championship", "Twin Gate", "TAG", 78L, "dg_paradox", "KAGETORA & Susumu", 4L)
    )

    fun buildDragongateFeuds(): List<Feud> = listOf(
        Feud("dg_f1", "New Era vs. PARADOX", "dg_kato", "Yoshiki Kato", "dg_yamato", "YAMATO", 82L, 3L, "HEATED", true),
        Feud("dg_f2", "Z-Brats Mind Games", "dg_shun", "Shun Skywalker", "dg_yoshioka", "Yuki Yoshioka", 84L, 4L, "BLOOD_FEUD", true),
        Feud("dg_f3", "Gold vs. Rolling Lariat", "dg_kikuta", "Madoka Kikuta", "dg_minoura", "Kota Minoura", 76L, 2L, "WARM", true)
    )

    // --- TJPW ---
    fun buildTjpwRoster(): List<Wrestler> = listOf(
        w("tjpw_shoko", "Shoko Nakajima", "Big Kaiju", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Three-Time Princess Ace", "Northern Lights", 77, 94, 89, 89, 86, 22_000L, 94, 13, 91),
        w("tjpw_mizuki", "Mizuki", "Popping Sugar Rabbit", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Whirling Candy Superstar", "Cutie Special", 75, 95, 86, 91, 87, 23_000L, 93, 14, 92, "tjpw_miu", "Miu Watanabe"),
        w("tjpw_miu", "Miu Watanabe", "Muscle Idol", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Giant Swing Powerhouse", "Teardrop", 90, 81, 82, 89, 85, 21_000L, 95, 13, 91, "tjpw_mizuki", "Mizuki"),
        w("tjpw_rika", "Rika Tatsumi", "White Dragon", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Unhinged Hip-Attack Ace", "White Dragon Sleeper", 81, 84, 85, 90, 82, 19_000L, 88, 12, 88),
        w("tjpw_ito", "Maki Itoh", "Cutest in the World", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Charismatic Idol Brawler", "Itoh Punish", 78, 77, 79, 95, 84, 19_000L, 85, 12, 87),
        w("tjpw_zara", "Zara Zakher", "International Princess", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "American Joshi Invader", "Control Alt Delete", 82, 85, 84, 83, 78, 16_000L, 86, 11, 84),
        w("tjpw_suzume", "Suzume", "The Hornet", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "High-Speed Masked Bee", "Ring a Bell", 73, 94, 84, 84, 79, 15_000L, 93, 11, 93, "tjpw_arisu", "Arisu Endo"),
        w("tjpw_arisu", "Arisu Endo", "Daisy Monkey Flyer", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Spirited Camel Clutch Star", "Camel Clutch", 74, 91, 83, 83, 77, 14_000L, 94, 11, 93, "tjpw_suzume", "Suzume"),
        w("tjpw_kamiyu", "Yuki Kamifuku", "Model Height Icon", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Big-Boot Tall Diva", "Famouser", 79, 77, 76, 89, 78, 15_000L, 90, 10, 86),
        w("tjpw_prism", "Prism Greed", "Kazashiro & Aino", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Princess Tag Champions", "Venus DDT / Spinebuster", 84, 84, 81, 82, 76, 15_000L, 94, 11, 95)
    )

    fun buildTjpwTitles(): List<Championship> = listOf(
        Championship("tjpw_pop", "Princess of Princess Championship", "Princess Title", "WORLD", 80L, "tjpw_shoko", "Shoko Nakajima", 3L),
        Championship("tjpw_intl", "International Princess Championship", "Intl Princess", "MIDCARD", 75L, "tjpw_zara", "Zara Zakher", 2L),
        Championship("tjpw_tag", "Princess Tag Team Championship", "Princess Tag", "TAG", 74L, "tjpw_prism", "Prism Greed", 3L)
    )

    fun buildTjpwFeuds(): List<Feud> = listOf(
        Feud("tjpw_f1", "Kaiju vs. Sugar Rabbit", "tjpw_shoko", "Shoko Nakajima", "tjpw_mizuki", "Mizuki", 82L, 3L, "HEATED", true),
        Feud("tjpw_f2", "Muscle vs. International", "tjpw_miu", "Miu Watanabe", "tjpw_zara", "Zara Zakher", 77L, 2L, "WARM", true),
        Feud("tjpw_f3", "Cute Chaos vs. Dragon", "tjpw_ito", "Maki Itoh", "tjpw_rika", "Rika Tatsumi", 79L, 3L, "HEATED", true)
    )
}
