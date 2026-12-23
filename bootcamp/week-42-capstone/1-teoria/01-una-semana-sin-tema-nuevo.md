# Una semana sin tema nuevo

> Llevas 41 semanas añadiendo capas. Esta no añade ninguna: cierra. Al final hay una versión 1.0.0 que otra persona puede instalar, leer y mantener, y tú puedes explicar cada decisión que tiene dentro.

## 🎯 Objetivos

- Decir qué está terminado y qué no, con una lista y no con una sensación
- Congelar el alcance de la 1.0.0
- Repartir las 14 horas de esta semana

## 1. Qué entregas

| Pieza | Cómo se comprueba | Dónde lo aprendiste |
| --- | --- | --- |
| Una release firmada, con su AAB, su mapping y su ficha | La puerta: `./gradlew checkFieldRelease` | [semana 20](../../week-20-variantes_flavors_y_firma/README.md), [semana 37](../../week-37-r8_y_memoria/README.md), [semana 40](../../week-40-aab_y_play_console/README.md) |
| El CI en verde en `main` | La pestaña *Actions* de tu repositorio | [semana 39](../../week-39-ci_cd_con_github_actions/README.md) |
| Los tests de todas las capas | `./gradlew build` | [semana 34](../../week-34-estrategia_de_tests/README.md), [semana 35](../../week-35-tests_de_ui/README.md) |
| Un Baseline Profile de **tu** app, regenerado | `:app:generateBaselineProfile` | [semana 36](../../week-36-macrobenchmark_y_baseline_profiles/README.md) |
| La lista de seguridad, con evidencias | `docs/seguridad.md` | [semana 38](../../week-38-seguridad/README.md) |
| Un borrador en la pista interna, o el workflow listo para subirlo | `release.yml`. Sin cuenta de Play, el paso se salta y no pasa nada | [semana 40](../../week-40-aab_y_play_console/README.md) |
| La portada y la defensa | Una persona que no conoce tu app | [Teoría 05](05-la-defensa.md) |

## 2. Qué promete una 1.0.0

En una biblioteca, la 1.0.0 promete no romper su API. Una app no tiene API, pero sí promesas, y son para quien ya la tiene instalada:

- **Sus datos sobreviven a la actualización.** Desde hoy, cada cambio en la base de datos lleva su migración y su test ([semana 30](../../week-30-room_y_migraciones/README.md)).
- **Los archivos y los enlaces que creó siguen valiendo.** Una copia, un `bitacora://…`, un trabajo pendiente en WorkManager.
- **La siguiente versión le llega.** Misma clave de subida, mismo `applicationId`, `versionCode` mayor.

Lo que no promete: que no haya fallos. Para eso está el día después ([teoría 04](04-el-dia-despues.md)).

## 3. Congela el alcance

Hoy escribes dos listas en tu README: **lo que hace la 1.0.0** y **lo que no hace**. La segunda es la importante. Lo que se te ocurra esta semana va a la segunda, o a un *issue*.

Se arregla en la 1.0.0 | Va a la 1.1
--- | ---
Pierde datos o se cierra | Una pantalla nueva
Un control de seguridad sin respuesta | Cambiar una biblioteca por otra
Una pantalla que TalkBack no puede usar | Un módulo que quedaría mejor en dos
Un test que falla a veces | Subir versiones que no corrigen un aviso

Si dudas, pregunta: «¿publicaría la 1.0.0 sin esto?». Si la respuesta es sí, no entra.

## 4. Un plan para 14 horas

1. **Mira** (2 h): esta teoría, y el [mapa](02-el-mapa-del-bootcamp.md) para encontrar tus dos capas más flojas.
2. **Practica el papel** (3 h): en el ejercicio 01 auditas la release de otra persona; en el 02, resuelves un incidente.
3. **Cierra** (7 h): el proyecto.
4. **Explica** (2 h): recursos, cuestionario y ensayo de la defensa.

Etiqueta la primera candidata, `v1.0.0-rc.1`, **a mitad del proyecto** y no al final. La primera vez que un workflow de release se ejecuta de verdad suele fallar: un secreto que falta, una versión mal escrita. Mejor que sea con una candidata.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Rehacer la arquitectura en la última semana | Entregas algo peor de lo que tenías, y sin probar |
| «Está casi»: sin lista de lo que falta | Nadie sabe si está terminado, tú tampoco |
| Dejar la etiqueta para el último minuto | El workflow falla por algo pequeño y no hay tiempo |
| Copiar el dominio del ejemplo | La Bitácora del starter es de agro. La tuya tiene tu dominio, tus textos y tus reglas |

## 🧪 Comprueba que lo entendiste

1. ¿Qué tres cosas promete una app a quien ya la tiene instalada?
2. Encuentras un fallo que cierra la app con una foto muy grande, y una idea para el mapa. ¿Qué entra en la 1.0.0?
3. ¿Por qué se etiqueta una candidata antes de terminar?

---

Siguiente: [02 · El mapa del bootcamp](02-el-mapa-del-bootcamp.md)
