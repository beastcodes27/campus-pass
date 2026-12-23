package com.example.campuspass.data.organiser

import com.example.campuspass.data.remote.OrganiserApi
import com.example.campuspass.data.remote.OrganiserEventDto
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface OrganiserEventsResult {
    data class Success(val events: List<OrganiserEventDto>) : OrganiserEventsResult
    /** Token rejected. The interceptor has already cleared the session. */
    data object Unauthorized : OrganiserEventsResult
    /** Logged in, but not as an organiser. */
    data object Forbidden : OrganiserEventsResult
    data object NoInternet : OrganiserEventsResult
    data object ServerError : OrganiserEventsResult
}

class OrganiserRepository(private val api: OrganiserApi) {

    suspend fun getEvents(): OrganiserEventsResult = try {
        OrganiserEventsResult.Success(api.getEvents().events)
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        when (e.code()) {
            401 -> OrganiserEventsResult.Unauthorized
            403 -> OrganiserEventsResult.Forbidden
            else -> OrganiserEventsResult.ServerError
        }
    } catch (e: IOException) {
        OrganiserEventsResult.NoInternet
    } catch (e: Exception) {
        OrganiserEventsResult.ServerError
    }
}
