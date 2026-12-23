package dev.bitacora.report

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant
import java.util.UUID

enum class Level { LOW, MEDIUM, HIGH }

@Serializable
data class Sighting(val code: String, val level: Level, val latitude: Double, val longitude: Double)

@Serializable
data class Report(val id: String, val exportedAt: String, val sightings: List<Sighting>)

// Está en commonMain, pero viene de un proyecto de la JVM: compila porque el único target es la JVM.

/** El identificador de un informe nuevo: un UUID al azar, con guiones. */
fun newReportId(): String = UUID.randomUUID().toString()

/** Si [text] es un UUID completo: 32 cifras hexadecimales, en grupos de 8-4-4-4-12. */
fun isReportId(text: String): Boolean = try {
    UUID.fromString(text)
    true
} catch (_: IllegalArgumentException) {
    false
}

/** El instante en UTC, en ISO 8601: `2026-12-23T06:00:00Z`. */
fun exportedAt(epochMillis: Long): String = Instant.ofEpochMilli(epochMillis).toString()

/**
 * La posición con cuatro decimales, siempre con punto, sea cual sea el idioma del móvil: `4.6097, -74.0817`. La lee
 * otro programa. Un número que se redondea a cero no lleva signo: `0.0000`, no `-0.0000`.
 */
fun coordinates(latitude: Double, longitude: Double): String = String.format("%.4f, %.4f", latitude, longitude)

/** Cuántas hay de cada nivel, del más bajo al más alto, y solo los que aparecen: `LOW=2 HIGH=1`. */
fun summary(sightings: List<Sighting>): String =
    sightings.groupingBy { it.level }.eachCount().toSortedMap().entries.joinToString(" ") { "${it.key}=${it.value}" }

fun encode(report: Report): String = Json.encodeToString(report)

fun decode(text: String): Report = Json.decodeFromString(text)
