package scrabble.feature.words.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import ngz.markov.scrabbletraining.R
import scrabble.repository.OrderByType
import scrabble.repository.SearchType
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

/** Search mode and ordering pickers of the dictionary search criteria. */
@Composable
fun SearchFilterBar(
    searchType: SearchType,
    orderBy: OrderByType,
    onSearchTypeChange: (SearchType) -> Unit,
    onOrderByChange: (OrderByType) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.small)) {
        DropdownPicker(
            label = translatedString(R.string.search_mode_label),
            selectedLabel = searchType.displayLabel(),
            options = SearchType.entries.map { it.displayLabel() to it },
            onOptionChange = onSearchTypeChange,
        )
        DropdownPicker(
            label = translatedString(R.string.order_results_label),
            selectedLabel = orderBy.displayLabel(),
            options = OrderByType.entries.map { it.displayLabel() to it },
            onOptionChange = onOrderByChange,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> DropdownPicker(
    label: String,
    selectedLabel: String,
    options: List<Pair<String, T>>,
    onOptionChange: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(text = label) },
            trailingIcon = {
                DropdownMenuTrailingIcon()
            },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize(),
        ) {
            options.forEach { (optionLabel, option) ->
                DropdownMenuItem(
                    text = { Text(text = optionLabel) },
                    onClick = {
                        onOptionChange(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ExposedDropdownMenuBoxScope.DropdownMenuTrailingIcon() {
    Icon(painter = painterResource(R.drawable.ic_symbol_arrow_drop_down), contentDescription = null)
}

@Composable
private fun SearchType.displayLabel(): String =
    when (this) {
        SearchType.START_WITH -> translatedString(R.string.search_mode_start_with)
        SearchType.END_WITH -> translatedString(R.string.search_mode_end_with)
        SearchType.MIDDLE_IN -> translatedString(R.string.search_mode_middle_in)
        SearchType.WITH_CHARS -> translatedString(R.string.search_mode_with_chars)
    }

@Composable
private fun OrderByType.displayLabel(): String =
    when (this) {
        OrderByType.ALPHABETICAL -> translatedString(R.string.order_alphabetical)
        OrderByType.SIZE -> translatedString(R.string.order_size)
    }
