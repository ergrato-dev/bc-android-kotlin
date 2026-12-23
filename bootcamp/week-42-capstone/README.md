# Semana 42 — Capstone: la versión 1.0.0

> La última. No hay tema nuevo: hay que terminar. Auditas la release de otra persona, resuelves un incidente con una traza de verdad y cierras tu Bitácora: una puerta que mira cada release antes de que salga, una lista de seguridad con pruebas, una etiqueta `v1.0.0` construida por el CI y una defensa de diez minutos.

---

## 🎯 Objetivos de la Semana

Al finalizar esta semana serás capaz de:

- **Auditar** un APK ajeno y decidir si puede salir
- **Llevar** un incidente desde la traza hasta el parche, contando con los datos ya escritos
- **Escribir** una tarea de Gradle que mira los archivos de una variante y decide
- **Responder** a cada control de seguridad con una evidencia
- **Publicar** una 1.0.0 desde una etiqueta, con su ficha y su registro de cambios
- **Defender** tus decisiones, con lo que cuestan

---

## 📋 Prerrequisitos

- [Semana 41](../week-41-intro_a_kmp/README.md) completada, con su PR mezclado en `main`.
- El SDK de Android y `ANDROID_HOME`.
- Tu clave de subida y los secretos del entorno `release` de la [semana 39](../week-39-ci_cd_con_github_actions/README.md).
- Para regenerar el perfil, un emulador con KVM ([semana 36](../week-36-macrobenchmark_y_baseline_profiles/README.md)).
- **No** hace falta una cuenta de Google Play.

---

## 🗂️ Estructura de la Semana

```
week-42-capstone/
├── README.md                    # este archivo
├── rubrica-evaluacion.md        # cómo se evalúa la semana, y el cierre del bootcamp
├── 0-assets/                    # 3 diagramas SVG
├── 1-teoria/                    # 5 guías: sin tema nuevo
├── 2-practicas/                 # 2 ejercicios: auditar una release, y un incidente
├── 3-proyecto/                  # la capa 41, y última, de tu Bitácora: la 1.0.0
├── 4-recursos/                  # webgrafía, ebooks, vídeos
└── 5-glosario/                  # los términos de la semana, A-Z
```

---

## 📝 Contenidos

### Teoría

| Archivo | Tema | Duración |
| ------- | ---- | -------- |
| [01 · Una semana sin tema nuevo](1-teoria/01-una-semana-sin-tema-nuevo.md) | Qué se entrega, qué promete una 1.0.0 y cómo congelar el alcance | 20 min |
| [02 · El mapa del bootcamp](1-teoria/02-el-mapa-del-bootcamp.md) | Veintiuna preguntas para encontrar tus dos fases más flojas | 1 h |
| [03 · La puerta de la release](1-teoria/03-la-puerta-de-la-release.md) | Los archivos de una variante, las reglas aparte y la ficha | 30 min |
| [04 · El día después](1-teoria/04-el-dia-despues.md) | Un incidente, en orden: parar, entender, arreglar, publicar, contar | 20 min |
| [05 · La defensa](1-teoria/05-la-defensa.md) | La portada, las decisiones, la demostración y las preguntas | 20 min |

### Prácticas

| Ejercicio | Qué haces | Duración |
| --------- | --------- | -------- |
| [01 · Auditar una release](2-practicas/ejercicio-01-auditar_una_release/README.md) | Encontrar en un APK ajeno por qué no debería salir, y arreglarlo | 1 h 45 min |
| [02 · Un incidente en producción](2-practicas/ejercicio-02-un_incidente_en_produccion/README.md) | De una traza ofuscada a un parche que lee lo que dejó la versión mala | 1 h 45 min |

### Proyecto

La 1.0.0 de tu Bitácora: comprobada por una puerta, construida por el CI y explicada por ti.
→ [3-proyecto/README.md](3-proyecto/README.md)

---

## ⏱️ Distribución del Tiempo (14 horas)

| Actividad | Tiempo |
| --------- | ------ |
| Teoría (5 guías, con el repaso) | 2 h 30 min |
| Ejercicio 01 | 1 h 45 min |
| Ejercicio 02 | 1 h 45 min |
| Proyecto | 7 h |
| Recursos, glosario y cuestionario de la rúbrica | 30 min |
| Ensayo y defensa | 30 min |
| **Total** | **14 h** |

---

## 🎩 Trucos y atajos

| Truco | Cómo |
| ----- | ---- |
| Probar las reglas sin construir nada | `./gradlew -p build-logic test` |
| La puerta, con una versión cualquiera | `./gradlew checkFieldRelease -Pversion=1.0.0-rc.1` |
| Comparar el APK descargado con su ficha | `sha256sum app-field-release.apk; grep apk.sha256 fieldRelease.properties` |
| Ver el código de una versión sin perder lo tuyo | `git worktree add ../bitacora-1.0.0 v1.0.0` |
| Probar el README de verdad | `git clone` en una carpeta nueva, y solo lo que dice |
| Ejecutar algo como un móvil en español | `Locale.setDefault(Locale.forLanguageTag("es-CO"))` en el test |

---

## 📌 Entregables

1. ✅ Ejercicio 01: 7 de 7 en verde, `./gradlew build` en verde y `AUDITORIA.md`
2. ✅ Ejercicio 02: 7 de 7 en verde, `./gradlew build` en verde e `INCIDENTE.md`
3. ✅ Proyecto: rama `week-42` con `CapstoneTest`, `ReleaseRulesTest` y los tests anteriores en verde
4. ✅ Pull request `week-42` → `main`, con el README, `CHANGELOG.md` y `docs/seguridad.md`
5. ✅ La etiqueta `v1.0.0` y su *release* en GitHub, con el APK, el AAB, el mapping y la ficha
6. ✅ La defensa, y el cuestionario de la [rúbrica](rubrica-evaluacion.md) respondido antes de mirar las respuestas

---

## ✅ Verificación

En los ejercicios, dentro de cada `starter/`:

```bash
./gradlew test
```

En el proyecto, con `ANDROID_HOME` definida, primero `./gradlew -p build-logic test` y después `./gradlew :test --tests 'CapstoneTest'`. Los starters compilan y los tests nuevos empiezan en rojo. Al terminar, `./gradlew build` tiene que acabar con `BUILD SUCCESSFUL`.

---

## 🔗 Navegación

| Anterior | Actual | Siguiente |
| -------- | ------ | --------- |
| [Semana 41](../week-41-intro_a_kmp/README.md) | **Semana 42** | Has terminado el bootcamp 🎉 |

← [Volver al inicio del bootcamp](../../README.md)
