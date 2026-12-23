package dev.bitacora.backup

// La copia de la 1.2.0: una observación por línea, código|lugar|texto. Es el código de la etiqueta v1.2.0, tal cual.

data class Observation(val code: String, val place: Place, val text: String)

/** Lo que se ha podido leer de una copia. [damaged] son los números de las líneas que no se entienden, desde 1. */
data class Restored(val observations: List<Observation>, val damaged: List<Int> = emptyList())

fun backup(observations: List<Observation>): String =
    observations.joinToString("") { "${it.code}|${it.place.write()}|${it.text}\n" }

fun restore(file: String): Restored {
    val observations = file.lines().filter { it.isNotBlank() }.map { line ->
        val (code, place, text) = line.split("|", limit = 3)
        Observation(code, readPlace(place), text)
    }
    return Restored(observations)
}
