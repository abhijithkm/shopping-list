package space.abhijithkm.shoppinglist.ui

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import kotlinx.coroutines.launch
import space.abhijithkm.shoppinglist.R
import space.abhijithkm.shoppinglist.domain.NameError

@Composable
fun nameErrorMessage(error: NameError): String = stringResource(
    when (error) {
        NameError.EMPTY -> R.string.error_name_empty
        NameError.TOO_LONG -> R.string.error_name_too_long
        NameError.TAKEN -> R.string.error_name_taken
    },
)

/**
 * A dialog with one text field, used to name or rename a list or a category.
 * [onSubmit] returns the problem with the text, or null when it was accepted; the dialog then closes.
 */
@Composable
fun NameDialog(
    title: String,
    label: String,
    confirmLabel: String,
    maxLength: Int,
    onDismiss: () -> Unit,
    onSubmit: suspend (String) -> NameError?,
    initialValue: String = "",
) {
    var text by rememberSaveable { mutableStateOf(initialValue) }
    var error by remember { mutableStateOf<NameError?>(null) }
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    fun submit() {
        scope.launch {
            val problem = onSubmit(text)
            if (problem == null) onDismiss() else error = problem
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
            OutlinedTextField(
                value = text,
                onValueChange = {
                    if (it.length <= maxLength) {
                        text = it
                        error = null
                    }
                },
                label = { Text(label) },
                singleLine = true,
                isError = error != null,
                supportingText = error?.let { problem -> { Text(nameErrorMessage(problem)) } },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.focusRequester(focusRequester),
            )
        },
        confirmButton = { TextButton(onClick = { submit() }) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
