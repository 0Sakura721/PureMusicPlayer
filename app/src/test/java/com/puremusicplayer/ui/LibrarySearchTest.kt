package com.puremusicplayer.ui

import com.puremusicplayer.data.Song
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibrarySearchTest {

    private val song = Song(
        id = 1L,
        title = "Night Drive",
        artist = "Aster",
        album = "After Hours",
        albumId = 0L,
        duration = 210_000L,
        data = "/storage/emulated/0/Music/Neon_Road.mp3",
        size = 4_200_000L
    )

    @Test
    fun matchesTitleArtistAndAlbum() {
        assertTrue(matchesSongQuery(song, "night"))
        assertTrue(matchesSongQuery(song, "ASTER"))
        assertTrue(matchesSongQuery(song, "after hours"))
    }

    @Test
    fun matchesFilenameWithoutExtension() {
        assertTrue(matchesSongQuery(song, "neon_road"))
        assertTrue(matchesSongQuery(song, "NEON"))
    }

    @Test
    fun rejectsUnmatchedQueryAndAcceptsBlankQuery() {
        assertFalse(matchesSongQuery(song, "classical"))
        assertTrue(matchesSongQuery(song, "  "))
    }

    @Test
    fun matchesAlbumAndArtistGroupsByContainedSongMetadata() {
        val album = MusicGroup("Various Tracks", "Aster", null, listOf(song))
        val artist = MusicGroup("Various Artists", "1 首", null, listOf(song))

        assertTrue(matchesMusicGroup(album, "neon"))
        assertTrue(matchesMusicGroup(artist, "night drive"))
        assertTrue(matchesMusicGroup(album, "Various"))
        assertFalse(matchesMusicGroup(album, "classical"))
        assertTrue(matchesMusicGroup(album, "  "))
    }
}
