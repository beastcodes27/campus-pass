package com.example.campuspass.data.tickets

import com.example.campuspass.data.remote.BookResponse
import com.example.campuspass.data.remote.MyTicketsResponse
import com.example.campuspass.data.remote.TicketDto
import com.example.campuspass.data.remote.TicketsApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class TicketsRepositoryTest {

    private val saved = TicketEntity("OLD1", "Old Event", "Hall", "2027-01-01 10:00:00", "Amina")
    private val dto = TicketDto("NEW1", "New Event", "Room 2", "2027-02-01 18:00:00", "Amina")

    @Test
    fun refreshOfflineKeepsSavedTickets() = runBlocking {
        val dao = FakeTicketDao(listOf(saved))
        val repo = TicketsRepository(FakeApi(onMyTickets = { throw IOException("no network") }), dao)

        assertEquals(RefreshResult.Offline, repo.refresh())
        assertEquals(listOf(saved), repo.observeTickets().first())
    }

    @Test
    fun refreshReplacesWithServerList() = runBlocking {
        val dao = FakeTicketDao(listOf(saved))
        val repo = TicketsRepository(FakeApi(onMyTickets = { MyTicketsResponse(listOf(dto)) }), dao)

        assertEquals(RefreshResult.Updated, repo.refresh())
        assertEquals(listOf("NEW1"), repo.observeTickets().first().map { it.code })
    }

    @Test
    fun bookSavesTicketInRoom() = runBlocking {
        val dao = FakeTicketDao()
        val repo = TicketsRepository(FakeApi(onBook = { BookResponse(dto) }), dao)

        assertEquals(BookResult.Success("NEW1"), repo.book(eventId = 5))
        assertEquals("New Event", repo.observeTicket("NEW1").first()?.eventTitle)
    }

    @Test
    fun soldOutSavesNothing() = runBlocking {
        val dao = FakeTicketDao()
        val repo = TicketsRepository(FakeApi(onBook = { throw httpError(409) }), dao)

        assertEquals(BookResult.SoldOut, repo.book(eventId = 5))
        assertEquals(emptyList<TicketEntity>(), repo.observeTickets().first())
    }

    private fun httpError(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))
}

private class FakeApi(
    private val onBook: () -> BookResponse = { error("not used") },
    private val onMyTickets: () -> MyTicketsResponse = { error("not used") },
) : TicketsApi {
    override suspend fun book(eventId: Int): BookResponse = onBook()
    override suspend fun myTickets(): MyTicketsResponse = onMyTickets()
}

/** In-memory stand-in for Room with the same Flow behaviour. */
private class FakeTicketDao(initial: List<TicketEntity> = emptyList()) : TicketDao {
    private val rows = MutableStateFlow(initial.associateBy { it.code })

    override fun observeAll(): Flow<List<TicketEntity>> = rows.map { it.values.sortedBy(TicketEntity::startsAt) }
    override fun observeByCode(code: String): Flow<TicketEntity?> = rows.map { it[code] }
    override suspend fun upsert(ticket: TicketEntity) { rows.value = rows.value + (ticket.code to ticket) }
    override suspend fun upsertAll(tickets: List<TicketEntity>) { rows.value = rows.value + tickets.associateBy { it.code } }
    override suspend fun deleteAll() { rows.value = emptyMap() }
    override suspend fun replaceAll(tickets: List<TicketEntity>) { rows.value = tickets.associateBy { it.code } }
}
