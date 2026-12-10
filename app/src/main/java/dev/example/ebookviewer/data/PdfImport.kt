package dev.example.ebookviewer.data

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.os.OperationCanceledException
import android.provider.OpenableColumns
import dev.example.ebookviewer.reader.render.PdfOpenRequest
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest

internal data class PdfImportResult(val added: Int, val existing: Int, val failed: Int)

/** Called on the library IO queue. Registration never renders or uploads the selected PDFs. */
internal fun importPdfs(
    store: DocumentLibrary,
    resolver: ContentResolver,
    uris: List<Uri>,
    flags: Int,
    shelf: String?,
    fallbackTitle: String,
    cache: File,
    request: PdfOpenRequest = PdfOpenRequest()
): PdfImportResult {
    val known = store.list().associateBy { it.uri }
    val registered = known.keys.toMutableSet()
    val unique = uris.distinct()
    var added = 0
    var existing = 0
    var failed = 0
    val created = mutableListOf<String>()
    val copiesBySize = mutableMapOf<Long, MutableList<ReadingRecord>>()
    val digests = mutableMapOf<String, ByteArray>()
    fun indexCopy(record: ReadingRecord) {
        val token = record.managedCopy ?: return
        val size = store.copies.file(token).length()
        if (size > 0) copiesBySize.getOrPut(size) { mutableListOf() }.add(record)
    }
    known.values.forEach(::indexCopy)

    try {
        val records = unique.mapNotNull { uri ->
            request.throwIfCanceled()
            if (uri.scheme != "content" && uri.scheme != "file") {
                failed++
                return@mapNotNull null
            }
            try {
                val previous = known[uri.toString()]
                if (previous?.managedCopy != null) {
                    existing++
                    return@mapNotNull previous
                }
                if (uri.scheme == "content" &&
                    flags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION != 0
                ) {
                    try {
                        resolver.takePersistableUriPermission(
                            uri,
                            flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: SecurityException) {
                        // The app copy remains readable after a temporary provider grant expires.
                    }
                }
                val record = resolver.withPdfSource(uri, cache, request) { input, size ->
                    // Providers may return a different URI each time the same file is selected.
                    val candidates = when {
                        previous != null -> emptyList()
                        size < 0 -> copiesBySize.values.flatten()
                        else -> copiesBySize[size].orEmpty()
                    }
                    val digest = if (candidates.isEmpty()) null else input.pdfDigest(request)
                    if (digest != null) {
                        val match = candidates.firstOrNull { candidate ->
                            val token = requireNotNull(candidate.managedCopy)
                            val saved = digests[token] ?: try {
                                store.copies.file(token).inputStream().use {
                                    it.pdfDigest(request)
                                }.also { digests[token] = it }
                            } catch (_: IOException) {
                                null
                            }
                            saved != null && digest.contentEquals(saved)
                        }
                        if (match != null) return@withPdfSource match
                        input.channel.position(0)
                    }

                    val entry = previous ?: ReadingRecord(
                        uri.toString(),
                        resolver.pdfTitle(uri, request) ?: fallbackTitle,
                        System.currentTimeMillis()
                    )
                    val token = store.copies.copy(input, request::throwIfCanceled)
                    created.add(token)
                    entry.copy(managedCopy = token)
                }
                if (registered.add(record.uri)) added++ else existing++
                if (record.uri == uri.toString()) indexCopy(record)
                record
            } catch (error: OperationCanceledException) {
                throw error
            } catch (_: Exception) {
                failed++
                null
            }
        }
        request.throwIfCanceled()
        store.addAll(records, shelf)
        return PdfImportResult(added, existing, failed)
    } finally {
        created.forEach(store::removeUnreferencedCopy)
    }
}

private fun ContentResolver.pdfTitle(uri: Uri, request: PdfOpenRequest): String? {
    if (uri.scheme != "content") return uri.lastPathSegment
    return query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null,
        request.signal
    )?.use {
        if (it.moveToFirst()) it.getString(0)?.takeIf(String::isNotBlank) else null
    }
}

private fun InputStream.pdfDigest(request: PdfOpenRequest): ByteArray {
    val digest = MessageDigest.getInstance("SHA-256")
    val bytes = ByteArray(32 * 1024)
    while (true) {
        request.throwIfCanceled()
        val count = read(bytes)
        if (count < 0) return digest.digest()
        digest.update(bytes, 0, count)
    }
}

internal fun Intent.selectedPdfUris(): List<Uri> {
    val result = linkedSetOf<Uri>()
    clipData?.let { clip -> repeat(clip.itemCount) { clip.getItemAt(it).uri?.let(result::add) } }
    data?.let(result::add)
    return result.toList()
}
