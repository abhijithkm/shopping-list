package space.abhijithkm.shoppinglist.ui.categories

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import space.abhijithkm.shoppinglist.R
import space.abhijithkm.shoppinglist.domain.Limits
import space.abhijithkm.shoppinglist.ui.AppViewModelProvider
import space.abhijithkm.shoppinglist.ui.NameDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    viewModel: CategoriesViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var adding by rememberSaveable { mutableStateOf(false) }
    var renamingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.categories)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { adding = true }) {
                Icon(Icons.Default.Add, stringResource(R.string.new_category))
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            items(categories, key = { it.id }) { category ->
                ListItem(
                    headlineContent = { Text(category.name) },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { renamingId = category.id }) {
                                Icon(
                                    Icons.Default.Edit,
                                    stringResource(R.string.rename_category_named, category.name),
                                )
                            }
                            // The fallback category stays: it receives the items of deleted categories.
                            if (!category.isFallback) {
                                IconButton(onClick = { deletingId = category.id }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        stringResource(R.string.delete_category_named, category.name),
                                    )
                                }
                            }
                        }
                    },
                )
                HorizontalDivider()
            }
        }
    }

    if (adding) {
        NameDialog(
            title = stringResource(R.string.new_category),
            label = stringResource(R.string.category_name_label),
            confirmLabel = stringResource(R.string.create),
            maxLength = Limits.CATEGORY_NAME,
            onDismiss = { adding = false },
            onSubmit = { viewModel.addCategory(it) },
        )
    }

    val renaming = categories.firstOrNull { it.id == renamingId }
    if (renaming != null) {
        NameDialog(
            title = stringResource(R.string.rename_category),
            label = stringResource(R.string.category_name_label),
            confirmLabel = stringResource(R.string.save),
            maxLength = Limits.CATEGORY_NAME,
            initialValue = renaming.name,
            onDismiss = { renamingId = null },
            onSubmit = { viewModel.renameCategory(renaming.id, it) },
        )
    }

    val deleting = categories.firstOrNull { it.id == deletingId }
    if (deleting != null) {
        val fallbackName = categories.firstOrNull { it.isFallback }?.name.orEmpty()
        AlertDialog(
            onDismissRequest = { deletingId = null },
            title = { Text(stringResource(R.string.delete_category_title)) },
            text = { Text(stringResource(R.string.delete_category_body, deleting.name, fallbackName)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingId = null
                        scope.launch { viewModel.deleteCategory(deleting.id) }
                    },
                ) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deletingId = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}
