# Book Catalogue – Lab Task 04

**The University of Azad Jammu and Kashmir – Department of Software Engineering**
Mobile Application Development Lab · Seventh Semester · Session 2023-27 (SE)
Lab Instructor: Engr. Fahad Nisar

**Name:** ____________________  **Roll No:** ____________________

A searchable, filterable and sortable book catalogue built with **Kotlin** and **Jetpack Compose** (Material 3).
It uses an immutable `data class`, collection operations, a `LazyColumn` with stable keys, hoisted state and an empty state.

## Project structure

| File | Purpose |
|---|---|
| `app/src/main/java/com/example/bookcatalogue/Book.kt` | Immutable `Book` data class and the 12 sample books (same order as the lab sheet) |
| `app/src/main/java/com/example/bookcatalogue/BookLogic.kt` | Pure Kotlin: search, category filter, sorting, result line (no Android code) |
| `app/src/main/java/com/example/bookcatalogue/BookCatalogueScreen.kt` | **The new screen file**: hoisted state, `LazyColumn`, stateless `BookCard`, empty state |
| `app/src/main/java/com/example/bookcatalogue/MainActivity.kt` | Shows `BookCatalogueScreen()` |
| `app/src/test/java/com/example/bookcatalogue/BookLogicTest.kt` | JVM unit tests, including both dry-run exercises |

Earlier lab screens are not touched. To use the screen inside an existing project, copy `Book.kt`, `BookLogic.kt` and `BookCatalogueScreen.kt` and call `BookCatalogueScreen()` from any `setContent { }`.

## How to run

1. Open the project folder in **Android Studio** (Koala or newer) and wait for Gradle sync (needs internet the first time).
2. Pick an emulator or a phone and press **Run**.
3. Unit tests: `./gradlew test`.

## How each rule is implemented

| Rule | Where / how |
|---|---|
| R1 | `BookCard` is stateless: it receives `book`, `expanded`, `inReadingList` and reports taps with `onCardClick` / `onToggleReadingList`. It shows title, author, category; tapping expands it to show year and book id. |
| R2 | `filterBooks`: `searchText.trim()` then `contains(query, ignoreCase = true)` on title **or** author. |
| R3 | Category `FilterChip`s (All, Programming, Databases, Networks); `filterBooks` applies the category **and** the search together. |
| R4 | `sortBooks`: Title A to Z (default) and Newest first. Newest first uses year descending, then title as tie-breaker. |
| R5 | Add / Remove button on every card toggles the book id in `readingList` (a `Set<Int>`). It is kept in the screen, so it survives search, filter, sort and rotation. |
| R6 | `resultLine()` → `Showing X of 12 · Reading list: Y`. |
| R7 | When the derived list is empty the screen shows *No books match your search.* and a **Clear filters** button that resets **only** search and category. |
| R8 | `items(items = shownBooks, key = { it.id })` and the expanded cards are stored as a set of book ids, so an expanded card stays expanded on the same book. |

**State** (all hoisted in `BookCatalogueScreen`, all `rememberSaveable`, so it survives rotation): `searchText`, `category`, `sortOrder`, `readingList` (book ids), `expandedIds` (book ids).
The visible list is **derived** with `remember(books, searchText, category, sortOrder) { visibleBooks(...) }` and is never stored.

## Dry-run exercise 1 – Collection results

| Expression | Predicted (on paper) | Actual result |
|---|---|---|
| `count { it.category == "Databases" }` | 4 (ids 2, 5, 9, 12) | 4 |
| `filter { it.year >= 2022 }.map { it.title }` | Android with Compose, SQL in Practice, NoSQL Databases, Algorithms Explained, Query Optimisation | `[Android with Compose, SQL in Practice, NoSQL Databases, Algorithms Explained, Query Optimisation]` |
| `any { it.author.startsWith("Z") }` | false (no author starts with Z) | false |
| books whose title or author contains "data" (ignore case) | 3 (Database Design, Data Structures, NoSQL Databases) | 3 |

## Dry-run exercise 2 – Trace the screen

(For "type an" and "type zz" the old search text is replaced by the new text.)

| # | Action | Predicted: Showing / Reading list / first card | Actual result |
|---|---|---|---|
| 0 | App starts | Showing 12 of 12 · Reading list: 0 · Algorithms Explained | Showing 12 of 12 · Reading list: 0 · Algorithms Explained |
| 1 | Add *Routing and Switching* | Showing 12 of 12 · Reading list: 1 · Algorithms Explained | Showing 12 of 12 · Reading list: 1 · Algorithms Explained |
| 2 | Choose **Networks** | Showing 3 of 12 · Reading list: 1 · Network Fundamentals | Showing 3 of 12 · Reading list: 1 · Network Fundamentals |
| 3 | Type **an** | Showing 1 of 12 · Reading list: 1 · Routing and Switching | Showing 1 of 12 · Reading list: 1 · Routing and Switching |
| 4 | Choose **All** | Showing 6 of 12 · Reading list: 1 · Algorithms Explained | Showing 6 of 12 · Reading list: 1 · Algorithms Explained |
| 5 | Choose **Newest first** | Showing 6 of 12 · Reading list: 1 · Android with Compose | Showing 6 of 12 · Reading list: 1 · Android with Compose |
| 6 | Type **zz** | Showing 0 of 12 · Reading list: 1 · empty state | Showing 0 of 12 · Reading list: 1 · empty state |
| 7 | Tap **Clear filters** | Showing 12 of 12 · Reading list: 1 · Android with Compose (sort stays Newest first, reading list stays 1) | Showing 12 of 12 · Reading list: 1 · Android with Compose |

How the "actual" column was produced: the exact functions the screen calls (`visibleBooks`, `resultLine`) were run in `BookLogicTest.dryRun1_collectionResults` and `BookLogicTest.dryRun2_traceOfTheScreen`; both pass (`./gradlew test`).

Why 6 books at step 4: "an" appears in Algorithms Explained (Nadia Rehm**an**), Android with Compose, Cle**an** Code Habits, Data Structures (Imr**an** Haider), Routing **an**d Switching and SQL in Practice (S**an**a Javed).

## Emulator check

Tick after running the app on an emulator / device:

- [ ] Full list shows 12 books in Title A to Z order
- [ ] Search, category chips and sort work together
- [ ] Add / Remove marks stay after searching, filtering, sorting and rotating the screen
- [ ] An expanded card stays expanded on the same book after filter / sort
- [ ] Empty state appears for `zz`; Clear filters keeps sort and reading list

## Screenshots

The screenshots were taken from the real app running on an Android emulator (Pixel 6, API 34) by the UI test `ScreenshotTest` in GitHub Actions: full list; Networks + `an`; and `zz` (empty state).

| Full list | Filtered list | Empty state |
|---|---|---|
| ![Full list](screenshots/01_full_list.png) | ![Filtered list](screenshots/02_filtered_list.png) | ![Empty state](screenshots/03_empty_state.png) |

## Viva preparation – short answers

- **Why is the visible list derived instead of stored as state?**
  Because it can be calculated from search, category and sort. A stored copy could get out of date (for example, if one of the three changes and the copy is not updated). Deriving it gives a single source of truth.
- **Why is the reading list stored as a set of ids in the screen, not as a value inside each card?**
  A card is stateless and is removed and recreated while the list is filtered or sorted, so a value inside it would be lost. Ids in the screen survive filtering, sorting and rotation, and the result line can count them.
- **What goes wrong with expanded cards when list items have no key?**
  Compose identifies items by position. After a filter or sort, the card at that position is a different book, so the "expanded" mark would stay on the position and jump to the wrong book. With `key = { it.id }` the state follows the book.
- **Why does Clear filters keep the reading list and sort order?**
  Only search and category are *filters*. Sort order is a display preference and the reading list is the user's own data; resetting them would lose the user's work.
- **Why does searching `an` match Clean Code Habits?**
  Search checks title **or** author, ignoring case. "Cle**an**" contains "an" in the title, and the author "Kamr**an** Shah" does too.
