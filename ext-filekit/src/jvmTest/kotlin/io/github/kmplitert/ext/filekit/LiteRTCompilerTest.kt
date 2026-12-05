package io.github.kmplitert.ext.filekit

import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.test.runTest
import java.io.File
import kotlin.test.Test

class LiteRTCompilerTest {

    @Test
    fun loadsModelFromPlatformFile() = runTest {
        val resource = checkNotNull(javaClass.classLoader.getResource("CelsiusToFahrenheit.tflite"))
        val modelFile = PlatformFile(File(resource.toURI()))
        val compiler = LiteRTCompiler(modelFile)
        compiler.init()
        compiler.close()
    }
}
