package dev.bitacora.export

import java.io.File

/** Los informes, en archivos de [dir]. Si la carpeta no existe, la crea al guardar. */
class FileReportStore(private val dir: File) : ReportStore {
    override fun names(): Set<String> = TODO("Los nombres de los archivos de $dir")

    override fun save(name: String, text: String): Unit = TODO("Guardar $name en $dir")
}
