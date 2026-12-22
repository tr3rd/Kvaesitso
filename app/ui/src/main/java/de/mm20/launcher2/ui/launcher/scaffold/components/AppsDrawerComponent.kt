package de.mm20.launcher2.ui.launcher.scaffold.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.mm20.launcher2.applications.AppRepository
import de.mm20.launcher2.icons.IconService
import de.mm20.launcher2.search.Application
import de.mm20.launcher2.ui.component.ShapedLauncherIcon
import de.mm20.launcher2.ui.launcher.scaffold.LauncherScaffoldState
import de.mm20.launcher2.ui.locals.LocalGridSettings
import kotlinx.collections.immutable.toImmutableList
import org.koin.compose.koinInject

/**
 * nors-launcher: all-apps drawer as a scaffold component (swipe left by default).
 * The semi-transparent background and wallpaper blur are handled by the scaffold
 * (drawBackground = true).
 *
 * Performance note: unlike the search grid's GridItem, these tiles deliberately avoid
 * SearchableItemVM — no per-app notification/badge/tag subscriptions and no
 * SharedTransitionLayout. The drawer lists 100+ apps; one SearchableItemVM per app
 * (each subscribing to the global notification flow in SearchableItemVM.notifications)
 * was the cause of scroll jank. Tiles here only collect an icon flow.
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
        val iconService: IconService = koinInject()

        val apps by appRepository.findMany()
            .collectAsState(initial = emptyList<Application>().toImmutableList())

        val columnCount = LocalGridSettings.current.columnCount
        val iconSize = LocalGridSettings.current.iconSize

        val sortedApps = remember(apps) {
            apps.sortedBy { it.label.lowercase() }.toImmutableList()
        }

        LazyVerticalGrid(
            modifier = modifier.fillMaxSize(),
            columns = GridCells.Fixed(columnCount),
            contentPadding = insets,
        ) {
            items(sortedApps, key = { it.key }) { app ->
                DrawerAppTile(
                    app = app,
                    iconService = iconService,
                    iconSize = iconSize,
                )
            }
        }
    }

    @Composable
    private fun DrawerAppTile(
        app: Application,
        iconService: IconService,
        iconSize: Int,
    ) {
        val context = LocalContext.current
        val iconFlow = remember(app.key, iconSize) { iconService.getIcon(app, iconSize) }
        val icon by iconFlow.collectAsState(initial = null)
        val showLabels = LocalGridSettings.current.showLabels
        val labelSize = LocalGridSettings.current.labelSize

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { app.launch(context, null) }
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ShapedLauncherIcon(
                size = iconSize.dp,
                icon = { icon },
            )
            if (showLabels) {
                Text(
                    text = app.label,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = labelSize.sp,
                )
            }
        }
    }
}