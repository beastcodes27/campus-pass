package com.example.campuspass.data.tickets

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A booked ticket, saved on the phone so it opens without internet. */
@Entity(tableName = "tickets")
data class TicketEntity(
    /** Unique ticket code from the server; this is what the QR code will hold. */
    @PrimaryKey val code: String,
    val eventTitle: String,
    val venue: String,
    /** Same format as the API: "2027-01-08 09:00:00", campus local time. */
    val startsAt: String,
    val holderName: String,
)
