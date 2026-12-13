package com.example.data

import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.PushLevel
import com.example.model.Wrestler

/**
 * International independent & freelance stars verified via Cagematch.net with 50+ career matches
 * across UK/Ireland/Europe (OTT, ICW, TNT, BODYSLAM, RevPro, wXw), Japan freelancers (GLEAT,
 * BJW, FREEDOMS, ZERO1, 2AW, Ganbare), Australia (MCW, EPW, PWA), and Mexico Lucha Indies (IWRG, Crash, DTU).
 */
internal object IndieFreeAgentsGlobal {

    private fun fa(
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
        temperament: Int = 88,
        fatigue: Int = 12,
        tagChemistry: Int = 85,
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
        status = "FREE_AGENT",
        temperament = temperament,
        fatigue = fatigue,
        tagChemistry = tagChemistry,
        tagPartnerId = tagPartnerId,
        tagPartnerName = tagPartnerName
    )

    fun build(): List<Wrestler> = listOf(
        // UK, Ireland & Continental Europe Active Independents
        fa("fa_oku", "Michael Oku", "The OJMO", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "RevPro British Ace", "Half Crab", 77, 90, 88, 85, 78, 15_000L, 92, 13, 87),
        fa("fa_caranoir", "Cara Noir", "Black Swan", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Theatrical UK Indie Icon", "Blackout Sleeper", 81, 84, 87, 87, 75, 13_000L, 90, 12, 83),
        fa("fa_tischer", "Axel Tischer", "Axeman", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "European Touring Veteran", "Death Valley Bomb", 88, 76, 86, 82, 76, 13_000L, 92, 12, 92, "fa_bigdamo", "Big Damo"),
        fa("fa_bigdamo", "Big Damo", "Beast of Belfast", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "OTT World Champion & SAnitY", "Ulster Plantation", 93, 68, 79, 84, 78, 15_000L, 93, 13, 92, "fa_tischer", "Axel Tischer"),
        fa("fa_csterling", "Charlie Sterling", "The Whole Shebang", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "OTT & UK Heavyweight Vet", "Sterling Slam", 85, 76, 82, 83, 73, 11_000L, 88, 11, 84),
        fa("fa_santos", "Goldenboy Santos", "OTT European Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Irish High-Flying Contender", "Golden 450", 75, 91, 82, 83, 73, 10_500L, 91, 11, 85),
        fa("fa_dlynch", "Daragh Lynch", "OTT Irish Heavyweight", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Irish Heavyweight Champion", "Lynch Pin", 83, 77, 80, 80, 71, 9_500L, 90, 10, 84),
        fa("fa_mayfairs", "Tate Mayfairs", "TNT Undisputed Champ", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Cocky British Indie Champion", "Mayfair Drop", 79, 84, 83, 85, 74, 11_000L, 84, 12, 84),
        fa("fa_thelwell", "Tom Thelwell", "TNT Ultra X Champ", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Liverpool Aerial Flyer", "Shooting Star", 73, 93, 81, 80, 71, 9_500L, 91, 11, 85),
        fa("fa_critchy", "Critchy", "TNT IGNition Champ", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Scouse Hard-Hitting Striker", "Critchy Cutter", 81, 82, 80, 81, 71, 9_000L, 90, 11, 84),
        fa("fa_robbiex", "Robbie X", "British X-Factor", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "UK & NJPW Super Junior Star", "X-Clamation", 74, 95, 84, 81, 76, 13_500L, 92, 12, 87),
        fa("fa_rkj", "Ricky Knight Jr.", "RKJ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "British Heavyweight Powerhouse", "Shellshock", 87, 83, 83, 82, 75, 12_500L, 89, 13, 86),
        fa("fa_joelando", "Joe Lando", "British Gravity Star", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Creative UK Rope-Runner", "Lando Driver", 71, 95, 80, 81, 72, 9_500L, 92, 12, 86),
        fa("fa_leoncage", "Leon Cage", "British Cruiserweight", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Young UK Technical Flyer", "Cage Cutter", 73, 92, 84, 79, 71, 9_000L, 93, 11, 85),
        fa("fa_dannyblack", "Danny Black", "CPF High-Flyer", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "South London Aerial Ace", "Double Rotation", 73, 94, 82, 79, 71, 9_200L, 92, 11, 92),
        fa("fa_mayhew", "Maverick Mayhew", "UK Technical Vet", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Smooth British Technician", "Mayhew Clutch", 77, 85, 86, 80, 71, 9_500L, 90, 10, 85),
        fa("fa_arcade", "Arcade Violence", "Turnbull & Lawless", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "ICW World Tag Champions", "1UP Drop", 81, 86, 80, 84, 73, 10_500L, 91, 11, 96),
        fa("fa_makaveli", "Makaveli", "Smyth, Corvin & Black", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "OTT Tag Team Champions", "Belfast Drop", 87, 75, 80, 82, 73, 10_500L, 87, 11, 95),
        fa("fa_acttwo", "Act Two", "Harland & Knudsen", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "TNT Tag Team Champions", "Curtain Call", 82, 80, 82, 81, 71, 9_500L, 90, 10, 95),
        fa("fa_randers", "RandersPagne", "Adonis & Xander", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "BODYSLAM Danish Tag Champs", "Champagne Superkick", 78, 84, 80, 85, 71, 9_200L, 89, 10, 94),

        // Japan Men's Freelancers (GLEAT, BJW, FREEDOMS, ZERO1, 2AW, Ganbare, Michinoku)
        fa("fa_suzuki", "Minoru Suzuki", "Murder Grandpa", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Japanese Freelance Legend", "Gotch Piledriver", 95, 65, 93, 91, 84, 22_000L, 80, 16, 84),
        fa("fa_nakajima", "Katsuhiko Nakajima", "Strong Style Genius", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "ZERO1 World Heavyweight Champ", "Northern Lights Bomb", 94, 80, 91, 83, 82, 21_000L, 72, 13, 84),
        fa("fa_lindaman", "El Lindaman", "GLEAT Strongheart", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive German Suplex Ace", "Tiger Suplex", 82, 89, 87, 86, 78, 15_000L, 92, 12, 88),
        fa("fa_daichi", "Daichi Hashimoto", "BJW Strong Ace", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Hard-Kicking Puroresu Star", "Shining Wizard", 89, 77, 85, 81, 76, 14_000L, 91, 13, 87),
        fa("fa_irie", "Shigehiro Irie", "Beast Bomber", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Global Freelance Cannonball", "Beast Bomber", 91, 78, 79, 83, 76, 13_000L, 93, 14, 86),
        fa("fa_ninjamack", "Ninja Mack", "Masked Flip God", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Global Indie & NOAH Daredevil", "Ninja Bomb", 72, 97, 81, 86, 78, 14_500L, 91, 14, 87),
        fa("fa_thirata", "Tomoya Hirata", "King of FREEDOM", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "FREEDOMS World Champion", "German Suplex", 88, 76, 80, 81, 74, 12_000L, 91, 18, 86),
        fa("fa_tsugiura", "Toru Sugiura", "FREEDOMS & BJW Ace", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Deathmatch & Tag Champion", "Right Elbow", 89, 77, 81, 82, 74, 12_500L, 92, 17, 92),
        fa("fa_ysusumu", "Yuya Susumu", "Technical Junior Ace", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "FREEDOMS Jr & Ganbare Tag", "Front Crash", 76, 86, 89, 79, 73, 11_500L, 92, 12, 90),
        fa("fa_akobayashi", "Abdullah Kobayashi", "BJW Deathmatch Icon", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "BJW Death Match Heavy Champ", "Bakachinga Elbow", 92, 62, 72, 87, 76, 13_500L, 93, 19, 85),
        fa("fa_kyoshida", "Kazumasa Yoshida", "BJW Strong World Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Next-Gen Big Japan Power", "Tombstone Piledriver", 90, 74, 82, 80, 73, 11_500L, 92, 12, 86),
        fa("fa_skitamura", "Shoki Kitamura", "BJW & ZERO1 Junior", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "BJW Junior Heavyweight Champ", "Shindo", 76, 89, 84, 79, 72, 10_500L, 92, 12, 85),
        fa("fa_akotoge", "Atsushi Kotoge", "GLEAT G-REX Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Heart-and-Soul Junior Ace", "Kill Switch", 78, 88, 85, 83, 76, 13_500L, 94, 12, 88),
        fa("fa_rkawakami", "Ryuichi Kawakami", "GLEAT G-RUSH Champ", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Brutal Strong-Style Lariat", "Hurricane Driver", 90, 73, 81, 82, 74, 12_000L, 86, 12, 86),
        fa("fa_tito", "Takanori Ito", "GLEAT UWF Champion", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Shoot-Style Strike Specialist", "German Suplex", 88, 79, 89, 79, 73, 11_500L, 91, 11, 85),
        fa("fa_daimonji", "So Daimonji", "Black Generation Giant", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "GLEAT G-INFINITY Powerhouse", "Black Rain", 91, 75, 79, 81, 73, 11_500L, 88, 12, 93, "fa_swatanabe", "Soma Watanabe"),
        fa("fa_swatanabe", "Soma Watanabe", "GLEAT High-Flyer", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "GLEAT G-INFINITY Tag Champ", "Firebird Splash", 73, 93, 82, 80, 72, 10_500L, 91, 12, 93, "fa_daimonji", "So Daimonji"),
        fa("fa_hayabusa", "Hayabusa", "Resurrected Phoenix", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "ZERO1 Tag & Aerial Icon", "Phoenix Splash", 77, 92, 83, 87, 77, 14_000L, 92, 12, 92, "fa_kdoi", "Koji Doi"),
        fa("fa_kdoi", "Koji Doi", "ZERO1 Heavyweight Tank", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "NWA Intercontinental Tag Champ", "Murderer Lariat", 91, 71, 80, 81, 74, 12_000L, 89, 12, 92, "fa_hayabusa", "Hayabusa"),
        fa("fa_ndoi", "Naruki Doi", "Muscular Speed", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "ZERO1 Tag & Puroresu Star", "Bakatare Sliding Kick", 82, 88, 88, 86, 78, 15_000L, 92, 12, 91),
        fa("fa_tbaba", "Takumi Baba", "ZERO1 Junior Ace", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Two-Time ZERO1 Jr Champ", "BB Bomb", 75, 89, 84, 79, 71, 10_000L, 92, 11, 85),
        fa("fa_jmatsunaga", "Junya Matsunaga", "ZERO1 Rising Star", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Former ZERO1 World Champ", "Beesting", 85, 81, 83, 80, 73, 11_000L, 92, 12, 86),
        fa("fa_ttakizawa", "Taishi Takizawa", "2AW Openweight Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Three-Time 2AW Champion", "Takabisha", 87, 79, 83, 81, 74, 12_000L, 92, 12, 86),
        fa("fa_ayoshida", "Ayato Yoshida", "2AW Double Ace", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "2AW Openweight & Tag Star", "Backdrop Suplex", 86, 80, 86, 81, 75, 12_500L, 93, 12, 91, "fa_kmashimo", "Kengo Mashimo"),
        fa("fa_kmashimo", "Kengo Mashimo", "Chiba Strike Boss", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "2AW Veteran Submission Ace", "Mudo", 88, 72, 91, 81, 74, 12_500L, 92, 11, 91, "fa_ayoshida", "Ayato Yoshida"),
        fa("fa_mwatase", "Mizuki Watase", "Spirit of Ganbare Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Passionate Ganbare Ace", "Backdrop", 84, 80, 82, 84, 73, 11_000L, 93, 12, 85),
        fa("fa_mmochizuki", "Masaaki Mochizuki", "Ironman of Kicks", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Timeless Striker Legend", "Saikyo High Kick", 87, 81, 89, 83, 77, 14_500L, 95, 11, 90),

        // Australia & New Zealand Indies (PWA, MCW, EPW)
        fa("fa_kiedis", "Will Kiedis", "PWA Australia Champ", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Sydney Indie Main Eventer", "Kiedis Cutter", 79, 86, 82, 82, 72, 10_000L, 88, 11, 84),
        fa("fa_south", "Ricky South", "Aussie Heavyweight", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Australian Indie Standout", "Southern Lariat", 86, 78, 81, 81, 73, 10_500L, 91, 11, 85),
        fa("fa_abrooks", "Adam Brooks", "Loose Ledge", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "MCW Intercommonwealth Star", "Swanton Bomb", 79, 87, 83, 85, 74, 11_500L, 89, 11, 86),
        fa("fa_mpitt", "Marcius Pitt", "EPW Heavyweight Ace", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Perth Veteran Powerhouse", "Pitt Slam", 87, 74, 81, 81, 71, 9_500L, 90, 10, 84),
        fa("fa_jhartness", "James Hartness", "EPW Heavyweight Champ", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Western Australia Rising Star", "Hartness Driver", 83, 81, 80, 80, 71, 9_200L, 91, 10, 84),
        fa("fa_waterrapids", "Water Rapids", "Waterman & Rapid", Disposition.FACE, PushLevel.OPENER, DivisionType.TAG, "MCW World Tag Champions", "Tidal Wave", 80, 87, 82, 81, 72, 10_000L, 92, 11, 95),

        // Mexico Independent Lucha (IWRG, The Crash, DTU)
        fa("fa_arez", "Arez", "Master of Strange Style", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Creative Mexican Indie Flyer", "Arez Driver", 76, 94, 84, 82, 75, 11_500L, 88, 13, 86),
        fa("fa_aramis", "Aramís", "Air Luchador", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Independent Lucha Flyer", "Desnucadora", 73, 95, 82, 79, 73, 10_500L, 91, 12, 86),
        fa("fa_latigo", "Látigo", "Los Vipers Whip", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Aggressive Mexican Indie Heel", "Látigo Driver", 80, 88, 83, 81, 74, 11_000L, 86, 12, 87),
        fa("fa_dmtazul", "DMT Azul", "Diamante Azul", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "IWRG Intercontinental Champ", "Suplex Alemán", 90, 76, 83, 84, 78, 15_000L, 80, 12, 84),
        fa("fa_flamita", "Flamita", "El Fuego del Ring", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "IWRG Middleweight Champion", "Flamita Driver", 75, 95, 84, 81, 75, 12_000L, 86, 13, 88),
        fa("fa_toxin", "Toxin", "Black Generation Lucha", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Aggressive Mexican Flyer", "Toxin Driver", 80, 91, 82, 82, 74, 11_500L, 87, 13, 88),
        fa("fa_cerebro", "Cerebro Negro", "El Maestro Rudo", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "IWRG Mexico Technical Vet", "Cerebro Driver", 82, 76, 89, 81, 72, 10_000L, 90, 11, 85),
        fa("fa_texano", "El Texano Jr.", "El Vaquero", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "The Crash Tag Heavyweight", "Sitout Powerbomb", 88, 76, 82, 84, 76, 13_500L, 86, 12, 91, "fa_supernova", "Super Nova"),
        fa("fa_supernova", "Super Nova", "Misionero Aéreo", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "The Crash Tag Champion", "Nova Splash", 78, 89, 81, 80, 72, 10_500L, 88, 12, 91, "fa_texano", "El Texano Jr."),
        fa("fa_jungla", "Hermanos de la Jungla", "Aero & Fight Panther", Disposition.FACE, PushLevel.OPENER, DivisionType.TAG, "DTU High-Flying Tag Bros", "Panther Frog Splash", 78, 93, 80, 82, 72, 10_000L, 91, 13, 96)
    )
}
