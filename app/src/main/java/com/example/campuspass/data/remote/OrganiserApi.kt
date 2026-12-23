package com.example.campuspass.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET

@Serializable
data class OrganiserEventDto(
    val id: Int,
    val title: String,
    @SerialName("starts_at") val startsAt: String,
    val venue: String,
    val issued: Int,
    val scanned: Int,
)

@Serializable
data class OrganiserEventsResponse(val events: List<OrganiserEventDto>)

interface OrganiserApi {
    /** The organiser's own events with ticket counts. 401 → not logged in; 403 → not an organiser. */
    @GET("organiser-events.php")
    suspend fun getEvents(): OrganiserEventsResponse
}
