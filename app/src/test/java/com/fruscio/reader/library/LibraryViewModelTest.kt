package com.fruscio.reader.library

import org.junit.Assert.*
import org.junit.Test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.mockito.kotlin.*
import kotlinx.coroutines.flow.MutableStateFlow
import com.fruscio.reader.data.EbookEntity
import com.fruscio.reader.repository.LibraryRepository
import com.fruscio.reader.ui.ScreenSelectionTab
import com.fruscio.reader.data.BookDao
import com.fruscio.reader.library.CoverManager
import com.fruscio.reader.library.LibraryConfig
import com.fruscio.reader.library.LibraryScanner

class LibraryViewModelTest {
    @Test
    fun toggleAuthorExpansion_addsAndRemoves() {
        val bookDao: BookDao = mock()
        whenever(bookDao.getAllBooksFlow()).thenReturn(MutableStateFlow(emptyList()))
        val scanner: LibraryScanner = mock()
        val coverManager: CoverManager = mock()
        val libraryConfig: LibraryConfig = mock()
        whenever(libraryConfig.rootPathFlow).thenReturn(MutableStateFlow("/"))
        val repo = LibraryRepository(bookDao, scanner, coverManager, libraryConfig)
        val vm = LibraryViewModel(repo)

        assertTrue(vm.getExpandedAuthorsForTests().isEmpty())
        vm.toggleAuthorExpansion("Autore")
        assertTrue(vm.getExpandedAuthorsForTests().contains("Autore"))
        vm.toggleAuthorExpansion("Autore")
        assertFalse(vm.getExpandedAuthorsForTests().contains("Autore"))
    }

    @Test
    fun reading_ignoresSearch_andPutsTheLastReadFirst() = runBlocking {
        fun book(id: Long, progression: Double, lastReadAt: Long) = EbookEntity(
            id = id, title = "Book $id", author = null, filePath = "/$id.epub", lastLocationJson = null,
            format = "EPUB", coverPath = null, progression = progression, lastReadAt = lastReadAt, lastModified = 0
        )
        val bookDao: BookDao = mock()
        whenever(bookDao.getAllBooksFlow()).thenReturn(MutableStateFlow(listOf(book(1, 0.2, 10), book(2, 0.0, 0), book(3, 1.0, 30), book(4, 0.5, 20))))
        val libraryConfig: LibraryConfig = mock()
        whenever(libraryConfig.rootPathFlow).thenReturn(MutableStateFlow("/"))
        whenever(libraryConfig.rootPath).thenReturn("/")
        val vm = LibraryViewModel(LibraryRepository(bookDao, mock(), mock(), libraryConfig))
        vm.onPermissionResult(true)
        vm.onQueryChange("Book 1")

        val state = withTimeout(5000) { vm.uiState.first { it.query == "Book 1" && it.reading.size == 2 } }
        assertEquals(listOf(4L, 1L), state.reading.map { it.id })
        assertEquals(ScreenSelectionTab.Library, state.screenSelectionTab)
        // Finished books go last, whatever the order.
        vm.onQueryChange("")
        val all = withTimeout(5000) { vm.uiState.first { it.query == "" && it.books.size == 4 } }
        assertEquals(listOf(4L, 2L, 1L, 3L), all.books.map { it.id })
    }
}
