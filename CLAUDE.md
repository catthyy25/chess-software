# chess-software

Ajedrez online hecho con microservicios para una asignatura de la universidad.
Usa Java 27, Maven, Javalin, Gson y MySQL. Cada servicio es un módulo Maven con su `pom.xml` y su `Main`.

## Qué leer antes de empezar

Lee solo el documento que haga falta para la tarea:

| Si vas a... | Lee |
|---|---|
| Saber qué está hecho o por qué se decidió algo | `doc/estado.md` |
| Elegir la siguiente tarea | `doc/pendiente.md` |
| Tocar movimientos, jaque o final de partida | `doc/reglas-del-juego.md` |
| Tocar rutas, puertos, carpetas, FEN o el arranque | `doc/arquitectura.md` |
| Escribir código nuevo o justificar el diseño en clase | `doc/temario.md` |
| Actualizar la documentación | `doc/README.md` |

Si la documentación y el código no coinciden, manda el código: avísame de la diferencia.

## Arquitectura hexagonal

- `architecture` (`application` en login-service, que sigue el código del profe) contiene el modelo, las reglas, las operaciones y los puertos. No usa librerías externas.
- `infrastructure` contiene los adaptadores (Javalin, Gson, ficheros, MySQL).
- `infrastructure` depende de `architecture`, nunca al revés.
- Las operaciones reciben interfaces por el constructor, no implementaciones concretas.
- `Main` es el único sitio donde se crean los adaptadores y se unen las piezas.

## Normas de código

- Clases de unas 30 líneas y 40 como mucho, sin contar los `import`. Hasta 100 solo si está justificado.
- Sin comentarios ni código muerto: los nombres deben explicar el código.
- Streams mejor que bucles.
- Sin `if` anidados.
- Composición mejor que herencia: `implements` en lugar de `extends`.

## Comandos (PowerShell, desde la raíz del proyecto)

`mvn` no está en el PATH y `JAVA_HOME` apunta a Java 25, que no puede compilar este proyecto.
Ejecuta esto primero en cada terminal nueva. Usa el Maven que trae IntelliJ, así que la ruta cambia si se actualiza:

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-27"
$mvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.2\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
```

Compilar y probar:

```powershell
& $mvn compile
& $mvn -T 1C test
& $mvn -pl game-service test "-Dtest=CastlingTest"
```

Arrancar game-service (8080) y player-service (8081), cada uno en su terminal. Se paran con Ctrl+C:

```powershell
& $mvn -pl game-service compile org.codehaus.mojo:exec-maven-plugin:3.8.0:java "-Dexec.mainClass=software.ulpgc.gameservice.Main"
& $mvn -pl player-service compile org.codehaus.mojo:exec-maven-plugin:3.8.0:java "-Dexec.mainClass=software.ulpgc.playerservice.Main"
```

register-service (8082) y login-service (8083) necesitan MySQL y las variables `MYSQL_USER` y `MYSQL_PASSWORD`, que pongo yo.
Con Docker Desktop abierto, `docker compose up -d` enciende MySQL y Adminer. Después se arrancan sus `Main` desde IntelliJ, primero el de register-service, que crea la tabla.
Adminer se abre en `http://localhost:8091` y puede estar encendido a la vez que game-service.

## Forma de trabajar

- Una sola cosa cada vez. Si es grande, enséñame antes un plan corto.
- Cada regla o validación nueva lleva sus tests. Ejecútalos antes de dar algo por terminado.
- Al acabar, actualiza `doc` como explica `doc/README.md`.
- Explícame qué principio o patrón se ha aplicado y por qué, para poder defenderlo en clase.
- Pregúntame antes de:
  - hacer commit o push;
  - añadir dependencias;
  - cambiar una decisión de `doc/estado.md`;
  - borrar datos.

## Seguridad

- No escribas nunca contraseñas ni el contenido del `.env` en código, documentos, tests, commits o respuestas.
