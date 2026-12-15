package com.example.data

import com.example.model.ArenaTier
import com.example.model.SponsorDeal
import com.example.model.WorldArena
import kotlin.random.Random

object WorldArenasAndSponsorsData {

    val worldArenas: List<WorldArena> = listOf(
        // CLUB / BALLROOM TIER (1,200 - 3,500)
        WorldArena("arena_2300", "2300 Arena", "Philadelphia, PA", "USA", ArenaTier.CLUB, 1_300, 18_000L, 6L, 20L),
        WorldArena("arena_korakuen", "Korakuen Hall", "Tokyo", "Japan", ArenaTier.CLUB, 1_800, 24_000L, 8L, 25L),
        WorldArena("arena_york_hall", "York Hall", "London", "UK", ArenaTier.CLUB, 1_200, 16_000L, 6L, 20L),
        WorldArena("arena_melrose", "Melrose Ballroom", "New York, NY", "USA", ArenaTier.CLUB, 1_500, 22_000L, 5L, 20L),
        WorldArena("arena_electric", "Electric Ballroom", "London", "UK", ArenaTier.CLUB, 1_500, 20_000L, 5L, 20L),
        WorldArena("arena_naucalpan", "Arena Naucalpan", "Mexico City", "Mexico", ArenaTier.CLUB, 2_400, 21_000L, 5L, 20L),

        // THEATER / CIVIC HALL TIER (4,500 - 9,500)
        WorldArena("arena_hammerstein", "Hammerstein Ballroom", "New York, NY", "USA", ArenaTier.THEATER, 3_600, 48_000L, 9L, 42L),
        WorldArena("arena_wintrust", "Wintrust Arena", "Chicago, IL", "USA", ArenaTier.THEATER, 9_500, 85_000L, 8L, 50L),
        WorldArena("arena_dailys", "Daily's Place", "Jacksonville, FL", "USA", ArenaTier.THEATER, 5_500, 58_000L, 7L, 45L),
        WorldArena("arena_ota", "Ota Ward Gymnasium", "Tokyo", "Japan", ArenaTier.THEATER, 4_500, 52_000L, 7L, 45L),
        WorldArena("arena_copper_box", "Copper Box Arena", "London", "UK", ArenaTier.THEATER, 7_000, 68_000L, 7L, 48L),
        WorldArena("arena_oberhausen", "Turbinenhalle", "Oberhausen", "Germany", ArenaTier.THEATER, 4_200, 44_000L, 6L, 40L),
        WorldArena("arena_full_sail", "Performance Hall Orlando", "Orlando, FL", "USA", ArenaTier.THEATER, 5_000, 45_000L, 6L, 40L),

        // MAJOR ARENA TIER (14,000 - 21,500)
        WorldArena("arena_msg", "Madison Square Garden", "New York, NY", "USA", ArenaTier.ARENA, 19_500, 260_000L, 14L, 74L),
        WorldArena("arena_united", "United Center", "Chicago, IL", "USA", ArenaTier.ARENA, 20_500, 235_000L, 12L, 72L),
        WorldArena("arena_crypto", "Crypto.com Arena", "Los Angeles, CA", "USA", ArenaTier.ARENA, 19_000, 225_000L, 11L, 70L),
        WorldArena("arena_scotiabank", "Scotiabank Arena", "Toronto", "Canada", ArenaTier.ARENA, 19_800, 215_000L, 11L, 68L),
        WorldArena("arena_o2", "The O2 Arena", "London", "UK", ArenaTier.ARENA, 20_000, 240_000L, 12L, 70L),
        WorldArena("arena_mexico", "Arena México", "Mexico City", "Mexico", ArenaTier.ARENA, 16_500, 150_000L, 12L, 62L),
        WorldArena("arena_osaka", "Osaka-jō Hall", "Osaka", "Japan", ArenaTier.ARENA, 16_000, 185_000L, 11L, 68L),
        WorldArena("arena_sumo", "Ryōgoku Sumo Hall", "Tokyo", "Japan", ArenaTier.ARENA, 11_000, 145_000L, 11L, 65L),
        WorldArena("arena_qudos", "Qudos Bank Arena", "Sydney", "Australia", ArenaTier.ARENA, 18_500, 195_000L, 10L, 68L),
        WorldArena("arena_accor", "Accor Arena", "Paris", "France", ArenaTier.ARENA, 17_500, 205_000L, 11L, 68L),
        WorldArena("arena_uber", "Uber Arena", "Berlin", "Germany", ArenaTier.ARENA, 16_500, 190_000L, 10L, 66L),

        // STADIUM / DOME TIER (42,000 - 85,000)
        WorldArena("arena_wembley", "Wembley Stadium", "London", "UK", ArenaTier.STADIUM, 82_000, 780_000L, 18L, 84L),
        WorldArena("arena_tokyo_dome", "Tokyo Dome", "Tokyo", "Japan", ArenaTier.STADIUM, 55_000, 620_000L, 17L, 80L),
        WorldArena("arena_allegiant", "Allegiant Stadium", "Las Vegas, NV", "USA", ArenaTier.STADIUM, 65_000, 720_000L, 18L, 84L),
        WorldArena("arena_att", "AT&T Stadium", "Arlington, TX", "USA", ArenaTier.STADIUM, 85_000, 820_000L, 18L, 86L),
        WorldArena("arena_metlife", "MetLife Stadium", "East Rutherford, NJ", "USA", ArenaTier.STADIUM, 80_000, 790_000L, 17L, 85L),
        WorldArena("arena_rogers", "Rogers Centre", "Toronto", "Canada", ArenaTier.STADIUM, 52_000, 560_000L, 15L, 78L),
        WorldArena("arena_azteca", "Estadio Azteca", "Mexico City", "Mexico", ArenaTier.STADIUM, 84_000, 640_000L, 16L, 76L),
        WorldArena("arena_mcg", "Melbourne Cricket Ground", "Melbourne", "Australia", ArenaTier.STADIUM, 78_000, 710_000L, 16L, 82L)
    )

    fun defaultArenaForPromotion(shortName: String, prestige: Long): WorldArena {
        val preferredTier = when {
            prestige >= 84L -> ArenaTier.ARENA
            prestige >= 71L -> ArenaTier.THEATER
            else -> ArenaTier.CLUB
        }
        val regionHint = when (shortName.uppercase()) {
            "NJPW", "STARDOM", "NOAH", "AJPW", "DDT", "DRAGONGATE", "TJPW" -> "Japan"
            "REVPRO", "PROGRESS" -> "UK"
            "WXW" -> "Germany"
            "CMLL", "AAA" -> "Mexico"
            "MLP" -> "Canada"
            else -> "USA"
        }
        return worldArenas.firstOrNull { it.tier == preferredTier && it.country == regionHint }
            ?: worldArenas.firstOrNull { it.tier == preferredTier }
            ?: worldArenas.first()
    }

    fun defaultArenaForTier(tier: ArenaTier, shortName: String): WorldArena {
        val regionHint = when (shortName.uppercase()) {
            "NJPW", "STARDOM", "NOAH", "AJPW", "DDT", "DRAGONGATE", "TJPW" -> "Japan"
            "REVPRO", "PROGRESS" -> "UK"
            "WXW" -> "Germany"
            "CMLL", "AAA" -> "Mexico"
            "MLP" -> "Canada"
            else -> "USA"
        }
        return worldArenas.firstOrNull { it.tier == tier && it.country == regionHint }
            ?: worldArenas.firstOrNull { it.tier == tier }
            ?: worldArenas.first()
    }

    fun findArena(arenaId: String): WorldArena? = worldArenas.firstOrNull { it.id == arenaId }

    private data class SponsorTemplate(
        val id: String,
        val brandName: String,
        val category: String,
        val prestige: Long,
        val minPromoPrestige: Long,
        val minExposureLevel: Long,
        val weeklyPayout: Long,
        val signingBonus: Long,
        val merchBoostPercent: Long,
        val durationWeeks: Long = SponsorDeal.TERM_WEEKS
    )

    private val sponsorCatalog = listOf(
        SponsorTemplate("sp_local_pizza", "Slice & Slam Pizzeria", "Food & Beverage", 35L, 25L, 18L, 18_000L, 35_000L, 4L),
        SponsorTemplate("sp_indie_gear", "Ringside Threadz", "Apparel", 42L, 30L, 24L, 26_000L, 50_000L, 10L),
        SponsorTemplate("sp_hydration", "NitroBolt Hydration", "Beverage", 54L, 45L, 36L, 48_000L, 95_000L, 8L),
        SponsorTemplate("sp_gaming_chair", "TitanSeat Pro Gaming", "Gaming", 62L, 55L, 44L, 72_000L, 150_000L, 12L),
        SponsorTemplate("sp_protein", "IronPeak Nutrition", "Supplements", 68L, 60L, 50L, 92_000L, 190_000L, 14L),
        SponsorTemplate("sp_mobile_carrier", "Pulse5G Wireless", "Telecom", 74L, 66L, 56L, 125_000L, 260_000L, 12L),
        SponsorTemplate("sp_sneakers", "Vanguard Athletics", "Sportswear", 81L, 72L, 62L, 175_000L, 380_000L, 22L),
        SponsorTemplate("sp_console", "NexGen Interactive", "Video Games", 86L, 76L, 66L, 230_000L, 500_000L, 25L),
        SponsorTemplate("sp_prime_drink", "Velocity Energy Global", "Beverage", 89L, 78L, 68L, 280_000L, 600_000L, 28L),
        SponsorTemplate("sp_watch", "ChronoLux Geneva", "Luxury Watches", 91L, 82L, 72L, 310_000L, 680_000L, 18L),
        SponsorTemplate("sp_streaming", "StreamMax Ultra", "Media Tech", 93L, 84L, 76L, 360_000L, 800_000L, 24L),
        SponsorTemplate("sp_auto", "Apex Motors Global", "Automotive", 95L, 86L, 80L, 420_000L, 950_000L, 20L)
    )

    fun buildInitialSponsors(): List<SponsorDeal> = sponsorCatalog.map { t ->
        SponsorDeal(
            id = t.id,
            brandName = t.brandName,
            category = t.category,
            advertiserPrestige = t.prestige,
            minPromotionPrestige = t.minPromoPrestige,
            minExposureLevel = t.minExposureLevel,
            weeklyPayout = t.weeklyPayout,
            signingBonus = t.signingBonus,
            merchBoostPercent = t.merchBoostPercent,
            weeksRemaining = SponsorDeal.TERM_WEEKS,
            status = "AVAILABLE"
        )
    }

    fun generateFreshSponsorOffers(
        promotionPrestige: Long,
        existingIds: Set<String>,
        promotionExposure: Long = promotionPrestige
    ): List<SponsorDeal> {
        val prefixes = listOf("Hyperion", "Monarch", "Volt", "Atlas", "Summit", "Kuro", "Dynasty", "Metro")
        val categories = listOf(
            "Energy Drink" to 18L,
            "Apparel" to 24L,
            "Gaming" to 20L,
            "Tech" to 16L,
            "Beverage" to 15L,
            "Footwear" to 22L
        )
        return (1..3).map { idx ->
            val advPrestige = (promotionPrestige + Random.nextLong(-14L, 14L)).coerceIn(32L, 98L)
            val minReq = (advPrestige - 12L).coerceIn(25L, 88L)
            val minExp = (promotionExposure + Random.nextLong(-10L, 8L)).coerceIn(18L, 86L)
            val (cat, merchPct) = categories.random()
            val brand = "${prefixes.random()} $cat Co."
            val weekly = ((advPrestige * advPrestige) * 42L).coerceIn(18_000L, 480_000L)
            val bonus = (weekly * 2.1).toLong()
            val id = "sp_gen_${System.currentTimeMillis() % 100000}_$idx"
            SponsorDeal(
                id = if (id in existingIds) "${id}_x" else id,
                brandName = brand,
                category = cat,
                advertiserPrestige = advPrestige,
                minPromotionPrestige = minReq,
                minExposureLevel = minExp,
                weeklyPayout = weekly,
                signingBonus = bonus,
                merchBoostPercent = merchPct,
                weeksRemaining = SponsorDeal.TERM_WEEKS,
                status = "AVAILABLE"
            )
        }
    }
}
