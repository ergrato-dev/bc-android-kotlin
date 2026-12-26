# Rúbrica de Evaluación — Semana 42: Capstone

<!-- uso-ia:inicio -->
> [!IMPORTANT]
> **Condición para evaluar:** la entrega incluye `USO-IA.md` completo, según la
> [política de uso de IA](../../docs/uso-de-ia.md). Si falta, se devuelve sin nota y se puede corregir una vez. Ocultar
> el uso de IA se trata como plagio. Declararlo no baja la nota.
<!-- uso-ia:fin -->

## 📊 Distribución de Evidencias

| Tipo | Peso | Instrumento |
| ---- | ---- | ----------- |
| Conocimiento 🧠 | 30% | Cuestionario (10 preguntas, 60 puntos) y defensa (40 puntos) |
| Desempeño 💪 | 40% | Ejercicios 01 y 02 verificados por `./gradlew test` y sus informes |
| Producto 📦 | 30% | La versión 1.0.0 de la Bitácora |

**Nota mínima para aprobar**: 70% en cada tipo de evidencia.

---

## 🧠 Conocimiento (30%)

### Cuestionario (60 puntos)

| # | Pregunta | Puntaje |
| - | -------- | ------- |
| 1 | ¿Qué promete la 1.0.0 de una app a quien ya la tiene instalada? | 6 |
| 2 | ¿Qué comprueba la puerta que no pueda comprobar un test del código? ¿Y qué queda para una persona? | 6 |
| 3 | ¿Por qué `checkFieldRelease` no cuelga de `check`? | 6 |
| 4 | ¿Cómo sabe Gradle que tiene que empaquetar el APK y el AAB antes de la puerta? | 6 |
| 5 | Falta `CHANGELOG.md`. ¿Qué pasa con `@InputFile` y qué con `@InputFiles`? | 6 |
| 6 | ¿Por qué no basta con que el APK lleve `baseline.prof`? | 6 |
| 7 | La ficha coincide con el APK descargado. ¿Qué demuestra y qué no? | 6 |
| 8 | Falla la versión del 5 %. ¿En qué orden actúas? | 6 |
| 9 | ¿Por qué el arreglo de la escritura no es el arreglo del incidente? | 6 |
| 10 | ¿Cuándo no se puede volver al código de la versión anterior, aunque se le suba el `versionCode`? | 6 |

<details>
<summary>Respuestas</summary>

1. Que sus datos sobreviven a la actualización, que los archivos, enlaces y trabajos pendientes que creó siguen valiendo, y que la siguiente versión le llegará (misma clave, mismo `applicationId`, `versionCode` mayor).
2. Lo que solo se sabe con los archivos: quién firma, cuánto pesan, si llevan mapping y perfil, y si el cambio está contado. Una persona decide si conviene que salga hoy y a cuántos, después de haberla instalado.
3. En un PR no hay clave de subida, y no debe haberla: fallaría siempre, y se acabaría quitando.
4. Porque las entradas son los `Provider` de `variant.artifacts.get(...)`, que llevan la tarea que los produce.
5. Con `@InputFile`, Gradle falla antes de ejecutar la tarea y solo cuenta eso. Con `@InputFiles` puede faltar, y la tarea lo cuenta con los demás problemas.
6. Porque las bibliotecas traen el suyo y el archivo está siempre. Hay que mirar que haya reglas del paquete de la app.
7. Que los archivos van juntos y no se han estropeado. No quién los hizo: quien cambie uno puede cambiar la otra. De eso responde el certificado de la firma.
8. Parar el despliegue; entender (mapping de esa versión, `retrace`, código de su etiqueta, qué tienen en común los afectados); test que falla y arreglo; publicar un parche con `versionCode` mayor por un porcentaje pequeño; contarlo.
9. Porque la versión mala ya ha escrito datos en los móviles: la nueva tiene que saber leerlos.
10. Cuando la versión nueva ha migrado la base de datos o ha cambiado el formato de algo guardado: el código viejo no sabe abrirlo.

**Ejercicio 01**: firma de debug; `versionCode` 1; tráfico en claro; token en los recursos; `WipeReceiver` exportado (cualquier app cierra la sesión); `READ_CONTACTS` sin uso; la regla `-keep class ** { *; }`, que deja a R8 sin trabajo (1 639 740 bytes frente a 87 367) y conserva `DebugPanel`. No es un fallo: `ProfileInstallReceiver`, exportado por `androidx.profileinstaller` y protegido con el permiso `DUMP`; tampoco `MainActivity`, que es el lanzador. El token publicado hay que **revocarlo en el servidor**: quitarlo del APK no lo borra de los que ya se han descargado.

**Ejercicio 02**: `dev.bitacora.backup.PlaceKt.readPlace:9`; una línea se convierte en tres porque R8 metió `readPlace` y `restore` dentro de `main`. La causa está en `Place.write()`: `format` sin `Locale` escribe `4,6097` en español y `toDouble()` solo entiende el punto. En inglés, que es el idioma del CI, no se ve. La coma se puede cambiar sin riesgo porque `%.4f` no agrupa los miles y los dos números van separados por `;`. Parche: 1.2.1, 1020199. Para verlo antes: ejecutar los tests también en `es`.

</details>

### Defensa (40 puntos)

| Criterio | Puntaje |
| -------- | ------- |
| Dice qué es su app y para quién, en su dominio, sin nombrar tecnologías | 5 |
| Demostración con la release instalada: apunta sin conexión, cierra, abre y sincroniza | 10 |
| Tres decisiones, cada una con su alternativa y su coste | 10 |
| Responde a «enséñame dónde…» abriendo el archivo | 10 |
| Distingue lo que ha medido o ejecutado de lo que supone | 5 |

---

## 💪 Desempeño (40%)

### Ejercicio 01 — Auditar una release (20 puntos)

| Criterio | Puntaje |
| -------- | ------- |
| `./gradlew test`: 7 de 7 en verde, y `build` en verde | 9 |
| `AUDITORIA.md`: cada hallazgo con el comando que lo enseña, su riesgo y su gravedad | 6 |
| Explica el componente exportado que no es un fallo, y marca lo que no vio | 3 |
| El token: se quita y se revoca | 2 |
| **Subtotal** | **20** |

### Ejercicio 02 — Un incidente en producción (20 puntos)

| Criterio | Puntaje |
| -------- | ------- |
| `./gradlew test`: 7 de 7 en verde, y `build` en verde | 10 |
| Lee las copias de la 1.2.0 y cuenta las líneas dañadas, sin un `catch` general (revisión) | 4 |
| `INCIDENTE.md`: causa, afectados, por qué no se vio y qué cambia | 6 |
| **Subtotal** | **20** |

**Total Desempeño**: 40 puntos → 40% de la nota final.

---

## 📦 Producto (30%)

### Proyecto — La versión 1.0.0

| Criterio | Descripción | Puntaje |
| -------- | ----------- | ------- |
| Compilación y tests | `./gradlew build` en su máquina, con `CapstoneTest`, `ReleaseRulesTest` y los anteriores en verde, y la verificación de dependencias activada | 20 |
| La puerta | Archivos pedidos a AGP y no por su ruta, entradas declaradas, reglas aparte, todos los problemas a la vez (revisión) | 15 |
| La release | `v1.0.0` construida por el CI desde la etiqueta, firmada, con ficha y mapping guardados en la *release* de GitHub | 20 |
| El rendimiento | Baseline Profile regenerado esta semana | 5 |
| La seguridad | Doce controles con evidencias que se pueden abrir, y los riesgos que se aceptan | 15 |
| La portada | README con qué es, captura, cómo se construye, decisiones y lo que no hace. Otra persona la construye solo con él | 15 |
| El dominio | Nombre, textos, icono y reglas propios; `CHANGELOG.md` escrito para quien la usa | 10 |
| **Total** | | **100** |

### Penalizaciones

| Situación | Penalización |
| --------- | ------------ |
| No compila | 0 en Producto |
| Una clave, una contraseña o un token en el repositorio o en el APK | -40 |
| La release se construyó a mano y no en el CI | -15 |
| Desactivar la verificación de dependencias | -20 |
| Una evidencia de seguridad que no demuestra lo que dice | -5 cada una |
| Un test del starter borrado o debilitado para que pase | -20 |
| Código que no sabe explicar en la defensa | 0 en ese apartado |
| Código copiado de otro dominio | 0 en Producto |

No tener cuenta de Google Play **no** resta: el paso del workflow se salta, y basta con explicar qué haría. Si GitHub Actions no arranca por un límite de la cuenta, enséñalo y construye la release en local con el mismo comando del workflow: no se aplica la penalización.

---

## 🏁 Cierre del bootcamp

No suma ni resta a la nota de la semana: es la foto de tu Bitácora entera. El instructor la rellena contigo después de la defensa.

| Fase | Lo has conseguido si… | Sí / Todavía no |
| ---- | --------------------- | --------------- |
| 1 Kotlin | El dominio no deja escribir estados imposibles, y las corrutinas se cancelan con su ámbito | |
| 2 Gradle | Añadir un módulo son pocas líneas, y sabes por qué una tarea se ejecuta o no | |
| 3 Android | La app sobrevive al giro y a la muerte del proceso, y funciona con cada permiso denegado | |
| 4 Compose | Se usa con TalkBack, con letra grande, de noche y en una tableta | |
| 5 Datos | Sin conexión no se pierde nada, y la base de datos vieja se abre con la app nueva | |
| 6 Calidad | Un fallo a propósito en cualquier capa pone algún test en rojo | |
| 7 Producción | Una etiqueta basta para tener una release firmada y comprobada | |

Un «todavía no» lleva al lado la semana que se repasa. Las siete en «sí» son el bootcamp completo.

---

## 📅 Fecha de Entrega

- **Ejercicios**: al terminar cada uno; se comprueban con `./gradlew test`.
- **Proyecto**: 7 días después del inicio de la semana.
- **Defensa**: 10 minutos, en la fecha que diga el instructor.
- **Formato**: pull request `week-42` → `main` (mezclado con el CI en verde), la etiqueta `v1.0.0` y la *release* de GitHub en el repositorio del aprendiz.
