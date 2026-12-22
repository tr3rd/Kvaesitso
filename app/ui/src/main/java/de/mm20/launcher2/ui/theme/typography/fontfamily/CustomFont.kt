package de.mm20.launcher2.ui.theme.typography.fontfamily

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import java.io.File

/**
 * nors-launcher: resolve a user-imported font file (filesDir/fonts/<fileName>)
 * to a Compose FontFamily. Falls back to the platform sans-serif when the file
 * is missing or cannot be parsed.
 */
fun getCustomFontFamily(context: Context, fileName: String): FontFamily {
    val file = File(context.filesDir, "fonts/$fileName")
    if (!file.exists()) return FontFamily.SansSerif
    return try {
        FontFamily(Typeface.createFromFile(file))
    } catch (e: RuntimeException) {
        FontFamily.SansSerif
    }
}