package de.beatzofmelody.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LiveStatusResponse(
    val available: Boolean = false,
    @SerialName("is_live") val isLive: Boolean = false,
    val title: String = "Beatz of Melody",
    val detail: String = "",
    @SerialName("accept_music_requests") val acceptMusicRequests: Boolean = false
)

@Serializable
data class CurrentSongResponse(
    val available: Boolean = false,
    val title: String = "",
    val artist: String = "",
    @SerialName("fetched_at") val fetchedAt: Long = 0L
)

@Serializable
data class ChatMessage(
    val id: Long = 0L,
    val nickname: String = "Gast",
    val message: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class ListenerChatResponse(
    val available: Boolean = false,
    val csrf: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val error: String? = null
)

@Serializable
data class ChatPostResponse(
    val success: Boolean = false,
    val error: String? = null
)

@Serializable
data class MusicRequestStatusResponse(
    val available: Boolean = false,
    val maintenance: Boolean = false,
    @SerialName("is_live") val isLive: Boolean = false,
    @SerialName("accept_music_requests") val acceptMusicRequests: Boolean = false,
    @SerialName("show_title") val showTitle: String = "",
    val moderator: String = "",
    val csrf: String = "",
    val error: String? = null
)

@Serializable
data class MusicRequestSubmitResponse(
    val success: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val csrf: String? = null
)

@Serializable
data class ScheduleShow(
    val id: Long = 0L,
    val title: String = "",
    val description: String = "",
    @SerialName("moderator_name") val moderatorName: String = "",
    @SerialName("start_time") val startTime: String = "",
    @SerialName("end_time") val endTime: String = "",
    @SerialName("accept_music_requests") val acceptMusicRequests: Boolean = true
)

@Serializable
data class ScheduleDay(
    val date: String = "",
    @SerialName("date_label") val dateLabel: String = "",
    val weekday: String = "",
    @SerialName("is_today") val isToday: Boolean = false,
    val shows: List<ScheduleShow> = emptyList()
)

@Serializable
data class PublicScheduleResponse(
    val available: Boolean = false,
    val maintenance: Boolean = false,
    val days: List<ScheduleDay> = emptyList(),
    val error: String? = null
)

@Serializable
data class TeamMember(
    val id: Long = 0L,
    @SerialName("display_name") val displayName: String = "",
    val role: String = "",
    val bio: String = "",
    @SerialName("image_url") val imageUrl: String = ""
)

@Serializable
data class PublicTeamResponse(
    val available: Boolean = false,
    val maintenance: Boolean = false,
    val members: List<TeamMember> = emptyList(),
    val error: String? = null
)

@Serializable
data class ApplicationInitResponse(
    val available: Boolean = false,
    val maintenance: Boolean = false,
    val csrf: String = "",
    val roles: List<String> = listOf("Moderator", "Kinder-Moderator", "Sonstiges"),
    val error: String? = null
)

@Serializable
data class ApplicationSubmitRequest(
    val csrf: String,
    @SerialName("full_name") val fullName: String,
    val email: String,
    val age: String,
    @SerialName("desired_role") val desiredRole: String,
    val experience: String = "",
    @SerialName("show_idea") val showIdea: String = "",
    @SerialName("music_genres") val musicGenres: String = "",
    val availability: String = "",
    @SerialName("technical_setup") val technicalSetup: String = "",
    @SerialName("guardian_name") val guardianName: String = "",
    @SerialName("guardian_email") val guardianEmail: String = "",
    @SerialName("guardian_consent") val guardianConsent: Int = 0,
    val message: String
)

@Serializable
data class ApplicationSubmitResponse(
    val success: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val csrf: String? = null
)
