# El mapa del bootcamp

> Veintiuna preguntas, tres por fase. No son un examen: sirven para encontrar las dos capas que peor conoces mientras aún hay tiempo de repasarlas.

## 🎯 Objetivos

- Recorrer las siete fases en tu propia app
- Encontrar tus dos capas más flojas y repasarlas
- Señalar, para cada respuesta, el archivo o el test que la demuestra

![Las siete fases del bootcamp y lo que cada una deja en la Bitácora, de Kotlin a producción](../0-assets/01-mapa.svg)

## 1. Cómo usarlo

Responde en voz alta, con tu repositorio abierto. Puntúa cada respuesta:

- **2**: la respondo y enseño el archivo o el test.
- **1**: la respondo, pero no sé dónde se ve.
- **0**: no la sé.

Suma por fase, hasta 6. Las dos más bajas son tu repaso de hoy: vuelve al README de esas semanas y a su glosario, no a toda la teoría. Media hora por fase.

## 2. Las preguntas

### Fase 1 · Kotlin

- ¿Qué estados de tu dominio son imposibles porque los tipos no los dejan escribir? → [semana 5](../../week-05-enums_sealed_y_genericos/README.md)
- ¿Qué pasa con una corrutina si se cierra la pantalla? ¿Y con la excepción de una hija? → [semana 6](../../week-06-coroutines_y_concurrencia/README.md)
- ¿Qué diferencia hay entre `StateFlow` y `SharedFlow` cuando nadie escucha? → [semana 7](../../week-07-flow_y_programacion_reactiva/README.md)

### Fase 2 · Gradle

- ¿Por qué una tarea sale `UP-TO-DATE`, y qué pasa si no declara un archivo que lee? → [semana 9](../../week-09-gradle_por_dentro/README.md)
- ¿Qué hace que una tarea no se pueda reutilizar desde la caché en otra carpeta? → [semana 13](../../week-13-cache_de_build_local_y_remota/README.md)
- Llega un JAR cambiado con la misma versión. ¿Quién se entera? → [semana 14](../../week-14-dependencias_verificacion_y_rendimiento/README.md)

### Fase 3 · Android

- Android mata el proceso en segundo plano. ¿Qué recupera tu app, y de dónde? → [semana 16](../../week-16-actividades_y_ciclo_de_vida/README.md)
- Alguien niega la ubicación dos veces. ¿Qué ve y qué puede hacer? → [semana 19](../../week-19-permisos_de_camara_y_ubicacion/README.md)
- ¿Qué pasa si pierdes la clave de subida? ¿Y la de la app? → [semana 20](../../week-20-variantes_flavors_y_firma/README.md)

### Fase 4 · Compose

- ¿Quién es el dueño de cada estado de tu formulario? → [semana 21](../../week-21-compose_desde_cero_y_estado/README.md)
- ¿Por qué se recompone una fila que no ha cambiado, y cómo lo ves? → [semana 26](../../week-26-accesibilidad_y_recomposicion/README.md)
- ¿Qué cambia en tu app en una tableta, y qué test lo mira? → [semana 27](../../week-27-pantallas_grandes_y_mapa/README.md)

### Fase 5 · Datos

- ¿Cómo llega a la 1.0.0 quien tiene la base de datos de la versión 1? → [semana 30](../../week-30-room_y_migraciones/README.md)
- Dos móviles editan lo mismo sin conexión. ¿Quién gana, y por qué te parece bien? → [semana 32](../../week-32-workmanager_y_offline_first/README.md)
- ¿Qué módulo no puede ver a cuál, y qué lo impide? → [semana 33](../../week-33-modularizacion/README.md)

### Fase 6 · Calidad

- ¿Cuál es el test que más confianza te da, y cuál borrarías? → [semana 34](../../week-34-estrategia_de_tests/README.md)
- ¿Qué se rompe en la release y no en la debug? ¿Cómo lo has comprobado? → [semana 37](../../week-37-r8_y_memoria/README.md)
- ¿Qué puede hacer con tu APK quien lo descarga y lo abre? → [semana 38](../../week-38-seguridad/README.md)

### Fase 7 · Producción

- Alguien envía un PR desde un *fork*. ¿Qué secretos ve? → [semana 39](../../week-39-ci_cd_con_github_actions/README.md)
- ¿Qué haces si la versión del 5 % falla? → [semana 40](../../week-40-aab_y_play_console/README.md)
- ¿Qué parte de tu app podría usarse mañana en iOS, y qué falta por comprobar? → [semana 41](../../week-41-intro_a_kmp/README.md)

## 3. Una observación, de punta a punta

La mejor prueba de que entiendes tu app es seguir **un dato**. Alguien escribe «Roya en el lote 3» sin conexión y pulsa Guardar:

1. La pantalla manda un *intent* al `ViewModel`; no cambia nada por su cuenta (fase 4 y 5).
2. El *reducer* calcula el estado nuevo, y el repositorio guarda en Room. La lista se entera porque observa un `Flow` (fases 1 y 5).
3. WorkManager apunta el trabajo con la condición de tener red. Si el proceso muere, el trabajo sigue ahí (fase 5).
4. Vuelve la red: Ktor envía la observación, con el token que descifra el Keystore, a un servidor cuyos pines conoce la app (fases 5 y 6).
5. Todo eso funciona también con el código reducido y renombrado por R8, y arranca con su perfil (fase 6).
6. Y está en el móvil porque un workflow construyó, firmó y comprobó ese APK (fases 2 y 7).

Haz ese recorrido en tu código, con un dato de tu dominio. Apunta el archivo de cada paso: es la mitad de tu defensa.

## 🧪 Comprueba que lo entendiste

1. ¿Cuáles son tus dos fases más bajas, y qué vas a releer?
2. En tu app, ¿qué archivo decide que un trabajo pendiente sobrevive al cierre?
3. ¿Qué paso del recorrido no tiene ningún test? ¿Es un problema?

---

Anterior: [01 · Una semana sin tema nuevo](01-una-semana-sin-tema-nuevo.md) · Siguiente: [03 · La puerta de la release](03-la-puerta-de-la-release.md)
