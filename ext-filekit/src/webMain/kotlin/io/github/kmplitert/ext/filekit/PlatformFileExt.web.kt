@file:OptIn(ExperimentalFileKitApi::class, ExperimentalWasmJsInterop::class)

package io.github.kmplitert.ext.filekit

import io.github.vinceglb.filekit.ExperimentalFileKitApi
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.WebFile
import kotlin.js.ExperimentalWasmJsInterop
import org.w3c.dom.url.URL

internal actual fun PlatformFile.toModelFilePath(): String = when (val file = webFile) {
    is WebFile.FileWrapper -> URL.createObjectURL(file.file)
    is WebFile.OriginPrivateFile -> throw UnsupportedOperationException(
        "Origin private file system files cannot be used as LiteRT models. " +
            "Pick a model file from the browser instead."
    )
    is WebFile.DirectoryWrapper, is WebFile.OriginPrivateDirectory ->
        throw IllegalArgumentException("A directory cannot be used as a LiteRT model")
}
