package io.github.kmplitert.ext.filekit

import kotlin.test.Test
import kotlin.test.assertEquals

class ModelFilePathNormalizationTest {

    @Test
    fun plainPathIsUnchanged() {
        assertEquals("/models/model.tflite", normalizeFilePath("/models/model.tflite"))
    }

    @Test
    fun fileUriBecomesBarePath() {
        assertEquals("/models/model.tflite", normalizeFilePath("file:///models/model.tflite"))
    }

    @Test
    fun windowsFileUriDropsLeadingSlash() {
        assertEquals("C:/models/model.tflite", normalizeFilePath("file:///C:/models/model.tflite"))
    }
}
