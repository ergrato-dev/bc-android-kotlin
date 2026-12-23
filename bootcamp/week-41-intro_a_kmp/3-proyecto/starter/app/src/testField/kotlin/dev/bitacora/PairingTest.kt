package dev.bitacora

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dagger.hilt.android.testing.UninstallModules
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files
import kotlin.test.assertNull

// Semana 38: un enlace bitacora://pair?token=… guarda el token solo si la persona lo confirma. El TokenStore de verdad
// usa el Keystore, que Robolectric no tiene: aquí, uno con una clave de Tink en memoria.
@HiltAndroidTest
@UninstallModules(SecurityModule::class)
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class, qualifiers = "+es")
class PairingTest {
    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val rule = createEmptyComposeRule()

    @BindValue
    @JvmField
    val tokens = TokenStore(File(Files.createTempDirectory("token").toFile(), "token.bin"), testAead())

    private val token = "tk_4f9a2c7e1b0d5a8e3c6f"

    private fun open(uri: String) = Robolectric.buildActivity(MainActivity::class.java, Intent(Intent.ACTION_VIEW, Uri.parse(uri))).setup()

    @Test
    fun aConfirmedLinkSavesTheToken() {
        open("bitacora://pair?token=$token")
        rule.onNodeWithText("Vincular").performClick()
        rule.waitUntil(5_000) { tokens.read() == token }
    }

    // Sin tocar Vincular, el aviso está, y el token no.
    @Test
    fun withoutConfirmingNothingIsSaved() {
        open("bitacora://pair?token=$token")
        rule.onNodeWithText("¿Vincular este móvil con el servidor?").assertExists()
        assertNull(tokens.read())
    }

    // Un token que no lo parece ni siquiera pregunta.
    @Test
    fun aStrangeTokenIsIgnored() {
        open("bitacora://pair?token=corto")
        rule.onNodeWithText("¿Vincular este móvil con el servidor?").assertDoesNotExist()
    }
}
