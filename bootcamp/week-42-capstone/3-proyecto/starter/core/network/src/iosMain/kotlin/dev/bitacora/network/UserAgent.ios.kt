package dev.bitacora.network

import platform.UIKit.UIDevice

internal actual fun platform(): String = "iOS ${UIDevice.currentDevice.systemVersion}"
