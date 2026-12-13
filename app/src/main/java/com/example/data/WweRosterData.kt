package com.example.data

import com.example.model.Championship
import com.example.model.ContractType
import com.example.model.Disposition
import com.example.model.DivisionType
import com.example.model.Feud
import com.example.model.PushLevel
import com.example.model.Wrestler

/**
 * Current WWE main-roster contracted talent, championships, and rivalries (December 2026).
 */
internal object WweRosterData {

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
        temperament: Int = 78,
        fatigue: Int = 14,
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
        tagPartnerName = tagPartnerName,
        contractType = ContractType.WRITTEN
    )

    fun buildRoster(): List<Wrestler> = listOf(
        // RAW — Men's Division
        w("wwe_roman", "Roman Reigns", "The OTC", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "World Heavyweight OTC", "Spear", 91, 71, 80, 97, 98, 76_000L, 64, 15, 86, "wwe_jey", "Jey Uso"),
        w("wwe_seth", "Seth Rollins", "The Visionary", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Architect of Chaos", "The Stomp", 83, 86, 90, 93, 93, 55_000L, 84, 22, 86),
        w("wwe_bron", "Bron Breakker", "Unpredictable Badass", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Explosive Second-Gen Freak", "Spear", 93, 86, 78, 84, 88, 34_000L, 76, 12, 80),
        w("wwe_jey", "Jey Uso", "Main Event Jey", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Arena Yeet Phenomenon", "Uso Splash", 81, 81, 76, 94, 92, 42_000L, 89, 17, 96, "wwe_jimmy", "Jimmy Uso"),
        w("wwe_jimmy", "Jimmy Uso", "Big Jim", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Day One Ish Bloodline Vet", "Uso Splash", 80, 79, 75, 87, 84, 31_000L, 86, 14, 96, "wwe_jey", "Jey Uso"),
        w("wwe_knight", "LA Knight", "The Megastar", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Charismatic Mic Shark", "BFT", 81, 73, 75, 95, 90, 38_000L, 76, 12, 74),
        w("wwe_penta", "Penta", "Cero Miedo", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "World Tag Team Champion", "Penta Driver", 85, 89, 83, 92, 89, 34_000L, 82, 15, 93, "wwe_jevon", "Je'Von Evans"),
        w("wwe_jevon", "Je'Von Evans", "The Young OG", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "High-Flying Tag Champion", "OG Cutter", 75, 96, 80, 86, 84, 24_000L, 92, 14, 93, "wwe_penta", "Penta"),
        w("wwe_ethan", "Ethan Page", "All Ego", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Intercontinental Champion", "Ego's Edge", 82, 77, 82, 90, 84, 26_000L, 77, 13, 82),
        w("wwe_jacob", "Jacob Fatu", "The Samoan Werewolf", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Ferocious Samoan Destroyer", "Pop-Up Samoan Drop", 94, 84, 77, 86, 87, 31_000L, 70, 14, 86),
        w("wwe_solo", "Solo Sikoa", "The Tribal Heir", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Cold-Blooded MFT Leader", "Samoan Spike", 87, 73, 74, 83, 83, 29_000L, 75, 13, 85),
        w("wwe_dom", "Dominik Mysterio", "Dirty Dom", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Nuclear-Heat Schemer", "Frog Splash", 73, 81, 77, 93, 87, 27_000L, 84, 14, 88, "wwe_liv", "Liv Morgan"),
        w("wwe_jd", "JD McDonagh", "The Irish Ace", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Judgment Day Tactician", "Devlin Inside", 78, 83, 87, 79, 77, 20_000L, 84, 12, 85),
        w("wwe_logan", "Logan Paul", "The Maverick", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Viral Mega-Celebrity Heel", "Buckshot Lariat", 78, 89, 77, 94, 89, 48_000L, 58, 9, 86, "wwe_theory", "Austin Theory"),
        w("wwe_theory", "Austin Theory", "A-Town Down", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Brash Athletic Show-Off", "A-Town Down", 80, 84, 78, 84, 79, 22_000L, 79, 11, 86, "wwe_logan", "Logan Paul"),
        w("wwe_oba", "Oba Femi", "The Ruler", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Unstoppable Nigerian Colossus", "Fall From Grace", 95, 76, 80, 86, 86, 28_000L, 85, 12, 78),
        w("wwe_gable", "Chad Gable", "Master of Alpha", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Olympic Mat Technician", "Chaos Theory", 79, 81, 95, 86, 82, 25_000L, 85, 13, 86),
        w("wwe_reymysterio", "Rey Mysterio", "Master of 619", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Living Lucha Icon", "619", 72, 90, 86, 91, 88, 36_000L, 95, 16, 90, "wwe_dragonlee", "Dragon Lee"),
        w("wwe_dragonlee", "Dragon Lee", "El Dragon", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Explosive Lucha Striker", "Operation Dragon", 76, 94, 84, 81, 79, 21_000L, 90, 12, 90, "wwe_reymysterio", "Rey Mysterio"),
        w("wwe_hendry", "Joe Hendry", "Say His Name", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Viral Crossover Sensation", "Standing Ovation", 81, 76, 79, 95, 87, 29_000L, 93, 12, 85),
        w("wwe_carmelo", "Carmelo Hayes", "HIM", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Crisp Midcard Showstopper", "Nothing But Net", 76, 91, 84, 87, 81, 23_000L, 86, 12, 82),
        w("wwe_rusev", "Rusev", "The Bulgarian Brute", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Crushing Submission Hoss", "The Accolade", 91, 69, 81, 85, 83, 28_000L, 76, 11, 80),
        w("wwe_royce", "Royce Keys", "The Powerhouse", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Monstrous Spinebuster Enforcer", "World's Most Dangerous", 93, 73, 75, 82, 79, 22_000L, 82, 11, 80),
        w("wwe_bigcass", "Big Cass", "Seven Foot Force", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Towering Big Boot Giant", "East River Crossing", 89, 64, 71, 84, 79, 21_000L, 81, 11, 82),
        w("wwe_otis", "Otis", "Alpha Wrecking Ball", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Beloved Heavyweight Crowd Hero", "Caterpillar Elbow", 88, 66, 74, 89, 79, 18_000L, 94, 11, 91, "wwe_tozawa", "Akira Tozawa"),
        w("wwe_tozawa", "Akira Tozawa", "Stamina Monster", Disposition.FACE, PushLevel.OPENER, DivisionType.TAG, "Hyper-Fast Comedy Cruiser", "Deadly Senton", 70, 90, 82, 83, 73, 14_000L, 94, 11, 91, "wwe_otis", "Otis"),
        w("wwe_deltoro", "Cruz Del Toro", "LWO Aerialist", Disposition.FACE, PushLevel.OPENER, DivisionType.TAG, "Smooth Lucha Tag Specialist", "Phoenix Splash", 72, 90, 81, 76, 71, 14_000L, 91, 10, 92, "wwe_wilde", "Joaquin Wilde"),
        w("wwe_wilde", "Joaquin Wilde", "LWO Flyer", Disposition.FACE, PushLevel.OPENER, DivisionType.TAG, "Springboard Lucha Tag Star", "Wilde Thing", 72, 91, 80, 77, 71, 14_000L, 91, 10, 92, "wwe_deltoro", "Cruz Del Toro"),
        w("wwe_nima", "Bronco Nima", "Out The Mud Hoss", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "Heavy-Hitting Street Brawler", "OTM Spinebuster", 87, 75, 72, 78, 72, 13_500L, 85, 11, 92, "wwe_price", "Lucien Price"),
        w("wwe_price", "Lucien Price", "Out The Mud Striker", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "Brutal Tag Team Enforcer", "Price Check", 85, 77, 74, 79, 72, 13_500L, 86, 11, 92, "wwe_nima", "Bronco Nima"),
        w("wwe_americano", "El Grande Americano", "The Masked Legend", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Mysterious Olympic Luchador", "Diving Headbutt", 79, 82, 92, 87, 78, 19_000L, 85, 10, 90, "wwe_bravo", "Bravo Americano"),
        w("wwe_bravo", "Bravo Americano", "Los Americanos", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "Patriotic Masked Sidekick", "Americano Slam", 77, 81, 79, 79, 71, 13_000L, 87, 10, 91, "wwe_rayo", "Rayo Americano"),
        w("wwe_rayo", "Rayo Americano", "Los Americanos Bolt", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "Rapid-Fire Masked Flyer", "Rayo Splash", 74, 86, 78, 79, 71, 13_000L, 87, 10, 91, "wwe_bravo", "Bravo Americano"),
        w("wwe_cruzmontana", "Cruz Montana", "Raw Prospect", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Hungry Newcomer Contender", "Montana Driver", 77, 82, 79, 77, 70, 12_500L, 89, 10, 80),

        // RAW — Women's Division
        w("wwe_liv", "Liv Morgan", "The Miracle Kid", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Women's World Champion", "ObLIVion", 75, 83, 77, 90, 88, 35_000L, 78, 15, 88, "wwe_raquel", "Raquel Rodriguez"),
        w("wwe_iyo", "Iyo Sky", "Genius of the Sky", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Women's IC Champion", "Over the Moonsault", 77, 95, 91, 86, 87, 32_000L, 91, 14, 86),
        w("wwe_becky", "Becky Lynch", "The Man", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Trailblazing Main Eventer", "Dis-arm-her", 82, 77, 84, 94, 91, 45_000L, 86, 14, 82),
        w("wwe_bayley", "Bayley", "The Role Model", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Grand Slam Ring General", "Rose Plant", 79, 78, 86, 88, 86, 33_000L, 92, 14, 89, "wwe_lyra", "Lyra Valkyria"),
        w("wwe_asuka", "Asuka", "Empress of Tomorrow", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Unrelenting Joshi Striker", "Asuka Lock", 86, 84, 92, 87, 85, 31_000L, 88, 13, 84),
        w("wwe_vaquer", "Stephanie Vaquer", "La Primera", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Hard-Hitting Chilean Star", "SVB", 84, 86, 92, 86, 85, 29_000L, 88, 12, 86),
        w("wwe_roxanne", "Roxanne Perez", "The Prodigy", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Smug Judgment Day Phenom", "Pop Rocks", 73, 87, 87, 84, 83, 25_000L, 74, 14, 85, "wwe_raquel", "Raquel Rodriguez"),
        w("wwe_raquel", "Raquel Rodriguez", "Big Mami Cool", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Towering Judgment Day Muscle", "Tejana Bomb", 88, 72, 76, 80, 79, 22_000L, 86, 12, 88, "wwe_liv", "Liv Morgan"),
        w("wwe_naomi", "Naomi", "Proceed with Caution", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Athletic Veteran Schemer", "Rear View", 77, 88, 79, 87, 84, 27_000L, 84, 12, 84),
        w("wwe_nia", "Nia Jax", "Irresistible Force", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Dominant Samoan Giant", "Annihilator", 92, 58, 69, 83, 82, 26_000L, 79, 13, 86, "wwe_lash", "Lash Legend"),
        w("wwe_lyra", "Lyra Valkyria", "The Bird Lady", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Irish High-Impact Striker", "Nightwing", 78, 86, 85, 81, 79, 20_000L, 91, 12, 89, "wwe_bayley", "Bayley"),
        w("wwe_solruca", "Sol Ruca", "Sol Snatcher", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Gymnastic Surf Phenomenon", "Sol Snatcher", 75, 95, 81, 83, 80, 19_000L, 92, 12, 84),
        w("wwe_jaida", "Jaida Parker", "Ms. Parker", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Outspoken Street Brawler", "Hip-Check Smash", 84, 79, 75, 87, 79, 18_500L, 76, 11, 78),
        w("wwe_lolavice", "Lola Vice", "MMA Striker", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Spinning Backfist Specialist", "Spinning Backfist", 86, 82, 82, 83, 77, 17_500L, 85, 11, 80),
        w("wwe_ivynile", "Ivy Nile", "The Pitbull", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "American Made Powerhouse", "Diamond Chain Lock", 82, 80, 83, 76, 74, 15_000L, 90, 10, 83),
        w("wwe_maxxine", "Maxxine Dupri", "Alpha Academy Star", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Crowd-Favorite Underdog", "Ankle Lock", 68, 76, 74, 86, 75, 14_500L, 93, 10, 86),

        // SMACKDOWN — Men's Division
        w("wwe_cody", "Cody Rhodes", "American Nightmare", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Franchise Babyface Icon", "Cross Rhodes", 84, 79, 86, 95, 96, 65_000L, 93, 19, 85),
        w("wwe_punk", "CM Punk", "Best in the World", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Straight Edge Rebel Legend", "GTS", 82, 70, 88, 98, 95, 62_000L, 48, 20, 72),
        w("wwe_gunther", "Gunther", "The Ring General", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Imperious Mat General", "Powerbomb", 94, 69, 96, 87, 91, 49_000L, 91, 13, 82),
        w("wwe_drew", "Drew McIntyre", "Scottish Warrior", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Vengeful Claymore Assassin", "Claymore Kick", 91, 73, 82, 91, 90, 45_000L, 64, 15, 76),
        w("wwe_sami", "Sami Zayn", "The Underdog", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Undisputed WWE Champion", "Helluva Kick", 82, 83, 89, 92, 92, 46_000L, 91, 16, 94, "wwe_owens", "Kevin Owens"),
        w("wwe_owens", "Kevin Owens", "The Prizefighter", Disposition.HEEL, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Unfiltered Main Event Brawler", "Stunner", 90, 74, 84, 92, 88, 42_000L, 82, 18, 94, "wwe_sami", "Sami Zayn"),
        w("wwe_orton", "Randy Orton", "The Viper", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.HEAVYWEIGHT, "Apex Predator Icon", "RKO", 85, 76, 87, 91, 93, 52_000L, 85, 16, 85),
        w("wwe_priest", "Damian Priest", "El Campeón", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Bisexual Undertaker Brawler", "South of Heaven", 89, 77, 81, 86, 86, 33_000L, 89, 14, 84),
        w("wwe_balor", "Finn Bálor", "The Prince", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Precision Striker General", "Coup de Grâce", 79, 88, 89, 86, 85, 34_000L, 90, 14, 88),
        w("wwe_trick", "Trick Williams", "Whoop That Trick", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "United States Champion", "Trick Shot", 82, 83, 77, 94, 88, 30_000L, 89, 14, 84),
        w("wwe_fenix", "Rey Fénix", "King of the Ropes", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Gravity-Defying Lucha Star", "Black Fire Driver", 76, 98, 84, 84, 84, 29_000L, 86, 15, 92),
        w("wwe_saints", "Ricky Saints", "Absolute Icon", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.HEAVYWEIGHT, "Flashy Southern Showstopper", "Roshambo", 79, 83, 81, 91, 84, 26_000L, 68, 11, 80),
        w("wwe_nakamura", "Shinsuke Nakamura", "King of Strong Style", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Shadowy Samurai Striker", "Kinshasa", 83, 77, 86, 88, 82, 28_000L, 87, 13, 80),
        w("wwe_miz", "The Miz", "The A-Lister", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Two-Time Grand Slam Star", "Skull-Crushing Finale", 72, 74, 77, 94, 83, 30_000L, 92, 11, 85),
        w("wwe_tama", "Tama Tonga", "Bad Boy of MFT", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "WWE Tag Team Champion", "Cut Throat", 85, 83, 82, 83, 80, 22_000L, 87, 13, 95, "wwe_talla", "Talla Tonga"),
        w("wwe_talla", "Talla Tonga", "Giant of the MFTs", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.TAG, "Towering Tag Team Champion", "Chokeslam", 92, 68, 72, 80, 78, 20_000L, 86, 12, 95, "wwe_tama", "Tama Tonga"),
        w("wwe_ford", "Montez Ford", "The High-Flyer", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Street Profits Frog Splasher", "From The Heavens", 78, 92, 79, 89, 82, 22_000L, 90, 13, 96, "wwe_dawkins", "Angelo Dawkins"),
        w("wwe_dawkins", "Angelo Dawkins", "Curse of Greatness", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Street Profits Powerhouse", "Silencer", 85, 79, 77, 83, 79, 20_000L, 91, 12, 96, "wwe_ford", "Montez Ford"),
        w("wwe_axiom", "Axiom", "Golden Ratio", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Fraxiom Masked Technician", "Golden Ratio Kick", 74, 95, 88, 79, 80, 20_000L, 92, 13, 98, "wwe_frazer", "Nathan Frazer"),
        w("wwe_frazer", "Nathan Frazer", "Hyper-Speed Ace", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Fraxiom Phoenix Splasher", "Phoenix Splash", 74, 97, 84, 80, 80, 20_000L, 91, 14, 98, "wwe_axiom", "Axiom"),
        w("wwe_gargano", "Johnny Gargano", "Johnny Wrestling", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Heart-and-Soul Underdog", "Gargano Escape", 76, 85, 91, 84, 80, 22_000L, 93, 14, 88),
        w("wwe_erik", "Erik", "War Raider", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Hard-Hitting Heavyweight", "War Machine", 88, 74, 80, 78, 76, 18_500L, 92, 12, 97, "wwe_ivar", "Ivar"),
        w("wwe_ivar", "Ivar", "Viking Destroyer", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Agile 300-lb Moonsaulter", "Doomsday Moonsault", 89, 79, 78, 81, 78, 19_000L, 92, 13, 97, "wwe_erik", "Erik"),
        w("wwe_angel", "Angel", "Los Garza Lethal", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "Smooth Lucha Tag Star", "Wing Clipper", 76, 87, 82, 81, 74, 15_000L, 88, 11, 95, "wwe_berto", "Berto"),
        w("wwe_berto", "Berto", "Los Garza Striker", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "Precision Tag High-Flyer", "Moonsault", 75, 89, 81, 78, 73, 15_000L, 88, 11, 95, "wwe_angel", "Angel"),
        w("wwe_kit", "Kit Wilson", "YES BOY!", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "Pretty Deadly Showman", "Spilt Milk", 72, 80, 78, 86, 74, 15_000L, 91, 10, 96, "wwe_elton", "Elton Prince"),
        w("wwe_elton", "Elton Prince", "Pretty Deadly Ace", Disposition.HEEL, PushLevel.OPENER, DivisionType.TAG, "Theatrical British Tag Heel", "Spilt Milk", 73, 81, 79, 86, 74, 15_000L, 91, 10, 96, "wwe_kit", "Kit Wilson"),
        w("wwe_cardona", "Matt Cardona", "Indy God", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Returning Broski Heat Magnet", "Radio Silence", 79, 77, 78, 90, 81, 22_000L, 84, 11, 82),
        w("wwe_corbin", "Baron Corbin", "Lone Wolf", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Hard-Nosed End of Days Hoss", "End of Days", 88, 72, 77, 81, 77, 21_000L, 86, 11, 80),
        w("wwe_rtruth", "R-Truth", "Comedy Legend", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Beloved Arena Fan Favorite", "Little Jimmy", 73, 78, 74, 95, 84, 21_000L, 97, 8, 86),
        w("wwe_kyoki", "Kyoki", "SmackDown Striker", Disposition.HEEL, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Cold-Blooded Striking Prospect", "Kyoki Knee", 81, 85, 84, 78, 72, 13_500L, 88, 10, 80),

        // Unassigned / Special Signed Talent
        w("wwe_danhausen", "Danhausen", "Very Nice Very Evil", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Cult Comedy Curse Sensation", "Goodnighthausen", 68, 74, 73, 95, 83, 21_000L, 87, 8, 85),
        w("wwe_howdy", "Uncle Howdy", "Wyatt Sicks Leader", Disposition.FACE, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Eerie Firefly Cult Leader", "Sister Abigail", 84, 71, 77, 89, 82, 23_000L, 90, 10, 88),
        w("wwe_escobar", "Santos Escobar", "Legado Jefe", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Calculated Lucha Boss", "Phantom Driver", 80, 84, 84, 85, 78, 20_000L, 86, 11, 87),
        w("wwe_omos", "Omos", "The Nigerian Giant", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.HEAVYWEIGHT, "Seven-Foot-Three Attraction", "Tree Slam", 94, 50, 62, 78, 77, 21_000L, 89, 8, 76),
        w("wwe_crews", "Apollo Crews", "Explosive Athlete", Disposition.FACE, PushLevel.OPENER, DivisionType.HEAVYWEIGHT, "Powerhouse Standing Moonsault", "Spinout Powerbomb", 83, 85, 79, 77, 73, 15_000L, 93, 10, 82),

        // SMACKDOWN — Women's Division
        w("wwe_rhea", "Rhea Ripley", "Mami", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Dominant Goth Powerhouse", "Riptide", 90, 76, 84, 93, 94, 48_000L, 89, 15, 88, "wwe_bianca", "Bianca Belair"),
        w("wwe_bianca", "Bianca Belair", "The EST of WWE", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Unmatched Powerhouse Athlete", "KOD", 85, 87, 81, 89, 90, 41_000L, 93, 13, 88, "wwe_rhea", "Rhea Ripley"),
        w("wwe_tiffany", "Tiffany Stratton", "Tiffy Time", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "WWE Women's Champion", "Prettiest Moonsault", 76, 89, 80, 89, 88, 34_000L, 76, 12, 80),
        w("wwe_charlotte", "Charlotte Flair", "The Queen", Disposition.FACE, PushLevel.MAIN_EVENT, DivisionType.WOMENS, "Fourteen-Time World Icon", "Figure-Eight", 86, 81, 89, 89, 90, 46_000L, 72, 14, 86, "wwe_alexa", "Alexa Bliss"),
        w("wwe_alexa", "Alexa Bliss", "Five Feet of Fury", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.TAG, "Women's Tag Team Champion", "Twisted Bliss", 71, 84, 78, 92, 87, 33_000L, 88, 12, 93, "wwe_tatum", "Tatum Paxley"),
        w("wwe_tatum", "Tatum Paxley", "Possessed Grappler", Disposition.FACE, PushLevel.MIDCARD, DivisionType.TAG, "Women's Tag Team Champion", "Psycho Trap", 78, 83, 82, 85, 81, 19_000L, 90, 12, 93, "wwe_alexa", "Alexa Bliss"),
        w("wwe_jade", "Jade Cargill", "The Storm", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Sculpted Dominant Superstar", "Jaded", 90, 76, 73, 88, 86, 32_000L, 82, 11, 84),
        w("wwe_giulia", "Giulia", "Beautiful Madness", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Hard-Hitting Joshi Ace", "Northern Lights Bomb", 88, 86, 90, 89, 86, 30_000L, 80, 13, 86),
        w("wwe_grace", "Jordynne Grace", "The Juggernaut", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Musclebound Powerhouse", "Juggernaut Driver", 92, 78, 85, 84, 84, 27_000L, 89, 12, 82),
        w("wwe_blake", "Blake Monroe", "The Glamour", Disposition.HEEL, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Ruthless Stardom Alum", "Storm Zero", 81, 85, 84, 89, 84, 28_000L, 79, 12, 82),
        w("wwe_paige", "Paige", "Anti-Diva Returns", Disposition.FACE, PushLevel.UPPER_MIDCARD, DivisionType.WOMENS, "Returning Pioneer Icon", "Ram-Paige", 79, 77, 84, 92, 86, 30_000L, 80, 12, 82),
        w("wwe_jacy", "Jacy Jayne", "Toxic Attraction", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Women's US Champion", "Rolling Encore", 79, 82, 81, 86, 80, 21_000L, 84, 11, 86),
        w("wwe_chelsea", "Chelsea Green", "Hot Mess Diva", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Comedic Gold-Obsessed Star", "Unprettier", 73, 78, 78, 93, 83, 22_000L, 91, 10, 92, "wwe_piper", "Piper Niven"),
        w("wwe_piper", "Piper Niven", "Scottish Powerhouse", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Heavy-Hitting Enforcer", "Piper Driver", 89, 69, 78, 80, 77, 18_500L, 90, 11, 92, "wwe_chelsea", "Chelsea Green"),
        w("wwe_lash", "Lash Legend", "Boujee Bully", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Explosive 6-Foot Athlete", "Lash Extension", 89, 78, 74, 85, 79, 19_000L, 86, 11, 86, "wwe_nia", "Nia Jax"),
        w("wwe_candice", "Candice LeRae", "Poison Pixie", Disposition.HEEL, PushLevel.MIDCARD, DivisionType.WOMENS, "Crafty Indie-Bred Vet", "Wicked Stepsister", 75, 83, 86, 80, 76, 17_500L, 90, 11, 86),
        w("wwe_zelina", "Zelina Vega", "La Muñeca", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Fiery Mic-Sharp Underdog", "Code Red", 71, 85, 79, 88, 78, 18_500L, 88, 10, 84),
        w("wwe_michin", "Michin", "HBIC", Disposition.FACE, PushLevel.MIDCARD, DivisionType.WOMENS, "Hard-Kicking Street Fighter", "Eat Defeat", 80, 82, 81, 80, 76, 17_500L, 90, 11, 83),
        w("wwe_kiana", "Kiana James", "Corporate Shark", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "Ruthless Business Tactician", "401K", 76, 79, 79, 82, 74, 15_500L, 87, 10, 80),
        w("wwe_fallon", "Fallon Henley", "Country Tough", Disposition.HEEL, PushLevel.OPENER, DivisionType.WOMENS, "Hard-Chopping Southern Brawler", "Shining Wizard", 81, 80, 80, 81, 75, 16_000L, 89, 10, 85),
        w("wwe_bfab", "B-Fab", "Pride Enforcer", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Charismatic Ringside Talker", "Big Boot", 75, 76, 73, 84, 73, 14_500L, 90, 9, 85),
        w("wwe_lainey", "Lainey Reid", "SmackDown Prospect", Disposition.FACE, PushLevel.OPENER, DivisionType.WOMENS, "Hungry Athletic Rookie", "Reid Cutter", 77, 83, 79, 78, 71, 13_000L, 91, 10, 82)
    )

    fun buildTitles(): List<Championship> = listOf(
        Championship("wwe_undisputed", "Undisputed WWE Championship", "Undisputed WWE", "WORLD", 96L, "wwe_sami", "Sami Zayn", 5L),
        Championship("wwe_whc", "World Heavyweight Championship", "World Heavyweight", "WORLD", 94L, "wwe_roman", "Roman Reigns", 6L),
        Championship("wwe_womens", "WWE Women's Championship", "WWE Women's", "WOMENS", 90L, "wwe_tiffany", "Tiffany Stratton", 7L),
        Championship("wwe_womens_world", "WWE Women's World Championship", "Women's World", "WOMENS", 91L, "wwe_liv", "Liv Morgan", 5L),
        Championship("wwe_ic", "WWE Intercontinental Championship", "Intercontinental", "MIDCARD", 84L, "wwe_ethan", "Ethan Page", 3L),
        Championship("wwe_us", "WWE United States Championship", "United States", "MIDCARD", 83L, "wwe_trick", "Trick Williams", 4L),
        Championship("wwe_womens_ic", "WWE Women's Intercontinental Championship", "Women's IC", "WOMENS", 80L, "wwe_iyo", "Iyo Sky", 4L),
        Championship("wwe_womens_us", "WWE Women's United States Championship", "Women's US", "WOMENS", 78L, "wwe_jacy", "Jacy Jayne", 2L),
        Championship("wwe_world_tag", "WWE World Tag Team Championship", "World Tag Team", "TAG", 82L, "wwe_penta", "Penta & Je'Von Evans", 3L),
        Championship("wwe_tag", "WWE Tag Team Championship", "WWE Tag Team", "TAG", 81L, "wwe_tama", "Tama & Talla Tonga", 4L),
        Championship("wwe_womens_tag", "WWE Women's Tag Team Championship", "Women's Tag", "TAG", 78L, "wwe_alexa", "Alexa Bliss & Tatum Paxley", 3L)
    )

    fun buildFeuds(): List<Feud> = listOf(
        Feud("wwe_f1", "Tribal Chief vs. The Visionary", "wwe_roman", "Roman Reigns", "wwe_seth", "Seth Rollins", 92L, 6L, "BLOOD_FEUD", true),
        Feud("wwe_f2", "Underdog Crown vs. Viper", "wwe_sami", "Sami Zayn", "wwe_orton", "Randy Orton", 88L, 4L, "HEATED", true),
        Feud("wwe_f3", "Best in the World vs. Scottish Warrior", "wwe_punk", "CM Punk", "wwe_drew", "Drew McIntyre", 91L, 5L, "BLOOD_FEUD", true),
        Feud("wwe_f4", "Mami vs. The Glamour", "wwe_rhea", "Rhea Ripley", "wwe_blake", "Blake Monroe", 84L, 3L, "HEATED", true),
        Feud("wwe_f5", "Miracle Reign vs. La Primera", "wwe_liv", "Liv Morgan", "wwe_vaquer", "Stephanie Vaquer", 83L, 3L, "HEATED", true)
    )
}
