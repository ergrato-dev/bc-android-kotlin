# Lo que descarga cada móvil

> Un móvil tiene una ABI, una densidad y uno o dos idiomas. Lo demás que lleva un APK universal es peso que no usará nunca. El AAB permite repartirlo en **splits**. Esta teoría enseña cómo se dividen, cómo preguntar qué recibe un móvil concreto y cuánto descarga, y cuándo hay que apagar una división. También mide lo que se gana en la Bitácora, que es menos de lo que cuentan.

## 🎯 Objetivos

- Describir un móvil con un *device-spec* y sacar sus APK
- Medir la descarga con `get-size`
- Decidir qué divisiones dejar y cuál apagar

![Tres móviles y lo que recibe cada uno: el APK maestro es de todos, y se le suman el split de su ABI, el de su densidad y el de su idioma](../0-assets/02-splits.svg)

## 1. Los splits

De un módulo sale un **APK maestro** (`base-master.apk`: código, manifiesto y recursos comunes) y **splits de configuración**: uno por ABI, uno por densidad y uno por idioma. Android los instala juntos, como una sola app.

🔬 Los de la Bitácora: 1 maestro, 4 de ABI, 7 de densidad y 2 de idioma (`es` y `en`, por `localeFilters`). Y todo por duplicado:

```
2125738 splits/base-master.apk       minSdkVersion 26   dex comprimido
4063146 splits/base-master_2.apk     minSdkVersion 29   dex sin comprimir
```

Son **variantes** por versión de Android. En las nuevas, el `dex` va sin comprimir dentro del APK, para que Android lo lea sin extraerlo: el archivo ocupa el doble y la descarga casi igual, porque Play comprime al enviar. Otra razón para no mirar el tamaño del APK.

## 2. Un móvil concreto

```json
{
  "supportedAbis": ["arm64-v8a"],
  "supportedLocales": ["es-ES"],
  "screenDensity": 420,
  "sdkVersion": 36
}
```

```bash
bundletool get-device-spec --output=mi-movil.json     # el del móvil conectado
bundletool build-apks --bundle=app.aab --output=pixel.apks --device-spec=pixel.json
bundletool get-size total --apks=pixel.apks --device-spec=pixel.json
```

`get-size` escribe `MIN,MAX` y los bytes **comprimidos**: lo que se descarga.

🔬 La Bitácora, con R8 y `localeFilters`:

| Móvil | Recibe | Descarga |
| --- | --- | --- |
| Pixel, `arm64-v8a`, `es-ES`, 420 dpi, API 36 | maestro, `arm64_v8a`, `xxhdpi`, `es` | 2 078 071 bytes |
| Antiguo, `armeabi-v7a`, `en-US`, 240 dpi, API 26 | maestro, `armeabi_v7a`, `hdpi`, `en` | 2 064 868 bytes |
| Pixel en francés | maestro, `arm64_v8a`, `xxhdpi` | 2 072 964 bytes |
| APK universal | todo | 2 075 992 bytes |

El móvil en francés no recibe ningún split de idioma: usa los textos de `values/`, que van en el maestro.

## 3. ¿Y el ahorro?

En la Bitácora, **ninguno**: el Pixel descarga 2 KB **más** que con el APK universal, porque cada split es un APK con su manifiesto y su firma. No es un error: R8 dejó el código en su sitio (semana 37), `localeFilters` quitó los idiomas de AndroidX (semana 17), los iconos son vectores y las bibliotecas nativas son pequeñas. No queda nada que repartir.

🔬 La app del ejercicio 01, con fotos en cinco densidades y poco código: 324 007 bytes el universal, 136 270 la descarga de un Pixel. Un 58 % menos.

La división ahorra en apps con **bibliotecas nativas grandes** (un motor de juego, un modelo, un reproductor) o con **imágenes por densidad**. Antes de atribuirle un ahorro a algo, mídelo en tu app.

## 4. Apagar una división

```kotlin
android {
    bundle {
        language {
            enableSplit = false
        }
    }
}
```

Las tres vienen encendidas. La que a veces hay que apagar es la de **idioma**: si la app tiene su propio selector, el usuario puede elegir un idioma que su móvil no ha descargado, y vería los textos por defecto. O van todos en el maestro (`enableSplit = false`), o la app pide el que falta a Play con la biblioteca de *feature delivery*. Con pocos idiomas, lo primero.

La Bitácora no la apaga: no tiene selector propio. El idioma por app se elige en los ajustes de Android 13 (`generateLocaleConfig`, semana 17), y de eso se entera Play.

Apagar la de ABI o la de densidad «por si acaso» no arregla nada: hace que todos descarguen lo de todos.

## 5. Probar lo que se instala

Un fallo típico: la app funciona desde Android Studio (un APK con todo) y falla desde la tienda, porque busca un recurso o una biblioteca que está en otro split. Copiar el APK de un móvil a otro (*sideloading* de `base.apk` solo) da lo mismo. Prueba los splits antes de publicar:

```bash
bundletool build-apks --bundle=app.aab --output=app.apks --connected-device
bundletool install-apks --apks=app.apks
```

O sube el AAB a la pista interna, que es lo mismo que verá la gente (teoría 04).

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Selector de idioma propio con la división por idioma | En la tienda, el segundo idioma sale con los textos por defecto. En tu máquina, no |
| Comparar tamaños de archivo en vez de `get-size` | El `dex` sin comprimir dobla el APK sin doblar la descarga |
| Apagar todas las divisiones por un fallo | Se tapa el fallo y todos descargan de más |
| Pasar solo `base.apk` a otro móvil | Faltan sus splits: se cierra al abrir |

## 🧪 Comprueba que lo entendiste

1. ¿Qué recibe un móvil `armeabi-v7a`, en inglés y de 240 dpi?
2. ¿Por qué hay dos `base-master`? ¿Por qué uno ocupa el doble y se descarga casi igual?
3. ¿Por qué la Bitácora no ahorra nada y la app del ejercicio un 58 %?
4. ¿Cuándo se apaga la división por idioma? ¿Por qué la Bitácora no la apaga?

---

Siguiente: [03 · Las claves y la versión](03-las-claves-y-la-version.md)
