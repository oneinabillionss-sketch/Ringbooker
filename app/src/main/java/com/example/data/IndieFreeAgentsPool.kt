package com.example.data

import com.example.model.Wrestler

/**
 * Aggregated pool of 215+ active independent & freelance wrestlers verified via Cagematch.net
 * with 50+ career matches across North America, UK/Europe, Japan, Australia, and Mexico.
 */
internal object IndieFreeAgentsPool {
    fun buildFreeAgents(): List<Wrestler> =
        IndieFreeAgentsAmericas.build() +
            IndieFreeAgentsGlobal.build() +
            IndieFreeAgentsWomens.build()
}
