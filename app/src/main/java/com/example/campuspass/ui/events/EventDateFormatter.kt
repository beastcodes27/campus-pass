package com.example.campuspass.ui.events

import com.example.campuspass.data.remote.EventDetailsDto
import com.example.campuspass.data.remote.EventDto
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/**
 * Turns the server's "2026-01-09 09:00:00" into the card's "9" / "JAN" / "Fri 09:00 · Main Hall".
 * The time is campus local time, so it is shown as-is with no time-zone conversion.
 */
class EventDateFormatter(locale: Locale = Locale.getDefault()) {

    private val dayFormat = DateTimeFormatter.ofPattern("d", locale)
    private val monthFormat = DateTimeFormatter.ofPattern("MMM", locale)
    private val weekdayTimeFormat = DateTimeFormatter.ofPattern("EEE HH:mm", locale)
    private val fullDateFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", locale)
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", locale)
    private val upper: (String) -> String = { it.uppercase(locale).removeSuffix(".") }

    fun toUi(event: EventDto): EventUi {
        val start = parse(event.startsAt)
        return if (start == null) {
            EventUi(event.id, day = "–", month = "", title = event.title, subtitle = event.venue)
        } else {
            EventUi(
                id = event.id,
                day = start.format(dayFormat),
                month = upper(start.format(monthFormat)),
                title = event.title,
                subtitle = "${start.format(weekdayTimeFormat)} · ${event.venue}",
            )
        }
    }

    fun toDetailsUi(event: EventDetailsDto): EventDetailsUi {
        val start = parse(event.startsAt)
        return EventDetailsUi(
            id = event.id,
            day = start?.format(dayFormat) ?: "–",
            month = start?.let { upper(it.format(monthFormat)) } ?: "",
            title = event.title,
            fullDate = start?.format(fullDateFormat) ?: event.startsAt,
            time = start?.format(timeFormat) ?: "",
            venue = event.venue,
            description = event.description?.trim().orEmpty(),
        )
    }

    /** Accepts MySQL "yyyy-MM-dd HH:mm:ss" and ISO "yyyy-MM-ddTHH:mm[:ss]". */
    internal fun parse(value: String): LocalDateTime? = try {
        LocalDateTime.parse(value.trim().replace(' ', 'T'))
    } catch (e: DateTimeParseException) {
        null
    }
}
