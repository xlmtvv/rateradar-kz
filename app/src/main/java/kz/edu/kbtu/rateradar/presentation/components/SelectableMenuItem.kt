package kz.edu.kbtu.rateradar.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics

/** A menu item with a check mark when it is the current choice. */
@Composable
fun SelectableMenuItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = onClick,
        leadingIcon = {
            if (isSelected) Icon(Icons.Filled.Check, contentDescription = null)
        },
        modifier = Modifier.semantics { selected = isSelected },
    )
}
