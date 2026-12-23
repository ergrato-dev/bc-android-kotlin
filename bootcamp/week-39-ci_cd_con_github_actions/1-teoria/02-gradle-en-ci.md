# Gradle en CI

> El runner empieza vacío: sin `~/.gradle`, sin la distribución de Gradle, sin una sola dependencia descargada. Eso tiene un precio (descargarlo todo en cada ejecución) y un regalo: es la primera máquina limpia que ve tu proyecto. Esta teoría explica cómo prepara `setup-gradle` el runner, qué guarda su caché y quién la escribe, y lo que encontró el CI en la Bitácora la primera vez que la construyó.

## 🎯 Objetivos

- Preparar Java y Gradle en un job con `setup-java` y `setup-gradle`
- Saber qué guarda la caché de Gradle User Home, quién la escribe y cuándo se lee
- Elegir entre el proveedor de caché *enhanced* y el *basic*
- Entender por qué una máquina limpia falla donde la tuya pasa
- Leer lo que cuesta un build en el runner

![Una ejecución en main restaura la caché, construye y guarda una entrada nueva; un PR la restaura y no guarda nada](../0-assets/02-cache.svg)

## 1. Java y Gradle

```yaml
- uses: actions/setup-java@d1374f8ac74474200d16ef8ecee22c7ae7a51880 # v6.3.0
  with:
    distribution: temurin
    java-version: 21
- uses: gradle/actions/setup-gradle@8da46b539cd8fe6ab27ca75128919a18d757604c # v6.4.1
  with:
    cache-read-only: ${{ github.ref != 'refs/heads/main' }}
- run: ./gradlew build
```

`setup-java` instala el JDK y lo pone en `JAVA_HOME`. `setup-gradle` no ejecuta Gradle: deja el runner preparado para que lo ejecutes tú con `./gradlew`. Hace cuatro cosas:

| Qué | Para qué |
| --- | --- |
| Valida el wrapper | Comprueba que `gradle-wrapper.jar` es uno publicado por Gradle (un JAR cambiado en un PR ejecutaría lo que quisiera) |
| Restaura la caché de `~/.gradle` | Dependencias, la distribución del wrapper, los scripts compilados, los *transforms* |
| Registra los builds | Al acabar, un resumen de cada `./gradlew` en la página de la ejecución (*Job summary*) |
| Guarda la caché al acabar | Lo que se usó, limpio de lo que no (`cache-cleanup`) |

🔬 La primera ejecución dice `Gradle User Home cache not found. Will initialize empty.` y descarga `https://services.gradle.org/distributions/gradle-9.8.2-bin.zip`.

## 2. La caché, y quién la escribe

La caché de Actions tiene tres reglas que lo deciden todo:

- Una entrada **no se sobrescribe**: cada ejecución que guarda crea otra.
- Una rama ve las entradas de su rama **y las de la rama por defecto**; `main` solo ve las suyas. Los PR leen lo de `main`, pero lo que guarda un PR no lo ve nadie más.
- El repositorio tiene 10 GB por defecto; al pasarse, GitHub borra las que se usaron hace más tiempo.

Por eso **solo `main` escribe**: `cache-read-only: ${{ github.ref != 'refs/heads/main' }}`. Si cada PR guardara su caché, llenaría los 10 GB con entradas que nadie más puede leer, y echaría las de `main`.

🔬 Medido en el ejercicio 01 (un proyecto de la JVM con 12 tests), runner de 2 núcleos:

| Ejecución | Caché | `./gradlew build` |
| --- | --- | --- |
| Primera en `main` | `Gradle User Home cache not found` | 1 min 16 s |
| Segunda en `main` | `Cache hit` (dependencias, wrapper, transforms, DSL de Kotlin…) | 25 s |
| PR | Restaurada, `cache-read-only: true`, no guarda nada | 17 s |

La caché de **Gradle User Home** no es la **caché de build** (semana 14): la primera guarda lo descargado y lo preparado; la segunda, las salidas de las tareas. Pero la caché de build **local** vive dentro de Gradle User Home (`~/.gradle/caches/build-cache-1`), así que `setup-gradle` la guarda y la restaura con lo demás… si el proyecto la usa. 🔬 El ejercicio 01 no tiene `org.gradle.caching=true`: en la segunda ejecución, `4 actionable tasks: 4 executed`. La Bitácora sí la tiene (`gradle.properties`, semana 14): en la segunda, 284 de 539 tareas salen `FROM-CACHE` (apartado 5). La caché remota de la semana 14 (`bitacora.cacheUrl`) sería otra capa más, compartida con tu máquina; la Bitácora ya la escribe solo con `CI` definida, y GitHub define `CI=true` en todos los runners.

## 3. Dos proveedores de caché

`setup-gradle` 6 trae dos maneras de guardar `~/.gradle`:

| | `enhanced` (por defecto) | `basic` |
| --- | --- | --- |
| Código | `gradle-actions-caching`, propietario | Encima de `actions/cache`, MIT |
| Licencia | Gratis en repositorios públicos; *Free Preview* en privados | Gratis en todos |
| Entradas | Varias, por partes (dependencias, transforms, wrapper…), con claves de restauración | Una, con clave por el hash de los `*.gradle*`, el catálogo y el wrapper |
| Si cambia un `build.gradle.kts` | Restaura la más parecida y guarda lo nuevo | Empieza vacía |

🔬 En el log, el primero se presenta así: `Enhanced Caching: This build is using the proprietary 'gradle-actions-caching' provider for optimized caching support.`; con `cache-provider: basic`, `Basic Caching: This build uses the basic open-source caching provider.` En el ejercicio 01: con `basic`, 1 min 2 s la primera y 26 s la segunda (`Basic caching restored from cache key: setup-java-Linux-x64-gradle-8154…`). En un proyecto de ese tamaño no hay diferencia; la hay cuando cambia el build, porque `basic` empieza de cero.

En este bootcamp se usa el de por defecto. Si tu repositorio es privado y no quieres depender de una *Free Preview*, `cache-provider: basic`: el resto del workflow no cambia.

## 4. La primera máquina limpia

La Bitácora de la semana 38 pasa `./gradlew build` en tu máquina. 🔬 En el runner, el primer `./gradlew build` falló en 27 segundos, antes de compilar nada:

```
* What went wrong:
Error resolving plugin [id: 'com.android.application', version: '9.4.1', apply: false]
> A problem occurred configuring project ':build-logic'.
   > Dependency verification failed for configuration 'classpath'
     One artifact failed verification: kotlinx-coroutines-bom-1.8.0.pom (org.jetbrains.kotlinx:kotlinx-coroutines-bom:1.8.0) from repository Gradle Central Plugin Repository
```

No es cosa del CI. 🔬 En tu máquina, con un `GRADLE_USER_HOME` vacío, pasa lo mismo:

```bash
GRADLE_USER_HOME=$(mktemp -d) ./gradlew help
# One artifact failed verification: kotlinx-coroutines-bom-1.8.0.pom ...
```

Faltaban en `verification-metadata.xml` cinco POM (BOM y padres): `kotlinx-coroutines-bom` 1.7.3, 1.8.0 y 1.10.2, y `guava-parent` 33.4.0-jre y 33.7.2-jre. Gradle los lee para **decidir** versiones (un BOM fija las de otros; el padre de un POM pone las suyas). 🔬 En tu `~/.gradle` ya estaban: con ellos ahí, el build pasa con la verificación puesta, y `--write-verification-metadata` no los apuntó. Con un `~/.gradle` vacío, Gradle los descarga, los verifica y falla. El runner siempre empieza vacío.

La lección vale para cualquier cosa que tu máquina tenga y el repositorio no: una variable de entorno, un SDK, una propiedad en `~/.gradle/gradle.properties`, un archivo ignorado por git. **El CI la encuentra el primer día.** La verificación se regenera sobre un `~/.gradle` vacío:

```bash
GRADLE_USER_HOME=$(mktemp -d) ./gradlew --write-verification-metadata sha256 --no-build-cache clean help assembleDebug assembleRelease …
git diff --stat gradle/verification-metadata.xml   # 46 líneas: los 5 POM
```

🔬 7 min 51 s en tu máquina, porque lo descarga todo. El starter del proyecto de esta semana ya trae los cinco.

## 5. Lo que cuesta

🔬 La Bitácora en el runner de 2 núcleos y 7 GB (el 21 de noviembre de 2026):

| Qué | Tiempo | Notas |
| --- | --- | --- |
| `./gradlew build` entero | Cancelado a los 19 min | Los tests del raíz (TestKit) lanzan un build dentro de cada test: llevaba 4. En tu máquina tardan unos 50 min. `AAPT2 ... Daemon #1: Idle daemon unexpectedly exit.` antes de cancelarse |
| `./gradlew build -x :test`, sin caché | 18 min 6 s | 539 tareas; en el peor momento, 721 MB libres de 7 GB |
| `./gradlew build -x :test`, con la caché de `main` | 2 min 4 s | 284 tareas `FROM-CACHE` |
| `./gradlew :test --tests CiTest` | 6 s | Solo lee archivos |
| La release (`assembleFieldRelease bundleFieldRelease`), con la caché | 2 min 57 s | 54 de 120 tareas `FROM-CACHE` |

Los tests del raíz son el banco de pruebas del bootcamp, no los de la app: en el CI de la Bitácora van fuera (`-x :test`), salvo `CiTest`. La memoria es el otro límite: con 7 GB, el daemon de Gradle (2 GB), el de Kotlin, aapt2, R8 y lint van justos.

## 6. Tres reglas más

- **`./gradlew`, nunca `gradle`.** El wrapper fija la versión; el `gradle` que traiga la imagen es el que sea.
- **La caché de configuración, también en CI.** La Bitácora la tiene en `gradle.properties`. Puede llevar valores secretos, así que `setup-gradle` solo la guarda en la caché de Actions si le das `cache-encryption-key` (una clave AES, `openssl rand -base64 16`, como secreto). Sin ella, cada ejecución la crea de nuevo, y la reutilizan los `./gradlew` siguientes del mismo job.
- **Un solo `./gradlew` con varias tareas** mejor que varios: cada uno arranca la configuración del build.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Sin `setup-gradle` | Cada ejecución descarga la distribución y todas las dependencias |
| La caché de escritura en los PR | Entradas que nadie más lee, que echan las de `main` del límite de 10 GB |
| Pensar que `setup-gradle` trae la caché de build sin `org.gradle.caching=true` | Sin ella, las tareas se ejecutan igual; lo que se ahorra es la descarga |
| Regenerar la verificación con tu `~/.gradle` de siempre | No apunta lo que ya tenías: el CI fallará con lo que falte |
| `gradle build` en vez de `./gradlew build` | La versión de Gradle es la de la imagen |

## 🧪 Comprueba que lo entendiste

1. ¿Qué cuatro cosas hace `setup-gradle`? ¿Ejecuta Gradle?
2. ¿Por qué solo `main` escribe la caché? ¿Qué entradas ve un PR?
3. ¿Qué ahorra la caché de Gradle User Home y qué no? ¿Qué caché hace que una tarea salga `FROM-CACHE`?
4. ¿Por qué el primer build de la Bitácora en CI falló en 27 segundos, si en tu máquina pasaba?
5. ¿Qué diferencia a `enhanced` de `basic`, en licencia y cuando cambia un `build.gradle.kts`?

---

Siguiente: [03 · Jobs, matrices y artefactos](03-jobs-matrices-y-artefactos.md)
