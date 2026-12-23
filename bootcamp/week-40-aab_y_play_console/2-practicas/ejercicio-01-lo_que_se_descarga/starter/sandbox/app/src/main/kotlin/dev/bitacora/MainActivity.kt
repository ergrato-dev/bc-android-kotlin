package dev.bitacora

import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import java.util.Locale

// Ya está hecho: la pantalla enseña una foto y un saludo, y el botón cambia el idioma dentro de la app, sin pasar por
// los ajustes del sistema. Para eso necesita los textos de todos los idiomas, no solo los del idioma del móvil.
class MainActivity : ComponentActivity() {
    private var chosen = Locale.forLanguageTag("es")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val greeting = TextView(this)
        val button = Button(this)
        fun show() {
            val texts = createConfigurationContext(Configuration(resources.configuration).apply { setLocale(chosen) }).resources
            greeting.text = texts.getString(R.string.greeting)
            button.text = texts.getString(R.string.change_language)
        }
        button.setOnClickListener {
            chosen = Locale.forLanguageTag(if (chosen.language == "es") "en" else "es")
            show()
        }
        show()
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(ImageView(context).apply { setImageResource(R.drawable.field) })
            addView(greeting)
            addView(button)
        })
    }
}
