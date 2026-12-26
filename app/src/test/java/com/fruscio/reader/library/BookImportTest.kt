package com.fruscio.reader.library

import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.file.Files

class BookImportTest {
    @Test
    fun copies_neverOverwrites_andRefusesOtherFiles() {
        val dir = Files.createTempDirectory("import").toFile()
        val folder = java.io.File(dir, "books").apply { mkdirs() }

        assertEquals(ImportResult.ADDED, importBook(folder, "a.EPUB") { "one".byteInputStream() })
        assertEquals(ImportResult.EXISTS, importBook(folder, "a.EPUB") { "two".byteInputStream() })
        assertEquals("one", java.io.File(folder, "a.EPUB").readText())
        assertEquals(ImportResult.UNSUPPORTED, importBook(folder, "a.pdf") { "x".byteInputStream() })
        assertEquals(ImportResult.UNSUPPORTED, importBook(folder, null) { "x".byteInputStream() })
        assertEquals(ImportResult.FAILED, importBook(folder, "b.cbz") { throw java.io.IOException("gone") })
        // A path in the name stays inside the folder, and no partial file is left behind.
        assertEquals(ImportResult.ADDED, importBook(folder, "../c.epub") { "x".byteInputStream() })
        assertEquals(listOf("a.EPUB", "c.epub"), folder.list()!!.sorted())
        dir.deleteRecursively()
        Unit
    }
}
