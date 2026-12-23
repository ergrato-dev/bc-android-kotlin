package dev.bitacora.release

/** Una versión puesta en una pista. `fraction` es la parte de usuarios que la recibe: de 0.0 a 1.0. */
data class Release(val track: Track, val versionCode: Int, val fraction: Double = 1.0, val halted: Boolean = false)

/** De la más abierta a la más cerrada. */
enum class Track { PRODUCTION, OPEN, CLOSED, INTERNAL }

/** `tracks`: las pistas de prueba en las que está apuntado. Producción la ve todo el mundo. */
data class User(val id: String, val tracks: Set<Track> = emptySet())

/**
 * ¿Entra este usuario en el despliegue de [versionCode] al [fraction]?
 *
 * - La respuesta es siempre la misma para el mismo usuario, versión y porcentaje.
 * - Al subir el porcentaje, quien ya estaba dentro sigue dentro.
 * - En otra versión, los primeros son otros: el orden depende también del versionCode.
 */
fun inRollout(user: User, versionCode: Int, fraction: Double): Boolean {
    // TODO (paso 3)
    return Math.random() < fraction
}

/**
 * El versionCode que recibe [user] si instala o actualiza ahora, con [installed] en su móvil (`null`: no la tiene).
 *
 * - Solo cuentan las versiones de producción y de las pistas en las que está; de ellas, la de versionCode más alto.
 * - De un despliegue parado (`halted`) no entra nadie nuevo.
 * - Nunca se baja de versión: si nada es más alto que [installed], se queda con la que tiene.
 */
fun served(user: User, releases: List<Release>, installed: Int? = null): Int? {
    // TODO (paso 4): esto sirve siempre lo de producción.
    return releases.filter { it.track == Track.PRODUCTION }.maxOfOrNull { it.versionCode }
}
