# El Android App Bundle

> Hasta ahora la Bitácora acababa en un APK: un archivo con todo, para cualquier móvil. A Google Play se le entrega otra cosa, un **AAB**, y es Play quien fabrica los APK, uno distinto para cada tipo de móvil. Esta teoría abre un AAB, explica qué lleva y qué no, y enseña la herramienta que hace en tu máquina lo mismo que Play: **bundletool**.

## 🎯 Objetivos

- Explicar la diferencia entre un APK y un AAB, y por qué un AAB no se instala
- Reconocer las partes de un AAB
- Sacar los APK de un AAB con bundletool

![Gradle construye un AAB con el módulo base y sus metadatos; Google Play, o bundletool, saca de él un APK maestro y uno por ABI, densidad e idioma, y cada móvil recibe solo los suyos](../0-assets/01-aab.svg)

## 1. APK y AAB

| | APK | AAB |
| --- | --- | --- |
| Para quién | El móvil: Android lo instala | La tienda: Google Play lo procesa |
| Qué lleva | Lo de todos los móviles, o lo de uno | Todo, separado para poder repartirlo |
| Quién lo firma | Tú, con la clave que verá Android | Tú, con la **clave de subida**; los APK que salen de él los firma Play (teoría 03) |
| Cómo se construye | `./gradlew assembleFieldRelease` | `./gradlew bundleFieldRelease` |

Las apps nuevas se publican en Google Play como AAB. El APK sigue haciendo falta para instalar a mano, para otras tiendas y para los tests.

## 2. Qué hay dentro

Un AAB es un ZIP. 🔬 El de la Bitácora (`app-field-release.aab`, 5 513 177 bytes):

```
BundleConfig.pb                              cómo se divide y se comprime
BUNDLE-METADATA/
  com.android.tools.build.obfuscation/       el mapping de R8 (semana 37)
  com.android.tools.build.debugsymbols/      los símbolos de las bibliotecas nativas
  com.android.tools.build.profiles/          el Baseline Profile (semana 36)
base/
  manifest/AndroidManifest.xml
  dex/                                       classes.dex, classes2.dex
  lib/                                       una carpeta por ABI
  res/  resources.pb                         los recursos y su tabla
  assets/  root/
```

- **`base`** es el módulo de la app. Los módulos de función (*dynamic features*) irían al lado, cada uno en su carpeta. La Bitácora solo tiene `base`: los módulos de Gradle de la semana 33 (`:core:data`, `:feature:map`) son bibliotecas, y acaban dentro de él.
- El manifiesto y la tabla de recursos van en **protobuf**, no en el formato binario del APK: `aapt2 dump badging` no los lee. `bundletool dump manifest` sí.
- `BUNDLE-METADATA` es para Play. El mapping y los símbolos se quedan allí, y por eso el AAB pesa más que cualquier descarga y no hay que subir el `mapping.txt` aparte. El perfil sí sigue camino: 🔬 en el APK maestro aparece como `assets/dexopt/baseline.prof`.

## 3. bundletool

[bundletool](https://github.com/google/bundletool) es la herramienta con la que AGP construye el AAB y con la que Google Play saca los APK de él. Se descarga como un `.jar` ejecutable de sus *releases*, o como dependencia (`com.android.tools.build:bundletool`) del repositorio de Google. El bootcamp usa la 1.18.2.

```bash
alias bundletool='java -jar bundletool-all-1.18.2.jar'
bundletool validate --bundle=app-field-release.aab            # ¿es un AAB bien hecho?
bundletool dump manifest --bundle=app-field-release.aab       # el manifiesto, en XML
bundletool dump config --bundle=app-field-release.aab         # BundleConfig.pb, en JSON
bundletool build-apks --bundle=app-field-release.aab --output=bitacora.apks
bundletool install-apks --apks=bitacora.apks                  # los que tocan al móvil conectado
```

Un `.apks` es otro ZIP, con todos los APK y un índice (`toc.pb`) que dice a qué móviles va cada uno. No es algo que se publique: es para mirar y para probar.

🔬 Sin decirle con qué clave firmar, bundletool usa la de debug: `INFO: The APKs will be signed with the debug keystore found at '~/.android/debug.keystore'`. Sirve para probar en tu móvil, y no se actualiza sobre la app de la tienda: es otra firma (semana 20).

## 4. El APK universal

```bash
bundletool build-apks --bundle=app-field-release.aab --output=universal.apks --mode=universal
unzip universal.apks universal.apk
```

Un solo APK con todas las ABI, densidades e idiomas. Es lo que se manda a alguien que no puede usar Play. 🔬 El de la Bitácora: 2 265 893 bytes.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| `adb install app.aab` | No es un APK: Android no sabe instalarlo. Pasa por `build-apks` |
| Mirar el tamaño del AAB para saber lo que se descarga | Lleva lo de todos los móviles, y además los metadatos. Se mira con `get-size` (teoría 02) |
| Probar solo el APK de `assemble` | Lo que se publica son los APK que salen del AAB: prueba esos antes de una release |
| Subir el `mapping.txt` a mano junto al AAB | Ya va en `BUNDLE-METADATA` |

## 🧪 Comprueba que lo entendiste

1. ¿Por qué un AAB no se puede instalar? ¿Quién fabrica los APK?
2. ¿Qué hay en `BUNDLE-METADATA`, y qué parte de eso descarga un móvil?
3. ¿Dónde están `:core:data` y `:feature:map` dentro del AAB?
4. ¿Con qué clave firma bundletool si no le dices nada? ¿Para qué sirve ese APK y para qué no?

---

Siguiente: [02 · Lo que descarga cada móvil](02-lo-que-descarga-cada-movil.md)
