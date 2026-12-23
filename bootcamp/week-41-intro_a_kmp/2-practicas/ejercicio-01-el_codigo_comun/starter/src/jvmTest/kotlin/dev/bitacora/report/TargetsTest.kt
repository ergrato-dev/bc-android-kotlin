package dev.bitacora.report

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// En jvmTest: lee la configuración y los archivos del proyecto.
class TargetsTest {
    @Test
    fun thereAreTargetsOutsideTheJvm() {
        val targets = System.getProperty("targets").split(",")
        assertTrue("iosArm64" in targets && "linuxX64" in targets, "$targets")
    }

    // Aquí todo cabe en lo común: no hace falta código por plataforma.
    @Test
    fun allTheCodeIsCommon() = assertFalse(File("src").listFiles().orEmpty().any { it.name.endsWith("Main") && it.name != "commonMain" })
}
