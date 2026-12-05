package io.github.kmplitert.ext.filekit

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.path

internal actual fun PlatformFile.toModelFilePath(): String = normalizeFilePath(path)
