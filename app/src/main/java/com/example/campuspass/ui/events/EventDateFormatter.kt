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
    private val weekdayDateTimeFormat = DateTimeFormatter.ofPattern("EEE d MMM HH:mm", locale)
    private val fullDateTimeFormat = DateTimeFormatter.ofPattern("EEE d MMM yyyy, HH:mm", locale)
    private val upper: (String) -> String = { it.uppercase(locale).removeSuffix(".") }

    /** Day, month and "Fri 09:00 · Main Hall" for a card. */
    data class CardParts(val day: String, val month: String, val subtitle: String)

    fun cardParts(startsAt: String, venue: String): CardParts {
        val start = parse(startsAt) ?: return CardParts(day = "–", month = "", subtitle = venue)
        return CardParts(
            day = start.format(dayFormat),
            month = upper(start.format(monthFormat)),
            subtitle = "${start.format(weekdayTimeFormat)} · $venue",
        )
    }

    fun toUi(event: EventDto): EventUi {
        val parts = cardParts(event.startsAt, event.venue)
        return EventUi(event.id, parts.day, parts.month, event.title, parts.subtitle)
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

    /** Organiser cards include the date: "Fri 15 Jan 09:00 · Main Hall". */
    fun dateTimeVenue(startsAt: String, venue: String): String {
        val start = parse(startsAt) ?: return venue
        return "${start.format(weekdayDateTimeFormat).removeDotsAfterAbbreviations()} · $venue"
    }

    /** Ticket screen: "Fri 15 Jan 2027, 09:00 · Main Hall". */
    fun fullDateTimeVenue(startsAt: String, venue: String): String {
        val start = parse(startsAt) ?: return venue
        return "${start.format(fullDateTimeFormat).removeDotsAfterAbbreviations()} · $venue"
    }

    // Some locales write "Fri." / "Jan."; the design has no dots.
    private fun String.removeDotsAfterAbbreviations() = replace(".", "")

    /** Accepts MySQL "yyyy-MM-dd HH:mm:ss" and ISO "yyyy-MM-ddTHH:mm[:ss]". */
    internal fun parse(value: String): LocalDateTime? = try {
        LocalDateTime.parse(value.trim().replace(' ', 'T'))
    } catch (e: DateTimeParseException) {
        null
    }
}
