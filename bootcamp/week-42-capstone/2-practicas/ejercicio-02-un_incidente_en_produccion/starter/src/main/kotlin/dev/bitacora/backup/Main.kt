package dev.bitacora.backup

import java.io.File

// Hace de pantalla «Restaurar una copia»: es la entrada que sale al final de la traza.
fun main(args: Array<String>) {
    val restored = restore(File(args.single()).readText())
    println("${restored.observations.size} observaciones, ${restored.damaged.size} líneas dañadas")
}
