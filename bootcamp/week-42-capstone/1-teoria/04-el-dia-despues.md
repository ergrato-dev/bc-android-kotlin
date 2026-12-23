# El día después

> La 1.2.0 está en el 5 % de los móviles y llega una traza. Esta guía es el orden en que se hacen las cosas cuando algo falla en producción. En el ejercicio 02 lo sigues con un fallo de verdad.

## 🎯 Objetivos

- Seguir un orden: parar, entender, arreglar, publicar, contar
- Arreglar pensando en los datos que la versión mala ya ha escrito
- Escribir una nota del incidente que sirva a la siguiente persona

![Parar el despliegue, leer la traza con el mapping de esa versión, escribir el test que falla, arreglar también los datos ya escritos y publicar un parche con un versionCode mayor](../0-assets/03-incidente.svg)

## 1. Primero, parar

Antes de saber qué pasa, se para el despliegue. Es barato: nadie más recibe la versión, y si era una falsa alarma se reanuda. Parar **no** la quita de los móviles que ya la tienen ([semana 40](../../week-40-aab_y_play_console/README.md)).

## 2. Entender

1. **El mapping de esa versión**, no el de hoy. Está en el artefacto de su etiqueta, y la ficha dice cuál es.
2. **`retrace`** convierte una línea en varias: R8 mete unas funciones dentro de otras, y una sola línea de la traza puede esconder tres llamadas tuyas. Sin el mapping, la línea `MainKt.main(SourceFile:1984)` del ejercicio 02 no dice nada: el archivo tiene 9 líneas.
3. **El código de esa etiqueta**: `git switch --detach v1.2.0`. Los números de línea son los de entonces.
4. **Quiénes son**: ¿un modelo, una versión de Android, un idioma? Lo que tienen en común los afectados suele ser la causa. Y lo que tiene distinto tu CI es la razón de que no lo vieras.

## 3. Arreglar

- **Primero el test que falla**, con las condiciones de los afectados. Si no consigues que falle, todavía no lo has entendido.
- **Después, los datos.** La versión mala lleva días escribiendo archivos y filas. Arreglar la escritura no arregla lo escrito: la versión nueva tiene que **leer lo que dejó la mala**.
- **Que un dato roto no cierre la app.** Si una línea de mil no se entiende, se cuentan 999 y se avisa de una.
- **Solo eso.** El parche sale del código de la etiqueta, no de `main` con tres funciones a medias.

## 4. Publicar

El arreglo es una versión nueva, con un `versionCode` mayor: la 1.2.1. Pasa por el mismo camino, puerta incluida, y **empieza otra vez por un porcentaje pequeño**. La prisa es lo que publicó la anterior.

¿Y volver a la 1.1.0? Es publicar su código con un número mayor. Sirve si el arreglo va a tardar, pero cuidado con la base de datos: si la 1.2.0 la migró, el código viejo no sabe abrirla.

## 5. Contar

Una nota corta, en el repositorio, sin culpables:

```markdown
# 2027-02-03 · Restaurar una copia cierra la app en español

- Qué vio la gente:
- A quién, y desde cuándo:
- Causa:
- Por qué no lo vimos:
- Qué se arregló, y en qué versión:
- Qué cambia para que no se repita:
```

La penúltima pregunta importa más que la causa. «Fue un descuido» no evita el siguiente; «el CI solo prueba en inglés» sí.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Usar el mapping de `main` | Puede dar nombres y líneas que no son, y nadie avisa |
| Arreglar solo la escritura | La 1.2.1 se cierra con las copias que hizo la 1.2.0 |
| `catch (e: Exception) { }` alrededor | Ya no se cierra: pierde los datos en silencio |
| Aprovechar el parche para meter algo más | Si vuelve a fallar, no sabes por cuál de los dos |
| Lanzar el parche al 100 % | Dos fallos seguidos, y ahora lo tiene todo el mundo |

## 🧪 Comprueba que lo entendiste

1. ¿Qué haces antes de leer la traza?
2. ¿Por qué el arreglo tiene que leer los archivos de la versión mala?
3. ¿Cuándo no puedes volver al código de la versión anterior?

---

Anterior: [03 · La puerta de la release](03-la-puerta-de-la-release.md) · Siguiente: [05 · La defensa](05-la-defensa.md)
