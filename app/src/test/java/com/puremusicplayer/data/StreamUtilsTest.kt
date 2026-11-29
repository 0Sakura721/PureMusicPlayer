package com.puremusicplayer.data

import java.io.DataInputStream
import java.io.InputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamUtilsTest {

    @Test
    fun skipFullyConsumesExactByteCountWhenSkipIsUnsupportedAndReadsAreShort() {
        val stream = ChunkedInputStream(
            bytes = byteArrayOf(10, 11, 12, 13, 14, 15, 16),
            maxReadSize = 2,
            maxSkipSize = 0
        )
        val input = DataInputStream(stream)

        assertTrue(StreamUtils.skipFully(input, 5))
        assertEquals(15, input.read())
    }

    @Test
    fun skipFullyCombinesPartialSkipsAndShortReads() {
        val stream = ChunkedInputStream(
            bytes = byteArrayOf(20, 21, 22, 23, 24, 25, 26),
            maxReadSize = 2,
            maxSkipSize = 2
        )
        val input = DataInputStream(stream)

        assertTrue(StreamUtils.skipFully(input, 5))
        assertEquals(25, input.read())
    }

    @Test
    fun skipFullyReturnsFalseWhenStreamEndsEarly() {
        val input = DataInputStream(
            ChunkedInputStream(
                bytes = byteArrayOf(1, 2, 3),
                maxReadSize = 2,
                maxSkipSize = 0
            )
        )

        assertFalse(StreamUtils.skipFully(input, 4))
        assertEquals(-1, input.read())
    }

    private class ChunkedInputStream(
        private val bytes: ByteArray,
        private val maxReadSize: Int,
        private val maxSkipSize: Int
    ) : InputStream() {
        private var position = 0

        override fun read(): Int =
            if (position >= bytes.size) -1 else bytes[position++].toInt() and 0xFF

        override fun read(target: ByteArray, offset: Int, length: Int): Int {
            if (length == 0) return 0
            if (position >= bytes.size) return -1
            val count = minOf(length, maxReadSize, bytes.size - position)
            bytes.copyInto(target, offset, position, position + count)
            position += count
            return count
        }

        override fun skip(n: Long): Long {
            if (n <= 0) return 0
            val count = minOf(n, maxSkipSize.toLong(), (bytes.size - position).toLong()).toInt()
            position += count
            return count.toLong()
        }
    }
}
