# Glosario — Semana 42

| Término | Definición |
| --- | --- |
| **ADR** | *Architecture Decision Record*: una nota corta con una decisión, su alternativa y su coste |
| **`apksig`** | La biblioteca de Android que firma y verifica APK. `apksigner` y AGP la usan |
| **Auditoría** | Revisar una release desde fuera, con lo que ve quien la descarga |
| **`BuiltArtifactsLoader`** | Quien lee la carpeta de APK de una variante: archivo, `versionName` y `versionCode` |
| **Candidata (*release candidate*)** | Una versión que podría ser la definitiva: `1.0.0-rc.1`. Si pasa las pruebas, no se cambia nada |
| **Congelar el alcance** | Decidir qué entra en una versión y mandar lo demás a la siguiente |
| **Defensa** | La demostración y las preguntas con las que explicas tu app |
| **Evidencia** | El test, el archivo o la explicación que demuestra que un control se cumple |
| **Ficha** | El archivo que describe una release: versión, firmante, tamaños y resúmenes SHA-256 |
| **Incidente** | Algo que falla en producción y afecta a quien usa la app |
| **Keep a Changelog** | Un formato para el registro de cambios: por versión, y escrito para personas |
| **Nota del incidente (*postmortem*)** | Qué pasó, por qué, por qué no se vio y qué cambia. Sin culpables |
| **`onVariants`** | El punto del build en que AGP enseña cada variante para añadirle archivos o pedírselos |
| **Parche (*hotfix*)** | Una versión con un solo arreglo, hecha desde el código de la etiqueta que falla |
| **Presupuesto de tamaño** | El máximo que puede ocupar el APK. Pasarlo obliga a decir por qué |
| **Puerta (*release gate*)** | La comprobación de los archivos ya construidos, antes de que salgan |
| **Registro de cambios (*changelog*)** | Qué cambia en cada versión para quien usa la app |
| **`retrace`** | La herramienta que devuelve una traza ofuscada a los nombres y líneas del código, con su mapping |
| **SHA-256** | Un resumen de un archivo. Si cambia un byte, cambia el resumen |
| **`SingleArtifact`** | Los archivos que AGP produce para una variante: `APK`, `BUNDLE`, `OBFUSCATION_MAPPING_FILE`… |
| **Versionado semántico (SemVer)** | MAYOR.MENOR.PARCHE: rompe algo, añade algo, arregla algo |
