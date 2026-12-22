package de.mm20.launcher2.applications

import org.junit.Assert.assertEquals
import org.junit.Test

class AppRankingTest {

    private fun candidate(pkg: String, label: String, score: Float = 0.9f) =
        AppRanking.Candidate(packageName = pkg, label = label, score = score)

    @Test
    fun `empty query sorts alphabetically`() {
        val ranked = AppRanking.rank(
            "",
            listOf(candidate("b", "Zebra"), candidate("a", "Apple")),
            emptyMap(),
        )
        assertEquals(listOf("Apple", "Zebra"), ranked.map { it.label })
    }

    @Test
    fun `exact alias beats everything`() {
        val ranked = AppRanking.rank(
            "yt",
            listOf(
                candidate("youtube", "YouTube", score = 1.0f),
                candidate("ytv", "Yt Viewer", score = 1.0f),
            ),
            mapOf("ytv" to listOf("yt")),
        )
        assertEquals("ytv", ranked.first().packageName)
    }

    @Test
    fun `alias prefix beats label prefix`() {
        val ranked = AppRanking.rank(
            "you",
            listOf(
                candidate("a", "YouApp", score = 0.5f),      // label prefix, no alias
                candidate("b", "Beta", score = 0.5f),        // alias prefix
            ),
            mapOf("b" to listOf("youtube music")),
        )
        assertEquals("b", ranked.first().packageName)
    }

    @Test
    fun `label prefix beats substring`() {
        val ranked = AppRanking.rank(
            "note",
            listOf(
                candidate("a", "My Notes App", score = 0.5f),   // substring
                candidate("b", "Notes", score = 0.5f),           // prefix
            ),
            emptyMap(),
        )
        assertEquals("b", ranked.first().packageName)
    }

    @Test
    fun `higher fzf score wins among equal ranks`() {
        val ranked = AppRanking.rank(
            "ma",
            listOf(
                candidate("a", "Maps", score = 0.7f),
                candidate("b", "Mail", score = 0.95f),
            ),
            emptyMap(),
        )
        assertEquals("b", ranked.first().packageName)
    }

    @Test
    fun `aliases are matched case-insensitively`() {
        val ranked = AppRanking.rank(
            "YT",
            listOf(candidate("a", "Other"), candidate("b", "YouTube")),
            mapOf("b" to listOf("yt")),
        )
        assertEquals("b", ranked.first().packageName)
    }
}
