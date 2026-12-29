# Arquitectura

## Idea general

Arquitectura hexagonal: la lógica del juego no conoce Javalin, Gson ni MySQL. Cada servicio es un módulo Maven con su `pom.xml` y su `Main`.

```
architecture/        lo esencial, sin librerías externas
  model/             objetos de la realidad (Board, Player, User)
  domain/            reglas (MoveValidator, UserValidator)
  operations/        casos de uso (CreateGameOperation)
  ports/             interfaces hacia fuera (GameStore, GameSerializer)
infrastructure/
  adapters/          implementaciones de los ports
    serialization/   objeto a texto
    deserialization/ texto a objeto
    persistence/     MySQL
Main                 une las piezas y define las rutas
```

En login-service la carpeta se llama `application` y no `architecture`, porque parte del código que hizo el profesor en clase.

La regla importante: `infrastructure` depende de `architecture`, nunca al revés.

## frontend

NGINX es la entrada: entrega la página y pasa cada petición a su servicio: `/games`, `/local-games`, `/players`, `/users`, `/login` y `/matches`.

```
frontend/
  nginx.conf         reparto de las peticiones
  public/            lo que ve el navegador
    index.html       portada
    register.html    formulario de registro
    login.html       formulario de login
    play.html        elegir cómo jugar
    room.html        configurar una sala
    waiting.html     código de la sala y espera
    join.html        unirse con un código
    watch.html       mirar una partida con su código
    game.html        tablero
    profile.html     datos de la cuenta y avatar
    style.css        colores y tablero
    pages.css        portada y formularios
    js/
      architecture/      no conoce el navegador ni la red
        model/           FEN, movimientos, repetición, coronación, estado, sala y usuario
        operations/      casos de uso: entrar, salas, abrir y leer la partida, historial
        ports/           lo que se necesita de fuera: partidas, salas, jugadores, usuarios, llaves y sesión
      infrastructure/
        adapters/
          http/          un adaptador por servicio, con fetch
          storage/       sesión y colores, en sessionStorage; llaves, en localStorage
          ui/            tablero, ventanas, formularios y textos
      services.js        elige los adaptadores y comprueba que cumplen su puerto
      pages/             un archivo por página: une un caso de uso con la interfaz
  test/                  tests de los casos de uso, con dobles
```

Es la misma arquitectura hexagonal que en los servicios, más ligera:

- `architecture` no importa nada de `infrastructure`, y no usa `document`, `fetch` ni `sessionStorage`.
- JavaScript no tiene interfaces. Un puerto es la lista de operaciones que debe tener un adaptador, y `port` avisa al cargar la página si falta alguna.
- `services.js` hace lo que `Main` en Java. Para usar otro adaptador solo se cambia ese archivo.
- Los tests pasan dobles (`test/doubles.js`) a los mismos casos de uso.

Camino de un clic en `Create room`: `form.js` lee los campos, `pages/room.js` llama a `createRoomOperation`, que usa el puerto `MatchService`, y `httpMatchService` envía `POST /matches`.

## Camino de una petición

`PUT /games/{id}/e2e4` en game-service:

1. `Main` recibe la petición y crea `UpdateGameOperation`.
2. `JavalinContextInput` convierte el `Context` de Javalin en un `Input` propio.
3. La operación carga la partida y le añade el observador `GameSaver`. Si `StatusDetector` dice que ya ha terminado, responde 400.
4. `CoordinateMoveDeserializer` convierte `e2e4` en un `Move`.
5. `MoveValidator` comprueba que sea legal.
6. `Game.with(...)` crea la partida con la nueva posición y avisa a `GameSaver`, que la guarda.
7. Se devuelve un `Response` con el código y el contenido.

## Rutas

### game-service, puerto 8080

| Método y ruta | Qué hace | Respuestas |
|---|---|---|
| `POST /games` | Crea una partida y devuelve su id | 201 |
| `GET /games/{id}` | Devuelve la partida en FEN | 200, 404 |
| `PUT /games/{id}/{move}` | Hace un movimiento (`e2e4`, `e7e8n`). Con `?color=White`, solo si es su turno | 200, 400, 404 |
| `GET /games/{id}/status` | Dice cómo va la partida | 200, 404 |
| `POST /games/{id}/resignation` | Se rinde el color que tiene el turno, o el de `?color=White` | 200, 404, 409 |
| `GET /games/{id}/moves` | Devuelve los movimientos legales del turno, uno por línea (`e2e4`) | 200, 404 |

Las mismas seis rutas existen con `/local-games`, para las partidas de dos personas en la misma pantalla. Usan las mismas operaciones con otra tabla.

Desde el navegador, de `/games` solo se puede leer: NGINX responde 403 a lo demás. En una partida con un amigo se mueve con `/matches/{code}/moves/{move}`, y match-service llama a `/games` por la red privada.

### player-service, puerto 8081

| Método y ruta | Qué hace | Respuestas |
|---|---|---|
| `POST /players` | Crea un jugador (`name`, `avatar`, `email`) | 201, 400 |
| `POST /players/guest` | Crea un invitado | 201 |
| `GET /players/{id}` | Devuelve el jugador | 200, 404 |
| `PUT /players/{id}` | Cambia `name` o `avatar` | 200, 404 |

### register-service, puerto 8082

| Método y ruta | Qué hace | Respuestas |
|---|---|---|
| `POST /users` | Registra (`name`, `age`, `email`, `username`, `password`, `type`) y crea su jugador | 201, 400, 409, 503 |
| `PUT /users/{id}` | Cambia `name`, `username`, `email` y `avatar`. Necesita `password` | 200, 400, 403, 404, 409, 503 |
| `DELETE /users/{id}` | Borra la cuenta y conserva su jugador. Necesita `password` | 204, 403, 404, 503 |
| `GET /users/{id}` | Devuelve el usuario, sin la contraseña | 200, 404 |

### login-service, puerto 8083

| Método y ruta | Qué hace | Respuestas |
|---|---|---|
| `POST /login` | Comprueba `login` (usuario o email) y `password`, y devuelve el usuario | 200, 400, 401 |

### match-service, puerto 8084

| Método y ruta | Qué hace | Respuestas |
|---|---|---|
| `POST /matches` | Crea la sala (`playerId` y `color`: `White`, `Black` o `Random`) y devuelve su código y la llave (`key`) de quien la crea | 201, 400 |
| `POST /matches/{code}/players` | Une a la segunda persona (`playerId`), crea la partida y devuelve su llave (`key`) | 200, 400, 404, 409, 503 |
| `DELETE /matches/{code}` | Cancela la sala de `playerId` si aún espera. Necesita `key` | 204, 403, 404, 409 |
| `PUT /matches/{code}/moves/{move}` | Mueve con el color de `playerId`. Necesita `key` | 200, 400, 403, 404, 409, 503 |
| `POST /matches/{code}/resignation` | Rinde a `playerId` con su color. Necesita `key` | 200, 403, 404, 409, 503 |
| `PUT /matches/{code}/presence` | Avisa de que `playerId` sigue conectado, y responde `connected` o `disconnected` según esté el rival. Necesita `key` | 200, 403, 404, 409 |
| `GET /matches?playerId=...` | Devuelve las últimas 20 partidas acabadas de esa persona | 200, 400 |
| `GET /matches/{code}` | Devuelve la sala. Mientras falta alguien, no tiene su color ni `gameId`. Al acabar tiene `result` y `endedAt` | 200, 404 |

La llave solo sale al crear la sala y al unirse. Sin ella, o con la de otra persona, responde 403 `You are not in this match`.

En player-service los datos van en la URL: `?name=Ana&avatar=cat.png`.

En register-service, login-service y match-service van en el cuerpo de la petición, en JSON. Por ejemplo, para registrarse:

```json
{"name": "Ana", "age": 20, "email": "ana@mail.com", "username": "ana_1", "password": "...", "type": "Player"}
```

- Si el JSON está mal escrito, responde 400 `Invalid JSON`.
- Los campos a `null` cuentan como si no estuvieran. En register-service y match-service, también los que llevan otro objeto dentro; en login-service, eso es `Invalid JSON`.
- Ninguna de estas rutas devuelve la contraseña ni su hash.

## Formato FEN

Cada posición es una línea, y la partida entera son todas sus líneas:

```
rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1
```

- Tablero de la fila 8 a la 1. Mayúsculas para blancas, minúsculas para negras y números para casillas vacías.
- `b`: a quién le toca (`w` o `b`).
- `KQkq`: enroques que quedan.
- `e3`: casilla de captura al paso, o `-`.
- `0 1`: contadores de movimientos. Aquí son fijos.
- Si alguien se rinde, la partida acaba con una línea más: `0-1` (ganan negras) o `1-0` (ganan blancas).

## Cómo arrancar

La primera vez, copiar `.env.example` con el nombre `.env` y cambiar las dos contraseñas. `MYSQL_DATABASE` tiene que ser `register_db`. MySQL solo lee esas contraseñas al crear la base de datos: cambiarlas después no tiene efecto.

1. Abrir Docker Desktop y, en la raíz del proyecto, ejecutar `docker compose up -d --build`. La primera vez tarda unos minutos, porque descarga Java y Maven.
2. Abrir la página en `http://localhost:8000`. Si dice que un servicio no está disponible, esperar unos segundos y recargar.
3. Para ver la base de datos, abrir Adminer en `http://localhost:8091`.

Después de cambiar código Java hay que repetir el mismo comando: `--build` mete el código nuevo en los contenedores. Los cambios en `frontend/public` se ven al recargar la página.

El `.env` lo lee Docker y le pasa el usuario y la contraseña a cada servicio.

Un servicio también se puede arrancar desde IntelliJ, con `MYSQL_USER` y `MYSQL_PASSWORD` en su configuración de ejecución, pero la página usa siempre el del contenedor.

Prueba rápida en PowerShell:

```
curl.exe -X POST localhost:8000/local-games
curl.exe -X PUT localhost:8000/local-games/TU_ID/e2e4
curl.exe localhost:8000/local-games/TU_ID/status
```

## Problemas conocidos al arrancar

| Síntoma | Causa y solución |
|---|---|
| El puerto 8080 está ocupado | Puede quedar un contenedor de Adminer con la configuración antigua. Ejecutar `docker compose up -d` para que pase al 8091 |
| La página dice `The game service is not available`, o lo mismo con `player`, `register`, `login` o `match` | Ese servicio está arrancando o parado. Ver qué dice con `docker compose logs game-service` |
| La página dice `404 Not Found` o `405 Not Allowed` al entrar | NGINX sigue con la configuración antigua. Ejecutar `docker compose restart nginx` |
| Al registrarse o entrar, la página se recarga o sale `405 Not Allowed`, y no llega al tablero | El navegador guarda un JavaScript antiguo. Pulsar `F12`, clic derecho en recargar y elegir vaciar caché y volver a cargar |
| La página dice `The player service is not available` al registrarse o guardar el perfil | player-service está parado. No se ha guardado nada |
| `Communications link failure` | MySQL no está encendido. Primero Docker, después el servicio |
| `Server Error` tras reiniciar Docker | Los servicios abren una sola conexión con MySQL al arrancar. Ejecutar `docker compose restart` |
| He cambiado el código y no se nota | El contenedor lleva el código anterior. Ejecutar `docker compose up -d --build` |
| `docker compose down -v` no vacía la base de datos | Los datos están en la carpeta `db/mysql` del proyecto. Hay que borrar las filas en Adminer, o esa carpeta con Docker parado |
