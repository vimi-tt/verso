package elovaire.music.droidbeauty.app.data.youtube

import android.net.TestUri
import android.net.Uri
import elovaire.music.droidbeauty.app.domain.model.AudioMediaKind
import elovaire.music.droidbeauty.app.domain.model.Song
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecapAggregatorTest {

    private val zone: ZoneId = ZoneId.of("America/Sao_Paulo")

    private fun testSong(
        id: Long,
        title: String,
        artist: String = "Artist $id",
        album: String = "Album $id",
        genre: String = "",
        releaseYear: Int? = null,
    ) = Song(
        id = id,
        title = title,
        isExplicit = false,
        artist = artist,
        album = album,
        releaseYear = releaseYear,
        genre = genre,
        audioFormat = "FLAC",
        audioQuality = null,
        fileName = "$title.flac",
        albumId = id * 10L,
        durationMs = 240_000L,
        trackNumber = 1,
        discNumber = 1,
        dateAddedSeconds = 0L,
        dateModifiedSeconds = null,
        libraryPath = null,
        uri = TestUri("https://example.com/$id"),
        artUri = null,
        metadataResolved = true,
        albumArtist = artist,
        volumeNormalization = null,
        mediaKind = AudioMediaKind.Music,
        bookmarkMs = null,
        description = null,
    )

    private fun ts(year: Int, month: Int, day: Int, hour: Int = 14): Long =
        ZonedDateTime.of(year, month, day, hour, 0, 0, 0, zone).toInstant().toEpochMilli()

    @Test
    fun `ignores plays under 30 seconds and counts 30s or more`() {
        val songA = testSong(1L, "Track A")
        val songB = testSong(2L, "Track B")
        val events = listOf(
            ListeningStatEvent(songA, ts(2026, 3, 10), listenedMs = 29_999L, startedAtMs = ts(2026, 3, 10)),
            ListeningStatEvent(songB, ts(2026, 3, 10), listenedMs = 30_000L, startedAtMs = ts(2026, 3, 10)),
            ListeningStatEvent(songB, ts(2026, 3, 11), listenedMs = 60_000L, startedAtMs = ts(2026, 3, 11)),
            ListeningStatEvent(songB, ts(2026, 3, 12), listenedMs = 60_000L, startedAtMs = ts(2026, 3, 12)),
        )

        val report = RecapAggregator.aggregate(events, year = 2026, zoneId = zone)
        assertEquals(3, report.validPlaysCount)
        assertEquals(1, report.topTracks.size)
        assertEquals(songB.id, report.topTracks.first().song.id)
    }

    @Test
    fun `respects full calendar year window Jan 1 to Dec 31 in device timezone`() {
        val song = testSong(10L, "Boundary Song")
        val events = listOf(
            // Dec 31 previous year -> excluded
            ListeningStatEvent(song, ts(2025, 12, 31, 23), listenedMs = 120_000L, startedAtMs = ts(2025, 12, 31, 23)),
            // Jan 1 -> included
            ListeningStatEvent(song, ts(2026, 1, 1, 0), listenedMs = 120_000L, startedAtMs = ts(2026, 1, 1, 0)),
            // Dec 31 -> included
            ListeningStatEvent(song, ts(2026, 12, 31, 23), listenedMs = 120_000L, startedAtMs = ts(2026, 12, 31, 23)),
            // Jan 1 next year -> excluded
            ListeningStatEvent(song, ts(2027, 1, 1, 0), listenedMs = 120_000L, startedAtMs = ts(2027, 1, 1, 0)),
            // Extra play in May so we hit reduced threshold (3)
            ListeningStatEvent(song, ts(2026, 5, 10, 12), listenedMs = 120_000L, startedAtMs = ts(2026, 5, 10, 12)),
        )

        val report = RecapAggregator.aggregate(events, year = 2026, zoneId = zone)
        assertEquals(3, report.validPlaysCount)
        assertEquals(6L, report.totalMinutes)
        assertEquals(RecapHistoryStatus.REDUCED, report.historyStatus)
        assertEquals(12, report.monthlyEvolution.size)
    }

    @Test
    fun `unlocks full monthly Encore at 60 minutes and 10 plays`() {
        val song = testSong(11L, "Monthly Hit")
        val events = (1..10).map { day ->
            ListeningStatEvent(
                song = song,
                timestampMs = ts(2026, 12, day, 15),
                listenedMs = 360_000L, // 6 min each -> 60 min total
                startedAtMs = ts(2026, 12, day, 15),
            )
        }
        val report = RecapAggregator.aggregate(events, year = 2026, month = 12, zoneId = zone)
        assertEquals(RecapHistoryStatus.FULL, report.historyStatus)
        assertEquals(0L, report.minutesNeededForFull)
    }

    @Test
    fun `breaks ties deterministically for tracks and artists`() {
        val songZ = testSong(20L, "Zebra", artist = "Artist Z")
        val songA = testSong(10L, "Alpha", artist = "Artist A")
        val events = listOf(
            ListeningStatEvent(songZ, ts(2026, 2, 1), listenedMs = 120_000L, startedAtMs = ts(2026, 2, 1)),
            ListeningStatEvent(songZ, ts(2026, 2, 2), listenedMs = 120_000L, startedAtMs = ts(2026, 2, 2)),
            ListeningStatEvent(songA, ts(2026, 2, 3), listenedMs = 120_000L, startedAtMs = ts(2026, 2, 3)),
            ListeningStatEvent(songA, ts(2026, 2, 4), listenedMs = 120_000L, startedAtMs = ts(2026, 2, 4)),
        )

        val report = RecapAggregator.aggregate(events, year = 2026, zoneId = zone)
        // Equal plays (2) & equal listenedMs (240_000) -> most recent play (songA on Feb 4) wins deterministically
        assertEquals(songA.id, report.topTracks.first().song.id)
        assertEquals("Artist A", report.topArtists.first().artist)
    }

    @Test
    fun `ranks albums by distinct tracks heard and skips unreliable genres`() {
        val a1 = testSong(1L, "A1", artist = "Band", album = "Deep LP", genre = "Unknown Genre", releaseYear = 2000)
        val a2 = testSong(2L, "A2", artist = "Band", album = "Deep LP", genre = "Unknown Genre", releaseYear = 2000)
        val a3 = testSong(3L, "A3", artist = "Band", album = "Deep LP", genre = "", releaseYear = 2000)
        val single = testSong(4L, "S1", artist = "Solo", album = "Single", genre = "", releaseYear = 2020)

        val events = listOf(
            ListeningStatEvent(a1, ts(2026, 4, 1), listenedMs = 120_000L, startedAtMs = ts(2026, 4, 1)),
            ListeningStatEvent(a2, ts(2026, 4, 2), listenedMs = 120_000L, startedAtMs = ts(2026, 4, 2)),
            ListeningStatEvent(a3, ts(2026, 4, 3), listenedMs = 120_000L, startedAtMs = ts(2026, 4, 3)),
            ListeningStatEvent(single, ts(2026, 4, 4), listenedMs = 180_000L, startedAtMs = ts(2026, 4, 4)),
            ListeningStatEvent(single, ts(2026, 4, 5), listenedMs = 180_000L, startedAtMs = ts(2026, 4, 5)),
            ListeningStatEvent(single, ts(2026, 4, 6), listenedMs = 180_000L, startedAtMs = ts(2026, 4, 6)),
        )

        val report = RecapAggregator.aggregate(events, year = 2026, zoneId = zone)
        assertEquals("Deep LP", report.topAlbums.first().album)
        assertEquals(3, report.topAlbums.first().distinctTracksCount)
        assertTrue(report.genres.isEmpty())
        assertNotNull(report.musicalAge)
        // Weighted median: 2000 has 360s, 2020 has 540s -> median is 2020
        assertEquals(2020, report.musicalAge?.weightedReleaseYear)
        assertEquals(2, report.musicalAge?.decades?.size)
    }

    @Test
    fun `returns insufficient status when history is too small and omits missing musical age`() {
        val song = testSong(99L, "Only One", releaseYear = null)
        val events = listOf(
            ListeningStatEvent(song, ts(2026, 6, 1), listenedMs = 90_000L, startedAtMs = ts(2026, 6, 1)),
        )

        val report = RecapAggregator.aggregate(events, year = 2026, zoneId = zone)
        assertEquals(RecapHistoryStatus.INSUFFICIENT, report.historyStatus)
        assertEquals(2, report.playsNeededForRecap)
        assertNull(report.musicalAge)
    }

    @Test
    fun `debug fixture produces full valid report`() {
        val debugEvents = RecapDebugFixtures.buildDebugEvents(
            year = 2026,
            zoneId = zone,
            uriFactory = { TestUri(it) },
        )
        val report = RecapAggregator.aggregate(debugEvents, year = 2026, zoneId = zone)
        assertEquals(RecapHistoryStatus.FULL, report.historyStatus)
        assertEquals(5, report.topTracks.size)
        assertEquals(5, report.topArtists.size)
        assertTrue(report.genres.isNotEmpty())
        assertNotNull(report.musicalAge)
        assertTrue(report.musicalAge!!.decades.isNotEmpty())
        assertNotNull(report.listenerProfile)
        assertNotNull(report.quiz)
    }

    @Test
    fun `attributes collaborative tracks to primary artist and requires 70 percent genre coverage`() {
        val collab1 = testSong(1L, "Song 1", artist = "Aurora feat. Guest A", genre = "Pop")
        val collab2 = testSong(2L, "Song 2", artist = "Aurora ft. Guest B", genre = "Pop")
        val noGenre = testSong(3L, "Song 3", artist = "Aurora", genre = "")
        val events = listOf(
            ListeningStatEvent(collab1, ts(2026, 3, 1), listenedMs = 120_000L, startedAtMs = ts(2026, 3, 1)),
            ListeningStatEvent(collab2, ts(2026, 3, 2), listenedMs = 120_000L, startedAtMs = ts(2026, 3, 2)),
            ListeningStatEvent(noGenre, ts(2026, 3, 3), listenedMs = 120_000L, startedAtMs = ts(2026, 3, 3)),
        )
        val report = RecapAggregator.aggregate(events, year = 2026, zoneId = zone)
        assertEquals(1, report.topArtists.size)
        assertEquals("Aurora", report.topArtists.first().artist)
        assertEquals(3, report.topArtistSpotlight?.distinctTracksCount)
        // 2/3 = 66.7% < 70% -> genres omitted
        assertTrue(report.genres.isEmpty())
    }
}
