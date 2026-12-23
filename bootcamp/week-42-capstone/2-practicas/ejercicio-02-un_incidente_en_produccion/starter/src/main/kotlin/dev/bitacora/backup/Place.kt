package dev.bitacora.backup

data class Place(val lat: Double, val lng: Double)

fun Place.write(): String = "%.4f;%.4f".format(lat, lng)

fun readPlace(text: String): Place {
    val (lat, lng) = text.split(";")
    return Place(lat.toDouble(), lng.toDouble())
}
