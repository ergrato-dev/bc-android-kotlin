# Ejercicio 01 — Lo que se descarga

⏱️ 1 h 45 min · Teoría previa: 01 y 02

## Objetivo

Una app pequeña, con fotos en cinco densidades, una biblioteca nativa para cuatro ABI y un selector de idioma propio. Alguien apagó las divisiones del AAB «para que no falle nada» y dejó encendida la única que da problemas. Al terminar:

- hablas con bundletool: describes un móvil, sacas sus APK y mides su descarga;
- cada móvil recibe solo su ABI y su densidad;
- el botón de cambiar de idioma funciona también en la app instalada desde la tienda.

## Cómo está montado

`starter/` tiene dos partes:

- `sandbox/`: la app (`dev.bitacora.agro`), con R8 ya activado. Aquí tocas `app/build.gradle.kts`.
- El raíz: `src/main/kotlin/Bundletool.kt`, con cuatro funciones que devuelven los argumentos de bundletool, y `src/test/kotlin/DownloadTest.kt` (6 tests). `Tools.kt` construye el AAB de `sandbox/` una vez y **ejecuta bundletool de verdad** con lo que devuelven tus funciones.

Necesita `ANDROID_HOME`, con `build-tools;36.0.0` (`aapt2`). Compila, y al empezar fallan los 6.

## Pasos

1. **Lee `Bundletool.kt` y `Tools.kt`.** ¿Qué recibe bundletool en cada test? ¿Por qué cada argumento es un elemento de la lista y no una sola cadena?
2. **Las cuatro funciones** (teoría 01, apartados 3 y 4; teoría 02, apartado 2). `java -jar bundletool-all-1.18.2.jar help build-apks` lista las opciones; también están en la [documentación](https://developer.android.com/tools/bundletool). Si el archivo de salida ya existe, bundletool falla: hay una opción para sustituirlo. Pasan `theSpecDescribesThePhone` y `theUniversalApkHasEverything`.
3. **Mira antes de tocar.** Ejecuta los tests que siguen en rojo y lee qué APK salen. ¿Cuántos hay de cada tipo? ¿Dónde están las bibliotecas nativas y las fotos?
4. **Las divisiones** (teoría 02, apartado 4), en `sandbox/app/build.gradle.kts`: enciende las que sobran apagadas y apaga la que rompe el selector de `MainActivity`. No escribas lo que ya es el valor por defecto. Pasan los demás.
5. **Mide.** `./gradlew test -i | grep Universal`: ¿cuánto pesa el APK universal y cuánto descarga el Pixel? Apágalas las tres y mide otra vez. ¿Qué parte del ahorro es de la densidad y cuál de la ABI?
6. `./gradlew test`: 6 de 6. Después, `./gradlew build`.
7. **Opcional, con un móvil o un emulador**: `bundletool build-apks --connected-device` e `install-apks`. Con la división por idioma encendida, pulsa el botón. ¿Qué ves? Apágala y repite.
8. **`NOTAS.md`** (en `starter/`): los tres tamaños del paso 5 y de dónde sale el ahorro; por qué el fallo del idioma no se ve al ejecutar desde Android Studio; y qué dirías en una revisión a quien apagó las otras dos.

## 🧯 Si algo sale mal

| Síntoma | Qué hacer |
| --- | --- |
| `Define ANDROID_HOME` | Exporta la carpeta del SDK antes de ejecutar los tests |
| `bundletool no ha escrito …` | La función todavía devuelve `help`, o `--output` no es el que recibe |
| `File '…' already exists` | Falta la opción que sustituye el archivo de salida |
| `No es la salida de get-size` | `get-size` tiene un subcomando: `total` |
| `Falta "screenDensity":420` | El JSON es exacto: nombres con esas mayúsculas, números sin comillas |
| Sale `base-es.apk` en `everyPhoneHasEveryLanguage` | La división por idioma sigue encendida |
| Un cambio en `sandbox/` no se nota | ¿Es en `starter/sandbox/`? Los tests lo vuelven a construir si cambia |

## Entrega

Los 6 tests en verde, `./gradlew build` en verde, y `NOTAS.md` con el paso 8.
