package io.github.kmplitert.ext.filekit

import io.github.kmplitert.core.LiteRTAccelerator
import io.github.kmplitert.core.LiteRTCompiler as CoreLiteRTCompiler
import io.github.vinceglb.filekit.PlatformFile

/**
 * Creates a LiteRT compiler directly from a [PlatformFile].
 *
 * The platform-specific model reference is resolved by [toModelFilePath] so each LiteRT
 * backend receives what it expects:
 *  - a filesystem path on JVM, Android, Apple and other native targets;
 *  - a `blob:` object URL on JS and WasmJS, where browsers have no real filesystem.
 */
object LiteRTCompiler {
    operator fun invoke(
        platformFile: PlatformFile,
        accelerator: LiteRTAccelerator = LiteRTAccelerator.CPU
    ): CoreLiteRTCompiler = CoreLiteRTCompiler(
        filePath = platformFile.toModelFilePath(),
        accelerator = accelerator
    )
}

internal expect fun PlatformFile.toModelFilePath(): String

/**
 * Normalizes a `file://` URI into the bare filesystem path LiteRT's native backends need.
 * Also handles the Windows form `file:///C:/...` which otherwise becomes `/C:/...`.
 */
internal fun normalizeFilePath(path: String): String {
    if (!path.startsWith("file://", ignoreCase = true)) return path

    val stripped = path.removePrefix("file://")
    return if (stripped.length >= 3 && stripped[0] == '/' && stripped[2] == ':') {
        stripped.drop(1)
    } else {
        stripped
    }
}
