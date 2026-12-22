package com.example.campuspass.data.tickets

import com.example.campuspass.data.remote.TicketDto
import com.example.campuspass.data.remote.TicketsApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

sealed interface BookResult {
    data class Success(val code: String) : BookResult
    data object SoldOut : BookResult
    data object NotFound : BookResult
    /** Token rejected. The interceptor has already cleared the session. */
    data object Unauthorized : BookResult
    data object NoInternet : BookResult
    data object ServerError : BookResult
}

enum class RefreshResult { Updated, Offline, Failed }

/**
 * Room is the single source of truth for tickets: screens observe [observeTickets],
 * and the network only ever writes into Room.
 */
class TicketsRepository(
    private val api: TicketsApi,
    private val dao: TicketDao,
) {
    fun observeTickets(): Flow<List<TicketEntity>> = dao.observeAll()

    fun observeTicket(code: String): Flow<TicketEntity?> = dao.observeByCode(code)

    /** Books on the server, then saves the ticket on the phone before reporting success. */
    suspend fun book(eventId: Int): BookResult = try {
        val ticket = api.book(eventId).ticket.toEntity()
        dao.upsert(ticket)
        BookResult.Success(ticket.code)
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        when (e.code()) {
            409 -> BookResult.SoldOut
            404 -> BookResult.NotFound
            401 -> BookResult.Unauthorized
            else -> BookResult.ServerError
        }
    } catch (e: IOException) {
        BookResult.NoInternet
    } catch (e: Exception) {
        BookResult.ServerError
    }

    /**
     * Replaces the saved tickets with the server's list. On any failure Room is left
     * untouched, so saved tickets keep showing offline.
     */
    suspend fun refresh(): RefreshResult = try {
        dao.replaceAll(api.myTickets().tickets.map { it.toEntity() })
        RefreshResult.Updated
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        RefreshResult.Offline
    } catch (e: Exception) {
        RefreshResult.Failed
    }

    suspend fun clear() = dao.deleteAll()
}

private fun TicketDto.toEntity() = TicketEntity(
    code = code,
    eventTitle = eventTitle,
    venue = venue,
    startsAt = startsAt,
    holderName = holderName,
)
