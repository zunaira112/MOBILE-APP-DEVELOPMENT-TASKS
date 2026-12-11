package com.example.bookcatalogue

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Saves a set of book ids as a list, so it survives rotation. */
private val idSetSaver = listSaver<Set<Int>, Int>(
    save = { it.toList() },
    restore = { it.toSet() }
)

/**
 * The catalogue screen.
 *
 * All state is hoisted here: search text, category, sort order, the reading
 * list (as book ids) and the expanded cards (as book ids). Everything uses
 * rememberSaveable, so it survives rotation. The visible list is DERIVED from
 * that state, it is not stored.
 */
@Composable
fun BookCatalogueScreen(
    modifier: Modifier = Modifier,
    books: List<Book> = sampleBooks
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(CATEGORY_ALL) }
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.TITLE_A_Z) }
    var readingList by rememberSaveable(stateSaver = idSetSaver) { mutableStateOf(emptySet<Int>()) }
    var expandedIds by rememberSaveable(stateSaver = idSetSaver) { mutableStateOf(emptySet<Int>()) }

    // Derived, not stored: recalculated only when one of its inputs changes.
    val shownBooks = remember(books, searchText, category, sortOrder) {
        visibleBooks(books, searchText, category, sortOrder)
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(
            text = "Book Catalogue",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // R2: search
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Search title or author") },
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default,
            modifier = Modifier.fillMaxWidth().testTag("search")
        )

        // R3: category chips
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categoryChips.forEach { chip ->
                FilterChip(
                    selected = category == chip,
                    onClick = { category = chip },
                    label = { Text(chip) },
                    modifier = Modifier.testTag("chip_$chip")
                )
            }
        }

        // R4: sort control
        Row(
            modifier = Modifier.padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Sort:", style = MaterialTheme.typography.labelLarge)
            SortOrder.values().forEach { option ->
                FilterChip(
                    selected = sortOrder == option,
                    onClick = { sortOrder = option },
                    label = { Text(option.label) }
                )
            }
        }

        // R6: result line
        Text(
            text = resultLine(shownBooks.size, books.size, readingList.size),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        if (shownBooks.isEmpty()) {
            // R7: empty state. Clear filters resets ONLY search and category.
            EmptyState(
                onClearFilters = {
                    searchText = ""
                    category = CATEGORY_ALL
                }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // R8: every item is keyed by its book id.
                items(items = shownBooks, key = { it.id }) { book ->
                    BookCard(
                        book = book,
                        expanded = book.id in expandedIds,
                        inReadingList = book.id in readingList,
                        onCardClick = {
                            expandedIds = if (book.id in expandedIds) {
                                expandedIds - book.id
                            } else {
                                expandedIds + book.id
                            }
                        },
                        onToggleReadingList = {
                            readingList = if (book.id in readingList) {
                                readingList - book.id
                            } else {
                                readingList + book.id
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * R1: a stateless card. It owns no state: it receives its data and reports
 * taps through lambdas.
 */
@Composable
fun BookCard(
    book: Book,
    expanded: Boolean,
    inReadingList: Boolean,
    onCardClick: () -> Unit,
    onToggleReadingList: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = "by ${book.author}", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = book.category,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            if (expanded) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Year: ${book.year}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Book id: ${book.id}", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // R5: Add / Remove toggles the book on the reading list.
            if (inReadingList) {
                OutlinedButton(onClick = onToggleReadingList) { Text("Remove") }
            } else {
                Button(onClick = onToggleReadingList) { Text("Add") }
            }
        }
    }
}

@Composable
private fun EmptyState(onClearFilters: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "No books match your search.",
            style = MaterialTheme.typography.titleMedium
        )
        Button(onClick = onClearFilters) { Text("Clear filters") }
    }
}
