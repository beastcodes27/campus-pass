package com.example.campuspass.ui.events

import com.example.campuspass.data.remote.EventDto
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class EventDateFormatterTest {

    private val formatter = EventDateFormatter(Locale.UK)

    @Test
    fun formatsMysqlDatetime() {
        val ui = formatter.toUi(EventDto(7, "Freshers' Fair", "2027-01-08 09:00:00", "Main Hall"))
        assertEquals(EventUi(7, "8", "JAN", "Freshers' Fair", "Fri 09:00 · Main Hall"), ui)
    }

    @Test
    fun formatsIsoDatetimeWithoutSeconds() {
        val ui = formatter.toUi(EventDto(1, "Talk", "2026-12-25T18:30", "Room 4"))
        assertEquals("25", ui.day)
        assertEquals("DEC", ui.month)
        assertEquals("Fri 18:30 · Room 4", ui.subtitle)
    }

    @Test
    fun badDateFallsBackToVenueOnly() {
        val ui = formatter.toUi(EventDto(2, "Mystery", "soon", "Library"))
        assertEquals("–", ui.day)
        assertEquals("", ui.month)
        assertEquals("Library", ui.subtitle)
    }
}
