package de.mm20.launcher2.ui.launcher.scaffold.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import de.mm20.launcher2.applications.AppRepository
import de.mm20.launcher2.search.Application
import de.mm20.launcher2.ui.launcher.search.common.grid.GridItem
import de.mm20.launcher2.ui.launcher.scaffold.LauncherScaffoldState
import de.mm20.launcher2.ui.locals.LocalGridSettings
import kotlinx.collections.immutable.toImmutableList
import org.koin.compose.koinInject

/**
 * Full grid of all installed apps (the "app drawer"), opened by a configurable gesture.
 * The semi-transparent background and wallpaper blur are handled by the scaffold
 * (drawBackground = true), keeping the wallpaper visible behind the apps.
 *
 * Tiles reuse [GridItem] from the search results, so tap-to-launch, long-press
 * details popup, icon loading and the user's grid/icon settings all behave the
 * same as in search.
 */
internal object AppsDrawerComponent : ScaffoldComponent() {

    override val drawBackground: Boolean = true
    override val showSearchBar: Boolean = false
    override val hasIme: Boolean = false

    @Composable
    override fun Component(
        modifier: Modifier,
        insets: PaddingValues,
        state: LauncherScaffoldState,
    ) {
        val appRepository: AppRepository = koinInject()
        val apps by appRepository.findMany()
            .collectAsState(initial = emptyList<Application>().toImmutableList())
        val columnCount = LocalGridSettings.current.columnCount

        LazyVerticalGrid(
            modifier = modifier.fillMaxSize(),
            columns = GridCells.Fixed(columnCount),
            contentPadding = insets,
        ) {
            val sorted = apps.sortedBy { it.label.lowercase() }
            items(sorted, key = { it.key }) { app ->
                GridItem(item = app)
            }
        }
    }
}
