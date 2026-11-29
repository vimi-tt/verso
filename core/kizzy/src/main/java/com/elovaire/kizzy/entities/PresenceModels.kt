package com.elovaire.kizzy.entities

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Discord Gateway & Rich Presence wire models based on the Kizzy / KizzyRPC protocol.
 */
@Serializable
data class Timestamps(
    @SerialName("start") val start: Long? = null,
    @SerialName("end") val end: Long? = null,
)

@Serializable
data class Assets(
    @SerialName("large_image") val largeImage: String? = null,
    @SerialName("large_text") val largeText: String? = null,
    @SerialName("small_image") val smallImage: String? = null,
    @SerialName("small_text") val smallText: String? = null,
)

@Serializable
data class Metadata(
    @SerialName("button_urls") val buttonUrls: List<String?>? = null,
)

@Serializable
data class Activity(
    @SerialName("name") val name: String,
    @SerialName("state") val state: String? = null,
    @SerialName("details") val details: String? = null,
    @SerialName("type") val type: Int = TYPE_LISTENING,
    @SerialName("timestamps") val timestamps: Timestamps? = null,
    @SerialName("assets") val assets: Assets? = null,
    @SerialName("buttons") val buttons: List<String>? = null,
    @SerialName("metadata") val metadata: Metadata? = null,
    @SerialName("application_id") val applicationId: String? = null,
) {
    companion object {
        const val TYPE_PLAYING = 0
        const val TYPE_STREAMING = 1
        const val TYPE_LISTENING = 2
        const val TYPE_WATCHING = 3
        const val TYPE_COMPETING = 5
    }
}

@Serializable
data class Presence(
    @SerialName("activities") val activities: List<Activity>,
    @SerialName("afk") val afk: Boolean = false,
    @SerialName("since") val since: Long? = null,
    @SerialName("status") val status: String = "online",
)

@Serializable
data class IdentifyProperties(
    @SerialName("os") val os: String = "Android",
    @SerialName("browser") val browser: String = "Discord Android",
    @SerialName("device") val device: String = "Android",
)

@Serializable
data class Identify(
    @SerialName("token") val token: String,
    @SerialName("capabilities") val capabilities: Int = 65,
    @SerialName("properties") val properties: IdentifyProperties = IdentifyProperties(),
    @SerialName("compress") val compress: Boolean = false,
)

@Serializable
data class ResumePayload(
    @SerialName("token") val token: String,
    @SerialName("session_id") val sessionId: String,
    @SerialName("seq") val seq: Int,
)

data class DiscordUserInfo(
    val id: String,
    val username: String,
    val globalName: String?,
    val avatarUrl: String?,
)
