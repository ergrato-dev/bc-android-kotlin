package dev.bitacora

import android.content.SharedPreferences

/** El token con el que este móvil habla con el servidor. Llega al emparejarlo; sin él, es null. */
class Session(private val preferences: SharedPreferences) {
    var token: String?
        get() = preferences.getString("token", null)
        set(value) = preferences.edit().putString("token", value).apply()
}
