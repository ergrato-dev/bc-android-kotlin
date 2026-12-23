# Ejercicio 01 — Auditar una release

⏱️ 1 h 45 min · Teoría previa: 01 y 02

## Objetivo

Otra persona te pasa la 1.2.0 de su app y pregunta: «¿la publico?». Compila, y en su móvil funciona. No debería salir. Al terminar:

- has encontrado los motivos mirando el APK, no el código;
- distingues un fallo de algo que solo lo parece;
- la release sale bien, con y sin la clave de subida.

## Cómo está montado

- `sandbox/`: la app (`dev.bitacora.agro`). Aquí arreglas.
- `AUDITORIA.md`: la plantilla de tu informe.
- `src/test/kotlin/AuditTest.kt`: 7 tests. **Contienen las respuestas**: no los abras ni los ejecutes hasta el paso 3.

Necesita `ANDROID_HOME`, con `build-tools;36.0.0` y `cmdline-tools`. Compila, y al empezar fallan los 7.

## Pasos

1. **Construye la release y pregunta por ella**, sin abrir el código. Dentro de `starter/sandbox`:

   ```bash
   ./gradlew :app:assembleRelease
   APK=app/build/outputs/apk/release/app-release.apk
   $ANDROID_HOME/build-tools/36.0.0/aapt2 dump badging $APK
   $ANDROID_HOME/build-tools/36.0.0/apksigner verify --print-certs $APK
   $ANDROID_HOME/build-tools/36.0.0/aapt2 dump strings $APK
   $ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer manifest print $APK
   $ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer dex packages --defined-only $APK
   ```

   ¿Quién la firma? ¿Qué versión es para una persona y cuál para Android? ¿Qué pide? ¿Qué puede abrir otra app? ¿Qué hay dentro que no debería estar? ¿Pesa lo que esperas de una pantalla con dos botones?
2. **Escribe `AUDITORIA.md`**: cada hallazgo con el comando que lo enseña, qué puede pasar y su gravedad. Hay un componente exportado, sin que lo haya escrito nadie de la app, que **no** es un fallo: di cuál y por qué. Pon un veredicto.
3. **Compara.** Ahora sí: `./gradlew test` en `starter/`, y lee `AuditTest`. ¿Qué te faltaba? Añádelo, marcado como «no lo vi». ¿Has encontrado algo que los tests no miran?
4. **Arregla**, de más grave a menos, y ejecuta los tests después de cada arreglo:
   - el token no se cambia de sitio: se quita. ¿De dónde le llega a la Bitácora (semana 38)? ¿Basta con quitarlo, si la 1.1.0 ya lo llevaba?
   - `MainActivity` usa `WipeReceiver`: «Cerrar sesión» tiene que seguir funcionando;
   - la regla de R8 tiene un comentario que explica por qué se puso. ¿Existe todavía ese informe?
5. `./gradlew build` en verde.
6. **Actualiza el veredicto**, con el tamaño del APK antes y después.

## 🧯 Si algo sale mal

| Síntoma | Qué hacer |
| --- | --- |
| `Define ANDROID_HOME` | Exporta la carpeta del SDK antes de ejecutar los tests |
| `Supplied proguard configuration does not exist` | Has borrado `proguard-rules.pro` y `build.gradle.kts` lo sigue nombrando |
| El token sigue en el APK y ya no está en `strings.xml` | ¿Está escrito en el código? R8 no borra una cadena que se usa |
| `Sin clave, la firma la de debug` | Sin la propiedad, la release tiene que salir sin firmar, no con otra clave |
| `Falta WipeReceiver` | No lo borres: que deje de abrirse desde fuera |
| `r8DoesItsJob` falla por `DebugPanel` | Nadie lo usa y algo lo conserva |

## Entrega

Los 7 tests en verde, `./gradlew build` en verde, y `AUDITORIA.md` con los hallazgos, el que no lo era, lo que no viste y el veredicto final.
