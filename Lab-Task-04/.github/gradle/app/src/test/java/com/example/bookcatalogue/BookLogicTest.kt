package com.example.bookcatalogue

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Plain JVM tests of the same functions the screen uses.
 * Run with: ./gradlew test   (or right-click the file in Android Studio > Run)
 */
class BookLogicTest {

    private val books = sampleBooks

    private fun titles(
        search: String = "",
        category: String = CATEGORY_ALL,
        order: SortOrder = SortOrder.TITLE_A_Z
    ) = visibleBooks(books, search, category, order).map { it.title }

    // ---------- Data ----------

    @Test
    fun hasTwelveBooksInSheetOrder() {
        assertEquals(12, books.size)
        assertEquals((1..12).toList(), books.map { it.id })
        assertEquals("Kotlin Basics", books.first().title)
        assertEquals("Query Optimisation", books.last().title)
    }

    // ---------- Dry-run exercise 1 ----------

    @Test
    fun dryRun1_collectionResults() {
        assertEquals(4, books.count { it.category == "Databases" })
        assertEquals(
            listOf(
                "Android with Compose", "SQL in Practice", "NoSQL Databases",
                "Algorithms Explained", "Query Optimisation"
            ),
            books.filter { it.year >= 2022 }.map { it.title }
        )
        assertFalse(books.any { it.author.startsWith("Z") })
        assertEquals(
            3,
            books.count { it.title.contains("data", true) || it.author.contains("data", true) }
        )
    }

    // ---------- R2 search ----------

    @Test
    fun search_ignoresCaseAndOuterSpaces() {
        assertEquals(listOf("Clean Code Habits"), titles(search = "  CLEAN "))
    }

    @Test
    fun search_matchesAuthor() {
        assertEquals(listOf("Kotlin Basics"), titles(search = "sara mal"))
    }

    @Test
    fun search_an_matchesCleanCodeHabitsThroughTitleAndAuthor() {
        // "Cle-an" in the title and "Kamr-an" in the author.
        assertTrue("Clean Code Habits" in titles(search = "an"))
    }

    // ---------- R3 category ----------

    @Test
    fun category_limitsAndCombinesWithSearch() {
        assertEquals(4, titles(category = "Databases").size)
        assertEquals(listOf("Routing and Switching"), titles(search = "an", category = "Networks"))
    }

    // ---------- R4 sort ----------

    @Test
    fun sort_titleAtoZ_isDefault() {
        assertEquals("Algorithms Explained", titles().first())
        assertEquals("Wireless Networks", titles().last())
    }

    @Test
    fun sort_newestFirst_sameYearUsesTitleOrder() {
        assertEquals(
            listOf("Android with Compose", "Query Optimisation"),
            titles(order = SortOrder.NEWEST_FIRST).take(2)
        )
        assertEquals("Routing and Switching", titles(order = SortOrder.NEWEST_FIRST).last())
    }

    // ---------- R6 result line ----------

    @Test
    fun resultLine_format() {
        assertEquals("Showing 12 of 12 · Reading list: 0", resultLine(12, 12, 0))
    }

    // ---------- R7 empty state ----------

    @Test
    fun noMatch_givesEmptyList() {
        assertEquals(emptyList<String>(), titles(search = "zz"))
    }

    // ---------- Dry-run exercise 2 (state trace) ----------

    @Test
    fun dryRun2_traceOfTheScreen() {
        var search = ""
        var category = CATEGORY_ALL
        var order = SortOrder.TITLE_A_Z
        var readingList = setOf<Int>()
        fun shown() = visibleBooks(books, search, category, order)
        fun line() = resultLine(shown().size, books.size, readingList.size)

        assertEquals("Showing 12 of 12 · Reading list: 0", line())
        assertEquals("Algorithms Explained", shown().first().title)

        readingList = readingList + 7                       // add Routing and Switching
        assertEquals("Showing 12 of 12 · Reading list: 1", line())
        assertEquals("Algorithms Explained", shown().first().title)

        category = "Networks"                               // choose Networks
        assertEquals("Showing 3 of 12 · Reading list: 1", line())
        assertEquals("Network Fundamentals", shown().first().title)

        search = "an"                                       // type an
        assertEquals("Showing 1 of 12 · Reading list: 1", line())
        assertEquals("Routing and Switching", shown().first().title)

        category = CATEGORY_ALL                             // choose All
        assertEquals("Showing 6 of 12 · Reading list: 1", line())
        assertEquals("Algorithms Explained", shown().first().title)

        order = SortOrder.NEWEST_FIRST                      // choose Newest first
        assertEquals("Showing 6 of 12 · Reading list: 1", line())
        assertEquals("Android with Compose", shown().first().title)

        search = "zz"                                       // type zz
        assertEquals("Showing 0 of 12 · Reading list: 1", line())
        assertEquals(emptyList<Book>(), shown())

        search = ""                                         // tap Clear filters
        category = CATEGORY_ALL                             // (sort + reading list untouched)
        assertEquals("Showing 12 of 12 · Reading list: 1", line())
        assertEquals("Android with Compose", shown().first().title)
        assertEquals(SortOrder.NEWEST_FIRST, order)
        assertEquals(setOf(7), readingList)
    }
}
