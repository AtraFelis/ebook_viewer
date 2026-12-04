package dev.example.ebookviewer

import android.app.Application
import dev.example.ebookviewer.data.BookmarkRepository
import dev.example.ebookviewer.data.LibraryPreferencesRepository
import dev.example.ebookviewer.data.LibraryRepository
import dev.example.ebookviewer.data.ReaderSettingsRepository
import dev.example.ebookviewer.data.managedPdfFiles
import dev.example.ebookviewer.library.cover.BookCoverStore
import dev.example.ebookviewer.reader.ReadingHintState
import java.io.File
import java.util.concurrent.Executors

class ReaderApplication : Application() {
    internal val managedPdfs by lazy { managedPdfFiles(File(filesDir, "documents")) }
    internal val cancellation = Executors.newSingleThreadExecutor()
    internal val readingHint = ReadingHintState()
    internal val bookCovers: BookCoverStore by lazy { BookCoverStore(this) }
    val bookmarks: BookmarkRepository by lazy {
        BookmarkRepository { File(filesDir, "bookmarks.bin") }
    }
    val settings: ReaderSettingsRepository by lazy {
        ReaderSettingsRepository { File(filesDir, "reader-settings.bin") }
    }
    val library: LibraryRepository by lazy {
        LibraryRepository { File(filesDir, "reading-records.bin") }
    }
    internal val libraryPreferences: LibraryPreferencesRepository by lazy {
        LibraryPreferencesRepository { File(filesDir, "library-preferences.bin") }
    }
}
