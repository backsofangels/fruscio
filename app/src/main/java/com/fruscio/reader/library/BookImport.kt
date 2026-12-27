package com.fruscio.reader.library

import java.io.File
import java.io.InputStream

enum class ImportResult { ADDED, EXISTS, UNSUPPORTED, FAILED }

private val IMPORTABLE = setOf("epub", "cbz", "cbr")

/** Copies a picked file into the library folder. Never overwrites a file that is already there. */
fun importBook(folder: File, displayName: String?, open: () -> InputStream?): ImportResult {
    // The name comes from another app: only its last part, so it cannot point outside the folder.
    val name = File(displayName.orEmpty()).name
    if (name.substringAfterLast('.', "").lowercase() !in IMPORTABLE) return ImportResult.UNSUPPORTED
    val target = File(folder, name)
    if (target.exists()) return ImportResult.EXISTS
    var part: File? = null
    return try {
        // Copied under another extension first: the scanner never sees half a book.
        val tmp = File.createTempFile("import", ".part", folder).also { part = it }
        val source = open() ?: return ImportResult.FAILED
        source.use { input -> tmp.outputStream().use { input.copyTo(it) } }
        if (tmp.renameTo(target)) ImportResult.ADDED else ImportResult.FAILED
    } catch (e: Exception) {
        android.util.Log.e("BookImport", "Cannot copy $name", e)
        ImportResult.FAILED
    } finally {
        part?.delete()
    }
}
