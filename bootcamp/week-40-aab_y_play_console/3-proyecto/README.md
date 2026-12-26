# Proyecto — La Bitácora, lista para Google Play

⏱️ 5 h · Capa 39 del [proyecto hilo conductor](../../../docs/proyecto-hilo-conductor.md).

<!-- uso-ia:inicio -->
> [!IMPORTANT]
> **Declara el uso de IA.** Tu entrega incluye un archivo `USO-IA.md`, también si no usaste IA. Sin él
> no se evalúa. Copia la [plantilla](../../../docs/plantillas/USO-IA.md) y lee la [política de uso de IA](../../../docs/uso-de-ia.md).
<!-- uso-ia:fin -->

## Qué construyes

El workflow de la semana 39 deja un AAB firmado. Esta semana ese AAB sale con su número, con su ficha y con el paso que lo sube a la pista interna de Google Play. **No necesitas cuenta de Google Play**: todo se construye y se comprueba, y el paso de subida queda escrito y apagado.

- **La versión sale de la etiqueta**: `v1.4.2` es la `1.4.2`, y su `versionCode`, `1040299`. Nadie suma uno a mano.
- **La ficha y las notas**, en el repositorio y en los dos idiomas, dentro de los límites de Play.
- **Seguridad de los datos**, sacada del código y con un test que avisa cuando se queda atrás.
- **Gradle Play Publisher**: solo la release de field, a la interna y como borrador.

```
build-logic/src/main/kotlin/VersionCode.kt      1.4.2-rc.3 → 1040203
app/build.gradle.kts                            play { … }
app/data-safety.yml                             lo que sale del móvil, y por qué
app/src/main/play/                              la ficha y las notas, es-ES y en-US
.github/workflows/release.yml                   -Pversion, y la subida del borrador
```

## Dónde trabajas

En **tu repositorio**, rama `week-40`, a partir de lo que entregaste en la semana 39. El `starter/` es la Bitácora de la semana 39 resuelta. Trae ya, además:

- en `gradle/libs.versions.toml`, `play-publisher` 4.1.1 y `bundletool` 1.18.2, con lo que traen en `gradle/verification-metadata.xml`;
- en el `build.gradle.kts` raíz, bundletool como dependencia de los tests, con `guava` y `protobuf` subidas a las versiones corregidas;
- un test nuevo, `src/test/kotlin/PlayTest.kt` (7 tests). Construye una vez el AAB con `-Pversion=1.4.2-rc.3` y pregunta a bundletool. No habla con Google.

Con el starter fallan 6 de 7: pasa `aPhoneDownloadsItsPartWithinBudget`. Copia esos archivos a tu repositorio.

## Pasos

1. **Lee y ejecuta**: `./gradlew :test --tests 'PlayTest'`. Apunta qué teoría hay detrás de cada test.
2. **Mira tu AAB** (teorías 01 y 02). `./gradlew bundleFieldRelease`, y con `bundletool-all-1.18.2.jar`: ¿qué splits salen? ¿Cuánto descarga un Pixel y cuánto pesa el universal? ¿Compensa la división en tu app? Apúntalo.
3. **El número** (teoría 03, y tu ejercicio 02): `versionCode` en `build-logic/src/main/kotlin/VersionCode.kt`, usado en `bitacora.android-application.gradle.kts` con `project.version`. Llévate también sus tests a `build-logic/src/test/kotlin`. Pasa `theVersionCodeComesFromTheVersion`.
4. **La ficha** (teoría 06, apartado 1): `app/src/main/play`, con el título, las dos descripciones y las notas en `es-ES` y `en-US`, y el icono de 512 × 512. Es la ficha de **tu dominio**: qué hace la app y para quién, sin prometer nada que no haga. Pasan `theListingFitsInEveryLanguage` y `theIconIsTheSizePlayAsksFor`.
5. **Seguridad de los datos** (teoría 06, apartado 2): `app/data-safety.yml`. Antes de escribirlo, sigue cada dato: qué manda `RemoteObservation`, qué se queda en el móvil, qué permisos hay en el manifiesto fusionado y quién los puso. La forma del archivo está en las pistas. Pasa `theDataSafetyFormCoversThePermissions`.
6. **El plugin** (teoría 05, apartado 1): `alias(libs.plugins.play.publisher)` en la app, y con `apply false` en el raíz. Solo `fieldRelease`, pista `internal`, `DRAFT`. Ninguna credencial en el archivo. Pasa `onlyTheFieldReleaseIsPublishedAsADraft`.
7. **El workflow** (teoría 03, apartado 3, y teoría 05, apartado 3): en `release.yml`, `-Pversion` a partir de la etiqueta y, después de `upload-artifact`, el paso que sube **ese mismo AAB** si `vars.PLAY_PUBLISH` es `'true'`. Pasa `theReleaseWorkflowPublishesWhatItBuilt`, y los 8 de `CiTest` siguen en verde.
8. **Hasta donde se llega sin cuenta**: `./gradlew publishFieldReleaseBundle --artifact-dir app/build/outputs/bundle/fieldRelease`. ¿En qué falla? ¿Ha construido el AAB otra vez?
9. `./gradlew build`. Push, PR `week-40` → `main`, y el CI en verde.
10. **La etiqueta**: con el PR mezclado, `git tag v0.40.0 && git push origin v0.40.0`. Descarga el artefacto: ¿qué `versionCode` tiene? El paso de publicar, ¿sale en rojo, en verde o saltado?
11. **Explica en tu README**: la tabla del paso 2; cómo se lee tu `versionCode`; de dónde sale cada respuesta de *Seguridad de los datos*; y un **plan de despliegue** para tu app: pistas, escalones, con cuántos usuarios decides y qué haces si hay que parar.

**Si tienes cuenta de Google Play** (opcional): la primera subida, a mano; después, la cuenta de servicio con permiso solo para las pistas de prueba, el secreto `ANDROID_PUBLISHER_CREDENTIALS` en el entorno `release` y `PLAY_PUBLISH` a `true`.

## Criterios

Los de la [rúbrica](../rubrica-evaluacion.md):

- el `versionCode` derivado de la versión, creciente, y con lo que no cabe rechazado;
- la ficha y las notas de tu dominio, en los dos idiomas y dentro de los límites;
- *Seguridad de los datos* que coincide con lo que hace el código;
- solo la release de field se publica, como borrador, y sin credenciales en el repositorio;
- lo que se publicaría es el mismo AAB que quedó como artefacto;
- `PlayTest`, `CiTest` y los tests anteriores en verde, sin warnings de Kotlin.

## Pistas

- **La forma de `data-safety.yml`**: `encrypted-in-transit: true` y `collected:`, una lista con `type`, `permissions` (lista, puede ir vacía), `why`, `optional` y `shared`. Es nuestra, no de Google.
- `Unresolved reference 'ReleaseStatus'`: el import es `com.github.triplet.gradle.androidpublisher.ReleaseStatus`, en la primera línea del archivo.
- `-Pversion` no cambia nada: ¿usas `project.version` o un texto? `gradle.properties` tiene `version=1.0.0`, y `-P` le gana.
- `Versión no válida: v0.40.0`: falta quitar la `v`. En bash, `"${GITHUB_REF_NAME#v}"`.
- `No credentials specified`: es lo que tiene que salir en el paso 8.
- El icono adaptativo es un vector de 108 dp y Play pide un PNG de 512 × 512: Android Studio lo exporta (*Image Asset*), o dibújalo a partir del mismo diseño. Sin esquinas redondeadas: las pone Play.
- Los tests del raíz construyen copias del proyecto: `PlayTest` tarda un par de minutos.
