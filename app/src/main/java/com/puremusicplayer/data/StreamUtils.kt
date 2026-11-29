package com.puremusicplayer.data

import java.io.DataInputStream

/**
 * Input-stream helpers for metadata parsers.
 */
internal object StreamUtils {

    /**
     * Advances exactly [byteCount] bytes, even when skip() is unsupported or reads are short.
     *
     * @return false if the stream ends before all requested bytes have been consumed.
     */
    fun skipFully(input: DataInputStream, byteCount: Int): Boolean {
        if (byteCount < 0) return false

        var remaining = byteCount
        val buffer = ByteArray(minOf(8192, byteCount))
        while (remaining > 0) {
            val skipped = input.skip(remaining.toLong())
            if (skipped > 0) {
                remaining -= minOf(skipped, remaining.toLong()).toInt()
                continue
            }

            val read = input.read(buffer, 0, minOf(buffer.size, remaining))
            when {
                read < 0 -> return false
                read == 0 -> {
                    // Defensive fallback for streams that return zero for a non-empty read.
                    if (input.read() < 0) return false
                    remaining--
                }
                else -> remaining -= read
            }
        }
        return true
    }
}
