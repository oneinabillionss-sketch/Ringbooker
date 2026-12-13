package com.example.data

import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.PushLevel
import com.example.model.Wrestler

/**
 * Active Women's independent & freelance wrestlers verified via Cagematch.net with 50+ career
 * matches spanning US/Canada indies, UK/Europe, Australia, Mexico, and Joshi freelance circuits.
 */
internal object IndieFreeAgentsWomens {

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
        temperament: Int = 90,
        fatigue: Int = 11,
        tagChemistry: Int = 86,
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
        // Marquee Global Joshi & Women's Free Agents
        fa("fa_sareee", "Sareee", "The Sun God", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Freelance Strong-Style Ace", "Wrist-Clutch Uranage", 93, 83, 91, 88, 86, 26_000L, 92, 15, 92, "fa_iroha", "Takumi Iroha"),
        fa("fa_iroha", "Takumi Iroha", "Marvelous Running Three", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Marvelous Joshi Striker Ace", "Running Three", 90, 84, 88, 85, 83, 21_000L, 94, 14, 92, "fa_sareee", "Sareee"),
        fa("fa_utami", "Utami Hayashishita", "The Red Queen", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Powerhouse Joshi Megastar", "Hijack Bomb", 91, 79, 87, 87, 85, 24_000L, 91, 14, 88),
        fa("fa_hashimoto", "Chihiro Hashimoto", "Sendai Girls World Ace", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Olympic-Caliber Joshi Hoss", "Albright Suplex", 95, 76, 91, 84, 83, 20_000L, 94, 13, 89),
        fa("fa_miyu", "Miyu Yamashita", "Pink Striker", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "TJPW & Global Knockout Ace", "Skull Kick", 91, 82, 86, 83, 81, 17_000L, 91, 14, 88),
        fa("fa_hazuki", "Hazuki", "Wild Heart", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "SPARK Joshi World Champion", "Hazukistral", 83, 91, 86, 84, 80, 18_000L, 89, 13, 88),
        fa("fa_aono", "Miku Aono", "Blue Fire", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Marigold World Title Contender", "Double Arm Suplex", 84, 82, 85, 83, 79, 16_000L, 92, 13, 86),
        fa("fa_msakurai", "Mai Sakurai", "Noble Lady", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Marigold United National Vet", "My Panacea", 79, 81, 80, 84, 76, 13_500L, 88, 11, 85),
        fa("fa_vyuzuki", "Victoria Yuzuki", "Golden Rising Star", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Marigold Technical Flyer", "Rolling Suplex", 76, 87, 84, 82, 75, 13_000L, 93, 12, 85),
        fa("fa_iwata", "Mika Iwata", "Red Energy Striker", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Sendai Girls Kick Specialist", "Raion", 87, 84, 85, 82, 78, 15_000L, 92, 13, 95, "fa_takase", "Miyuki Takase"),
        fa("fa_takase", "Miyuki Takase", "Red Energy Powerhouse", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Joshi Freelance Workhorse", "Rolling Stone", 85, 81, 84, 84, 77, 14_000L, 93, 13, 95, "fa_iwata", "Mika Iwata"),
        fa("fa_hiroyo", "Hiroyo Matsumoto", "Lady Destroyer", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "OZ Academy Openweight Champ", "Rock Drop", 92, 74, 85, 84, 79, 16_000L, 94, 13, 89),
        fa("fa_aniki", "Ryo Mizunami", "Aniki", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Heavy-Chopping Crowd Hero", "Hot Limit", 90, 76, 83, 90, 79, 16_000L, 95, 15, 89),
        fa("fa_kakeru", "Kakeru", "OZ Pioneer Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Fast-Paced Joshi Freelancer", "Kakeru Driver", 77, 87, 83, 81, 74, 11_500L, 92, 12, 85),
        fa("fa_umesaki", "Haruka Umesaki", "Regina Di WAVE", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Diana & WAVE Tournament Ace", "La Magistral", 78, 89, 87, 84, 78, 15_000L, 93, 12, 88),
        fa("fa_cohaku", "Cohaku", "WAVE Tag Champion", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Crisp Technical Joshi Flyer", "Double Stomp", 76, 87, 85, 80, 73, 11_000L, 92, 11, 93, "fa_hanazono", "Momoka Hanazono"),
        fa("fa_hanazono", "Momoka Hanazono", "Osaka Sparkplug", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Charismatic WAVE Tag Champ", "Diving Knee", 74, 86, 81, 87, 74, 11_000L, 94, 11, 93, "fa_cohaku", "Cohaku"),
        fa("fa_suruga", "Mei Suruga", "Apple Goblin", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "ChocoPro & DPW World Star", "Lucifer", 73, 91, 88, 88, 79, 14_000L, 95, 11, 91),
        fa("fa_obihiro", "Sayaka Obihiro", "ChocoPro Tag Vet", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Asia Dream Tag Champion", "Obihiro Magic", 74, 81, 80, 84, 72, 9_500L, 95, 10, 88),
        fa("fa_momono", "Mio Momono", "Marvelous Sparkplug", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Hyper-Fast Joshi Workhorse", "JK Bomb", 78, 94, 86, 85, 78, 14_000L, 93, 13, 90),
        fa("fa_veny", "VENY", "ASUKA Freelancer", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Explosive Moonsault Phenom", "Moonsault Press", 83, 92, 84, 86, 78, 14_500L, 90, 12, 86),
        fa("fa_rina", "Rina Yamashita", "Deathmatch Amazon", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "GCW & Japan Hardcore Star", "Splash Mountain", 90, 77, 79, 83, 77, 13_000L, 88, 18, 84),
        fa("fa_umino", "Tsukina Umino", "Ice Ribbon Ace", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Former ICExInfinity Champion", "Umino Suplex", 79, 83, 82, 81, 73, 11_000L, 92, 11, 86),
        fa("fa_yanagawa", "Sumika Yanagawa", "JTO & Ice Ribbon Star", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "High-Kick Technical Joshi", "Yanagawa Kick", 81, 84, 84, 80, 73, 11_000L, 92, 11, 87),
        fa("fa_matsushita", "Kaho Matsushita", "Ice Ribbon Ribbon Tag", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Triangle & Tag Champion", "Falcon Arrow", 79, 83, 81, 79, 71, 9_500L, 92, 10, 86),

        // North American & Global Marquee Women's Free Agents
        fa("fa_kairi", "Kairi Sane", "Pirate Princess", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Joshi & Global Elbow Ace", "Insane Elbow", 79, 88, 87, 90, 85, 25_000L, 94, 13, 90),
        fa("fa_dakota", "Dakota Kai", "Captain of Team Kick", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Sharp-Kicking Kiwi Tactician", "GTK", 78, 85, 85, 84, 81, 20_000L, 92, 11, 88),
        fa("fa_shayna", "Shayna Baszler", "Queen of Spades", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "MMA Submission Killer", "Kirifuda Clutch", 91, 71, 91, 81, 81, 22_000L, 88, 11, 86),
        fa("fa_elayna", "Elayna Black", "Generation of Jade", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Rebellious Indie Breakout", "Jaded DDT", 74, 83, 79, 87, 77, 15_000L, 86, 11, 83),
        fa("fa_priscilla", "Priscilla Kelly", "Hell's Favorite", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Gothic Indie Brawler", "Trapping Suplex", 79, 81, 81, 86, 77, 15_000L, 87, 11, 85),
        fa("fa_scarlett", "Scarlett Bordeaux", "Smoke Show", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "Charismatic Dark Temptress", "Scarlett Driver", 74, 77, 75, 89, 76, 13_500L, 88, 9, 84),
        fa("fa_stephdelander", "Steph De Lander", "Deathmatch Queen", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "GCW & Aussie Heavyweight", "Chokeslam", 89, 73, 76, 85, 76, 14_500L, 87, 13, 88),
        fa("fa_kelly", "Killer Kelly", "Portuguese Assassin", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Sadistic Submission Brawler", "Killer Clutch", 84, 78, 85, 82, 75, 13_000L, 85, 11, 86),
        fa("fa_shazza", "Shazza McKenzie", "Freelance Legacy Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Aussie-US Indie Veteran", "Shazza Driver", 78, 81, 83, 83, 74, 10_500L, 92, 11, 85),
        fa("fa_johnnie", "Johnnie Robbie", "West Coast Women's Ace", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "West Coast Pro Champion", "Package Slam", 80, 82, 81, 80, 72, 9_500L, 90, 10, 84),
        fa("fa_forza", "Gabby Forza", "Limitless World Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Intergender Power Striker", "Forza Driver", 86, 77, 79, 81, 72, 9_500L, 91, 11, 83),
        fa("fa_vertvixen", "VertVixen", "Texas Indie Queen", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Inspire & TJPW Tourer", "Knee Trigger", 78, 85, 80, 82, 72, 9_500L, 91, 10, 85),
        fa("fa_hyan", "Hyan", "Lone Star Heart", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Crisp Texas Indie Veteran", "Beauty Sleep", 80, 81, 82, 81, 73, 10_000L, 92, 11, 86),
        fa("fa_lufisto", "LuFisto", "First Lady of Hardcore", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Canadian Hardcore Legend", "Burning Hammer", 91, 70, 80, 85, 76, 11_500L, 90, 14, 86),
        fa("fa_matthews", "Nicole Matthews", "Canadian Ninja", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Technical Pacific NW Vet", "Vancouver Maneuver", 81, 78, 88, 83, 74, 10_500L, 91, 10, 88),
        fa("fa_kalexa", "Kylie Alexa", "Wrestling Open Champ", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Wrestling Open Women's Ace", "Alexa Cutter", 75, 84, 80, 82, 71, 9_000L, 92, 10, 84),
        fa("fa_kristara", "Kristara", "IWS & C4 Champion", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Canadian Two-Promotion Champ", "Kristara Bomb", 84, 80, 81, 82, 73, 10_000L, 91, 11, 84),
        fa("fa_tnieves", "Tiffany Nieves", "NWA World Women's", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "NWA Women's Heavyweight Star", "Nieves Slam", 82, 79, 80, 84, 74, 11_000L, 88, 10, 83),
        fa("fa_lfeist", "Leela Feist", "OVW Women's Ace", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "OVW Championship Contender", "Feist Stunner", 78, 81, 79, 81, 71, 9_000L, 91, 10, 83),
        fa("fa_dsheik", "Dark Sheik", "Hoodslam Icon", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Hoodslam Golden Gig Vet", "Pedigree", 81, 78, 80, 88, 74, 10_500L, 92, 11, 85),
        fa("fa_vipress", "Vipress", "The Venomous One", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "West Coast & Hoodslam Vet", "Venom Strike", 79, 82, 81, 82, 71, 9_000L, 89, 10, 84),
        fa("fa_cking", "Charity King", "New Texas Women's", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "New Texas Pro Women's Champ", "King's Crown", 78, 83, 79, 82, 71, 9_000L, 91, 10, 84),

        // UK, Ireland, Europe, Australia & Lucha Women's Independents
        fa("fa_mgrace", "Myla Grace", "OTT Women's Champion", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Irish High-Energy Striker", "Shining Wizard", 76, 87, 81, 83, 75, 11_000L, 91, 10, 84),
        fa("fa_martina", "Session Moth Martina", "TNT Extreme Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Cult Irish Party Brawler", "Jagerbomb", 81, 77, 76, 92, 76, 11_500L, 94, 13, 86),
        fa("fa_jburke", "Journey Burke", "ICW Women's Champ", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "Scottish Indie Powerhouse", "Burke Driver", 82, 78, 80, 81, 71, 9_200L, 88, 10, 83),
        fa("fa_ejayne", "Emersyn Jayne", "Caledonian Crusher", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Scottish Intergender Star", "Package Piledriver", 86, 79, 82, 82, 74, 11_000L, 89, 12, 84),
        fa("fa_avaughan", "Anita Vaughan", "Hyperactive Striker", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Sendai Girls & wXw Tag Champ", "Emerald Cutter", 82, 84, 84, 82, 76, 12_500L, 91, 11, 94, "fa_sreed", "Safire Reed"),
        fa("fa_sreed", "Safire Reed", "Hyperactive Flyer", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Sendai Girls Tag Champ / UK", "Shooting Star", 75, 90, 83, 81, 73, 11_000L, 92, 11, 94, "fa_avaughan", "Anita Vaughan"),
        fa("fa_laustin", "Lana Austin", "LALLIE Tag Star", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "TNT Women's Tag Champion", "Austin Driver", 78, 80, 81, 84, 72, 9_500L, 88, 10, 93, "fa_hbarlow", "Hollie Barlow"),
        fa("fa_hbarlow", "Hollie Barlow", "LALLIE Powerhouse", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "TNT Women's Tag Champion", "Barlow Bomb", 83, 76, 79, 80, 71, 9_200L, 89, 10, 93, "fa_laustin", "Lana Austin"),
        fa("fa_ereid", "Erika Reid", "MCW Women's Ace", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Melbourne City Women's Star", "Reid Driver", 78, 83, 81, 81, 71, 9_500L, 91, 10, 88, "fa_skassidy", "Shay Kassidy"),
        fa("fa_skassidy", "Shay Kassidy", "MCW Women's Champ", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "Aussie Technical Challenger", "Kassidy Lock", 77, 81, 84, 82, 71, 9_500L, 89, 10, 88, "fa_ereid", "Erika Reid"),
        fa("fa_lshadow", "Lady Shadow", "The Crash Femenil", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "Tijuana Lucha Femenil Champ", "Shadow Driver", 78, 86, 82, 81, 72, 9_500L, 88, 11, 84),
        fa("fa_sagittarius", "Sagittarius", "IWRG Women's Champ", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "IWRG Intercontinental Champ", "Sagittarius Arrow", 76, 88, 82, 80, 72, 9_500L, 91, 11, 84)
    )
}
