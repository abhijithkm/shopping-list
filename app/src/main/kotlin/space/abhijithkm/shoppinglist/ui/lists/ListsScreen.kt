package space.abhijithkm.shoppinglist.ui.lists

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import space.abhijithkm.shoppinglist.R
import space.abhijithkm.shoppinglist.data.ListSummary
import space.abhijithkm.shoppinglist.domain.Limits
import space.abhijithkm.shoppinglist.ui.AppViewModelProvider
import space.abhijithkm.shoppinglist.ui.NameDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListsScreen(
    onOpenList: (Long) -> Unit,
    onOpenCategories: () -> Unit,
    viewModel: ListsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val lists by viewModel.lists.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var creating by rememberSaveable { mutableStateOf(false) }
    var renamingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val deletedMessage = stringResource(R.string.list_deleted)
    val undoLabel = stringResource(R.string.undo)
    val context = LocalContext.current
    val offMessage = stringResource(R.string.notifications_off)
    val settingsLabel = stringResource(R.string.settings)

    /** Says why nothing is pinned, with a way to the app's page in system settings. */
    fun explainNotificationsOff() {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(offMessage, settingsLabel, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) {
                val page = Uri.fromParts("package", context.packageName, null)
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, page))
            }
        }
    }

    val askToNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) explainNotificationsOff()
    }

    fun togglePriority(summary: ListSummary) {
        val marking = !summary.priority
        scope.launch {
            viewModel.setPriority(summary.id, marking)
            if (!marking || NotificationManagerCompat.from(context).areNotificationsEnabled()) return@launch
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                askToNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                explainNotificationsOff()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.lists_title)) },
                actions = {
                    IconButton(onClick = onOpenCategories) {
                        Icon(painterResource(R.drawable.ic_category), stringResource(R.string.categories))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { creating = true }) {
                Icon(Icons.Default.Add, stringResource(R.string.new_list))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val current = lists
        when {
            current == null -> Box(Modifier.fillMaxSize().padding(padding))
            current.isEmpty() -> EmptyLists(Modifier.fillMaxSize().padding(padding))
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(current, key = { it.id }) { summary ->
                    ListCard(
                        summary = summary,
                        onOpen = { onOpenList(summary.id) },
                        onRename = { renamingId = summary.id },
                        onTogglePriority = { togglePriority(summary) },
                        onDelete = {
                            scope.launch {
                                val deleted = viewModel.deleteList(summary.id) ?: return@launch
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = deletedMessage,
                                    actionLabel = undoLabel,
                                    duration = SnackbarDuration.Long,
                                )
                                if (result == SnackbarResult.ActionPerformed) viewModel.restoreList(deleted)
                            }
                        },
                    )
                }
            }
        }
    }

    if (creating) {
        NameDialog(
            title = stringResource(R.string.new_list),
            label = stringResource(R.string.list_name_label),
            confirmLabel = stringResource(R.string.create),
            maxLength = Limits.LIST_NAME,
            onDismiss = { creating = false },
            onSubmit = { viewModel.createList(it) },
        )
    }

    val renaming = lists?.firstOrNull { it.id == renamingId }
    if (renaming != null) {
        NameDialog(
            title = stringResource(R.string.rename_list),
            label = stringResource(R.string.list_name_label),
            confirmLabel = stringResource(R.string.save),
            maxLength = Limits.LIST_NAME,
            initialValue = renaming.name,
            onDismiss = { renamingId = null },
            onSubmit = { viewModel.renameList(renaming.id, it) },
        )
    }
}

@Composable
private fun ListCard(
    summary: ListSummary,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onTogglePriority: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val status = when {
        summary.totalCount == 0 -> stringResource(R.string.list_no_items)
        summary.openCount == 0 ->
            pluralStringResource(R.plurals.list_items_all_done, summary.totalCount, summary.totalCount)
        else -> pluralStringResource(R.plurals.list_items_left, summary.openCount, summary.openCount)
    }
    ElevatedCard(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (summary.priority) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = stringResource(R.string.priority),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 12.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, stringResource(R.string.more_options))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(
                                    if (summary.priority) R.string.remove_priority else R.string.mark_priority,
                                ),
                            )
                        },
                        onClick = {
                            menuOpen = false
                            onTogglePriority()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.rename)) },
                        onClick = {
                            menuOpen = false
                            onRename()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete)) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLists(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.lists_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.lists_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
