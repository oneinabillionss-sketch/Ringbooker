package com.example.data

import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.PushLevel
import com.example.model.Wrestler

/**
 * North American (US & Canada) active independent & freelance wrestlers verified via Cagematch.net
 * with 50+ career matches across IWTV, DEFY, Beyond/Wrestling Open, AIW, ACTION, BLP, Freelance,
 * West Coast Pro, Revolver, Limitless, C4, IWS, Smash, Mystery Wrestling, NWA, OVW, and New Texas Pro.
 */
internal object IndieFreeAgentsAmericas {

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
        temperament: Int = 86,
        fatigue: Int = 12,
        tagChemistry: Int = 84,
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
        // Marquee Free Agents & North American Touring Headliners
        fa("fa_aleister", "Aleister Black", "Father of Sin", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Occult Martial Arts Striker", "Black Mass", 88, 81, 88, 88, 86, 28_000L, 84, 12, 85),
        fa("fa_sheamus", "Sheamus", "The Celtic Warrior", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Hard-Hitting Banger Veteran", "Brogue Kick", 93, 72, 81, 88, 86, 30_000L, 90, 14, 88),
        fa("fa_braun", "Braun Strowman", "Monster of All Monsters", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "385-lb Running Freight Train", "Running Powerslam", 95, 62, 68, 84, 84, 28_000L, 86, 13, 82),
        fa("fa_kross", "Karrion Kross", "Tick Tock", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Doomsday Manipulation Heavy", "Kross Jacket", 88, 73, 81, 87, 81, 21_000L, 86, 11, 86),
        fa("fa_vikingo", "El Hijo del Vikingo", "Aerial Phenomenon", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Lucha Libre Indie Flyer", "Cuerno del Vikingo", 74, 99, 82, 84, 81, 21_000L, 86, 19, 86),
        fa("fa_gresham", "Jonathan Gresham", "The Octopus", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Pure Technical Master", "Octopus Hold", 76, 82, 97, 79, 78, 16_000L, 74, 11, 86),
        fa("fa_dijak", "Donovan Dijak", "Feast Your Eyes", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Six-Foot-Seven Aerial Hoss", "Feast Your Eyes", 89, 84, 83, 84, 80, 18_500L, 88, 12, 86),
        fa("fa_callihan", "Sami Callihan", "The Death Machine", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "REVOLVER & Hardcore Outlaw", "Cactus Special", 90, 76, 80, 88, 80, 18_000L, 84, 15, 88),
        fa("fa_carlito", "Carlito", "Caribbean Cool", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Apple-Spitting Veteran", "Backstabber", 77, 78, 80, 91, 82, 20_000L, 88, 10, 86),
        fa("fa_elijah", "Elijah", "Walk With Elijah", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Guitar-Slinging Powerhouse", "Drift Away", 84, 72, 76, 90, 79, 17_500L, 90, 10, 85),
        fa("fa_smason", "Silas Mason", "The Thrillbilly", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "NWA Worlds Heavyweight Champ", "Thrill Ride", 89, 72, 77, 86, 78, 16_000L, 86, 11, 82),
        fa("fa_latimer", "Thom Latimer", "The Real Man", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Former NWA World Champion", "Pop-Up Powerbomb", 88, 74, 80, 82, 77, 15_000L, 85, 11, 83),

        // DEFY, West Coast Pro, Hoodslam & Pacific Coast Indies
        fa("fa_chhun", "Cody Chhun", "The Emerald Ace", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "DEFY World Champion", "Chhun Driver", 81, 88, 85, 84, 77, 13_000L, 92, 13, 88),
        fa("fa_rosas", "Guillermo Rosas", "PNW Heavyweight", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "DEFY Pacific NW Champion", "Rosas Driver", 86, 77, 81, 81, 73, 10_500L, 88, 12, 85),
        fa("fa_icarus", "Judas Icarus", "Sinner & Saint", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Pacific NW Tag & Singles Star", "Icarus Driver", 82, 83, 84, 80, 74, 11_000L, 89, 12, 96, "fa_twilliams", "Travis Williams"),
        fa("fa_twilliams", "Travis Williams", "The Golden Boy", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "DEFY Tag Team Champion", "Golden Drop", 84, 80, 82, 81, 73, 10_500L, 90, 12, 96, "fa_icarus", "Judas Icarus"),
        fa("fa_blackwood", "Kevin Blackwood", "Buffalo Technical Ace", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "West Coast Pro Standout", "Diving Double Stomp", 82, 84, 88, 79, 75, 12_000L, 91, 13, 88),
        fa("fa_priest", "Adam Priest", "Southern Catch Killer", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "West Coast Pro Heavy Champ", "DDT / Crossface", 85, 78, 90, 82, 74, 11_000L, 88, 12, 84),
        fa("fa_massaro", "Vinnie Massaro", "Snakeman", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Bay Area Brawling Legend", "Snakeman Slam", 87, 71, 76, 86, 74, 10_500L, 93, 14, 85),
        fa("fa_titus", "Titus Alexander", "West Coast Prodigy", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Arrogant California Ace", "Chaos Theory", 77, 88, 84, 83, 73, 10_000L, 84, 11, 84),
        fa("fa_jamesc", "James C", "Best Athlete in East Bay", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Hoodslam Veteran Showman", "Bay Driver", 78, 83, 79, 84, 71, 9_000L, 89, 10, 84),

        // IWTV, Beyond Wrestling, Wrestling Open, Limitless & Northeast Indies
        fa("fa_mathers", "Marcus Mathers", "Young Dumb N Broke", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "IWTV Standout Indie Ace", "450 Splash", 77, 92, 82, 85, 76, 11_000L, 91, 14, 86),
        fa("fa_bronson", "Bear Bronson", "Wrestling Open Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Heavy-Hitting Bear Country Hoss", "Banzai Drop", 90, 72, 76, 81, 75, 11_000L, 90, 13, 86),
        fa("fa_oliver", "Jordan Oliver", "The Clout Cutter", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "East Coast Indie Workhorse", "Clout Cutter", 77, 90, 82, 82, 76, 11_500L, 89, 15, 89),
        fa("fa_clancy", "Ryan Clancy", "Pure Wrestling Student", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "IWTV Technical Specialist", "Bridging Suplex", 76, 81, 88, 76, 71, 9_000L, 94, 10, 85),
        fa("fa_deppen", "Tony Deppen", "Nasty Indie Veteran", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Beyond & ROH Workrate Grit", "Running Knee Strike", 83, 85, 87, 82, 76, 12_000L, 88, 14, 86),
        fa("fa_agreene", "Anthony Greene", "Retrosexual", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Limitless & NOAH Global Vet", "So Much Prettier", 80, 84, 85, 85, 76, 13_500L, 91, 12, 87),
        fa("fa_bdonovan", "Bryce Donovan", "Big Man on Campus", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Towering Wrestling Open Star", "Chokeslam", 89, 71, 75, 83, 73, 10_000L, 90, 11, 93, "fa_borlando", "Bobby Orlando"),
        fa("fa_borlando", "Bobby Orlando", "Bobby Junior", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Wrestling Open Crowd Hero", "Sliced Bread", 76, 82, 78, 89, 74, 10_000L, 94, 12, 93, "fa_bdonovan", "Bryce Donovan"),
        fa("fa_dwaller", "Dustin Waller", "Northeast High-Flyer", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Former Wrestling Open Champ", "450 Splash", 74, 92, 81, 80, 72, 9_500L, 92, 12, 94, "fa_kking", "Kylon King"),
        fa("fa_kking", "Kylon King", "Miracle Generation", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive Beyond Tag & Solo", "Springboard Cutter", 75, 91, 82, 81, 72, 9_500L, 92, 12, 94, "fa_dwaller", "Dustin Waller"),
        fa("fa_ichiban", "Ichiban", "Number One", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Masked New England Flyer", "Flatliner", 73, 93, 81, 84, 73, 9_500L, 94, 11, 86),
        fa("fa_stetson", "Steven Stetson", "The Rough Rider", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Outlaw Cowboy Brawler", "Lariat", 85, 72, 76, 83, 71, 8_800L, 90, 11, 84),
        fa("fa_lovedoug", "Love Doug", "Mr. Romance", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Worcester Comedy Technician", "Heartbreaker", 71, 78, 80, 90, 72, 8_500L, 95, 9, 86),
        fa("fa_thomas", "Channing Thomas", "Limitless Mainstay", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Northeast Indie Contender", "Flatliner", 81, 78, 79, 80, 70, 8_500L, 87, 10, 83),
        fa("fa_cole", "Dezmond Cole", "The Sauce of Maine", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Limitless Athletic Flyer", "Frog Splash", 75, 90, 79, 82, 71, 8_500L, 91, 11, 84),
        fa("fa_dcarter", "Darius Carter", "Aristocrat of Wrestling", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "NYC Technical Catch Vet", "Carter Clutch", 81, 74, 89, 84, 72, 9_500L, 88, 10, 82),
        fa("fa_krule", "Krule", "The Monster of IWTV", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Masked Deathmatch Monster", "Chokeslam", 93, 66, 68, 84, 76, 11_500L, 82, 16, 82),

        // Midwest, South, AIW, BLP, Freelance, ACTION, OVW, Revolver & New Texas Pro
        fa("fa_chambers", "Damian Chambers", "REVOLVER World Champ", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Relentless Midwest Brawler", "Chambers Slam", 87, 76, 79, 80, 73, 10_500L, 86, 12, 83),
        fa("fa_outlaw", "Trevor Outlaw", "Freelance World Champ", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Chicago Indie Villain", "Outlaw Driver", 82, 79, 81, 85, 74, 10_500L, 85, 11, 86),
        fa("fa_manders", "1 Called Manders", "Cornbelt Cowboy", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Hard-Hitting Midwest Hoss", "Cornbelt Lariat", 90, 74, 77, 82, 75, 11_000L, 91, 13, 85),
        fa("fa_thatcher", "Timothy Thatcher", "British Catch Master", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Old-School Catch Freelancer", "Fujiwara Armbar", 87, 68, 95, 76, 75, 13_000L, 89, 11, 86),
        fa("fa_tankman", "Calvin Tankman", "Heavyweight Hustle", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive 350-lb Athlete", "Tankman Driver", 93, 76, 75, 83, 77, 13_500L, 90, 12, 85),
        fa("fa_something", "Jake Something", "Midwest Powerhouse", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Former DPW World Champion", "Into the Void", 92, 77, 78, 81, 78, 14_500L, 89, 13, 85),
        fa("fa_swann", "Rich Swann", "All Night Long", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "REVOLVER & Former World Champ", "Phoenix Splash", 74, 93, 81, 85, 77, 15_000L, 82, 13, 88),
        fa("fa_wentz", "Zachary Wentz", "REVOLVER Remix Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "High-Octane Tag & Singles Star", "UFO Cutter", 74, 94, 81, 83, 76, 14_000L, 88, 12, 95, "fa_miguel", "Trey Miguel"),
        fa("fa_miguel", "Trey Miguel", "The Fresh Prince", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "OI4K & X-Division Flyer", "Meteora", 73, 95, 82, 83, 77, 14_500L, 88, 12, 95, "fa_wentz", "Zachary Wentz"),
        fa("fa_zayne", "Alex Zayne", "The Sauce", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Creative Global Indie Flyer", "Taco Driver", 74, 94, 80, 80, 75, 12_000L, 90, 12, 84),
        fa("fa_trevorlee", "Trevor Lee", "Carolina Caveman", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Hard-Snapping Technical Star", "Cave In", 79, 87, 85, 84, 76, 13_500L, 91, 11, 86),
        fa("fa_mack", "Willie Mack", "Chocolate Thunder", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Athletic Heavyweight Flyer", "Stunner", 86, 84, 78, 88, 78, 14_000L, 92, 13, 86),
        fa("fa_warhorse", "Warhorse", "Rule Ass", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Heavy Metal Indie Cult Hero", "Top Rope Elbow", 83, 77, 76, 89, 76, 11_000L, 93, 12, 85),
        fa("fa_rajdhesi", "Raj Dhesi", "Modern Day Maharaja", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Touring Former World Champ", "Khallas", 86, 68, 75, 84, 78, 16_000L, 88, 11, 84),
        fa("fa_fredrosser", "Fred Rosser", "Mr. No Days Off", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "NJPW Strong Openweight Vet", "Chickenwing", 84, 78, 85, 82, 76, 14_000L, 94, 11, 86),
        fa("fa_cedric", "Cedric Alexander", "Lumbar Check", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Precision Cruiserweight", "Lumbar Check", 76, 92, 85, 79, 77, 16_000L, 86, 10, 85),
        fa("fa_ku", "Kevin Ku", "BLP Heavyweight Champ", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Shoot-Style Tag & Singles Ace", "Full Nelson Slam", 87, 80, 90, 78, 75, 11_500L, 91, 12, 97, "fa_garrini", "Dominic Garrini"),
        fa("fa_garrini", "Dominic Garrini", "The Bone Collector", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Jiu-Jitsu Shoot Specialist", "Triangle Choke", 85, 76, 92, 76, 73, 10_500L, 92, 11, 97, "fa_ku", "Kevin Ku"),
        fa("fa_barkley", "Wes Barkley", "AIW Absolute Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Cleveland Indie Main Eventer", "Barkley Driver", 84, 79, 82, 83, 73, 10_000L, 92, 12, 85),
        fa("fa_holloway", "Sam Holloway", "AIW Heavyweight Hoss", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Former AIW Absolute Champ", "Holloway Slam", 89, 73, 78, 80, 72, 9_800L, 88, 11, 84),
        fa("fa_etaylor", "Eric Taylor", "Cleveland Ace", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "AIW Hard-Hitting Contender", "Taylor Cutter", 82, 83, 81, 81, 72, 9_500L, 90, 11, 85),
        fa("fa_cstone", "Chuck Stone", "The Stone Man", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "AIW Absolute Bruiser", "Stone Breaker", 87, 71, 75, 81, 71, 9_000L, 87, 11, 83),
        fa("fa_broner", "Isaiah Broner", "AIW Intense Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive Midwest Powerhouse", "Spinebuster", 90, 75, 77, 81, 72, 9_500L, 91, 11, 84),
        fa("fa_kaplan", "Kaplan", "The Monolith", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Ohio Indie Heavyweight", "Chokeslam", 88, 69, 74, 79, 70, 8_800L, 86, 10, 82),
        fa("fa_bengston", "Darian Bengston", "ACTION Champion", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Georgia Indie Breakout Star", "Bengston Bomb", 80, 88, 81, 84, 73, 9_800L, 92, 11, 85),
        fa("fa_bosby", "Tim Bosby", "Southern Tough", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Former ACTION Champion", "Bosby Driver", 86, 74, 78, 80, 71, 9_000L, 88, 10, 83),
        fa("fa_parnell", "Jake Parnell", "Midwest Workhorse", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Gateway & ACTION Brawler", "Parnell Driver", 84, 80, 81, 82, 72, 9_500L, 91, 12, 86),
        fa("fa_suged", "Suge D", "Pineapple Pete", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Veteran Southern Technician", "Side Slam", 77, 79, 83, 86, 72, 9_000L, 93, 10, 88),
        fa("fa_dbang", "Davey Bang", "BLP Midwest Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Chicago Aerial Standout", "450 Splash", 74, 92, 81, 82, 73, 9_800L, 92, 11, 95),
        fa("fa_agonzalez", "Alfonso Gonzalez", "Chicago Workhorse", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Former Freelance World Champ", "Lariat", 85, 79, 80, 81, 72, 9_500L, 88, 11, 84),
        fa("fa_dmonroe", "Devon Monroe", "The Runway", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Former Freelance World Champ", "Runway Kick", 74, 87, 79, 86, 72, 9_200L, 91, 10, 84),
        fa("fa_khernandez", "Koda Hernandez", "Freelance Legacy", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Midwest Technical Flyer", "Package Piledriver", 79, 84, 83, 80, 71, 9_000L, 88, 11, 84),
        fa("fa_bidol", "Bryan Idol", "NWA National Champ", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Old-School Powerhouse", "Idolizer", 84, 75, 80, 85, 74, 11_000L, 86, 10, 83),
        fa("fa_heath", "Heath", "Hottest Free Agent", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "NWA TV & Smash Champion", "Wake Up Call", 81, 76, 78, 86, 76, 13_000L, 93, 10, 88),
        fa("fa_misery", "Alex Misery", "NWA Television Champ", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Gritty Southern Challenger", "Misery Driver", 82, 79, 78, 80, 71, 9_200L, 85, 10, 82),
        fa("fa_herro", "Kal Herro", "OVW Heavyweight Star", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Charismatic Louisville Ace", "Herro Worship", 77, 86, 81, 85, 73, 10_000L, 91, 11, 84),
        fa("fa_djackson", "Dustin Jackson", "OVW Double Champ", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "OVW Heavyweight & US Star", "Jackson Slam", 84, 78, 80, 82, 72, 9_800L, 88, 11, 84),
        fa("fa_dorion", "Danny Orion", "New Texas Pro Champ", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Texas Indie Workhorse", "Orion Driver", 80, 84, 81, 81, 71, 9_000L, 91, 11, 84),

        // Canadian Independents (C4, IWS, Smash, Mystery Wrestling & Maple Leaf Circuit)
        fa("fa_pco", "PCO", "Not Human", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Unkillable Canadian Monster", "PCOsault", 91, 72, 70, 86, 78, 15_000L, 84, 19, 80),
        fa("fa_knott", "Joshua Knott", "Smash Pro Champion", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Ontario Heavyweight Contender", "Knott Bomb", 86, 76, 80, 81, 72, 9_500L, 87, 11, 84),
        fa("fa_vane", "Alexander Vane", "Reigning Smash Ace", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Smash Pro Champion", "Vane Breaker", 84, 80, 82, 82, 73, 9_800L, 88, 11, 84),
        fa("fa_benito", "Junior Benito", "C4 Wrestling Champ", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive Ottawa Flyer", "Benito Splash", 78, 90, 82, 84, 74, 10_500L, 92, 12, 86),
        fa("fa_vertigo", "Vaughn Vertigo", "C4 Underground Ace", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Canadian Indie Technical Flyer", "Vertigo Bomb", 76, 91, 84, 81, 73, 10_000L, 89, 12, 86),
        fa("fa_mjlee", "Myung-Jae Lee", "C4 Underground Champ", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "High-Impact Canadian Striker", "Lee Kick", 82, 86, 82, 79, 71, 9_000L, 91, 11, 84),
        fa("fa_grayson", "Stu Grayson", "Quebec Powerhouse", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive Canadian Striker", "Nightfall", 88, 86, 84, 79, 77, 14_500L, 92, 12, 88),
        fa("fa_psychomike", "Psycho Mike", "Mystery Wrestling Hero", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Canadian Comedy Showman", "Psycho Slam", 74, 78, 77, 89, 72, 9_200L, 94, 10, 85),
        fa("fa_lightning", "London Lightning", "Northern Thunder", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "C4 & Mystery Wrestling Flyer", "Lightning Strike", 74, 90, 80, 82, 71, 9_000L, 92, 11, 91),
        fa("fa_ddubois", "Dante Dubois", "IWS Canadian Champ", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Montreal Indie Brawler", "Dubois Driver", 83, 79, 80, 80, 71, 9_000L, 88, 11, 84),

        // North American Independent Tag Teams & Global Free Agent Duos
        fa("fa_gyv", "Grizzled Young Vets", "Gibson & Drake", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "UK & MLP Tag Tacticians", "Ticket to Mayhem", 84, 78, 88, 86, 78, 16_000L, 87, 11, 97),
        fa("fa_anderson", "Karl Anderson", "Machine Gun", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Global Bullet Club Original", "Gun Stun", 82, 76, 84, 85, 78, 17_000L, 88, 11, 98, "fa_gallows", "Luke Gallows"),
        fa("fa_gallows", "Luke Gallows", "The Big LG", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Seven-Foot Tag Enforcer", "Gallows Pole", 89, 64, 72, 84, 77, 17_000L, 89, 11, 98, "fa_anderson", "Karl Anderson"),
        fa("fa_taven", "Matt Taven", "Melrose Kingdom", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Former ROH & CMLL Star", "Climax", 80, 83, 84, 85, 77, 15_500L, 90, 12, 97, "fa_bennett", "Mike Bennett"),
        fa("fa_bennett", "Mike Bennett", "The Prodigy", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Hard-Nosed Kingdom Veteran", "Piledriver", 84, 76, 82, 83, 76, 15_000L, 90, 11, 97, "fa_taven", "Matt Taven"),
        fa("fa_bangmatthews", "Bang & Matthews", "Freelance Tag Champs", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Midwest High-Flying Duo", "Double Cutter", 76, 91, 81, 81, 73, 10_000L, 92, 11, 96),
        fa("fa_verdict", "The Verdict", "Donovan & Scalice", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "Wrestling Open Tag Champs", "Chokeslam / Elbow", 86, 75, 76, 80, 70, 9_000L, 89, 10, 94),
        fa("fa_macizos", "Los Macizos", "Miedo & Ciclope", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Lucha Ultraviolent Tag Icons", "Double Sitout Powerbomb", 90, 81, 76, 83, 76, 12_000L, 90, 16, 97),
        fa("fa_sinnersaint", "Sinner & Saint", "Icarus & Williams", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "DEFY Tag Team Champions", "PNW Doomsday", 84, 83, 83, 81, 74, 11_000L, 90, 12, 97),
        fa("fa_pme", "PME", "Tenaglia & Collins", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "AIW Tag Team Standouts", "Philly Marino Express", 80, 88, 82, 82, 72, 10_000L, 93, 11, 96),
        fa("fa_topteam", "Top Team", "Lucas & Terry Yaki", Disposition.FACE, PushLevel.OPENER, DivisionType.TAG, "ACTION Tag Team Champions", "Double Enzuigiri", 77, 90, 81, 80, 71, 9_500L, 92, 11, 95),
        fa("fa_tdt", "Le Tabarnak de Team", "St-Jacques & Dubois", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "IWS Tag Team Legends", "Quebec Driver", 89, 75, 81, 84, 74, 11_000L, 93, 12, 98),
        fa("fa_countrygents", "The Country Gentlemen", "AJ & KC Cazana", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "NWA World Tag Champions", "Southern Spike", 83, 78, 81, 82, 74, 12_000L, 92, 11, 96),
        fa("fa_soloangels", "Solo & Angels", "West Coast Tag Champs", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "West Coast Pro Tag Champs", "Wingsnapper / Stomp", 78, 89, 83, 81, 74, 12_000L, 90, 11, 94)
    )
}
