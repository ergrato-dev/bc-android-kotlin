package dev.bitacora.report

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

// En commonTest: se ejecutan una vez por cada target que se pueda ejecutar en esta máquina.
class ReportTest {
    private val sightings = listOf(
        Sighting("A-1", Level.HIGH, 4.6097, -74.0817),
        Sighting("A-2", Level.LOW, 4.61, -74.08),
        Sighting("A-3", Level.LOW, 4.62, -74.07),
    )

    @Test
    fun aNewIdIsAnId() {
        assertTrue(isReportId(newReportId()))
        assertNotEquals(newReportId(), newReportId())
    }

    // java.util.UUID.fromString rellena con ceros los grupos cortos: 1-1-1-1-1 le vale.
    @Test
    fun aShortIdIsNotAnId() {
        for (text in listOf("", "A-1", "1-1-1-1-1", "550e8400-e29b-41d4-a716-44665544000g")) assertFalse(isReportId(text), "«$text»")
    }

    @Test
    fun theDateIsInUtc() = assertEquals("2026-12-23T06:00:00Z", exportedAt(1_798_005_600_000))

    @Test
    fun theCoordinatesUseAPoint() = assertEquals("4.6097, -74.0817", coordinates(4.60971, -74.08172))

    @Test
    fun theZerosAreNotLost() = assertEquals("4.0600, -0.0050", coordinates(4.06, -0.005))

    @Test
    fun zeroHasNoSign() = assertEquals("0.0000, 0.0000", coordinates(-0.00001, 0.0))

    @Test
    fun theSummaryGoesFromLowToHigh() = assertEquals("LOW=2 HIGH=1", summary(sightings))

    @Test
    fun theReportSurvivesTheTrip() {
        val report = Report(newReportId(), exportedAt(0), sightings)
        assertEquals(report, decode(encode(report)))
    }
}
