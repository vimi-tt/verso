package elovaire.music.droidbeauty.app.data.library.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

internal enum class PlaybackOrigin(val storageKey: String) {
    Search("search"),
    Playlist("playlist"),
    Recommendation("recommendation"),
    Download("download"),
    Other("other"),
    ;

    companion object {
        fun fromStorageKey(key: String?): PlaybackOrigin {
            return entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: Other
        }
    }
}

@Entity(
    tableName = "listening_play_events",
    indices = [
        Index(value = ["startedAtMs"]),
        Index(value = ["trackId"]),
        Index(value = ["artist"]),
    ],
)
internal data class ListeningPlayEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val trackId: Long,
    val title: String,
    val artist: String,
    val album: String,
    val artUri: String?,
    val genre: String,
    val releaseYear: Int?,
    val startedAtMs: Long,
    val listenedMs: Long,
    val durationMs: Long,
    val origin: String,
    val importedFromLegacy: Boolean = false,
)

@Dao
internal interface ListeningPlayEventDao {
    @Insert
    suspend fun insert(event: ListeningPlayEventEntity): Long

    @Insert
    suspend fun insertAll(events: List<ListeningPlayEventEntity>)

    @Query("UPDATE listening_play_events SET listenedMs = listenedMs + :deltaMs WHERE id = :eventId")
    suspend fun addListenedMs(eventId: Long, deltaMs: Long)

    @Query("UPDATE listening_play_events SET genre = :genre WHERE trackId = :trackId AND (genre = '' OR LOWER(genre) = 'unknown genre')")
    suspend fun updateGenreForTrack(trackId: Long, genre: String)

    @Query("SELECT COUNT(*) FROM listening_play_events")
    suspend fun countAll(): Int

    @Query("SELECT * FROM listening_play_events ORDER BY startedAtMs ASC")
    fun observeAll(): Flow<List<ListeningPlayEventEntity>>

    @Query("SELECT * FROM listening_play_events ORDER BY startedAtMs ASC")
    suspend fun getAll(): List<ListeningPlayEventEntity>

    @Query("SELECT * FROM listening_play_events WHERE startedAtMs >= :startMs AND startedAtMs <= :endMs ORDER BY startedAtMs ASC")
    suspend fun getInRange(startMs: Long, endMs: Long): List<ListeningPlayEventEntity>
}
