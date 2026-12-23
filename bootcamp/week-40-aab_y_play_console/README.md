# Semana 40 — AAB y Play Console

> La Bitácora se construye y se firma sola en cada etiqueta. Falta que llegue a la gente. Esta semana abres el **AAB** y ves qué descarga cada móvil, sacas el `versionCode` de la etiqueta, separas la clave que tienes tú de la que guarda Google, y preparas la subida a la pista interna de Google Play con su ficha y sus declaraciones. Sin cuenta de Play: todo se comprueba en tu máquina, y el último paso queda escrito y apagado.

---

## 🎯 Objetivos de la Semana

Al finalizar esta semana serás capaz de:

- **Explicar** qué lleva un AAB y **sacar** de él los APK de un móvil con bundletool
- **Medir** lo que descarga cada móvil, y **decidir** qué divisiones dejar encendidas
- **Distinguir** la clave de subida de la de la app, y **derivar** el `versionCode` de la versión
- **Predecir** qué versión recibe un usuario y **decidir** si un despliegue sube, espera o se para
- **Configurar** la publicación desde el CI con los permisos justos, dejando a una persona lo que es suyo
- **Preparar** la ficha y *Seguridad de los datos* a partir del código

---

## 📋 Prerrequisitos

- [Semana 39](../week-39-ci_cd_con_github_actions/README.md) completada.
- El SDK de Android y `ANDROID_HOME`, con `build-tools;36.0.0` (`aapt2`).
- `bundletool-all-1.18.2.jar`, de las [releases de bundletool](https://github.com/google/bundletool/releases/tag/1.18.2), para usarlo en la terminal. Los tests traen el suyo.
- **No** hace falta cuenta de Google Play. Si tienes una, el proyecto dice qué más puedes hacer.

---

## 🗂️ Estructura de la Semana

```
week-40-aab_y_play_console/
├── README.md                    # este archivo
├── rubrica-evaluacion.md        # cómo se evalúa la semana
├── 0-assets/                    # 5 diagramas SVG
├── 1-teoria/                    # 6 archivos, un concepto cada uno
├── 2-practicas/                 # 2 ejercicios: lo que se descarga, y la versión y el despliegue
├── 3-proyecto/                  # la capa 39 de tu Bitácora: lista para Google Play
├── 4-recursos/                  # webgrafía, ebooks, vídeos
└── 5-glosario/                  # los términos de la semana, A-Z
```

---

## 📝 Contenidos

### Teoría

| Archivo | Tema | Duración |
| ------- | ---- | -------- |
| [01 · El Android App Bundle](1-teoria/01-el-aab.md) | APK y AAB; qué hay dentro; bundletool; el APK universal | 30 min |
| [02 · Lo que descarga cada móvil](1-teoria/02-lo-que-descarga-cada-movil.md) | Splits por ABI, densidad e idioma; *device-spec* y `get-size`; cuánto se ahorra de verdad; qué división apagar | 35 min |
| [03 · Las claves y la versión](1-teoria/03-las-claves-y-la-version.md) | Clave de subida y clave de la app; `versionCode` a partir de la etiqueta | 30 min |
| [04 · Pistas y despliegue](1-teoria/04-pistas-y-despliegue.md) | Interna, cerrada, abierta y producción; despliegue escalonado; Android vitals | 35 min |
| [05 · Publicar desde el CI](1-teoria/05-publicar-desde-el-ci.md) | Gradle Play Publisher; la cuenta de servicio; borradores y promoción | 35 min |
| [06 · La ficha y las declaraciones](1-teoria/06-la-ficha-y-las-declaraciones.md) | Ficha en el repositorio; *Seguridad de los datos*; API objetivo; actualizaciones y reseñas dentro de la app | 35 min |

### Prácticas

| Ejercicio | Qué haces | Duración |
| --------- | --------- | -------- |
| [01 · Lo que se descarga](2-practicas/ejercicio-01-lo_que_se_descarga/README.md) | Hablar con bundletool, arreglar las divisiones de un AAB y medir la descarga | 1 h 45 min |
| [02 · La versión y el despliegue](2-practicas/ejercicio-02-la_version_y_el_despliegue/README.md) | El `versionCode`, quién recibe qué y cuándo parar, en Kotlin puro | 1 h 45 min |

### Proyecto

La Bitácora lista para Google Play: versión desde la etiqueta, ficha en dos idiomas, *Seguridad de los datos* con un test y la subida del borrador en el workflow.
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
| Lo que descarga el móvil conectado | `bundletool get-device-spec --output=mi.json`, y `get-size total --apks=… --device-spec=mi.json` |
| Instalar lo mismo que daría Play | `bundletool build-apks --connected-device …` e `install-apks` |
| El manifiesto de un AAB | `bundletool dump manifest --bundle=app.aab` |
| Solo un dato del manifiesto | `bundletool dump manifest --bundle=app.aab --xpath=/manifest/@android:versionCode` |
| Los splits de una app instalada | `adb shell pm path dev.bitacora.agro` |
| Las tareas de publicar | `./gradlew :app:tasks --group publishing` |
| Los permisos y quién los pone | `app/build/outputs/logs/manifest-merger-*-report.txt` |
| La versión de una etiqueta, en bash | `${GITHUB_REF_NAME#v}` |

---

## 📌 Entregables

1. ✅ Ejercicio 01: `./gradlew test` con 6 de 6 en verde, `./gradlew build` en verde y `NOTAS.md` con el paso 8
2. ✅ Ejercicio 02: 11 de 11 en verde, `./gradlew build` en verde y `NOTAS.md` con el paso 7
3. ✅ Proyecto: rama `week-40` con `PlayTest`, `CiTest` y los tests anteriores en verde, y la etiqueta `v0.40.0` con su artefacto
4. ✅ Pull request `week-40` → `main`, con el README y el plan de despliegue
5. ✅ Cuestionario de la [rúbrica](rubrica-evaluacion.md) respondido antes de mirar las respuestas

---

## ✅ Verificación

En cada `starter/` (ejercicios y proyecto), con `ANDROID_HOME` definida:

```bash
./gradlew test
```

Los starters compilan y los tests nuevos empiezan en rojo. Al terminar, `./gradlew build` tiene que acabar con `BUILD SUCCESSFUL`. En el proyecto, `./gradlew :test --tests 'PlayTest'` ejecuta solo los de esta semana.

---

## 🔗 Navegación

| Anterior | Actual | Siguiente |
| -------- | ------ | --------- |
| [Semana 39](../week-39-ci_cd_con_github_actions/README.md) | **Semana 40** | [Semana 41](../week-41-intro_a_kmp/README.md) |

← [Volver al inicio del bootcamp](../../README.md)
