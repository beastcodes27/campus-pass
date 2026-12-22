package com.example.campuspass.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class EventDto(
    val id: Int,
    val title: String,
    /** MySQL DATETIME in campus local time, e.g. "2026-01-09 09:00:00". */
    @SerialName("starts_at") val startsAt: String,
    val venue: String,
)

@Serializable
data class EventsResponse(val events: List<EventDto>)

@Serializable
data class EventDetailsDto(
    val id: Int,
    val title: String,
    @SerialName("starts_at") val startsAt: String,
    val venue: String,
    val description: String? = null,
)

@Serializable
data class EventDetailsResponse(val event: EventDetailsDto)

interface EventsApi {
    /** Needs the Bearer token (added by [AuthInterceptor]); 401 if it is missing or expired. */
    @GET("events.php")
    suspend fun getEvents(): EventsResponse

    /** 200 → one event; 404 → no event with that id; 401 → token missing or expired. */
    @GET("event.php")
    suspend fun getEvent(@Query("id") id: Int): EventDetailsResponse
}
