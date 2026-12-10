package dev.example.ebookviewer.data

import android.content.ContentResolver
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.StatFs
import dev.example.ebookviewer.reader.render.PdfDocumentSource
import dev.example.ebookviewer.reader.render.PdfFailure
import dev.example.ebookviewer.reader.render.PdfOpenRequest
import dev.example.ebookviewer.reader.render.PdfSourceException
import java.io.File
import java.io.FileInputStream

internal fun managedPdfFiles(directory: File): ManagedPdfFiles = ManagedPdfFiles(directory) {
    StatFs(requireNotNull(directory.parentFile).path).availableBytes
}

/** The existing source adapter owns provider cancellation, pipe limits and descriptor cleanup. */
internal fun ManagedPdfFiles.import(
    resolver: ContentResolver,
    uri: Uri,
    cache: File,
    request: PdfOpenRequest
): String = resolver.withPdfSource(uri, cache, request) { input, _ ->
    copy(input, request::throwIfCanceled)
}

internal fun <T> ContentResolver.withPdfSource(
    uri: Uri,
    cache: File,
    request: PdfOpenRequest,
    read: (FileInputStream, Long) -> T
): T {
    val descriptor = openFileDescriptor(uri, "r", request.signal)
        ?: throw PdfSourceException(PdfFailure.UNAVAILABLE)
    val prepared = PdfDocumentSource(cache).prepare(descriptor, request)
    return ParcelFileDescriptor.AutoCloseInputStream(prepared).use {
        read(it, prepared.statSize)
    }
}
