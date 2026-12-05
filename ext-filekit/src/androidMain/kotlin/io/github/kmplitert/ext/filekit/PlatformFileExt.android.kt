package io.github.kmplitert.ext.filekit

import io.github.vinceglb.filekit.AndroidFile
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.context
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.path
import java.io.File

internal actual fun PlatformFile.toModelFilePath(): String {
    val androidFile = androidFile
    if (androidFile is AndroidFile.UriWrapper) {
        val uri = androidFile.uri
        if (uri.scheme.equals("content", ignoreCase = true) ||
            uri.scheme.equals("file", ignoreCase = true)
        ) {
            val cacheDir = FileKit.context.cacheDir
            val safeName = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val cacheFile = File.createTempFile("kmplitert-model-", "-$safeName", cacheDir)
            val resolver = FileKit.context.contentResolver
            resolver.openInputStream(uri)?.use { input ->
                cacheFile.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IllegalStateException("Cannot open model Uri: $uri")
            return cacheFile.absolutePath
        }
    }
    return normalizeFilePath(path)
}
