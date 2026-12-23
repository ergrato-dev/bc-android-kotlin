import org.gradle.testkit.runner.TaskOutcome
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// Semana 41: :core:model y :core:network, multiplataforma. Un código, tres targets: la JVM, Android e iOS. El de iOS solo
// se compila: para ejecutarlo hace falta un Mac.
class KmpTest {
    private val shared = listOf("model", "network")

    @Test
    fun theSharedCodeLivesInCommonMain() {
        for (module in shared) assertFalse(File("core/$module/src/main").exists(), "core/$module/src/main sigue ahí")
        assertTrue(File("core/model/src/commonMain/kotlin/dev/bitacora/model/Observation.kt").isFile)
        assertTrue(File("core/network/src/commonMain/kotlin/dev/bitacora/network/Network.kt").isFile)
    }

    @Test
    fun theSharedModulesCompileForIos() {
        val result = Project().run(*shared.map { ":core:$it:compileKotlinIosArm64" }.toTypedArray())
        for (module in shared) assertEquals(TaskOutcome.SUCCESS, result.outcome(":core:$module:compileKotlinIosArm64"))
    }

    // Con solo la JVM y Android, java.* compila en commonMain: quien lo impide es el target de iOS.
    @Test
    fun javaDoesNotGetIntoTheSharedCode() {
        val project = Project()
        val file = project.file("core/model/src/commonMain/kotlin/dev/bitacora/model/Id.kt")
        file.parentFile.mkdirs()
        file.writeText("package dev.bitacora.model\n\nfun newId(): String = java.util.UUID.randomUUID().toString()\n")
        val failed = project.fail(":core:model:build")
        assertTrue("Unresolved reference 'java'" in failed.output, failed.output)
    }

    // Los mismos tests, dos veces: contra lo que usa :core:data y contra lo que usa la app.
    @Test
    fun theCommonTestsRunOnTheJvmAndOnAndroid() {
        val project = Project()
        project.run(*shared.flatMap { listOf(":core:$it:jvmTest", ":core:$it:testAndroidHostTest") }.toTypedArray())
        for (module in shared) {
            fun tests(task: String) = File(project.dir, "core/$module/build/test-results/$task").listFiles().orEmpty()
                .filter { it.extension == "xml" }
                .sumOf { Regex("""<testsuite [^>]*?tests="(\d+)"""").find(it.readText())!!.groupValues[1].toInt() }
            assertTrue(tests("jvmTest") > 0, "sin tests en :core:$module")
            assertEquals(tests("jvmTest"), tests("testAndroidHostTest"), "tests de :core:$module")
        }
    }

    // Nadie elige a mano: Gradle da a cada uno la variante que pide.
    @Test
    fun eachConsumerGetsItsVariant() {
        val project = Project()
        fun variant(consumer: String, configuration: String) =
            project.run("$consumer:dependencyInsight", "--dependency", ":core:network", "--configuration", configuration, "-q").output
        val app = variant(":app", "fieldDebugRuntimeClasspath")
        assertTrue("Variant androidRuntimeElements" in app, app)
        val data = variant(":core:data", "runtimeClasspath")
        assertTrue("Variant jvmRuntimeElements" in data, data)
    }
}
