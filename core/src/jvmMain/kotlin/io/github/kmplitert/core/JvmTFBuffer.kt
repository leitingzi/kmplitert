package io.github.kmplitert.core

import com.sun.jna.Pointer
import io.github.kmplitert.core.model.LiteRtTensorBuffer
import io.github.kmplitert.core.model.LiteRtTensorBufferLockMode
import java.util.concurrent.atomic.AtomicBoolean

class JvmTFBuffer(
    val buffer: LiteRtTensorBuffer
) : TFBuffer {
    private val closed = AtomicBoolean(false)

    override fun writeInt(data: IntArray) {
        withLockWrite { write(0, data, 0, data.size) }
    }

    override fun writeFloat(data: FloatArray) {
        withLockWrite { write(0, data, 0, data.size) }
    }

    override fun writeInt8(data: ByteArray) {
        withLockWrite { write(0, data, 0, data.size) }
    }

    override fun writeBoolean(data: BooleanArray) {
        val bytes = ByteArray(data.size) {
            if (data[it]) 1 else 0
        }
        withLockWrite { write(0, bytes, 0, bytes.size) }
    }

    override fun writeLong(data: LongArray) {
        withLockWrite { write(0, data, 0, data.size) }
    }

    override suspend fun readInt(): IntArray {
        ensureOpen()
        val size = buffer.getPackedSize()
        val numElements = (size / 4).toInt()
        val intArray = IntArray(numElements)
        return withLockRead {
            intArray.also { read(0, it, 0, numElements) }
        }
    }

    override suspend fun readFloat(): FloatArray {
        ensureOpen()
        val size = buffer.getPackedSize()
        val numElements = (size / 4).toInt()
        return withLockRead {
            FloatArray(numElements).also { read(0, it, 0, numElements) }
        }
    }

    override suspend fun readInt8(): ByteArray {
        ensureOpen()
        val size = buffer.getPackedSize()
        val numElements = size.toInt()
        return withLockRead {
            ByteArray(numElements).also { read(0, it, 0, numElements) }
        }
    }

    override suspend fun readBoolean(): BooleanArray {
        ensureOpen()
        val size = buffer.getPackedSize()
        val numElements = size.toInt()
        return withLockRead {
            val bytes = ByteArray(numElements)
            read(0, bytes, 0, numElements)
            BooleanArray(numElements) { bytes[it] != 0.toByte() }
        }
    }

    override suspend fun readLong(): LongArray {
        ensureOpen()
        val size = buffer.getPackedSize()
        val numElements = (size / 8).toInt()
        return withLockRead {
            LongArray(numElements).also { read(0, it, 0, numElements) }
        }
    }

    private inline fun <T> withLock(lockMode: LiteRtTensorBufferLockMode, block: (Pointer) -> T): T {
        ensureOpen()
        val address = buffer.lock(lockMode = lockMode)
        try {
            return block(address)
        } finally {
            buffer.unlock()
        }
    }

    private inline fun <T> withLockRead(block: Pointer.() -> T): T {
        ensureOpen()
        return withLock(lockMode = LiteRtTensorBufferLockMode.Read, block)
    }

    private inline fun <T> withLockWrite(block: Pointer.() -> T): T {
        ensureOpen()
        return withLock(lockMode = LiteRtTensorBufferLockMode.Write, block)
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) {
            buffer.destroy()
        }
    }

    internal fun ensureOpen() {
        check(!closed.get()) {
            "Tensor buffer is closed"
        }
    }
}
