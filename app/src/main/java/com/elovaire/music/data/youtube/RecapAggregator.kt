package elovaire.music.droidbeauty.app.data.youtube

import elovaire.music.droidbeauty.app.data.library.db.PlaybackOrigin
import elovaire.music.droidbeauty.app.domain.model.AudioMediaKind
import elovaire.music.droidbeauty.app.domain.model.Song
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.roundToInt

internal const val RECAP_MIN_PLAY_MS = 30_000L
internal const val RECAP_FULL_MIN_PLAYS = 10
internal const val RECAP_FULL_MIN_MINUTES_ANNUAL = 300L // 5 hours
internal const val RECAP_FULL_MIN_MINUTES_MONTHLY = 60L // 1 hour
internal const val RECAP_REDUCED_MIN_PLAYS = 3
internal const val RECAP_GENRE_MIN_COVERAGE = 0.70f

internal enum class RecapHistoryStatus {
    INSUFFICIENT,
    REDUCED,
    FULL,
}

internal enum class RecapListenerArchetype {
    ALBUM_EXPLORER,
    LOOP_DEVOTEE,
    NIGHT_OWL,
    MARATHONER,
    DISCOVERY_CURATOR,
    STEADY_LISTENER,
}

internal data class RecapPeakDay(
    val date: LocalDate,
    val minutes: Long,
    val plays: Int,
)

internal data class RecapNumberOneQuiz(
    val options: List<Song>,
    val correctIndex: Int,
)

internal data class RecapRankedTrack(
    val song: Song,
    val playCount: Int,
    val listenedMs: Long,
    val firstPlayedAtMs: Long,
)

internal data class RecapTopArtistSpotlight(
    val artist: String,
    val artUri: android.net.Uri?,
    val minutes: Long,
    val playCount: Int,
    val distinctTracksCount: Int,
    val firstHeardAtMs: Long,
    val peakMonth: Int,
    val peakMonthMinutes: Long,
)

internal data class RecapRankedArtist(
    val artist: String,
    val artUri: android.net.Uri?,
    val minutes: Long,
    val playCount: Int,
)

internal data class RecapRankedAlbum(
    val album: String,
    val artist: String,
    val artUri: android.net.Uri?,
    val distinctTracksCount: Int,
    val playCount: Int,
    val minutes: Long,
)

internal data class RecapGenreStat(
    val genre: String,
    val playCount: Int,
    val minutes: Long,
    val sharePercent: Int,
)

internal data class RecapMonthEvolution(
    val month: Int,
    val minutes: Long,
    val plays: Int,
    val topTrackArtUri: android.net.Uri? = null,
    val topTrackTitle: String? = null,
)

internal data class RecapDecadeStat(
    val decade: Int,
    val sharePercent: Int,
    val minutes: Long,
    val isPredominant: Boolean,
)

internal data class RecapMusicalAge(
    val estimatedAgeYears: Int,
    val weightedReleaseYear: Int,
    val sampleTracksWithYear: Int,
    val totalDistinctTracks: Int,
    val decades: List<RecapDecadeStat> = emptyList(),
)

internal data class RecapListenerProfile(
    val archetype: RecapListenerArchetype,
    val metricValue: String,
    val thresholdDescriptionKey: String,
    val distinctArtistsCount: Int = 0,
    val distinctTracksCount: Int = 0,
    val nightSharePercent: Int = 0,
    val topTrackSharePercent: Int = 0,
    val longestSessionMinutes: Long = 0L,
)

internal data class RecapReport(
    val year: Int,
    val month: Int?,
    val historyStatus: RecapHistoryStatus,
    val validPlaysCount: Int,
    val playsNeededForRecap: Int,
    val minutesNeededForFull: Long = 0L,
    val totalMinutes: Long,
    val peakDay: RecapPeakDay?,
    val quiz: RecapNumberOneQuiz?,
    val topTracks: List<RecapRankedTrack>,
    val topArtistSpotlight: RecapTopArtistSpotlight?,
    val topArtists: List<RecapRankedArtist>,
    val topAlbums: List<RecapRankedAlbum>,
    val genres: List<RecapGenreStat>,
    val monthlyEvolution: List<RecapMonthEvolution>,
    val musicalAge: RecapMusicalAge?,
    val listenerProfile: RecapListenerProfile?,
    val topYearPlaylistSongs: List<Song>,
)

internal object RecapAggregator {

    private val invalidGenres = setOf(
        "",
        "unknown",
        "unknown genre",
        "desconhecido",
        "desconocido",
        "inconnu",
        "music",
        "música",
        "musica",
        "audio",
        "other",
        "outro",
        "misc",
        "n/a",
    )

    fun aggregate(
        events: List<ListeningStatEvent>,
        year: Int,
        month: Int? = null,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): RecapReport {
        val isMonthly = month != null && month in 1..12
        val windowStart = if (isMonthly) {
            ZonedDateTime.of(year, month, 1, 0, 0, 0, 0, zoneId)
        } else {
            ZonedDateTime.of(year, 1, 1, 0, 0, 0, 0, zoneId)
        }
        val windowEnd = if (isMonthly) {
            windowStart.plusMonths(1).minusNanos(1)
        } else {
            // Full calendar year: Jan 1 through Dec 31 (matches StatsScreen window)
            ZonedDateTime.of(year, 12, 31, 23, 59, 59, 999_999_999, zoneId)
        }
        val startMs = windowStart.toInstant().toEpochMilli()
        val endMs = windowEnd.toInstant().toEpochMilli()

        val validEvents = events
            .asSequence()
            .filter { it.song.mediaKind == AudioMediaKind.Music }
            .filter { it.listenedMs >= RECAP_MIN_PLAY_MS }
            .map { event ->
                val effectiveTs = event.startedAtMs.takeIf { it > 0L } ?: event.timestampMs
                event to effectiveTs
            }
            .filter { (_, ts) -> ts in startMs..endMs }
            .sortedBy { (_, ts) -> ts }
            .toList()

        val validPlaysCount = validEvents.size
        val totalMs = validEvents.sumOf { (event, _) -> event.listenedMs }
        val totalMinutes = totalMs / 60_000L
        val requiredFullMinutes = if (isMonthly) RECAP_FULL_MIN_MINUTES_MONTHLY else RECAP_FULL_MIN_MINUTES_ANNUAL

        val historyStatus = when {
            validPlaysCount < RECAP_REDUCED_MIN_PLAYS -> RecapHistoryStatus.INSUFFICIENT
            validPlaysCount < RECAP_FULL_MIN_PLAYS || totalMinutes < requiredFullMinutes -> RecapHistoryStatus.REDUCED
            else -> RecapHistoryStatus.FULL
        }
        val minutesNeededForFull = (requiredFullMinutes - totalMinutes).coerceAtLeast(0L)

        if (historyStatus == RecapHistoryStatus.INSUFFICIENT) {
            return RecapReport(
                year = year,
                month = month,
                historyStatus = historyStatus,
                validPlaysCount = validPlaysCount,
                playsNeededForRecap = (RECAP_REDUCED_MIN_PLAYS - validPlaysCount).coerceAtLeast(1),
                minutesNeededForFull = minutesNeededForFull,
                totalMinutes = totalMinutes,
                peakDay = null,
                quiz = null,
                topTracks = emptyList(),
                topArtistSpotlight = null,
                topArtists = emptyList(),
                topAlbums = emptyList(),
                genres = emptyList(),
                monthlyEvolution = emptyList(),
                musicalAge = null,
                listenerProfile = null,
                topYearPlaylistSongs = emptyList(),
            )
        }

        // Peak listening day, monthly top tracks, and session streaks
        val dayBuckets = HashMap<LocalDate, Pair<Long, Int>>()
        val monthBuckets = HashMap<Int, Pair<Long, Int>>()
        val monthTrackBuckets = HashMap<Int, HashMap<Long, Triple<Song, Long, Int>>>()
        var nightMinutes = 0L
        var discoveryPlays = 0
        val dayTrackCounts = HashMap<Pair<LocalDate, Long>, Int>()
        var longestSessionMs = 0L
        var currentSessionMs = 0L
        var lastEventEndMs = Long.MIN_VALUE

        validEvents.forEach { (event, ts) ->
            val zdt = Instant.ofEpochMilli(ts).atZone(zoneId)
            val date = zdt.toLocalDate()
            val prevDay = dayBuckets[date] ?: (0L to 0)
            dayBuckets[date] = (prevDay.first + event.listenedMs) to (prevDay.second + 1)

            val m = zdt.monthValue
            val prevMonth = monthBuckets[m] ?: (0L to 0)
            monthBuckets[m] = (prevMonth.first + event.listenedMs) to (prevMonth.second + 1)

            val mTracks = monthTrackBuckets.getOrPut(m) { HashMap() }
            val prevTrack = mTracks[event.song.id]
            val resolvedSong = if (prevTrack != null && prevTrack.first.artUri != null) {
                prevTrack.first
            } else {
                event.song
            }
            mTracks[event.song.id] = Triple(
                resolvedSong,
                (prevTrack?.second ?: 0L) + event.listenedMs,
                (prevTrack?.third ?: 0) + 1,
            )

            // Contiguous session tracking (gap <= 15 min)
            if (lastEventEndMs != Long.MIN_VALUE && (ts - lastEventEndMs) <= 15 * 60_000L) {
                currentSessionMs += event.listenedMs
            } else {
                currentSessionMs = event.listenedMs
            }
            lastEventEndMs = ts + event.listenedMs
            if (currentSessionMs > longestSessionMs) longestSessionMs = currentSessionMs

            val hour = zdt.hour
            if (hour >= 22 || hour < 4) {
                nightMinutes += event.listenedMs / 60_000L
            }
            if (event.origin == PlaybackOrigin.Recommendation || event.origin == PlaybackOrigin.Search) {
                discoveryPlays += 1
            }
            val dtKey = date to event.song.id
            dayTrackCounts[dtKey] = (dayTrackCounts[dtKey] ?: 0) + 1
        }

        val peakDay = dayBuckets.entries
            .sortedWith(
                compareByDescending<Map.Entry<LocalDate, Pair<Long, Int>>> { it.value.first }
                    .thenByDescending { it.value.second }
                    .thenBy { it.key },
            )
            .firstOrNull()
            ?.let { (date, pair) ->
                RecapPeakDay(
                    date = date,
                    minutes = (pair.first / 60_000L).coerceAtLeast(1L),
                    plays = pair.second,
                )
            }

        // Top tracks (ordered by playCount, tie-broken by listenedMs, then most recent play)
        data class TrackAccum(
            var song: Song,
            var playCount: Int = 0,
            var listenedMs: Long = 0L,
            var firstPlayedAtMs: Long = Long.MAX_VALUE,
            var lastPlayedAtMs: Long = Long.MIN_VALUE,
        )

        val trackMap = LinkedHashMap<Long, TrackAccum>()
        validEvents.forEach { (event, ts) ->
            val acc = trackMap.getOrPut(event.song.id) { TrackAccum(song = event.song) }
            if (acc.song.artUri == null && event.song.artUri != null) acc.song = acc.song.copy(artUri = event.song.artUri)
            if (acc.song.releaseYear == null && event.song.releaseYear != null) acc.song = acc.song.copy(releaseYear = event.song.releaseYear)
            if (!isReliableGenre(acc.song.genre) && isReliableGenre(event.song.genre)) {
                acc.song = acc.song.copy(genre = event.song.genre)
            }
            acc.playCount += 1
            acc.listenedMs += event.listenedMs
            if (ts < acc.firstPlayedAtMs) acc.firstPlayedAtMs = ts
            if (ts > acc.lastPlayedAtMs) acc.lastPlayedAtMs = ts
        }

        val rankedTracks = trackMap.values
            .sortedWith(
                compareByDescending<TrackAccum> { it.playCount }
                    .thenByDescending { it.listenedMs }
                    .thenByDescending { it.lastPlayedAtMs }
                    .thenBy { it.song.title.lowercase() }
                    .thenBy { it.song.id },
            )
            .map {
                RecapRankedTrack(
                    song = it.song,
                    playCount = it.playCount,
                    listenedMs = it.listenedMs,
                    firstPlayedAtMs = it.firstPlayedAtMs,
                )
            }

        val top5Tracks = rankedTracks.take(5)
        val topYearPlaylistSongs = rankedTracks.take(100).map { it.song }

        // Quiz: "Which track was your #1?" (correct + 3 distractors from top 10)
        val quiz = if (rankedTracks.size >= 2) {
            val numberOne = rankedTracks.first().song
            val distractors = rankedTracks.drop(1).take(9).take(3).map { it.song }
            val options = (listOf(numberOne) + distractors).sortedBy { it.id }
            val correctIndex = options.indexOfFirst { it.id == numberOne.id }.coerceAtLeast(0)
            RecapNumberOneQuiz(options = options, correctIndex = correctIndex)
        } else {
            null
        }

        // Top Artists: collaborative tracks count toward the primary artist (before feat./ft./;).
        // Ordered by listenedMs, tie-broken by playCount, then most recent play.
        data class ArtistAccum(
            val artist: String,
            var artUri: android.net.Uri? = null,
            var listenedMs: Long = 0L,
            var playCount: Int = 0,
            val distinctTrackIds: HashSet<Long> = HashSet(),
            var firstHeardAtMs: Long = Long.MAX_VALUE,
            var lastHeardAtMs: Long = Long.MIN_VALUE,
            val monthlyMs: HashMap<Int, Long> = HashMap(),
        )

        val artistMap = LinkedHashMap<String, ArtistAccum>()
        validEvents.forEach { (event, ts) ->
            val name = extractPrimaryArtist(event.song.artist)
            if (name.isBlank() || name.equals("Unknown Artist", ignoreCase = true)) return@forEach
            val key = name.lowercase()
            val acc = artistMap.getOrPut(key) { ArtistAccum(artist = name) }
            if (acc.artUri == null && event.song.artUri != null) acc.artUri = event.song.artUri
            acc.listenedMs += event.listenedMs
            acc.playCount += 1
            acc.distinctTrackIds += event.song.id
            if (ts < acc.firstHeardAtMs) acc.firstHeardAtMs = ts
            if (ts > acc.lastHeardAtMs) acc.lastHeardAtMs = ts
            val m = Instant.ofEpochMilli(ts).atZone(zoneId).monthValue
            acc.monthlyMs[m] = (acc.monthlyMs[m] ?: 0L) + event.listenedMs
        }

        val sortedArtists = artistMap.values.sortedWith(
            compareByDescending<ArtistAccum> { it.listenedMs }
                .thenByDescending { it.playCount }
                .thenByDescending { it.lastHeardAtMs }
                .thenBy { it.artist.lowercase() },
        )

        val topArtistSpotlight = sortedArtists.firstOrNull()?.let { lead ->
            val peakMonthEntry = lead.monthlyMs.entries
                .sortedWith(
                    compareByDescending<Map.Entry<Int, Long>> { it.value }
                        .thenBy { it.key },
                )
                .firstOrNull()
            RecapTopArtistSpotlight(
                artist = lead.artist,
                artUri = lead.artUri,
                minutes = (lead.listenedMs / 60_000L).coerceAtLeast(1L),
                playCount = lead.playCount,
                distinctTracksCount = lead.distinctTrackIds.size,
                firstHeardAtMs = lead.firstHeardAtMs,
                peakMonth = peakMonthEntry?.key ?: 1,
                peakMonthMinutes = ((peakMonthEntry?.value ?: 0L) / 60_000L).coerceAtLeast(1L),
            )
        }

        val top5Artists = sortedArtists.take(5).map {
            RecapRankedArtist(
                artist = it.artist,
                artUri = it.artUri,
                minutes = (it.listenedMs / 60_000L).coerceAtLeast(1L),
                playCount = it.playCount,
            )
        }

        // Top 5 Albums (weighted by distinct tracks heard, then listenedMs, then playCount)
        data class AlbumAccum(
            val album: String,
            val artist: String,
            var artUri: android.net.Uri? = null,
            val distinctTrackIds: HashSet<Long> = HashSet(),
            var playCount: Int = 0,
            var listenedMs: Long = 0L,
        )

        val albumMap = LinkedHashMap<String, AlbumAccum>()
        validEvents.forEach { (event, _) ->
            val albumName = event.song.album.trim()
            if (albumName.isBlank() || albumName.equals("Unknown Album", ignoreCase = true)) return@forEach
            val artistName = event.song.artist.trim()
            val key = "${albumName.lowercase()}|${artistName.lowercase()}"
            val acc = albumMap.getOrPut(key) { AlbumAccum(album = albumName, artist = artistName) }
            if (acc.artUri == null && event.song.artUri != null) acc.artUri = event.song.artUri
            acc.distinctTrackIds += event.song.id
            acc.playCount += 1
            acc.listenedMs += event.listenedMs
        }

        val top5Albums = albumMap.values
            .sortedWith(
                compareByDescending<AlbumAccum> { it.distinctTrackIds.size }
                    .thenByDescending { it.listenedMs }
                    .thenByDescending { it.playCount }
                    .thenBy { it.album.lowercase() },
            )
            .take(5)
            .map {
                RecapRankedAlbum(
                    album = it.album,
                    artist = it.artist,
                    artUri = it.artUri,
                    distinctTracksCount = it.distinctTrackIds.size,
                    playCount = it.playCount,
                    minutes = (it.listenedMs / 60_000L).coerceAtLeast(1L),
                )
            }

        // Genres: ONLY if >= 70% of plays have reliable genre metadata
        val genreMap = LinkedHashMap<String, Pair<Int, Long>>()
        var validGenrePlays = 0
        validEvents.forEach { (event, _) ->
            val raw = event.song.genre.trim()
            if (!isReliableGenre(raw)) return@forEach
            validGenrePlays += 1
            val key = raw.lowercase()
            val prev = genreMap[key] ?: (0 to 0L)
            genreMap[key] = (prev.first + 1) to (prev.second + event.listenedMs)
        }
        val genreCoverageOk = validGenrePlays >= 2 && (validGenrePlays.toFloat() / validPlaysCount) >= RECAP_GENRE_MIN_COVERAGE
        val genres = if (genreCoverageOk && genreMap.isNotEmpty()) {
            genreMap.entries
                .sortedWith(
                    compareByDescending<Map.Entry<String, Pair<Int, Long>>> { it.value.first }
                        .thenByDescending { it.value.second }
                        .thenBy { it.key },
                )
                .take(5)
                .map { (key, stats) ->
                    val displayName = key.replaceFirstChar { it.titlecase() }
                    val share = ((stats.first * 100f) / validGenrePlays).roundToInt().coerceIn(1, 100)
                    RecapGenreStat(
                        genre = displayName,
                        playCount = stats.first,
                        minutes = (stats.second / 60_000L).coerceAtLeast(1L),
                        sharePercent = share,
                    )
                }
        } else {
            emptyList()
        }

        // Month-by-month evolution (Jan..Dec) with top track artwork per month
        val monthlyEvolution = (1..12).map { m ->
            val pair = monthBuckets[m] ?: (0L to 0)
            val topMonthTrack = monthTrackBuckets[m]?.values
                ?.sortedWith(compareByDescending<Triple<Song, Long, Int>> { it.third }.thenByDescending { it.second })
                ?.firstOrNull()
                ?.first
            RecapMonthEvolution(
                month = m,
                minutes = pair.first / 60_000L,
                plays = pair.second,
                topTrackArtUri = topMonthTrack?.artUri,
                topTrackTitle = topMonthTrack?.title,
            )
        }

        // Musical Age: weighted median of valid release years (1920..year) + decade breakdown
        val yearWeights = HashMap<Int, Long>()
        val decadeWeights = HashMap<Int, Long>()
        val tracksWithYearIds = HashSet<Long>()
        var totalYearWeightMs = 0L
        validEvents.forEach { (event, _) ->
            val ry = event.song.releaseYear ?: return@forEach
            if (ry in 1920..year) {
                val w = event.listenedMs.coerceAtLeast(1L)
                yearWeights[ry] = (yearWeights[ry] ?: 0L) + w
                val dec = (ry / 10) * 10
                decadeWeights[dec] = (decadeWeights[dec] ?: 0L) + w
                totalYearWeightMs += w
                tracksWithYearIds += event.song.id
            }
        }
        val musicalAge = if (totalYearWeightMs > 0L && tracksWithYearIds.isNotEmpty()) {
            val sortedYears = yearWeights.entries.sortedBy { it.key }
            val halfWeight = totalYearWeightMs / 2.0
            var cumulative = 0.0
            var medianYear = sortedYears.first().key
            for ((ry, w) in sortedYears) {
                cumulative += w
                if (cumulative >= halfWeight) {
                    medianYear = ry
                    break
                }
            }
            val estimatedAge = (year - medianYear + 18).coerceIn(14, 95)
            val topDecade = decadeWeights.maxByOrNull { it.value }?.key
            val decades = decadeWeights.entries
                .sortedBy { it.key }
                .map { (dec, w) ->
                    RecapDecadeStat(
                        decade = dec,
                        sharePercent = ((w * 100.0) / totalYearWeightMs).roundToInt().coerceIn(1, 100),
                        minutes = (w / 60_000L).coerceAtLeast(1L),
                        isPredominant = dec == topDecade,
                    )
                }
            RecapMusicalAge(
                estimatedAgeYears = estimatedAge,
                weightedReleaseYear = medianYear,
                sampleTracksWithYear = tracksWithYearIds.size,
                totalDistinctTracks = trackMap.size,
                decades = decades,
            )
        } else {
            null
        }

        // Deterministic Listener Profile
        val maxSingleDayTrackPlays = dayTrackCounts.values.maxOrNull() ?: 0
        val topTrackShare = rankedTracks.firstOrNull()?.let { it.playCount.toFloat() / validPlaysCount } ?: 0f
        val topAlbumDistinct = top5Albums.firstOrNull()?.distinctTracksCount ?: 0
        val nightShare = if (totalMinutes > 0L) nightMinutes.toFloat() / totalMinutes else 0f
        val discoveryShare = discoveryPlays.toFloat() / validPlaysCount
        val longestSessionMinutes = longestSessionMs / 60_000L

        val listenerProfile = when {
            nightShare >= 0.35f -> RecapListenerProfile(
                archetype = RecapListenerArchetype.NIGHT_OWL,
                metricValue = "${(nightShare * 100).roundToInt()}%",
                thresholdDescriptionKey = "night_owl",
                distinctArtistsCount = sortedArtists.size,
                distinctTracksCount = trackMap.size,
                nightSharePercent = (nightShare * 100).roundToInt(),
                topTrackSharePercent = (topTrackShare * 100).roundToInt(),
                longestSessionMinutes = longestSessionMinutes,
            )
            topTrackShare >= 0.30f || maxSingleDayTrackPlays >= 8 -> RecapListenerProfile(
                archetype = RecapListenerArchetype.LOOP_DEVOTEE,
                metricValue = "${(topTrackShare * 100).roundToInt()}%",
                thresholdDescriptionKey = "loop_devotee",
                distinctArtistsCount = sortedArtists.size,
                distinctTracksCount = trackMap.size,
                nightSharePercent = (nightShare * 100).roundToInt(),
                topTrackSharePercent = (topTrackShare * 100).roundToInt(),
                longestSessionMinutes = longestSessionMinutes,
            )
            longestSessionMinutes >= 90L -> RecapListenerProfile(
                archetype = RecapListenerArchetype.MARATHONER,
                metricValue = "${longestSessionMinutes}m",
                thresholdDescriptionKey = "marathoner",
                distinctArtistsCount = sortedArtists.size,
                distinctTracksCount = trackMap.size,
                nightSharePercent = (nightShare * 100).roundToInt(),
                topTrackSharePercent = (topTrackShare * 100).roundToInt(),
                longestSessionMinutes = longestSessionMinutes,
            )
            topAlbumDistinct >= 4 -> RecapListenerProfile(
                archetype = RecapListenerArchetype.ALBUM_EXPLORER,
                metricValue = "$topAlbumDistinct",
                thresholdDescriptionKey = "album_explorer",
                distinctArtistsCount = sortedArtists.size,
                distinctTracksCount = trackMap.size,
                nightSharePercent = (nightShare * 100).roundToInt(),
                topTrackSharePercent = (topTrackShare * 100).roundToInt(),
                longestSessionMinutes = longestSessionMinutes,
            )
            discoveryShare >= 0.40f || sortedArtists.size >= 15 -> RecapListenerProfile(
                archetype = RecapListenerArchetype.DISCOVERY_CURATOR,
                metricValue = "${sortedArtists.size}",
                thresholdDescriptionKey = "discovery_curator",
                distinctArtistsCount = sortedArtists.size,
                distinctTracksCount = trackMap.size,
                nightSharePercent = (nightShare * 100).roundToInt(),
                topTrackSharePercent = (topTrackShare * 100).roundToInt(),
                longestSessionMinutes = longestSessionMinutes,
            )
            else -> RecapListenerProfile(
                archetype = RecapListenerArchetype.STEADY_LISTENER,
                metricValue = "$validPlaysCount",
                thresholdDescriptionKey = "steady_listener",
                distinctArtistsCount = sortedArtists.size,
                distinctTracksCount = trackMap.size,
                nightSharePercent = (nightShare * 100).roundToInt(),
                topTrackSharePercent = (topTrackShare * 100).roundToInt(),
                longestSessionMinutes = longestSessionMinutes,
            )
        }

        return RecapReport(
            year = year,
            month = month,
            historyStatus = historyStatus,
            validPlaysCount = validPlaysCount,
            playsNeededForRecap = 0,
            minutesNeededForFull = minutesNeededForFull,
            totalMinutes = totalMinutes.coerceAtLeast(1L),
            peakDay = peakDay,
            quiz = quiz,
            topTracks = top5Tracks,
            topArtistSpotlight = topArtistSpotlight,
            topArtists = top5Artists,
            topAlbums = top5Albums,
            genres = genres,
            monthlyEvolution = monthlyEvolution,
            musicalAge = musicalAge,
            listenerProfile = listenerProfile,
            topYearPlaylistSongs = topYearPlaylistSongs,
        )
    }

    /**
     * Collaborative tracks are attributed to the primary artist (the segment before
     * feat./ft./featuring/;/•/·) so collaborations don't fragment artist rankings.
     */
    fun extractPrimaryArtist(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        return trimmed
            .split(Regex("""\s*(?:\bfeat\.?\b|\bft\.?\b|\bfeaturing\b|;|•|·)\s*""", RegexOption.IGNORE_CASE))
            .firstOrNull()
            ?.trim()
            .orEmpty()
            .ifBlank { trimmed }
    }

    fun isReliableGenre(raw: String): Boolean {
        val clean = raw.trim().lowercase()
        return clean.length >= 2 && clean !in invalidGenres
    }
}

internal object RecapDebugFixtures {
    fun buildDebugEvents(
        year: Int,
        zoneId: ZoneId = ZoneId.systemDefault(),
        uriFactory: (String) -> android.net.Uri = { android.net.Uri.parse(it) },
    ): List<ListeningStatEvent> {
        fun song(
            id: Long,
            title: String,
            artist: String,
            album: String,
            genre: String,
            releaseYear: Int?,
        ) = Song(
            id = id,
            title = title,
            isExplicit = false,
            artist = artist,
            album = album,
            releaseYear = releaseYear,
            genre = genre,
            audioFormat = "FLAC",
            audioQuality = "Hi-Res",
            fileName = "$title.flac",
            albumId = id * 10L,
            durationMs = 225_000L,
            trackNumber = 1,
            discNumber = 1,
            dateAddedSeconds = 0L,
            dateModifiedSeconds = null,
            libraryPath = null,
            uri = uriFactory("https://example.com/$id"),
            artUri = null,
            metadataResolved = true,
            albumArtist = artist,
            volumeNormalization = null,
            mediaKind = AudioMediaKind.Music,
            bookmarkMs = null,
            description = null,
        )

        val tracks = listOf(
            song(1001L, "Midnight Echoes", "Aurora Vale", "Neon Solitude", "Synthwave", 2019),
            song(1002L, "Glass Horizon", "Aurora Vale", "Neon Solitude", "Synthwave", 2019),
            song(1003L, "Velvet Rain", "Aurora Vale", "Neon Solitude", "Synthwave", 2019),
            song(1004L, "Static Dreams", "Aurora Vale", "Neon Solitude", "Synthwave", 2019),
            song(1005L, "Golden Hour Drift", "Solaris Duo", "Coastline Tapes", "Indie Pop", 2022),
            song(1006L, "Paper Satellites", "The Analog Kids", "1998 Sessions", "Alternative", 1998),
            song(1007L, "Blueberry Vinyl", "Miles & Co.", "Late Quartet", "Jazz", 1984),
            song(1008L, "Pulse Runner", "Kairo", "Night Shift", "Electronic", 2024),
        )

        val origins = listOf(
            PlaybackOrigin.Playlist,
            PlaybackOrigin.Search,
            PlaybackOrigin.Recommendation,
            PlaybackOrigin.Download,
        )

        val result = ArrayList<ListeningStatEvent>()
        val monthPlayCounts = listOf(3, 5, 4, 7, 6, 9, 12, 8, 10, 14, 6) // Jan..Nov
        monthPlayCounts.forEachIndexed { idx, count ->
            val month = idx + 1
            for (i in 0 until count) {
                val track = tracks[(i + idx) % tracks.size]
                val day = ((i * 2) % 14) + 1
                val hour = if (i % 3 == 0) 23 else 15
                val ts = ZonedDateTime.of(year, month, day, hour, 20, 0, 0, zoneId).toInstant().toEpochMilli()
                result += ListeningStatEvent(
                    song = track,
                    timestampMs = ts,
                    listenedMs = 210_000L + (i * 15_000L),
                    startedAtMs = ts,
                    origin = origins[(i + idx) % origins.size],
                )
            }
        }
        return result
    }
}
