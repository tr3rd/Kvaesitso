package de.mm20.launcher2.applications

import java.util.Locale

/**
 * Commander-style ranking for app search results (reference: astroboii47/Commander,
 * AppCatalog.search). Matching itself is done by fzf scoring upstream; this only decides
 * ORDER: alias exact > alias prefix > label prefix > label substring > fzf score > shorter label.
 * Pure Kotlin so it is unit-testable on the JVM.
 */
object AppRanking {

    data class Candidate(
        val packageName: String,
        val label: String,
        val score: Float,
    )

    fun rank(
        query: String,
        candidates: List<Candidate>,
        aliases: Map<String, List<String>>,
    ): List<Candidate> {
        if (query.isBlank()) {
            return candidates.sortedBy { it.label.lowercase(Locale.ROOT) }
        }
        val q = query.trim().lowercase(Locale.ROOT)
        return candidates.sortedWith(
            compareBy<Candidate> { aliasRank(it.packageName, aliases, q) }
                .thenBy { labelRank(it.label, q) }
                .thenByDescending { it.score }
                .thenBy { it.label.length }
        )
    }

    private fun aliasRank(packageName: String, aliases: Map<String, List<String>>, q: String): Int {
        val terms = aliases[packageName].orEmpty().map { it.lowercase(Locale.ROOT) }
        return when {
            terms.any { it == q } -> 0
            terms.any { it.startsWith(q) } -> 1
            else -> 2
        }
    }

    private fun labelRank(label: String, q: String): Int {
        val l = label.lowercase(Locale.ROOT)
        return when {
            l.startsWith(q) -> 0
            l.contains(q) -> 1
            else -> 2
        }
    }
}
