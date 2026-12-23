# Un código, varias plataformas

> La Bitácora tiene reglas que no son de Android: qué código lleva la siguiente observación, cuánto puede ocupar una descripción, qué significa un 409 del servidor. Si mañana hay una app de iPhone, alguien las escribirá otra vez en Swift, y un día dejarán de coincidir. Kotlin Multiplatform (KMP) permite escribirlas una vez y compilarlas para cada plataforma. No comparte la app entera: comparte lo que tú decidas.

## 🎯 Objetivos

- Explicar qué hace KMP y en qué se diferencia de otras formas de compartir código
- Distinguir target, source set y compilación
- Decidir cuándo compensa y cuándo basta una biblioteca de Kotlin normal

![commonMain se compila junto a jvmMain, androidMain e iosMain, y de cada pareja sale un artefacto distinto: un JAR, un AAR y un klib](../0-assets/01-targets.svg)

## 1. Qué hace

KMP no es un intérprete ni una capa que se ejecuta dentro de la app. Es el compilador de Kotlin produciendo, a partir del mismo código, **lo nativo de cada plataforma**:

| Target | Compilador | Qué sale |
| --- | --- | --- |
| `jvm()` | Kotlin/JVM | Un JAR con bytecode |
| `android { }` | Kotlin/JVM, contra `android.jar` | Un AAR |
| `iosArm64()`, `iosSimulatorArm64()` | Kotlin/Native | Un *klib* y, en un Mac, un framework que Xcode usa como cualquier otro |
| `linuxX64()`, `mingwX64()`, `macosArm64()` | Kotlin/Native | Un klib o un ejecutable |
| `js()`, `wasmJs()` | Kotlin/JS, Kotlin/Wasm | JavaScript o WebAssembly |

Según su documentación, KMP es estable en Android, iOS, la JVM y JavaScript. La interfaz se puede quedar en cada plataforma (Compose en Android, SwiftUI en iOS) o compartirse con Compose Multiplatform. Esta semana compartimos solo lógica.

## 2. Tres palabras

- **Target**: una plataforma para la que se compila. Se declaran en `kotlin { }`.
- **Source set**: una carpeta de código con sus dependencias: `src/commonMain/kotlin`, `src/jvmMain/kotlin`, `src/androidMain/kotlin`, `src/iosMain/kotlin`. Los de tests acaban en `Test`.
- **Compilación**: cada target compila **su source set y todos los que tiene por encima**. `compileKotlinJvm` compila `commonMain` y `jvmMain` juntos; `compileKotlinIosArm64`, `commonMain`, `iosMain` y los intermedios.

La regla que ordena todo: **lo específico ve lo común; lo común no ve lo específico**. Desde `jvmMain` llamas a `nextCode()`; desde `commonMain` no puedes llamar a nada de `jvmMain` (salvo con `expect`, teoría 04).

```kotlin
plugins {
    kotlin("multiplatform") version "2.4.21"
}

kotlin {
    jvm()
    iosArm64()

    sourceSets {
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}
```

## 3. Cuándo no

`:core:model` es hoy una biblioteca de Kotlin/JVM, y la app de Android la usa sin problema. Android entiende JAR. **Para compartir entre Android y un servidor en la JVM no hace falta KMP**: un `bitacora.kotlin-library` ya lo hace, con menos build.

| Situación | Qué usar |
| --- | --- |
| Solo Android | Módulos de Kotlin (semana 33) |
| Android y un backend o un escritorio en la JVM | Módulos de Kotlin |
| Lo anterior, y una parte necesita APIs de Android y otra de la JVM | KMP empieza a servir |
| Android e iOS, o la web | KMP |

Cuesta: builds más largos, un compilador más (820 MB en disco, medido en la teoría 03), bibliotecas que tienen que existir para todos tus targets y, para iOS, un Mac. Lo recuperas cuando la regla compartida es **complicada y cambia**: validaciones, sincronización, cálculos. No por compartir cuatro `data class`.

Lo habitual es empezar por abajo: el dominio, después la red y los datos, y la interfaz al final o nunca. Es lo que harás con `:core:model` y `:core:network`.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Pasar a KMP «por si acaso» | Pagas el build sin compartir nada |
| Empezar por la interfaz | Es lo que más cambia entre plataformas y lo que menos se ahorra |
| Creer que KMP «traduce» Kotlin a Swift | iOS recibe un binario con su API; el código sigue siendo Kotlin |
| Un módulo `shared` con todo dentro | Vuelve la app monolítica: los módulos de la semana 33 siguen valiendo |

## 🧪 Comprueba que lo entendiste

1. ¿Qué archivos compila `compileKotlinIosArm64`? ¿Y `compileKotlinJvm`?
2. Un backend en Ktor necesita `nextCode()`. ¿Hace falta KMP?
3. ¿Por qué `commonMain` no puede usar algo de `androidMain`?
4. ¿Qué parte de tu app sería la primera en compartirse? ¿Por qué esa?

---

Siguiente: [02 · El código común](02-el-codigo-comun.md)
