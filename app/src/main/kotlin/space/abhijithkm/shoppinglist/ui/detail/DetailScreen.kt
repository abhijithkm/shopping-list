package space.abhijithkm.shoppinglist.ui.detail

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import space.abhijithkm.shoppinglist.R
import space.abhijithkm.shoppinglist.data.Category
import space.abhijithkm.shoppinglist.data.Item
import space.abhijithkm.shoppinglist.domain.Limits
import space.abhijithkm.shoppinglist.domain.NameError
import space.abhijithkm.shoppinglist.ui.AppViewModelProvider
import space.abhijithkm.shoppinglist.ui.NameDialog
import space.abhijithkm.shoppinglist.ui.nameErrorMessage

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val current = state) {
        DetailUiState.Loading -> Box(Modifier.fillMaxSize())
        DetailUiState.Missing -> LaunchedEffect(Unit) { onBack() }
        is DetailUiState.Ready -> ReadyContent(current, viewModel, onBack)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun ReadyContent(
    state: DetailUiState.Ready,
    viewModel: DetailViewModel,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var renaming by rememberSaveable { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    val undoLabel = stringResource(R.string.undo)
    val itemDeletedMessage = stringResource(R.string.item_deleted)
    val checkedRemovedMessage = stringResource(R.string.checked_items_removed)

    val selectedCategory = state.categories.firstOrNull { it.id == selectedCategoryId }
        ?: state.categories.firstOrNull { it.isFallback }
        ?: state.categories.firstOrNull()
    val allItems = state.sections.flatMap { it.items }

    /** Runs [action], then offers to take it back for a few seconds. */
    fun withUndo(message: String, action: suspend () -> Unit, undo: suspend () -> Unit) {
        scope.launch {
            action()
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) undo()
        }
    }

    fun deleteItem(item: Item) = withUndo(
        message = itemDeletedMessage,
        action = { viewModel.deleteItem(item) },
        undo = { viewModel.restoreItems(listOf(item)) },
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(state.listName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val total = state.openCount + state.checkedCount
                        if (total > 0) {
                            Text(
                                text = if (state.openCount == 0) {
                                    stringResource(R.string.detail_all_done)
                                } else {
                                    pluralStringResource(R.plurals.detail_left, state.openCount, state.openCount)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.rename_list)) },
                                onClick = {
                                    menuOpen = false
                                    renaming = true
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.uncheck_all)) },
                                enabled = state.checkedCount > 0,
                                onClick = {
                                    menuOpen = false
                                    viewModel.uncheckAll()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.remove_checked)) },
                                enabled = state.checkedCount > 0,
                                onClick = {
                                    menuOpen = false
                                    var removed = emptyList<Item>()
                                    withUndo(
                                        message = checkedRemovedMessage,
                                        action = { removed = viewModel.removeChecked() },
                                        undo = { viewModel.restoreItems(removed) },
                                    )
                                },
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AddItemBar(
                categories = state.categories,
                selected = selectedCategory,
                onSelect = { selectedCategoryId = it },
                onAdd = { name, quantity, categoryId -> viewModel.addItem(name, quantity, categoryId) },
            )
        },
    ) { padding ->
        if (state.sections.isEmpty()) {
            EmptyList(Modifier.fillMaxSize().padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                state.sections.forEach { section ->
                    stickyHeader(key = "category-${section.category.id}") {
                        CategoryHeader(section.category.name)
                    }
                    items(section.items, key = { it.id }) { item ->
                        SwipeableItemRow(
                            item = item,
                            onToggle = { checked -> viewModel.setChecked(item.id, checked) },
                            onEdit = { editingId = item.id },
                            onDelete = { deleteItem(item) },
                        )
                    }
                }
            }
        }
    }

    if (renaming) {
        NameDialog(
            title = stringResource(R.string.rename_list),
            label = stringResource(R.string.list_name_label),
            confirmLabel = stringResource(R.string.save),
            maxLength = Limits.LIST_NAME,
            initialValue = state.listName,
            onDismiss = { renaming = false },
            onSubmit = { viewModel.renameList(it) },
        )
    }

    val editing = allItems.firstOrNull { it.id == editingId }
    if (editing != null) {
        EditItemDialog(
            item = editing,
            categories = state.categories,
            onDismiss = { editingId = null },
            onSave = { name, quantity, categoryId -> viewModel.updateItem(editing.id, name, quantity, categoryId) },
            onDelete = {
                editingId = null
                deleteItem(editing)
            },
        )
    }
}

@Composable
private fun CategoryHeader(name: String) {
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableItemRow(
    item: Item,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    // The swipe only triggers the delete; the row is never left in the "dismissed" state. That state is
    // saved per item id, so an item brought back by Undo would otherwise return already swiped away.
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) onDelete()
            false
        },
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        ItemRow(item, onToggle, onEdit, onDelete)
    }
}

@Composable
private fun ItemRow(
    item: Item,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val deleteLabel = stringResource(R.string.delete)
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // Swiping is not possible with a screen reader, so the same delete is offered as an action.
                .semantics { customActions = listOf(CustomAccessibilityAction(deleteLabel) { onDelete(); true }) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .toggleable(value = item.checked, role = Role.Checkbox, onValueChange = onToggle)
                    .padding(start = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = item.checked, onCheckedChange = null)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyLarge,
                        textDecoration = if (item.checked) TextDecoration.LineThrough else null,
                        color = if (item.checked) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                    if (item.quantity.isNotEmpty()) {
                        Text(
                            text = item.quantity,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, stringResource(R.string.edit_item_named, item.name))
            }
        }
    }
}

/** A category choice; the selected one shows a tick as well as a colour, so colour is not the only cue. */
@Composable
private fun CategoryChip(category: Category, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(category.name) },
        leadingIcon = if (selected) {
            {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun EmptyList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.detail_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.detail_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

/** Category chips, a name field, a quantity field and the add button, kept above the keyboard. */
@Composable
private fun AddItemBar(
    categories: List<Category>,
    selected: Category?,
    onSelect: (Long) -> Unit,
    onAdd: suspend (name: String, quantity: String, categoryId: Long) -> NameError?,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val chipRowState = rememberLazyListState()

    // The default category ("Other") is the last chip; scroll it into view so the selection is visible.
    LaunchedEffect(selected?.id, categories.size) {
        val index = categories.indexOfFirst { it.id == selected?.id }
        if (index >= 0 && chipRowState.layoutInfo.visibleItemsInfo.none { it.index == index }) {
            chipRowState.animateScrollToItem(index)
        }
    }

    fun submit() {
        val category = selected ?: return
        if (name.isBlank()) return
        scope.launch {
            if (onAdd(name, quantity, category.id) == null) {
                name = ""
                quantity = ""
            }
        }
    }

    Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .imePadding()
                .padding(vertical = 8.dp),
        ) {
            LazyRow(
                state = chipRowState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(categories, key = { it.id }) { category ->
                    CategoryChip(
                        category = category,
                        selected = category.id == selected?.id,
                        onClick = { onSelect(category.id) },
                    )
                }
            }
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= Limits.ITEM_NAME) name = it },
                    modifier = Modifier.weight(1f),
                    label = { Text(stringResource(R.string.add_item_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { if (it.length <= Limits.QUANTITY) quantity = it },
                    modifier = Modifier.width(96.dp),
                    label = { Text(stringResource(R.string.quantity_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                )
                FilledIconButton(onClick = { submit() }, enabled = name.isNotBlank()) {
                    Icon(Icons.Default.Add, stringResource(R.string.add_item_button))
                }
            }
        }
    }
}

@Suppress("AutoboxingStateCreation") // rememberSaveable keeps a plain boxed Long state saveable.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditItemDialog(
    item: Item,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: suspend (name: String, quantity: String, categoryId: Long) -> NameError?,
    onDelete: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(item.name) }
    var quantity by rememberSaveable { mutableStateOf(item.quantity) }
    var categoryId by rememberSaveable { mutableStateOf(item.categoryId) }
    var error by remember { mutableStateOf<NameError?>(null) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_item)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        if (it.length <= Limits.ITEM_NAME) {
                            name = it
                            error = null
                        }
                    },
                    label = { Text(stringResource(R.string.item_name_label)) },
                    singleLine = true,
                    isError = error != null,
                    supportingText = error?.let { problem -> { Text(nameErrorMessage(problem)) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { if (it.length <= Limits.QUANTITY) quantity = it },
                    label = { Text(stringResource(R.string.quantity_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.category_label), style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    categories.forEach { category ->
                        CategoryChip(
                            category = category,
                            selected = category.id == categoryId,
                            onClick = { categoryId = category.id },
                        )
                    }
                }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.delete))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    scope.launch {
                        val problem = onSave(name, quantity, categoryId)
                        if (problem == null) onDismiss() else error = problem
                    }
                },
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
