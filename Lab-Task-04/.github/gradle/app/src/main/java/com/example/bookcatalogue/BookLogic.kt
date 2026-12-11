package com.example.bookcatalogue

/** Sort choices offered by the sort control (R4). */
enum class SortOrder(val label: String) {
    TITLE_A_Z("Title A to Z"),      // default
    NEWEST_FIRST("Newest first")
}

/** Category chips (R3). "All" means no category limit. */
const val CATEGORY_ALL = "All"
val categoryChips: List<String> = listOf(CATEGORY_ALL, "Programming", "Databases", "Networks")

/**
 * R2 + R3: keep the books that match the search text AND the chosen category.
 * Search matches any part of the title or the author, ignoring letter case
 * and outer spaces.
 */
fun filterBooks(books: List<Book>, searchText: String, category: String): List<Book> {
    val query = searchText.trim()
    return books.filter { book ->
        val categoryOk = category == CATEGORY_ALL || book.category == category
        val searchOk = query.isEmpty() ||
            book.title.contains(query, ignoreCase = true) ||
            book.author.contains(query, ignoreCase = true)
        categoryOk && searchOk
    }
}

/**
 * R4: Title A to Z, or Newest first. Books from the same year appear in title
 * order, so title is the tie-breaker for Newest first.
 */
fun sortBooks(books: List<Book>, order: SortOrder): List<Book> = when (order) {
    SortOrder.TITLE_A_Z ->
        books.sortedWith(compareBy<Book, String>(String.CASE_INSENSITIVE_ORDER) { it.title })
    SortOrder.NEWEST_FIRST ->
        books.sortedWith(
            compareByDescending<Book> { it.year }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
        )
}

/** The visible list is always derived from the state, never stored. */
fun visibleBooks(
    books: List<Book>,
    searchText: String,
    category: String,
    order: SortOrder
): List<Book> = sortBooks(filterBooks(books, searchText, category), order)

/** R6: "Showing X of 12 · Reading list: Y" */
fun resultLine(shown: Int, total: Int, readingListCount: Int): String =
    "Showing $shown of $total · Reading list: $readingListCount"
