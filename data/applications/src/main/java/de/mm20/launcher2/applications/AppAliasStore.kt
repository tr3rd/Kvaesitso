package de.mm20.launcher2.applications

import android.content.Context

/**
 * Per-app search aliases, Commander-style (reference: astroboii47/Commander
 * AppSearchTerms.kt): packageName -> comma-separated search terms.
 * Stored in SharedPreferences.
 */
class AppAliasStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun aliases(): Map<String, List<String>> =
        prefs.all.mapNotNull { (pkg, value) ->
            (value as? String)
                ?.split(',')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.takeIf { it.isNotEmpty() }
                ?.let { pkg to it }
        }.toMap()

    fun save(packageName: String, terms: String) {
        val normalized = terms.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(", ")
        if (normalized.isBlank()) {
            prefs.edit().remove(packageName).apply()
        } else {
            prefs.edit().putString(packageName, normalized).apply()
        }
    }

    private companion object {
        const val PREFS = "nors_app_aliases"
    }
}
