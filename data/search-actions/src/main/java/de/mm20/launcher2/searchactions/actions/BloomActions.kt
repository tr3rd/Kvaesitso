package de.mm20.launcher2.searchactions.actions

import android.content.Context
import android.content.Intent
import android.net.Uri
import de.mm20.launcher2.ktx.tryStartActivity

/**
 * nors-launcher: opens Bloom's capture screen via the bloom://capture deep link.
 * Bloom package: com.rrajath.grove (Bloom, formerly Grove); legacy grove:// scheme also works.
 */
data class BloomCaptureAction(
    override val label: String = "Capture in Bloom",
) : SearchAction {
    override val icon: SearchActionIcon = SearchActionIcon.Note
    override val iconColor: Int = 0
    override val customIcon: String? = null

    override fun start(context: Context) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("bloom://capture")).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.tryStartActivity(intent)
    }
}

/**
 * nors-launcher: opens Bloom with its own note search already executed
 * (bloom://search/<query> deep link).
 */
data class BloomSearchAction(
    override val label: String,
    val query: String,
) : SearchAction {
    override val icon: SearchActionIcon = SearchActionIcon.Note
    override val iconColor: Int = 0
    override val customIcon: String? = null

    override fun start(context: Context) {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("bloom://search/${Uri.encode(query)}")
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.tryStartActivity(intent)
    }
}

/**
 * nors-launcher: launches Discord, falling back to discord.com in the browser
 * when the app is not installed.
 */
data class DiscordAction(
    override val label: String = "Open Discord",
) : SearchAction {
    override val icon: SearchActionIcon = SearchActionIcon.Search
    override val iconColor: Int = 0
    override val customIcon: String? = null

    override fun start(context: Context) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage("com.discord")
        if (launchIntent != null) {
            context.tryStartActivity(
                launchIntent.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
            )
        } else {
            context.tryStartActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.com")).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            )
        }
    }
}