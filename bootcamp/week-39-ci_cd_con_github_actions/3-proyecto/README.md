# Proyecto — La Bitácora en CI

⏱️ 5 h · Capa 38 del [proyecto hilo conductor](../../../docs/proyecto-hilo-conductor.md).

<!-- uso-ia:inicio -->
> [!IMPORTANT]
> **Declara el uso de IA.** Tu entrega incluye un archivo `USO-IA.md`, también si no usaste IA. Sin él
> no se evalúa. Copia la [plantilla](../../../docs/plantillas/USO-IA.md) y lee la [política de uso de IA](../../../docs/uso-de-ia.md).
<!-- uso-ia:fin -->

## Qué construyes

Hasta ahora la Bitácora solo se construía en tu máquina. Esta semana cada cambio se construye en GitHub antes de entrar en `main`, la release firmada sale de una etiqueta, los tests del dispositivo se ejecutan cada semana en un emulador del runner y Dependabot propone las versiones nuevas:

- **CI** en cada PR y en `main`: `./gradlew build` sin el banco de pruebas del bootcamp, con caché de Gradle que solo escribe `main` e informes como artefacto.
- **Release** con cada etiqueta `v*`: APK y AAB firmados con tu clave de subida, y el mapping de R8, desde el entorno `release`.
- **Instrumentados** cada semana y a mano: `DeviceTest` en el dispositivo gestionado de la semana 35, con KVM.
- **Dependabot** para el catálogo y las acciones, agrupado.
- **`main` protegida**: nada entra sin PR y sin el CI en verde.

```
.github/
  workflows/
    ci.yml            pull_request + push main → build -x :test, CiTest, informes
    release.yml       push tags v* → entorno release → APK + AAB + mapping
    instrumented.yml  schedule + workflow_dispatch → KVM → pixel6Api36FieldDebugAndroidTest
  dependabot.yml      gradle (agrupado) + github-actions
```

## Dónde trabajas

En **tu repositorio**, rama `week-39`, a partir de lo que entregaste en la semana 38. El `starter/` es la Bitácora de la semana 38 resuelta. Trae ya:

- en `gradle/verification-metadata.xml`, los POM y `.module` que una caché llena esconde (`kotlinx-coroutines-bom`, `guava-parent`, `junit-bom`…): sin ellos, el build falla en una máquina limpia (teoría 02, apartado 4), y el runner siempre lo es. Los starters de las semanas 15 a 38 ya los traen; tu archivo, si lo regeneraste con `~/.gradle` lleno, puede que no;
- en `gradle/libs.versions.toml`, `snakeyaml-engine` 3.2 (`libs.snakeyaml.engine`), con lo suyo en la verificación, y en el `build.gradle.kts` raíz, como dependencia de los tests.

Y un test nuevo:

- `src/test/kotlin/CiTest.kt`, en la raíz: lee los tres workflows y `dependabot.yml` y comprueba que piden lo que tienen que pedir. No ejecuta nada: que funcionen se ve en *Actions*.

Con la Bitácora de la semana 38 y estos cambios, fallan los 8 de `CiTest` (no hay `.github/`). Los demás siguen en verde. Copia esos archivos a tu repositorio.

**Todo esto se ejecuta en GitHub**: tu repositorio tiene que estar allí, y el CI gasta minutos si es privado (teoría 01, apartado 2). Un ciclo completo de esta semana son unos 90 minutos de runner.

## Pasos

1. **Lee y ejecuta**: `./gradlew :test --tests 'CiTest'`. Apunta qué teoría hay detrás de cada test.
2. **La máquina limpia** (teoría 02, apartado 4). Con **tu** `verification-metadata.xml` de la semana 38: `GRADLE_USER_HOME=$(mktemp -d) ./gradlew help`. ¿Falla algo? Si no, quita de una copia el componente `kotlinx-coroutines-bom` 1.8.0 y repite: con tu `~/.gradle` de siempre pasa, y con uno vacío no. ¿Por qué? (Tarda: lo descarga todo.)
3. **El CI** (teorías 01, 02 y 03): `.github/workflows/ci.yml`. Eventos, `permissions`, `concurrency` (que cancele solo en los PR), un job `build` con `ubuntu-24.04`, `timeout-minutes: 45`, Java 21 y `setup-gradle` de solo lectura salvo en `main`. Dos pasos: `./gradlew build -x :test` y `./gradlew :test --tests CiTest`. Los informes (`**/build/reports/` y `**/build/test-results/`) como artefacto, también si falla. ¿Por qué `-x :test`? Lee la pista.
4. **Súbelo** en la rama `week-39` y abre el PR `week-39` → `main`. ¿Qué tarda la primera ejecución? Cuando entre en `main`, ¿qué tarda la siguiente con la caché? Apúntalo.
5. **La release** (teoría 04): `.github/workflows/release.yml`. Solo etiquetas `v*`, entorno `release`, la clave de subida de la semana 20 decodificada en `$RUNNER_TEMP`, las contraseñas por `ORG_GRADLE_PROJECT_bitacora*`, y `./gradlew assembleFieldRelease bundleFieldRelease`. Sube el APK, el AAB y `app/build/outputs/mapping/fieldRelease/mapping.txt` con `if-no-files-found: error`. Crea el entorno con la regla de etiquetas `v*` y sus tres secretos.
6. **Los instrumentados** (teoría 05): `.github/workflows/instrumented.yml`. `schedule` (una vez por semana, a un minuto que no sea en punto) y `workflow_dispatch`, KVM con la regla de udev, `./gradlew :app:pixel6Api36FieldDebugAndroidTest -Pandroid.testoptions.manageddevices.emulator.gpu=swiftshader_indirect` y el informe de `app/build/reports/androidTests/` como artefacto.
7. **Dependabot** (teoría 06): `.github/dependabot.yml` con `gradle` (todas en un grupo) y `github-actions`, semanal.
8. `./gradlew :test --tests 'CiTest'`: 8 de 8. Después, `./gradlew build` en tu máquina (con el banco de pruebas: tarda). Push, y el CI del PR en verde.
9. **Mezcla el PR** y, ya en `main`:
   - Lanza los instrumentados: `gh workflow run instrumented.yml`. ¿Pasa `DeviceTest`? Si LeakCanary falla en `addingShowsTheRow`, lee la cadena entera en el informe: ¿qué objeto retiene la actividad, de quién es y cuándo la suelta? Arréglalo sin quitar LeakCanary (pista).
   - Crea la etiqueta: `git tag v0.39.0 && git push origin v0.39.0`. Descarga el artefacto: ¿la firma del APK es la de tu clave de subida (`apksigner verify --print-certs`)? ¿Qué pesan el APK y el AAB?
   - Cuando llegue el PR de Dependabot: ¿qué cambia, y en qué falla el CI? Sigue la teoría 06, apartado 3, con una de las actualizaciones: regenera la verificación sobre un `GRADLE_USER_HOME` vacío, mira el diff y OSV. No la mezcles si es una mayor o si no sabes qué trae.
10. **Protege `main`** (teoría 03, apartado 5): un ruleset con PR obligatorio y el check `build`. Prueba un `git push` directo a `main`: ¿qué dice?
11. **Explica en tu README** qué ejecuta el CI y qué no (y por qué); los tiempos que mediste, sin caché, con caché y en un PR; cómo llega la clave de subida al job sin pasar por ningún script; qué encontró el CI que tu máquina no (la verificación, y lo de LeakCanary si te pasó); qué hiciste con el PR de Dependabot. Pega el enlace a una ejecución de cada workflow.
12. **El PR** de esta semana ya está mezclado (paso 9). Abre otro, `week-39-notes` → `main`, con el README y el arreglo de `DeviceTest` si lo hubo, y el CI en verde.

## Criterios

Los de la [rúbrica](../rubrica-evaluacion.md):

- el CI en cada PR y en `main`, con el token de solo lectura, las acciones fijadas, la caché que solo escribe `main` y los informes como artefacto;
- la release firmada solo desde una etiqueta y el entorno `release`, con los secretos por `env` y la clave fuera del workspace;
- los instrumentados con KVM, cada semana y a mano, en verde (con la fuga de la plataforma explicada, si apareció);
- Dependabot agrupado, y un PR suyo analizado;
- `CiTest` y los tests de la semana 38 en verde, sin warnings de Kotlin;
- los tiempos medidos y lo que encontró el CI, explicados.

## Pistas

- **¿Por qué `-x :test`?** Los tests del raíz (`BuildTest`, `SecurityTest`…) son el banco de pruebas del bootcamp: cada uno copia el proyecto y lanza un build de Gradle dentro (TestKit). En tu máquina tardan unos 50 minutos. 🔬 En el runner de 2 núcleos, en 19 minutos habían pasado 4, y la ejecución se canceló. Son para ti y para la corrección, no para cada PR. `CiTest` sí, porque solo lee archivos.
- **`build -x :test` en el runner**: 🔬 18 min 6 s la primera vez, 539 tareas, con 721 MB libres de 7 GB en el peor momento. Con la caché de `main`, 2 min 4 s (284 tareas `FROM-CACHE`): la caché de build local viaja en la de `setup-gradle`.
- `Dependency verification failed ... kotlinx-coroutines-bom-1.8.0.pom` (u otro `.pom` o `.module`): tu `verification-metadata.xml` se generó con la caché llena. Copia el del starter.
- `Unable to resolve action`: el SHA no es de ese repositorio; sácalo otra vez con `gh api repos/<dueño>/<repo>/commits/<etiqueta> --jq .sha`.
- La release falla con `Failed to read key upload from store "…": Tag number over 30 is not supported`: la clave llegó vacía. ¿Los secretos están en el entorno `release`, con esos nombres?
- `Branch "week-39" is not allowed to deploy to release`: estás lanzando la release desde una rama. Solo con una etiqueta.
- `gh workflow run instrumented.yml` dice que no existe: `workflow_dispatch` solo funciona con workflows que ya están en la rama por defecto. Mezcla antes.
- **LeakCanary en el runner**: 🔬 en la imagen ATD del CI, Android guarda la ventana de la actividad cerrada en `InteractionJankMonitor$Configuration.mContext` hasta que vence un mensaje programado, unos 4 segundos después. Es de la plataforma, no de la Bitácora. LeakCanary 2.14 lee `LeakCanary.config.referenceMatchers` y solo hace fallar las fugas de la app: en un `@BeforeClass` de `DeviceTest`, añade un `LibraryLeakReferenceMatcher` con `ReferencePattern.InstanceFieldPattern("com.android.internal.jank.InteractionJankMonitor\$Configuration", "mContext")`.
- **`EmulatorStartFailedException` en `pixel6Api36Setup`**: el emulador no arrancó y ningún test llegó a ejecutarse. 🔬 Pasó en 3 de 5 ejecuciones semanales con el mismo commit. Repite con `gh run rerun <id> --failed` (teoría 05, apartado 5).
- **Un job que falla en 2 segundos y sin log**: mira las anotaciones con `gh run view <id>`. 🔬 `The job was not started because recent account payments have failed or your spending limit needs to be increased`: es la facturación de la cuenta, no el workflow.
- `PreferencesTest > theFiltersSurviveClosingTheApp` con `ComposeTimeoutException`: espera 5 s a que DataStore escriba en el disco. 🔬 Falló una vez en un `./gradlew test` completo, con todo compilando a la vez, y pasó 3 de 3 ejecutado solo. Repítelo solo antes de buscar un fallo tuyo.
- El push directo a `main` falla con `push declined due to repository rule violations`: es el ruleset. Todo por PR.
