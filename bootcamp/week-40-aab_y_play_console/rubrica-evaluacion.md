# Rúbrica de Evaluación — Semana 40: AAB y Play Console

<!-- uso-ia:inicio -->
> [!IMPORTANT]
> **Condición para evaluar:** la entrega incluye `USO-IA.md` completo, según la
> [política de uso de IA](../../docs/uso-de-ia.md). Si falta, se devuelve sin nota y se puede corregir una vez. Ocultar
> el uso de IA se trata como plagio. Declararlo no baja la nota.
<!-- uso-ia:fin -->

## 📊 Distribución de Evidencias

| Tipo | Peso | Instrumento |
| ---- | ---- | ----------- |
| Conocimiento 🧠 | 30% | Cuestionario de autoevaluación (10 preguntas) |
| Desempeño 💪 | 40% | Ejercicios 01 y 02 verificados por `./gradlew test` |
| Producto 📦 | 30% | Proyecto semanal: la Bitácora, lista para Google Play |

**Nota mínima para aprobar**: 70% en cada tipo de evidencia.

---

## 🧠 Conocimiento (30%)

| # | Pregunta | Puntaje |
| - | -------- | ------- |
| 1 | ¿Por qué un AAB no se instala? ¿Qué lleva que no lleva ningún APK, y qué parte de `BUNDLE-METADATA` sí llega al móvil? | 10 |
| 2 | ¿Qué APK recibe un Pixel `arm64-v8a` en español? ¿Y uno en francés, si la app tiene español e inglés? ¿Por qué hay dos `base-master`? | 10 |
| 3 | ¿Por qué la Bitácora no ahorra nada con las divisiones y la app del ejercicio 01 un 58 %? ¿Qué conclusión sacas para otra app? | 10 |
| 4 | ¿Cuándo se apaga la división por idioma, y por qué el fallo no se ve en Android Studio? ¿Por qué no se apagan las otras dos? | 10 |
| 5 | ¿Quién tiene la clave de subida y quién la de la app? ¿Qué pasa si se pierde cada una? ¿Por qué el mapa puede salir vacío solo en la versión de la tienda? | 10 |
| 6 | ¿Qué `versionCode` tienen `1.4.2-rc.3` y `1.4.2`? ¿Por qué se rechaza `1.100.0`? ¿Qué inconveniente tiene sacarlo del número de ejecución del CI? | 10 |
| 7 | Un probador de la cerrada recibe la versión de producción. ¿Por qué? ¿Cómo se vuelve a una versión anterior? | 10 |
| 8 | ¿Qué hace parar un despliegue y qué no? ¿Cuáles son los dos umbrales de Android vitals? ¿Por qué no bastan para decidir, y qué pasa con 40 usuarios? | 10 |
| 9 | ¿Por qué `DRAFT` y la pista interna? ¿Qué gana `--artifact-dir`? ¿Qué permisos lleva la cuenta de servicio? ¿Qué no puede hacer el plugin la primera vez? | 10 |
| 10 | ¿Qué es «recopilar» en *Seguridad de los datos*? ¿Qué declara la Bitácora y qué no? ¿Qué se le escapa al test? ¿Qué `targetSdk` pide Play para actualizar en diciembre de 2026? | 10 |

**Total**: 100 puntos → 30% de la nota final.

<details>
<summary>Respuestas</summary>

1. Está separado para que la tienda lo reparta, con el manifiesto y los recursos en protobuf: Android no lo sabe leer. Lleva lo de todos los móviles y `BUNDLE-METADATA` (el mapping de R8, los símbolos nativos, el perfil). El mapping y los símbolos se quedan en Play; el Baseline Profile llega como `assets/dexopt/baseline.prof` (medido).
2. `base-master`, `base-arm64_v8a`, el de su densidad (`xxhdpi` con 420 dpi) y `base-es`. En francés, los mismos sin el de idioma: usa los textos de `values/`, que van en el maestro. Son variantes por versión de Android (26 y 29 en la Bitácora): en las nuevas el `dex` va sin comprimir, y el archivo ocupa el doble con una descarga parecida.
3. En la Bitácora, R8, `localeFilters` y los iconos vectoriales ya quitaron lo que sobraba: 2 078 071 bytes frente a 2 075 992 del universal, 2 KB más, porque cada split lleva su manifiesto y su firma. La del ejercicio tiene fotos en cinco densidades: 136 270 frente a 324 007. La división ahorra con bibliotecas nativas grandes o imágenes por densidad; hay que medirlo.
4. Cuando la app tiene su propio selector: el idioma elegido puede no estar descargado. Android Studio instala un APK con todos los idiomas. Las otras dos no dependen de nada que cambie en el móvil: apagarlas solo hace que todos descarguen de más.
5. La de subida, tú; la de la app, Google con Play App Signing. La de subida se cambia pidiéndolo en Play Console; la de la app, si la guardas tú y la pierdes, no: no puedes actualizar más. La clave de Maps está restringida a una huella, y los APK de la tienda van firmados con la de Google: hay que registrar las dos.
6. 1040203 y 1040299. Daría 2000099, el mismo que `2.0.0`: chocaría al subir. El número de ejecución cambia al cambiar de CI o de workflow, no existe en tu máquina y no dice qué versión es.
7. Producción tiene un `versionCode` más alto que la cerrada, y Play da el más alto de las pistas en las que está. No se vuelve: se publica el código viejo con un número más alto.
8. Nadie más la recibe; quien la tiene se queda con ella. 1,09 % de usuarios con cierres y 0,47 % con ANR. Son el límite a partir del que la app pierde visibilidad, no el objetivo: hay que comparar con la versión anterior. Con 40 usuarios, un solo cierre es un 2,5 %: se espera.
9. Para que una persona lo revise antes de que llegue a nadie; el valor por defecto es `COMPLETED`. Publica el mismo archivo que quedó como artefacto, sin reconstruir ni necesitar la clave de firma. Esta app y las pistas de prueba, no producción. Crear la app: la primera subida es a mano.
10. Que el dato salga del móvil, aunque vaya a tu servidor. Ubicación precisa y aproximada y el contenido que escribe el usuario; las fotos no, se quedan en el móvil. El test ve permisos, no campos nuevos en lo que se manda ni lo que recopila un SDK sin permiso. API 36, desde el 31 de agosto de 2026.

**Ejercicio 01, paso 5**: con las divisiones bien puestas, 324 007 bytes el universal y 136 270 la descarga del Pixel (medido el 23 de diciembre de 2026). Casi todo el ahorro es de las fotos; las bibliotecas nativas son de pocos KB. El fallo del idioma no se ve desde Android Studio porque instala un APK con todos los textos.

**Ejercicio 02, paso 7**: parar el despliegue de la `1.4.2` (1040299); arreglar y sacar la `1.4.3` (1040399), que empieza en el 1 % y que reciben también quienes tienen la `1.4.2`. Parar no la quita del móvil: `aHaltedRolloutTakesNobodyNew` lo comprueba con `installed = 101`. `decide` deja pasar una versión que multiplica los cierres sin llegar al umbral: hay que darle los vitals de la anterior. Caben 98 candidatas; para más, otra cifra a costa del mayor.

</details>

---

## 💪 Desempeño (40%)

### Ejercicio 01 — Lo que se descarga (20 puntos)

| Criterio | Puntaje |
| -------- | ------- |
| `./gradlew test`: 6 de 6 en verde | 12 |
| `bundle { }` solo con lo que cambia el valor por defecto, y con el porqué en un comentario (revisión) | 4 |
| `NOTAS.md`: paso 8, con los tres tamaños medidos y de dónde sale el ahorro | 4 |
| **Subtotal** | **20** |

### Ejercicio 02 — La versión y el despliegue (20 puntos)

| Criterio | Puntaje |
| -------- | ------- |
| `./gradlew test`: 11 de 11 en verde | 12 |
| La versión se valida entera antes de convertirla, y `inRollout` no guarda estado (revisión) | 4 |
| `NOTAS.md`: paso 7, con el plan para la versión que borra datos | 4 |
| **Subtotal** | **20** |

**Total Desempeño**: 40 puntos → 40% de la nota final.

---

## 📦 Producto (30%)

### Proyecto Semanal — La Bitácora, lista para Google Play

| Criterio | Descripción | Puntaje |
| -------- | ----------- | ------- |
| Compilación | `./gradlew build` en su máquina, sin warnings de Kotlin ni errores de lint, con la caché de configuración activada | 10 |
| Tests | `PlayTest`, `CiTest` y los tests anteriores en verde, y los de `VersionCode` en `build-logic` | 20 |
| La versión | `versionCode` derivado de la versión, y la versión de la etiqueta en el workflow; el artefacto de `v0.40.0` lleva `400099` | 15 |
| La publicación | Solo `fieldRelease`, interna y borrador; el AAB del artefacto; credencial por `env` y paso apagado sin cuenta | 15 |
| Las declaraciones | `data-safety.yml` coincide con lo que manda la app y con el manifiesto fusionado (revisión) | 15 |
| Adaptación al dominio | Ficha y notas de su app en dos idiomas, sin prometer lo que no hace; README con las medidas y el plan de despliegue | 15 |
| Entrega | Rama `week-40` mezclada por PR con el CI en verde, y la etiqueta | 10 |
| **Total** | | **100** |

### Penalizaciones

| Situación | Penalización |
| --------- | ------------ |
| No compila | 0 en Producto |
| Una credencial o una clave en el repositorio, aunque sea privado | -30 |
| `releaseStatus` distinto de `DRAFT`, o la pista de producción, desde el CI | -20 |
| Declarar que no se recopilan datos | -20 |
| `versionCode` escrito a mano, o con la hora del build | -15 |
| La ficha promete algo que la app no hace | -10 |
| Tamaños inventados, sin decir cómo se midieron | -10 |
| Un test del starter borrado o debilitado para que pase | -20 |
| Código copiado de otro dominio | 0 en Producto |

---

## 📅 Fecha de Entrega

- **Ejercicios**: al terminar cada uno; se comprueban con `./gradlew test`.
- **Proyecto**: 7 días después del inicio de la semana.
- **Formato**: pull request `week-40` → `main` (mezclado con el CI en verde) en el repositorio del aprendiz.
