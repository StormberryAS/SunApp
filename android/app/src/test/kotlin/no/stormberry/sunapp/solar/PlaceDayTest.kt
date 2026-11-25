package no.stormberry.sunapp.solar

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class PlaceDayTest {

    private val oslo = ZoneId.of("Europe/Oslo")
    private val sydney = ZoneId.of("Australia/Sydney")

    @Test
    fun `today is the date in the place's zone, not the phone's`() {
        // 23:30 in Oslo on Monday 16 November 2026 is already Tuesday morning in Sydney.
        val now = Instant.parse("2026-11-16T22:30:00Z")
        assertEquals(LocalDate.of(2026, 11, 16), PlaceDay.today(oslo, now))
        assertEquals(LocalDate.of(2026, 11, 17), PlaceDay.today(sydney, now))
    }

    @Test
    fun `an unknown zone id falls back to UTC, and no place means the phone's zone`() {
        assertEquals(ZoneOffset.UTC, PlaceDay.zoneOf("Mars/Olympus", oslo))
        assertEquals(oslo, PlaceDay.zoneOf(null, oslo))
        assertEquals(sydney, PlaceDay.zoneOf("Australia/Sydney", oslo))
    }

    @Test
    fun `a screen on today follows the new place's today, a picked date stays`() {
        val now = Instant.parse("2026-11-16T22:30:00Z")
        val osloToday = LocalDate.of(2026, 11, 16)
        assertEquals(LocalDate.of(2026, 11, 17), PlaceDay.afterPlaceChange(osloToday, oslo, sydney, now))
        val picked = LocalDate.of(2026, 12, 24)
        assertEquals(picked, PlaceDay.afterPlaceChange(picked, oslo, sydney, now))
    }
}
