package de.mm20.launcher2.ui.settings.appaliases

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import de.mm20.launcher2.applications.AppAliasStore
import de.mm20.launcher2.applications.AppRepository
import de.mm20.launcher2.search.Application
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.component.preferences.PreferenceCategory
import de.mm20.launcher2.ui.component.preferences.PreferenceScreen
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable
data object AppAliasesSettingsRoute : NavKey

/**
 * Commander-style per-app search aliases: type a short term (e.g. "yt") in the
 * launcher search to find the app, even when its name doesn't match.
 */
@Composable
fun AppAliasesSettingsScreen() {
    val appRepository: AppRepository = koinInject()
    val aliasStore: AppAliasStore = koinInject()
    val apps by appRepository.findMany()
        .collectAsState(initial = emptyList<Application>().toImmutableList())
    // Snapshot aliases when the screen opens; each row saves its own edits.
    val aliases = remember { aliasStore.aliases() }

    PreferenceScreen(title = stringResource(R.string.preference_screen_app_aliases)) {
        item {
            PreferenceCategory {
                Text(
                    text = stringResource(R.string.preference_screen_app_aliases_summary),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(apps.sortedBy { it.label.lowercase() }, key = { it.key }) { app ->
            val packageName = app.componentName.packageName
            var terms by remember(packageName) {
                mutableStateOf(aliases[packageName]?.joinToString(", ").orEmpty())
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                OutlinedTextField(
                    value = terms,
                    onValueChange = { newValue ->
                        terms = newValue
                        aliasStore.save(packageName, newValue)
                    },
                    modifier = Modifier.width(160.dp),
                    singleLine = true,
                    label = { Text(stringResource(R.string.preference_screen_app_aliases_field)) },
                    placeholder = {
                        Text(stringResource(R.string.preference_screen_app_aliases_placeholder))
                    },
                )
            }
        }
    }
}
