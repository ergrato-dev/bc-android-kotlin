package dev.bitacora

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.Module
import dagger.Provides
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import dev.bitacora.data.ObservationRepository
import dev.bitacora.data.SettingsRepository
import dev.bitacora.data.testing.FakeRepository
import dev.bitacora.data.testing.FakeSettings
import javax.inject.Singleton
import leakcanary.DetectLeaksAfterTestSuccess
import leakcanary.LeakCanary
import org.junit.BeforeClass
import shark.LibraryLeakReferenceMatcher
import shark.ReferencePattern
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.security.KeyStore
import javax.inject.Inject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.runner.RunWith

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [AppModule::class])
object DeviceModule {
    @Provides
    @Singleton
    fun observations(): ObservationRepository = FakeRepository()

    @Provides
    @Singleton
    fun settings(): SettingsRepository = FakeSettings()
}

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class DeviceTest {
    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    // Semana 37: al acabar cada test que pasa, LeakCanary busca objetos que deberían haberse liberado (la actividad,
    // el ViewModel) y siguen en memoria. Si hay alguno, el test falla con la cadena de referencias. Va por fuera de
    // la regla de la actividad: cuando mira, la actividad ya está destruida.
    @get:Rule(order = 1)
    val leaks = DetectLeaksAfterTestSuccess()

    @get:Rule(order = 2)
    val rule = createAndroidComposeRule<MainActivity>()

    companion object {
        // Semana 39: en la imagen ATD del CI, Android guarda la ventana de la actividad cerrada en el monitor de jank
        // (InteractionJankMonitor) hasta que vence un mensaje programado, unos segundos después. LeakCanary lo veía
        // como fuga de la app y el test fallaba en el runner, no en el emulador de la semana 36. Es de la plataforma:
        // se marca como fuga de biblioteca, que LeakCanary informa pero no hace fallar.
        @BeforeClass
        @JvmStatic
        fun ignoreThePlatformJankMonitor() {
            LeakCanary.config = LeakCanary.config.copy(
                referenceMatchers = LeakCanary.config.referenceMatchers + LibraryLeakReferenceMatcher(
                    pattern = ReferencePattern.InstanceFieldPattern(
                        "com.android.internal.jank.InteractionJankMonitor\$Configuration",
                        "mContext",
                    ),
                    description = "InteractionJankMonitor keeps the destroyed window until its timeout message runs",
                ),
            )
        }
    }

    // Semana 36: en el dispositivo, el idioma es el suyo. Con "Descripción" escrito a mano, este test fallaba en un
    // emulador en inglés: los textos salen de los recursos, como en la app.
    @Test
    fun addingShowsTheRow() {
        val high = rule.activity.getString(R.string.level_high)
        rule.onNodeWithText(rule.activity.getString(R.string.description_hint)).performTextInput("riego")
        rule.onNodeWithText(high).performClick()
        rule.onNodeWithText("A-1 · $high · riego").assertExists()
    }

    // Semana 36: timeToFullDisplayMs de Macrobenchmark sale de aquí. En Robolectric, ReportDrawnWhen no llega a
    // reportFullyDrawn: esto solo se puede comprobar en un dispositivo.
    @Test
    fun itReportsFullyDrawn() {
        rule.waitUntil(5_000) { rule.activity.fullyDrawnReporter.isFullyDrawnReported }
    }

    // Semana 38: el TokenStore de la app, con la clave del Keystore (Robolectric no lo tiene). El archivo no lleva el
    // token, y la clave no se puede sacar del Keystore: no hay bytes que leer.
    @Inject
    lateinit var tokens: TokenStore

    @Test
    fun theKeystoreKeepsTheToken() {
        hilt.inject()
        val token = "tk_4f9a2c7e1b0d5a8e3c6f"
        tokens.save(token)
        assertEquals(token, tokens.read())
        val file = File(rule.activity.filesDir, "token.bin")
        assertFalse(token in file.readBytes().toString(Charsets.ISO_8859_1))
        val key = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.getKey("bitacora_token", null)
        assertNull(key.encoded)
    }
}
