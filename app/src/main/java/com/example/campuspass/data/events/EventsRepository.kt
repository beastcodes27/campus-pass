package com.example.campuspass.data.events

import com.example.campuspass.data.remote.EventDto
import com.example.campuspass.data.remote.EventsApi
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface EventsResult {
    data class Success(val events: List<EventDto>) : EventsResult
    /** Token rejected. The interceptor has already cleared the session. */
    data object Unauthorized : EventsResult
    data object NoInternet : EventsResult
    data object ServerError : EventsResult
}

class EventsRepository(private val api: EventsApi) {

    suspend fun getEvents(): EventsResult = try {
        EventsResult.Success(api.getEvents().events)
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        if (e.code() == 401) EventsResult.Unauthorized else EventsResult.ServerError
    } catch (e: IOException) {
        EventsResult.NoInternet
    } catch (e: Exception) {
        EventsResult.ServerError
    }
}
