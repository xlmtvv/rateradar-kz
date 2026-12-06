package kz.edu.kbtu.rateradar.presentation.offices

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.presentation.common.labelRes
import kz.edu.kbtu.rateradar.presentation.components.SelectableMenuItem

/** The city name in the top app bar. Tapping it opens a menu with all cities. */
@Composable
fun CitySelector(
    city: City,
    onCitySelected: (City) -> Unit,
) {
    var isMenuOpen by remember { mutableStateOf(false) }
    val cityName = stringResource(city.labelRes())
    val description = stringResource(R.string.change_city, cityName)

    Box {
        TextButton(
            onClick = { isMenuOpen = true },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            modifier = Modifier.semantics { contentDescription = description },
        ) {
            Text(text = cityName, style = MaterialTheme.typography.titleLarge)
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = isMenuOpen, onDismissRequest = { isMenuOpen = false }) {
            City.entries.forEach { item ->
                SelectableMenuItem(
                    text = stringResource(item.labelRes()),
                    isSelected = item == city,
                    onClick = {
                        isMenuOpen = false
                        onCitySelected(item)
                    },
                )
            }
        }
    }
}
