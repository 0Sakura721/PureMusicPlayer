package com.puremusicplayer.ui

import com.puremusicplayer.data.Song

/**
 * Matches a library search query against the user-visible song metadata and local filename.
 * MediaStore songs expose their filesystem path in [Song.data]; SAF entries may leave it empty.
 */
internal fun matchesSongQuery(song: Song, query: String): Boolean {
    val normalized = query.trim().lowercase()
    if (normalized.isEmpty()) return true

    val filePath = song.data.ifBlank { song.uri?.lastPathSegment.orEmpty() }
    val fileName = filePath.substringAfterLast('/').substringBeforeLast('.')
    return song.title.contains(normalized, ignoreCase = true) ||
        song.artist.contains(normalized, ignoreCase = true) ||
        song.album.contains(normalized, ignoreCase = true) ||
        fileName.contains(normalized, ignoreCase = true)
}

/**
 * Matches a group by its display title or by any song it contains.
 * A matching group keeps its full track list when opened, as users browse albums/artists.
 */
internal fun matchesMusicGroup(group: MusicGroup, query: String): Boolean {
    val normalized = query.trim()
    if (normalized.isEmpty()) return true
    return group.title.contains(normalized, ignoreCase = true) ||
        group.songs.any { matchesSongQuery(it, normalized) }
}
