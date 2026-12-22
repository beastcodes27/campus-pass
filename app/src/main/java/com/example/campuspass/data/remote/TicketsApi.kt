package com.example.campuspass.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

@Serializable
data class TicketDto(
    val code: String,
    @SerialName("event_title") val eventTitle: String,
    val venue: String,
    @SerialName("starts_at") val startsAt: String,
    @SerialName("holder_name") val holderName: String,
)

@Serializable
data class BookResponse(val ticket: TicketDto)

@Serializable
data class MyTicketsResponse(val tickets: List<TicketDto>)

interface TicketsApi {
    /**
     * 201 → new ticket; 200 → you already had one for this event (same ticket returned);
     * 409 → sold out; 404 → no such event; 401 → token missing or expired.
     */
    @FormUrlEncoded
    @POST("book.php")
    suspend fun book(@Field("event_id") eventId: Int): BookResponse

    /** All of the logged-in user's tickets. */
    @GET("my-tickets.php")
    suspend fun myTickets(): MyTicketsResponse
}
