# Semana 41 — Introducción a Kotlin Multiplatform

> El dominio y la red de la Bitácora no saben nada de Android. Esta semana lo demuestras: `:core:model` y `:core:network` pasan a compilar para la JVM, Android e iOS desde el mismo código, con los mismos tests. Aprendes qué es común de verdad, qué hacer con lo que no lo es, y hasta dónde se llega sin un Mac. La app no nota nada, y ese es el objetivo.

---

## 🎯 Objetivos de la Semana

Al finalizar esta semana serás capaz de:

- **Decidir** cuándo compensa Kotlin Multiplatform y cuándo basta una biblioteca de Kotlin
- **Escribir** código común sin `java.*` y **configurar** el build para que lo compruebe
- **Convertir** un módulo en multiplataforma con AGP 9 sin tocar a quien lo usa
- **Elegir** entre `expect`/`actual`, una interfaz y una biblioteca
- **Ejecutar** los mismos tests en varias plataformas
- **Explicar** qué está comprobado de iOS y qué falta

---

## 📋 Prerrequisitos

- [Semana 40](../week-40-aab_y_play_console/README.md) completada.
- El SDK de Android y `ANDROID_HOME`.
- Unos 2 GB libres en `~/.konan`, para el compilador de Kotlin/Native. Lo baja Gradle la primera vez.
- **No** hace falta un Mac ni Xcode: lo de iOS se compila, no se ejecuta. Si tienes uno, el proyecto dice qué más puedes hacer.

---

## 🗂️ Estructura de la Semana

```
week-41-intro_a_kmp/
├── README.md                    # este archivo
├── rubrica-evaluacion.md        # cómo se evalúa la semana
├── 0-assets/                    # 6 diagramas SVG
├── 1-teoria/                    # 6 archivos, un concepto cada uno
├── 2-practicas/                 # 2 ejercicios: el código común, y expect y actual
├── 3-proyecto/                  # la capa 40 de tu Bitácora: el núcleo, multiplataforma
├── 4-recursos/                  # webgrafía, ebooks, vídeos
└── 5-glosario/                  # los términos de la semana, A-Z
```

---

## 📝 Contenidos

### Teoría

| Archivo | Tema | Duración |
| ------- | ---- | -------- |
| [01 · Un código, varias plataformas](1-teoria/01-un-codigo-varias-plataformas.md) | Targets, source sets y compilaciones; cuándo no usar KMP | 30 min |
| [02 · El código común](1-teoria/02-el-codigo-comun.md) | Qué ve `commonMain`; el target que lo comprueba; sustitutos de `java.*` | 35 min |
| [03 · Un módulo multiplataforma en la app](1-teoria/03-un-modulo-multiplataforma.md) | El plugin de Android para KMP; variantes; tareas; Kotlin/Native y la verificación | 35 min |
| [04 · expect y actual](1-teoria/04-expect-y-actual.md) | La pareja; interfaz o `expect`; source sets intermedios | 35 min |
| [05 · La red, el JSON y los tests en común](1-teoria/05-la-red-el-json-y-los-tests.md) | Ktor, serialization y corrutinas; `commonTest`; cobertura | 35 min |
| [06 · iOS, sin un Mac](1-teoria/06-ios-sin-un-mac.md) | Klib y framework; Kotlin desde Swift; qué se comparte después | 30 min |

### Prácticas

| Ejercicio | Qué haces | Duración |
| --------- | --------- | -------- |
| [01 · El código común](2-practicas/ejercicio-01-el_codigo_comun/README.md) | Quitar Java de un módulo que decía ser común, y ejecutarlo como programa nativo | 1 h 45 min |
| [02 · expect y actual](2-practicas/ejercicio-02-expect_y_actual/README.md) | Un `expect` con dos `actual` para tres targets, y una interfaz donde conviene | 1 h 45 min |

### Proyecto

El dominio y la red de la Bitácora, para la JVM, Android e iOS, y un servidor que sabe quién pregunta.
→ [3-proyecto/README.md](3-proyecto/README.md)

---

## ⏱️ Distribución del Tiempo (14 horas)

| Actividad | Tiempo |
| --------- | ------ |
| Teoría (6 archivos) | 3 h 20 min |
| Ejercicio 01 | 1 h 45 min |
| Ejercicio 02 | 1 h 45 min |
| Proyecto | 5 h |
| Recursos y glosario | 1 h 10 min |
| Autoevaluación (cuestionario de la rúbrica) | 1 h |
| **Total** | **14 h** |

---

## 🎩 Trucos y atajos

| Truco | Cómo |
| ----- | ---- |
| Todos los tests de un módulo KMP | `./gradlew :core:model:allTests` |
| Comprobar rápido que lo común es común | `./gradlew :core:model:compileKotlinIosArm64` |
| Qué variante recibe la app | `./gradlew :app:dependencyInsight --dependency :core:network --configuration fieldDebugRuntimeClasspath` |
| Buscar Java en lo común | `grep -rnE "java\.|String\.format" src/commonMain` |
| Mover sin perder la historia | `git mv src/main/kotlin src/commonMain/kotlin` |
| Saber si hay versión multiplataforma de una biblioteca | [klibs.io](https://klibs.io/) |
| Recuperar espacio | Borra de `~/.konan` las versiones de Kotlin que ya no uses |

---

## 📌 Entregables

1. ✅ Ejercicio 01: `./gradlew allTests` con 18 de 18 en verde, `./gradlew build` en verde y `NOTAS.md` con el paso 8
2. ✅ Ejercicio 02: 15 de 15 en verde, `./gradlew build` en verde y `NOTAS.md` con el paso 8
3. ✅ Proyecto: rama `week-41` con `KmpTest`, los `UserAgentTest` y los tests anteriores en verde
4. ✅ Pull request `week-41` → `main`, con el README y lo que no está comprobado de iOS
5. ✅ Cuestionario de la [rúbrica](rubrica-evaluacion.md) respondido antes de mirar las respuestas

---

## ✅ Verificación

En los ejercicios, dentro de cada `starter/`:

```bash
./gradlew allTests
```

En el proyecto, con `ANDROID_HOME` definida, `./gradlew :test --tests 'KmpTest'` ejecuta los de esta semana. Los starters compilan y los tests nuevos empiezan en rojo. Al terminar, `./gradlew build` tiene que acabar con `BUILD SUCCESSFUL`.

Ojo: `./gradlew test` **no** ejecuta los tests de los módulos multiplataforma (teoría 03, apartado 3).

---

## 🔗 Navegación

| Anterior | Actual | Siguiente |
| -------- | ------ | --------- |
| [Semana 40](../week-40-aab_y_play_console/README.md) | **Semana 41** | [Semana 42](../week-42-capstone/README.md) |

← [Volver al inicio del bootcamp](../../README.md)
