# Tests instrumentados en CI

> Los tests de Robolectric y los de la JVM corren en cualquier runner. Los instrumentados (`DeviceTest`, los benchmarks, la generación del Baseline Profile) necesitan un Android de verdad, y en CI eso es un emulador dentro de una máquina virtual. Esta teoría explica cómo se enciende KVM en el runner, cómo arranca el emulador gestionado de la semana 35 sin tocar nada más, lo que cuesta, y lo que encontró la primera vez.

## 🎯 Objetivos

- Dar acceso a `/dev/kvm` en un runner de Linux
- Ejecutar los tests de un Gradle Managed Device en CI
- Decidir cuándo se ejecutan: en cada PR, cada noche o a mano
- Leer un fallo que solo pasa en CI

![El job habilita KVM, Gradle descarga el emulador y la imagen ATD, arranca el dispositivo gestionado, ejecuta DeviceTest y sube el informe](../0-assets/05-instrumentados.svg)

## 1. KVM en el runner

El emulador de Android x86_64 necesita aceleración por hardware: sin ella, o no arranca o tarda minutos en cada pantalla. En Linux eso es KVM, como en la semana 36 en WSL2. Los runners de Linux de GitHub tienen `/dev/kvm`, pero el usuario del job no puede abrirlo. 🔬 Antes y después de una regla de udev:

```
crw-rw---- 1 root kvm 10, 232 Nov 21 10:29 /dev/kvm
crw-rw-rw- 1 root kvm 10, 232 Nov 21 10:32 /dev/kvm
```

```yaml
- name: Enable KVM
  run: |
    echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm.rules
    sudo udevadm control --reload-rules
    sudo udevadm trigger --name-match=kvm
```

El runner se tira al acabar el job: abrir `/dev/kvm` a todos los usuarios no deja nada abierto en ningún sitio.

## 2. El dispositivo gestionado, en CI

La Bitácora ya tiene un Gradle Managed Device desde la semana 35 (`pixel6Api36`, imagen `aosp-atd`). En CI no hay que crear un AVD ni arrancar nada a mano: Gradle descarga lo que falta, arranca el emulador sin ventana, instala, ejecuta y lo apaga.

```yaml
- run: ./gradlew :app:pixel6Api36FieldDebugAndroidTest -Pandroid.testoptions.manageddevices.emulator.gpu=swiftshader_indirect
- uses: actions/upload-artifact@cf430e030ddbb5b0abf93d22962f4752f3646cd9 # v7.0.2
  if: ${{ !cancelled() }}
  with:
    name: instrumented-reports
    path: app/build/reports/androidTests/
```

`swiftshader_indirect`: el runner no tiene GPU, y el emulador dibuja por software. 🔬 AGP 9.4.1 avisa: `The option setting 'android.testoptions.manageddevices.emulator.gpu=swiftshader_indirect' is experimental.`

🔬 Lo que hizo `pixel6Api36Setup` en el runner, la primera vez:

```
Preparing "Install Android Emulator v.37.3.10".
Preparing "Install AOSP ATD Intel x86_64 Atom System Image API 36.0 (revision 1)".
Installing AOSP ATD Intel x86_64 Atom System Image in /usr/local/lib/android/sdk/system-images/android-36/aosp_atd/x86_64
```

La imagen ATD (*Automated Test Device*) es una Android recortada para tests: sin apps de Google, sin lo que no hace falta para instrumentar. Según Google, gasta menos CPU y memoria que una imagen normal; aquí no se ha comparado con la `google_apis` de la semana 36.

🔬 Lo que tarda `DeviceTest` (3 tests) en el runner:

| Parte | Sin caché de Gradle útil (21 de noviembre) | Con la caché de `main` (14 de diciembre) |
| --- | --- | --- |
| Compilar, hasta `pixel6Api36Setup` | 6 min 37 s | 46 s |
| Descargar emulador e imagen y primer arranque | 3 min 20 s | 2 min 19 s |
| Ejecutar los tests | 37 s | 37 s |
| Build de Gradle entero | 10 min 34 s | 3 min 42 s |

La caché quita la compilación, no el emulador: la imagen se descarga y arranca de cero en cada ejecución.

La alternativa a GMD es [`reactivecircus/android-emulator-runner`](https://github.com/ReactiveCircus/android-emulator-runner): una acción que crea un AVD, lo arranca y ejecuta el script que le des con el emulador encendido (`connectedCheck`, `adb`…). Sirve para cualquier cosa que necesite un emulador en marcha; GMD solo para los tests de Gradle, pero sin una acción más que fijar y actualizar.

## 3. Cuándo

| Cuándo | Para qué |
| --- | --- |
| En cada PR | Si son pocos y rápidos, y lo que prueban se rompe a menudo |
| Cada noche o cada semana (`schedule`) | Si son lentos: se entera `main`, no cada PR |
| A mano (`workflow_dispatch`) | Antes de una release, o para reproducir un fallo |

```yaml
on:
  schedule:
    - cron: "0 4 * * 1"    # los lunes a las 4:00 UTC
  workflow_dispatch:
```

`schedule` solo se ejecuta en la rama por defecto, y GitHub lo **retrasa** cuando hay mucha carga (a las horas en punto, más). En un repositorio público sin actividad durante 60 días, GitHub desactiva los workflows programados.

Para la Bitácora, `DeviceTest` tiene 3 tests: los minutos se van en arrancar, no en probar. Cada semana y a mano.

## 4. Lo que encontró el CI

🔬 La primera ejecución falló. `DeviceTest` tiene LeakCanary desde la semana 37 (`DetectLeaksAfterTestSuccess`), y en el runner:

```
addingShowsTheRow
leakcanary.NoLeakAssertionFailedError: Application memory leaks were detected:
444431 bytes retained by leaking objects
├─ android.os.MessageQueue instance
│    HandlerThread: "main"
│    ↓ MessageQueue[0]
│      ~~~
├─ android.os.Message instance
│    Message.when = 114336 (3994 ms after heap dump)
│    Message.callback = instance @37392968 of com.android.internal.jank.FrameTracker$2$$ExternalSyntheticLambda0
```

La cadena se lee de arriba abajo: la cola de mensajes del hilo principal guarda un mensaje, y el mensaje, un `FrameTracker` de `com.android.internal.jank`. Ese paquete no es de la Bitácora ni de Compose: es el monitor de *jank* de Android, que retiene la ventana de la actividad cerrada en `InteractionJankMonitor$Configuration.mContext`. Y `3994 ms after heap dump` dice cuándo la suelta: el mensaje está programado para unos 4 segundos después. No es una fuga que crezca, es una referencia con fecha de caducidad, y LeakCanary miró antes.

Quitar LeakCanary taparía también las fugas propias. Se marca solo esa referencia como **fuga de biblioteca**: LeakCanary la informa, pero no hace fallar el test.

```kotlin
companion object {
    @BeforeClass
    @JvmStatic
    fun ignoreThePlatformJankMonitor() {
        LeakCanary.config = LeakCanary.config.copy(
            referenceMatchers = LeakCanary.config.referenceMatchers + LibraryLeakReferenceMatcher(
                pattern = ReferencePattern.InstanceFieldPattern(
                    "com.android.internal.jank.InteractionJankMonitor\$Configuration",
                    "mContext",
                ),
                description = "InteractionJankMonitor keeps the destroyed window until its timeout message runs",
            ),
        )
    }
}
```

🔬 Con el arreglo, los tests pasaron las tres veces que llegaron a ejecutarse.

## 5. Cuando falla el emulador, no el test

🔬 «Que llegaron a ejecutarse», porque no siempre llegan. De las cinco primeras ejecuciones semanales de la Bitácora, **todas con el mismo commit**, tres fallaron antes del primer test:

```
Failed to create Emulator snapshot image (5/5). Error: ...EmulatorStartFailedException: Unable to start Android emulator for dev36_aosp_atd_x86_64_Pixel_6. Error message from emulator process = []
> Task :app:pixel6Api36Setup FAILED
```

| Fecha | Resultado |
| --- | --- |
| 23 y 30 de noviembre, 21 de diciembre | Falla `pixel6Api36Setup` |
| 7 y 14 de diciembre | En verde |

`/dev/kvm` tenía los permisos abiertos en las cinco, y el emulador y la imagen eran las mismas versiones. La causa **no está identificada**: el emulador muere sin mensaje, y AGP lo intenta cinco veces, cada cinco segundos, sin suerte. Lo que sí se puede hacer:

- **Mira qué tarea falla.** `...Setup FAILED` es infraestructura; `...AndroidTest FAILED` es un test. No se arreglan igual.
- **Repite el job**: `gh run rerun <id> --failed`. Cae en otra máquina, y puede bastar. Repetir un *test* que falla a ratos, en cambio, esconde un fallo.
- **No lo pongas como check obligatorio** mientras falle así: bloquearía PR que no tienen nada mal. Es otra razón para ejecutarlo cada semana y no en cada PR.
- **Si te pasa siempre, busca la causa**: un paso más que ejecute `$ANDROID_HOME/emulator/emulator -accel-check` y arranque el AVD con `-verbose` enseña lo que AGP se calla.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Sin la regla de udev | El emulador no puede abrir `/dev/kvm` |
| Instrumentados en cada PR sin necesitarlo | Cada PR paga el arranque del emulador |
| Sin `if: ${{ !cancelled() }}` en el informe | Solo se sube cuando todo va bien |
| `schedule` a la hora en punto | Se retrasa más; elige un minuto cualquiera |
| Tratar `...Setup FAILED` como un test roto | Se busca en el código un fallo que está en el emulador |
| Leer «pasa en mi emulador» como «está bien» | Otra imagen, otra velocidad: el CI ve lo que tu máquina no |

## 🧪 Comprueba que lo entendiste

1. ¿Por qué hace falta la regla de udev, si el runner ya tiene `/dev/kvm`?
2. ¿Qué hace Gradle con un dispositivo gestionado que no tienes que hacer tú? ¿Qué descarga la primera vez?
3. ¿Qué es una imagen ATD y por qué se usa en CI?
4. ¿Cuándo ejecutarías los instrumentados en cada PR, y cuándo cada semana?
5. ¿Qué encontró LeakCanary en el runner que no encontró en la semana 37?
6. El workflow falla en `pixel6Api36Setup` y el commit no ha cambiado. ¿Qué haces primero, y qué no harías?

---

Siguiente: [06 · Dependencias al día](06-dependencias-al-dia.md)
