package de.mm20.launcher2.searchactions.builders

import android.content.Context
import de.mm20.launcher2.searchactions.TextClassificationResult
import de.mm20.launcher2.searchactions.actions.BloomCaptureAction
import de.mm20.launcher2.searchactions.actions.BloomSearchAction
import de.mm20.launcher2.searchactions.actions.DiscordAction
import de.mm20.launcher2.searchactions.actions.SearchAction
import de.mm20.launcher2.searchactions.actions.SearchActionIcon

/**
 * nors-launcher: trigger-prefixed quick actions (Commander-style).
 *
 *  - "! <text>"  → Capture in Bloom   (opens bloom://capture)
 *  - "# <text>"  → Search Bloom       (opens bloom://search/<text>)
 *
 * Wired always-on in SearchActionServiceImpl.search() (same pattern as
 * PrivateSpaceLockActionBuilder) — no DB entry, no settings toggle needed.
 */
class BloomActionBuilder : SearchActionBuilder {
    override val label: String = "Bloom"
    override val key: String = "bloom"
    override val icon: SearchActionIcon = SearchActionIcon.Note

    override fun build(context: Context, classifiedQuery: TextClassificationResult): SearchAction? {
        val text = classifiedQuery.text.trim()
        return when {
            text.startsWith("!") -> BloomCaptureAction()
            text.startsWith("#") -> {
                val query = text.removePrefix("#").trim()
                if (query.isEmpty()) {
                    null
                } else {
                    BloomSearchAction(
                        label = "Search Bloom for \"$query\"",
                        query = query,
                    )
                }
            }

            else -> null
        }
    }
}

/**
 * nors-launcher: type "dc" (or "dc <anything>") → Open Discord.
 */
class DiscordActionBuilder : SearchActionBuilder {
    override val label: String = "Discord"
    override val key: String = "discord"
    override val icon: SearchActionIcon = SearchActionIcon.Search

    override fun build(context: Context, classifiedQuery: TextClassificationResult): SearchAction? {
        val text = classifiedQuery.text.trim().lowercase()
        return if (text == "dc" || text.startsWith("dc ")) {
            DiscordAction()
        } else {
            null
        }
    }
}