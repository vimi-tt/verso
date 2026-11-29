package elovaire.music.droidbeauty.app.data.spotify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpotifyPlaylistClientTest {

    @Test
    fun `parsePlaylistsPageJson extracts items and next pagination url`() {
        val body = """
            {
              "items": [
                {
                  "id": "pl_1",
                  "name": "Road Trip",
                  "owner": { "display_name": "Vimi" },
                  "tracks": { "total": 420 },
                  "images": [{ "url": "https://i.scdn.co/image/1" }]
                }
              ],
              "next": "https://api.spotify.com/v1/me/playlists?offset=50&limit=50"
            }
        """.trimIndent()

        val page = SpotifyPlaylistClient.parsePlaylistsPageJson(body)
        assertEquals(1, page.items.size)
        assertEquals("pl_1", page.items[0].id)
        assertEquals(420, page.items[0].trackCount)
        assertEquals("https://api.spotify.com/v1/me/playlists?offset=50&limit=50", page.nextUrl)
    }

    @Test
    fun `parseTracksPageJson skips null tracks and reads total and next`() {
        val body = """
            {
              "total": 250,
              "next": "https://api.spotify.com/v1/playlists/abc/tracks?offset=100&limit=100",
              "items": [
                { "track": null },
                {
                  "track": {
                    "name": "Starboy",
                    "artists": [{ "name": "The Weeknd" }, { "name": "Daft Punk" }],
                    "album": { "name": "Starboy" }
                  }
                }
              ]
            }
        """.trimIndent()

        val page = SpotifyPlaylistClient.parseTracksPageJson(body)
        assertEquals(250, page.total)
        assertEquals(1, page.tracks.size)
        assertEquals("Starboy", page.tracks[0].title)
        assertEquals("The Weeknd, Daft Punk", page.tracks[0].artist)
        assertEquals("Starboy", page.tracks[0].album)
        assertEquals("https://api.spotify.com/v1/playlists/abc/tracks?offset=100&limit=100", page.nextUrl)
    }

    @Test
    fun `parsePathfinderTracksPageJson parses algorithmic playlist GraphQL response`() {
        val body = """
            {
              "data": {
                "playlistV2": {
                  "content": {
                    "totalCount": 30,
                    "items": [
                      {
                        "itemV2": {
                          "data": {
                            "name": "Veridis Quo",
                            "artists": { "items": [{ "profile": { "name": "Daft Punk" } }] },
                            "albumOfTrack": { "name": "Discovery" }
                          }
                        }
                      }
                    ]
                  }
                }
              }
            }
        """.trimIndent()

        val page = SpotifyPlaylistClient.parsePathfinderTracksPageJson(body)
        assertEquals(30, page.total)
        assertEquals(1, page.tracks.size)
        assertEquals("Veridis Quo", page.tracks[0].title)
        assertEquals("Daft Punk", page.tracks[0].artist)
        assertEquals("Discovery", page.tracks[0].album)
        assertNull(page.nextUrl)
    }
}
