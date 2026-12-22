package com.example.campuspass.data.tickets

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketDao {

    /** Emits again whenever the table changes, so the UI updates by itself. */
    @Query("SELECT * FROM tickets ORDER BY startsAt")
    fun observeAll(): Flow<List<TicketEntity>>

    @Query("SELECT * FROM tickets WHERE code = :code")
    fun observeByCode(code: String): Flow<TicketEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(ticket: TicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tickets: List<TicketEntity>)

    @Query("DELETE FROM tickets")
    suspend fun deleteAll()

    /** Makes the table match the server in one step, so the list never flashes empty. */
    @Transaction
    suspend fun replaceAll(tickets: List<TicketEntity>) {
        deleteAll()
        upsertAll(tickets)
    }
}
