# Documentación de chess-software

Memoria del proyecto: qué está hecho, por qué está hecho así y qué falta. Sirve para retomar el trabajo sin tener que explicarlo todo otra vez.

| Documento | Para qué sirve |
|---|---|
| [estado.md](estado.md) | Qué hay hecho en cada servicio, decisiones tomadas e historial |
| [reglas-del-juego.md](reglas-del-juego.md) | Reglas del ajedrez, en qué clase está cada una y cuáles faltan |
| [arquitectura.md](arquitectura.md) | Carpetas, rutas HTTP, formatos y cómo arrancar todo |
| [temario.md](temario.md) | Lo que piden los apuntes de clase y dónde se aplica en el código |
| [videos-clase.md](videos-clase.md) | Lo que enseña cada kata del canal y cómo usarlo aquí |
| [pendiente.md](pendiente.md) | Lo que falta por hacer, en orden |

## Cómo se mantiene

Al terminar cada cosa (una regla, una ruta, un servicio):

1. Pasarla de `pendiente.md` a `estado.md`, y añadir una línea al historial.
2. Si es una regla del ajedrez, cambiar su estado en `reglas-del-juego.md`.
3. Si cambia una ruta, un puerto o una carpeta, actualizar `arquitectura.md`.
4. Si se usa un concepto nuevo de clase, añadirlo a `temario.md`.
5. Si se aplica algo de una kata, cambiar su fila en `videos-clase.md`.

Aquí no se escriben contraseñas ni el contenido del `.env`.

Última revisión: 24 de diciembre de 2026, sobre el commit `97bbe0d`.
