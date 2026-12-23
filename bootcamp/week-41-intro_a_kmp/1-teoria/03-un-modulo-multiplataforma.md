# Un módulo multiplataforma en la app

> Convertir `:core:model` son diez líneas de Gradle y mover dos carpetas. Lo interesante es lo que no cambia: `:core:data`, `:feature:map` y la app siguen escribiendo `project(":core:model")`, y cada una recibe algo distinto. Esta teoría monta el módulo y explica qué se mueve por debajo.

## 🎯 Objetivos

- Configurar un módulo con JVM, Android e iOS en AGP 9
- Explicar cómo elige Gradle la variante de cada consumidor
- Prever qué tareas cambian de nombre

![La app pide la variante androidRuntimeElements de core:network y core:data la jvmRuntimeElements; las dos salen del mismo módulo](../0-assets/03-variantes.svg)

## 1. El plugin

En AGP 9, el target de Android de un módulo KMP lo pone un plugin propio, `com.android.kotlin.multiplatform.library`. La documentación de Android avisa de que usar `com.android.library` con KMP depende de APIs obsoletas que se eliminan en AGP 10. Y con `com.android.application` no se mezcla: la app se queda en su módulo, y usa el compartido.

Como convention plugin, en `build-logic/src/main/kotlin/bitacora.kotlin-multiplatform.gradle.kts`:

```kotlin
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlinx.kover")
}

kotlin {
    jvmToolchain(21)
    compilerOptions { allWarningsAsErrors.set(true) }

    jvm()
    android {
        compileSdk = 37
        minSdk = 26
        withHostTest {}      // sin esto, commonTest no se ejecuta contra Android
    }
    iosArm64()
}
```

`android { }` está **dentro de `kotlin { }`** y es mucho más corto que el de siempre: una sola variante, sin flavors ni build types. Los recursos y los tests están apagados hasta que los pides.

Cada módulo pone lo suyo. Las dependencias van por source set:

```kotlin
kotlin {
    android { namespace = "dev.bitacora.network" }

    sourceSets {
        commonMain.dependencies {
            api(libs.ktor.client.core)
            implementation(project.dependencies.platform(libs.serialization.bom))
            implementation(libs.serialization.json)
        }
    }
}
```

Un BOM se escribe `project.dependencies.platform(...)`: el bloque de un source set no es el `dependencies { }` normal. Y `ktor-client-core`, sin `-jvm` ni `-iosarm64`: el sufijo lo elige Gradle.

## 2. Quién recibe qué

Un módulo multiplataforma publica una **variante** por target, cada una con sus atributos. El consumidor dice lo que es y Gradle empareja (semana 10). 🔬 Con `dependencyInsight` sobre `:core:network`:

| Consumidor | Variante |
| --- | --- |
| `:app`, `fieldDebugRuntimeClasspath` | `androidRuntimeElements` |
| `:core:data`, `runtimeClasspath` | `jvmRuntimeElements` |

Hay una sutileza. `:core:data` es de la JVM: se **compila** contra la variante `jvm` y, dentro de la app, se **ejecuta** con la de Android. Funciona porque las dos tienen la misma API pública. Si una función existiera solo en `jvmMain` y `:core:data` la llamara, compilaría y sus tests pasarían; el fallo saldría en el móvil, con `NoSuchMethodError` o `NoClassDefFoundError`. Lo que usen otros módulos se declara en común.

## 3. Lo que cambia de nombre

| Antes | Ahora |
| --- | --- |
| `src/main/kotlin`, `src/test/kotlin` | `src/commonMain/kotlin`, `src/commonTest/kotlin` |
| `:core:model:jar` | `:core:model:jvmJar` |
| `:core:model:test` | `:core:model:jvmTest`, `testAndroidHostTest`, o `allTests` para todos |

🔬 `./gradlew :core:model:test` ya no funciona: `task 'test' is ambiguous in project ':core:model'. Candidates are: 'testAndroid', 'testAndroidHostTest'.` Y lo peligroso es lo que **no** falla: `./gradlew test`, sin módulo, se salta los módulos multiplataforma, porque ninguno tiene una tarea que se llame así. `check` y `build` sí ejecutan `allTests`. El CI de la semana 39 usa `build`, así que no pierde nada.

🔬 El APK no lo nota: con los dos módulos convertidos y el `UserAgent` nuevo, la release de field tiene 3 088 bytes más de `dex` y el archivo pesa lo mismo, 2 256 121 bytes. Al móvil no va nada de KMP: solo bytecode, como antes.

## 4. Lo que se descarga

El primer build con un target nativo baja el compilador de Kotlin/Native. 🔬 En Linux: 220 MB comprimidos y 820 MB en `~/.konan`. Si además ejecutas tests en `linuxX64`, baja LLVM y un *sysroot*, y se queda en 1,8 GB. Se comparte entre proyectos con la misma versión de Kotlin.

Llega como una dependencia más, de Maven Central, así que la **verificación** (semana 14) también la mira: `kotlin-native-prebuilt-2.4.21-linux-x86_64.tar.gz` está en `gradle/verification-metadata.xml`, con los klib de iOS. El archivo es distinto en cada sistema: el del starter es el de Linux, como el de `aapt2`. En un Mac o en Windows, regenera la verificación.

Entre lo nuevo está `opentelemetry-api` 1.41.0, con dos avisos moderados en OSV. Con `dependencies` se ve de dónde sale: de `swiftExportClasspathResolvable`, la herramienta de Swift export. No va en el APK y aquí no se ejecuta, así que se apunta y se espera a una versión de Kotlin que la suba. Es el razonamiento de la semana 38: qué trae el aviso, dónde corre y a quién llega.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| `compileSdk version is not set` | Falta en `android { }`, dentro de `kotlin { }` |
| Olvidar `withHostTest {}` | No hay `testAndroidHostTest`, y nadie avisa |
| Dejar archivos en `src/main` | No se compilan: el módulo sale vacío y falla quien lo usa |
| Poner la dependencia en `jvmMain` | iOS y Android no la ven |
| Fiarse de `./gradlew test` | Se salta los módulos multiplataforma |

## 🧪 Comprueba que lo entendiste

1. ¿Por qué `:app` y `:core:data` reciben artefactos distintos de la misma línea `project(":core:network")`?
2. ¿Cómo puede un test de `:core:data` pasar y la app fallar con `NoSuchMethodError`?
3. ¿Qué tarea ejecuta todos los tests de un módulo KMP?
4. ¿Por qué `com.android.application` se queda fuera del módulo compartido?

---

Siguiente: [04 · expect y actual](04-expect-y-actual.md)
