# Glosario — Semana 41

| Término | Definición |
| --- | --- |
| **`actual`** | La implementación de un `expect` en una plataforma o en un grupo de ellas |
| **`allTests`** | La tarea que ejecuta los tests de todos los targets que se pueden ejecutar en esta máquina |
| **`androidHostTest`** | El source set de los tests de Android que corren en tu JVM. Se activa con `withHostTest {}` |
| **cinterop** | La herramienta de Kotlin/Native que genera Kotlin a partir de cabeceras de C u Objective-C |
| **`commonMain`, `commonTest`** | El código y los tests comunes a todos los targets declarados |
| **Compilación** | La unidad que se compila para un target: su source set y todos los que tiene por encima |
| **Compose Multiplatform** | Compose para iOS, escritorio y web, de JetBrains. No es necesario para usar KMP |
| **Darwin** | El motor de Ktor para Apple, sobre `NSURLSession` |
| **`expect`** | Una declaración sin cuerpo en común que cada plataforma tiene que cumplir |
| **Framework** | El formato de biblioteca que usa Xcode. Enlazarlo pide un Mac |
| **`iosArm64`** | El target de un iPhone o un iPad de verdad |
| **`iosSimulatorArm64`** | El target del simulador en un Mac con Apple Silicon. Es el que ejecuta tests |
| **klib** | La biblioteca compilada de Kotlin/Native: se publica y se usa desde otros módulos. No se ejecuta |
| **KMP (Kotlin Multiplatform)** | Compilar el mismo código Kotlin para varias plataformas, a lo nativo de cada una |
| **`~/.konan`** | La carpeta donde Kotlin/Native guarda su compilador y sus herramientas |
| **Kotlin/Native** | El compilador de Kotlin a código máquina, sin JVM |
| **kotlinx-io** | La biblioteca multiplataforma de entrada y salida. De ella sale `kotlinx.io.IOException` |
| **Plantilla de jerarquía** | Las reglas que crean `iosMain`, `appleMain` o `nativeMain` según los targets |
| **Source set** | Una carpeta de código con sus dependencias |
| **Source set intermedio** | El que está entre `commonMain` y los de cada target, como `iosMain` o `jvmCommonMain` |
| **Swift export** | La generación de una API de Swift directamente, sin pasar por Objective-C. En Beta en diciembre de 2026 |
| **Target** | Una plataforma para la que se compila |
| **`@Throws`** | La anotación que permite que una excepción llegue a Swift como error, en vez de cerrar la app |
| **`typealias` (con `actual`)** | Cumplir un `expect` con un tipo que la plataforma ya tiene |
| **Variante** | Lo que publica un módulo para un tipo de consumidor. Gradle elige por atributos |
| **XCFramework** | Un paquete con el framework para el dispositivo y para el simulador |
