package com.puremusicplayer.data

import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EmbeddedLyricsTest {

    @Test
    fun readsLyricsWithoutExtendedHeader() {
        val frame = usltFrame(3)
        val header = "ID3".toByteArray(StandardCharsets.ISO_8859_1) +
            byteArrayOf(3, 0, 0) +
            syncSafe(frame.size)
        assertEquals(
            "lyrics",
            EmbeddedLyrics.readMp3Lyrics(ByteArrayInputStream(header + frame))
        )
    }

    @Test
    fun readsLyricsAfterId3v23ExtendedHeader() {
        assertEquals("lyrics", parseTag(3, id3v23ExtendedHeader(6)))
    }

    @Test
    fun readsLyricsAfterId3v24ExtendedHeader() {
        assertEquals("lyrics", parseTag(4, id3v24ExtendedHeader(6)))
    }

    @Test
    fun readsLyricsAfterId3v23ExtendedHeaderWithCrc() {
        assertEquals("lyrics", parseTag(3, id3v23ExtendedHeader(10)))
    }

    @Test
    fun rejectsId3v23ExtendedHeaderSmallerThanMinimum() {
        val body = int32(5) + byteArrayOf(0, 0, 0, 0, 0)
        assertNull(parseTag(3, body))
    }

    @Test
    fun rejectsId3v24ExtendedHeaderSmallerThanMinimum() {
        val body = syncSafe(5) + byteArrayOf(1, 0, 0, 0, 0)
        assertNull(parseTag(4, body))
    }

    @Test
    fun rejectsTruncatedId3v23ExtendedHeader() {
        val body = int32(10) + byteArrayOf(0, 0)
        assertNull(parseTag(3, body))
    }

    @Test
    fun rejectsTruncatedId3v24ExtendedHeader() {
        val body = syncSafe(10) + byteArrayOf(1, 0)
        assertNull(parseTag(4, body))
    }

    private fun parseTag(major: Int, body: ByteArray): String? {
        val header = "ID3".toByteArray(StandardCharsets.ISO_8859_1) +
            byteArrayOf(major.toByte(), 0, 0x40) +
            syncSafe(body.size)
        return EmbeddedLyrics.readMp3Lyrics(ByteArrayInputStream(header + body))
    }

    private fun id3v23ExtendedHeader(size: Int): ByteArray {
        require(size == 6 || size == 10)
        val payload = ByteArray(size)
        if (size == 10) payload[0] = 0x80.toByte() // CRC present
        return int32(size) + payload + usltFrame(3)
    }

    private fun id3v24ExtendedHeader(size: Int): ByteArray {
        require(size >= 6)
        val payload = ByteArray(size - 4)
        payload[0] = 1 // number of flag bytes
        payload[1] = 0 // no extended flags set
        return syncSafe(size) + payload + usltFrame(4)
    }

    private fun usltFrame(major: Int): ByteArray {
        val text = "lyrics".toByteArray(StandardCharsets.ISO_8859_1)
        val content = byteArrayOf(0, 'e'.code.toByte(), 'n'.code.toByte(), 'g'.code.toByte(), 0) + text
        val size = if (major >= 4) syncSafe(content.size) else int32(content.size)
        return "USLT".toByteArray(StandardCharsets.ISO_8859_1) +
            size + byteArrayOf(0, 0) + content
    }

    private fun int32(value: Int): ByteArray = byteArrayOf(
        (value ushr 24).toByte(),
        (value ushr 16).toByte(),
        (value ushr 8).toByte(),
        value.toByte()
    )

    private fun syncSafe(value: Int): ByteArray = byteArrayOf(
        ((value ushr 21) and 0x7F).toByte(),
        ((value ushr 14) and 0x7F).toByte(),
        ((value ushr 7) and 0x7F).toByte(),
        (value and 0x7F).toByte()
    )
}
