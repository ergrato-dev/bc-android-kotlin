# iOS, sin un Mac

> Hasta aquí todo se ha compilado en tu máquina, también para `iosArm64`. Lo que falta para que un iPhone use ese código pide Xcode, y Xcode pide un Mac. Esta teoría cuenta el resto del camino para que sepas qué pedir y qué prometer. Lo que no se ha ejecutado aquí está dicho.

## 🎯 Objetivos

- Separar lo que se comprueba en Linux de lo que necesita un Mac
- Saber cómo ve Swift una API de Kotlin
- Planear qué se compartiría después, y en qué orden

![En Linux y Windows se produce el klib; el framework, el simulador y la app necesitan un Mac con Xcode](../0-assets/06-ios.svg)

## 1. Hasta dónde llega tu máquina

| Paso | Linux o Windows | Mac |
| --- | --- | --- |
| Compilar `commonMain` e `iosMain` a un klib | Sí 🔬 | Sí |
| Usar `platform.UIKit` y `platform.Foundation` en `iosMain` | Sí 🔬 | Sí |
| Klib con *cinterop* a una biblioteca de Objective-C | No | Sí |
| Enlazar el framework | No | Sí |
| Ejecutar los tests en el simulador | No | Sí, con `iosSimulatorArm64()` |
| Construir y firmar la app | No | Sí, con Xcode |

«Compila para iOS» es una garantía de **tipos**: existe todo lo que llamas y no hay `java.*`. No dice que funcione. En la Bitácora, `UserAgent.ios.kt` no lo ha ejecutado nadie, y el README tiene que decirlo.

En CI, GitHub tiene runners de macOS: un job aparte con `iosSimulatorArm64Test` da lo que falta sin comprar un Mac. En repositorios privados, sus minutos cuestan más que los de Linux.

## 2. Lo que recibe Xcode

En un Mac se declara el framework, y Xcode lo enlaza en cada build:

```kotlin
listOf(iosArm64(), iosSimulatorArm64()).forEach {
    it.binaries.framework {
        baseName = "Bitacora"
        isStatic = true
    }
}
```

Un iPhone y un simulador son targets distintos. Para repartirlo a quien no tiene tu código, los dos van en un *XCFramework*. Conviene **un solo framework** que exporte los módulos: con dos, cada uno lleva su propia copia de la biblioteca de Kotlin y sus clases no son las mismas.

## 3. Cómo lo ve Swift

Hoy el puente es Objective-C, y se nota:

| Kotlin | Swift, por Objective-C |
| --- | --- |
| `fun List<Observation>.nextCode()` en `Observation.kt` | `ObservationKt.nextCode(list)` |
| `enum class Level` | Una clase: el `switch` pide `default` |
| `sealed interface` | Clases sin comprobar que estén todas |
| Argumentos por defecto | No hay: se pasan todos |
| `suspend fun` | `async`, con matices al cancelar |
| `Flow<T>` | Un objeto sin tipo cómodo de recorrer |
| Una excepción sin `@Throws` | **Termina la app** |

La última es la que duele: `@Throws(IOException::class)` en lo que pueda fallar, o mejor, un tipo de resultado como `RefreshResult`, que ya tienes.

La alternativa es **Swift export**, que genera Swift directamente. Su documentación la da en Beta en diciembre de 2026. Antes de elegir, mira ahí qué admite.

Por eso la API que se comparte se diseña **pequeña**: unas pocas funciones y tipos simples. `internal` no se exporta, y es tu mejor herramienta.

## 4. Qué vendría después

| Paso | Qué pide |
| --- | --- |
| `:core:model`, `:core:network` | Hecho esta semana |
| `:core:database` | Room 3 es multiplataforma: `iosArm64` para KSP, el *driver* incluido y la ruta del archivo |
| `:core:data` | DataStore por `-core`; `File` sale de sus firmas |
| Los ViewModel | `lifecycle-viewmodel` es multiplataforma; Hilt no |
| La interfaz | SwiftUI, o Compose Multiplatform |

En cada escalón la pregunta es la misma: ¿la regla es compleja y cambia? La base de datos y la sincronización, sí. Una pantalla de ajustes, probablemente no.

Y una que no es técnica: el equipo de iOS va a depurar tu Kotlin. Si no participa en la decisión, acabará escribiendo su versión al lado.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Decir «funciona en iOS» porque compila | Nadie lo ha ejecutado |
| Lanzar excepciones hacia Swift sin `@Throws` | La app se cierra |
| Exportarlo todo | Una API enorme, con nombres raros, que no puedes cambiar |
| Un framework por módulo | Tipos duplicados que no encajan entre sí |

## 🧪 Comprueba que lo entendiste

1. ¿Qué garantiza `compileKotlinIosArm64` y qué no?
2. ¿Por qué `RefreshResult` es mejor que una excepción para Swift?
3. ¿Qué tendrías que cambiar en `:core:data` para compartirlo?
4. Te piden «la app en iOS en un mes, total ya usamos KMP». ¿Qué contestas?

---

Volver al [README de la semana](../README.md)
