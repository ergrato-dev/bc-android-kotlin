package dev.bitacora.network

import android.os.Build

internal actual fun platform(): String = "Android ${Build.VERSION.SDK_INT}"
