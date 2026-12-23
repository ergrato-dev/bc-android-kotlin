package dev.bitacora.release

/** Lo que dice Android vitals de la versión nueva: usuarios activos, y cuántos sufrieron un cierre o un ANR. */
data class Vitals(val users: Int, val crashed: Int, val anr: Int)

/** Qué hacer con el despliegue: subir a [Advance.fraction], seguir igual o pararlo. */
sealed interface Decision {
    data class Advance(val fraction: Double) : Decision
    data object Wait : Decision
    data object Halt : Decision
}

/** Los umbrales de mal comportamiento de Google Play, por usuarios activos al día. */
const val BAD_CRASH_RATE = 0.0109
const val BAD_ANR_RATE = 0.0047

/** Los escalones del despliegue de la Bitácora. */
val STEPS = listOf(0.01, 0.05, 0.20, 0.50, 1.0)

/** Con menos usuarios, un cierre suelto no dice nada. */
const val MIN_USERS = 500

/**
 * La decisión con el despliegue en [fraction]:
 *
 * - con menos de [MIN_USERS] usuarios, esperar;
 * - si los cierres o los ANR llegan a su umbral, parar;
 * - si no, el siguiente escalón de [STEPS]; en el último, esperar: no hay más.
 */
fun decide(fraction: Double, vitals: Vitals): Decision {
    // TODO (paso 5)
    return Decision.Advance(1.0)
}
