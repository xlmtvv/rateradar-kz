package kz.edu.kbtu.rateradar.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.usecase.UpdateFavoriteNoteUseCase
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme

/** A dialog to edit the personal note of a favorite office. An empty note clears it. */
@Composable
fun NoteDialog(
    officeName: String,
    note: String,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val maxLength = UpdateFavoriteNoteUseCase.MAX_LENGTH
    val isTooLong = note.length > maxLength
    val focusRequester = remember { FocusRequester() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.note_dialog_title, officeName),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        text = {
            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                label = { Text(stringResource(R.string.note)) },
                isError = isTooLong,
                minLines = 2,
                maxLines = 4,
                supportingText = {
                    Row {
                        if (isTooLong) Text(stringResource(R.string.note_too_long))
                        Spacer(Modifier.weight(1f))
                        Text(stringResource(R.string.note_counter, note.length, maxLength))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
            )
            // The keyboard opens right away, so the user can start typing. The request stays next to the field:
            // the dialog has its own window, and after a rotation the field must be on screen before it takes focus.
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !isTooLong) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Preview
@Composable
private fun NoteDialogPreview() {
    RateRadarTheme(darkTheme = false) {
        NoteDialog(
            officeName = "TRUMP (АКА)",
            note = "Good rates, small queue",
            onNoteChange = {},
            onSave = {},
            onDismiss = {},
        )
    }
}
