# Estado del proyecto

Revisado el 29 de diciembre de 2026.

## Resumen

| Servicio | Puerto | Estado | Guarda en | Tests |
|---|---|---|---|---|
| game-service | 8080 | Se puede jugar una partida | MySQL, la misma base de datos que register-service | 91 |
| player-service | 8081 | Hecho | MySQL, la misma base de datos que register-service | 11 |
| register-service | 8082 | Hecho: registro, perfil y baja | MySQL | 39 |
| login-service | 8083 | Login hecho | MySQL, la misma base de datos que register-service | 8 |
| match-service | 8084 | Terminado: jugar con un amigo, resultado e historial | MySQL, la misma base de datos que register-service | 54 |
| frontend | 8000, con NGINX | Hecho: portada, registro, login, perfil, invitado, salas, tablero, historial, repetición y espectador | | 28 |

Pasan los 203 tests de Java y los 28 del frontend.

## Qué hay hecho

### game-service

- **Modelo:** `Board`, `InitialBoard` (dónde empieza cada pieza), `Square`, `File`, `Rank`, `Piece`, `Color`, `Move`, `Position`, `State`, `CastlingRight` y `Game`.
- **Reglas:** una clase por pieza, más enroque, captura al paso y coronación eligiendo pieza. El detalle está en [reglas-del-juego.md](reglas-del-juego.md).
- **Final de partida:** jaque, jaque mate, ahogado, tablas por falta de piezas y rendición. Lo decide `StatusDetector`, y una partida terminada no admite más movimientos.
- **Movimientos posibles:** `GET /games/{id}/moves` devuelve todos los movimientos legales de quien tiene el turno. Los busca `LegalMoveDetector`, que también usan el mate y el ahogado.
- **Color opcional:** mover y rendirse aceptan `?color=White`. Si llega, solo mueve quien tiene el turno, y se rinde ese color. Sin él, se usa el del turno, como en el modo de un solo ordenador.
- **Guardado automático:** `Game` avisa a sus observadores en cada movimiento y `GameSaver` guarda la partida.
- **MySQL:** `SqlGameStore` guarda cada partida en la tabla `games` si es con un amigo, o en `local_games` si es de dos personas en la misma pantalla. Las crea al arrancar.
- **Formato:** las partidas se guardan en FEN, una línea por posición. Si alguien se rinde, se añade una última línea: `0-1` si ganan negras o `1-0` si ganan blancas.

### player-service

- Crear, consultar y modificar jugadores (nombre, avatar y email).
- Crear invitados con el nombre `Invitado-xxxx`, avatar por defecto y sin email.
- `SqlPlayerStore` los guarda en la tabla `players`, que crea al arrancar.
- Al modificar, solo cambian el nombre y el avatar, y lo que llega vacío no borra lo anterior.

### register-service

- Registro con nombre, edad, email, usuario, contraseña y tipo (`Player` o `Spectator`).
- Al registrarse se crea también su jugador en player-service, tanto para `Player` como para `Spectator`. Lo pide `HttpPlayerGateway`, y si player-service está apagado responde 503 y no guarda nada.
- `PUT /users/{id}` cambia el nombre, el usuario, el email y el avatar. Pide la contraseña, porque todavía no hay sesión segura.
- `DELETE /users/{id}` borra la cuenta, con la contraseña. El jugador se conserva para el historial, con el nombre `Deleted player` y el avatar por defecto. Si player-service está apagado, no se borra nada.
- Las cuentas anteriores a los perfiles reciben su jugador la primera vez que guardan el perfil.
- Validaciones en `UserValidator`. Si el nombre de usuario o el email ya existen, responde 409. El email se compara sin distinguir mayúsculas.
- Los datos llegan en el cuerpo de la petición, en JSON. Los lee `JsonBodyReader`.
- La contraseña se guarda con hash SHA-256.
- Las respuestas no incluyen el hash: `JsonUserResponseSerializer` convierte el `User` en un `UserResponse`, que no tiene ese campo.
- La tabla `users` de MySQL la crea `SqlUserStore` al arrancar. `SqlRunner` ejecuta el SQL y trata sus errores.

### login-service

- Parte del código que hizo el profesor en clase. Conserva sus carpetas (`application` en vez de `architecture`) y sus nombres: `LoginUseCase`, `LoginDialog`, `SessionHandler` y `ErrorDialog`.
- Se entra con el usuario o el email, sin distinguir mayúsculas, más la contraseña. Lo comprueba `MySqlSessionHandler`, que solo lee la tabla `users`.
- Si falla el usuario o la contraseña, responde el mismo 401, para no revelar qué cuentas existen.
- No mantiene la sesión iniciada: devuelve los datos del usuario, sin token ni cookie.
- Su `User` no tiene contraseña, así que no se puede devolver por error.
- `Sha256PasswordHasher` está repetido en register-service. Si se cambia el hash en uno, hay que cambiarlo en el otro o nadie podrá entrar.
- `LdapSessionHandler` es del profesor y no se usa: nunca encuentra al usuario.

### match-service

- `POST /matches` crea una sala y devuelve un código de 6 cifras. Quien la crea elige `White`, `Black` o `Random`.
- `CodeGenerator` sortea el código y no repite ninguno que ya se haya usado. `ColorChooser` comprueba el color o lo sortea.
- `POST /matches/{code}/players` une a la segunda persona, que recibe el otro color. Entonces `HttpGameGateway` pide la partida a game-service y la sala guarda su id.
- Quien crea la sala y quien se une reciben una llave secreta, que `SeatKeys` crea y comprueba. Para mover, rendirse o cancelar hay que enviarla: saber el id de otra persona no basta. Están en la tabla `seat_keys`, y consultar la sala no las enseña.
- `PUT /matches/{code}/presence` avisa de que alguien sigue en la partida, y responde si el rival también está. `PresenceMonitor` lo da por desconectado tras 15 segundos sin noticias. Se guarda en memoria, porque solo importa en ese momento.
- Solo caben dos personas, y nadie puede unirse a su propia sala: responde 409.
- Si game-service está apagado responde 503, y la sala sigue abierta.
- `PlayMatchOperation` comprueba que quien juega está en la sala y que ya han entrado las dos personas. Después ejecuta una `MatchAction`: `MoveAction` o `ResignAction`.
- match-service le dice a game-service el color de quien mueve, y game-service comprueba el turno y las reglas.
- `DELETE /matches/{code}` cancela la sala. Solo puede quien la creó, y solo mientras espera.
- Cuando una jugada acaba la partida, `ResultRecorder` guarda quién ganó, cómo acabó y la fecha. Con jaque mate gana quien mueve, al rendirse gana la otra persona y en las tablas no gana nadie.
- El resultado va dentro del JSON de la sala, así que la tabla no cambia. Las partidas acabadas antes de esto no tienen resultado y no salen en el historial.
- `GET /matches?playerId=...` devuelve las últimas 20 partidas acabadas de una persona, la más nueva primero.
- Si game-service se apaga justo después de la última jugada, ese resultado no se guarda.
- La tabla `matches` la crea `SqlMatchStore` al arrancar.
- Si dos personas se unen en el mismo instante, podría quedarse la última. Está sin resolver.
- No comprueba que el jugador exista en player-service.

### Contenedores

- `docker compose up -d --build` enciende todo: MySQL, Adminer, los cinco servicios y NGINX.
- Los cinco servicios usan el mismo `Dockerfile`. Cambia el argumento `SERVICE`, que dice qué módulo va dentro.
- Todos dependen de MySQL y esperan a que esté listo (`service_healthy`). Además, register-service espera a player-service y match-service a game-service.
- La dirección de MySQL y de los otros servicios llega en `MYSQL_HOST`, `PLAYER_HOST` y `GAME_HOST`. Sin ellas se usa `localhost`.

### frontend

- Al abrir `http://localhost:8000` sale la portada, con tres opciones: registrarse, entrar o jugar como invitado.
- `register.html` y `login.html` piden los datos y enseñan el error del servicio. Si todo va bien, se entra directamente a `play.html`, también después de registrarse.
- Los formularios llevan `method="post"`: si falla el JavaScript, la contraseña no acaba en la dirección de la página.
- NGINX envía `Cache-Control: no-cache` con la página, para que el navegador pregunte siempre si hay una versión nueva.
- El invitado no escribe nada: player-service le crea el nombre.
- `play.html` deja jugar con un amigo, unirse con un código, jugar dos personas en la misma pantalla (`Two players, one screen`) o mirar una partida. Sale después de entrar, también para el invitado.
- `room.html` configura la sala: piezas (blancas, negras o al azar) y colores del tablero (violeta, verde o madera).
- `waiting.html` enseña el código, con botones para copiarlo y para cancelar la sala. Pregunta cada segundo si ha entrado alguien, y entonces abre la partida.
- `join.html` busca la sala al escribir el código y enseña quién espera y qué color toca.
- Los colores del tablero son de cada persona: se guardan en su navegador, solo en esa pestaña.
- Arriba a la derecha salen el avatar y el usuario. Al pulsarlos se abre `profile.html`, donde se cambian los datos. El invitado no tiene perfil.
- En el perfil, `Delete account` pide la contraseña y avisa de que no se puede deshacer. Después vuelve a la portada.
- El avatar es una de las seis piezas. En player-service se guarda su nombre (`queen`), y cualquier otro valor, como `default.png`, se ve como un peón.
- Los datos de quien entra se guardan en el navegador (`sessionStorage`), solo en esa pestaña y sin la contraseña. Sirven para enseñarlos, no como sesión segura.
- La llave de cada partida se guarda en `localStorage`, que no se borra al cerrar la pestaña. En otro navegador, esa partida solo se puede mirar.
- Sin haber entrado, `game.html` devuelve a la portada. `Leave` borra esos datos y también vuelve a ella.
- Quien se registra como espectador entra en `watch.html`, escribe el código de una sala y mira la partida en directo. No puede crear, unirse ni jugar: esas páginas lo devuelven a `watch.html`. Tampoco tiene historial.
- El límite del espectador está en la página. En una partida ajena, match-service responde 403 si intenta mover, pero no sabe qué tipo de usuario es quien crea una sala.
- Los jugadores y los invitados también pueden mirar, con `Watch a game`. El código sale junto al tablero.
- El tablero está en `game.html`, para los dos modos de jugar. Si la dirección acaba en un código de 6 cifras, es una partida con un amigo; si acaba en un id, es de dos personas en la misma pantalla, donde mueven los dos colores. Se mueve eligiendo la casilla de origen y luego la de destino.
- Enseña el turno, el jaque, los movimientos rechazados, el final de la partida y la lista de movimientos (`e2e4`).
- El título (`ChessGame`) y los colores, en tonos violeta, los eligió catthyy25.
- Con jaque o mate, el tablero se oscurece y un foco ilumina al rey atacado. La casilla elegida también se ilumina. La página no calcula el jaque: se lo dice game-service.
- Al elegir una pieza, las casillas a las que puede ir se ven en dorado, y en rojo si come. En la captura al paso sale dorada, porque la casilla está vacía.
- Al terminar la partida, una ventana dice qué color gana, o `Draw` si son tablas, y deja jugar otra vez o ver el tablero.
- El botón `Resign` sale mientras la partida está en juego. Pregunta antes de rendirse, y pierde el color que tiene el turno.
- En la partida con un amigo se ve quién juega, un borde dorado marca el turno y solo se pueden mover las piezas propias. Con negras, el tablero sale girado.
- Los movimientos del rival aparecen sin recargar: la página pregunta cada segundo a game-service hasta que termina la partida.
- Si una tercera persona abre la dirección de la partida, puede mirarla, pero no mover.
- Al terminar una partida salen cuatro botones para recorrerla: principio, anterior, siguiente y final. `replayOf` usa las posiciones que ya guarda la partida.
- Si el rival se va, sale `Your friend is disconnected`. Si falla el servidor, `Connection lost. Trying again...`, y se quita solo al volver. Los dos avisos están en `watchers.js`. NGINX espera 2 segundos como mucho a un servicio apagado.
- Una pestaña mucho tiempo en segundo plano puede salir como desconectada, porque el navegador frena sus temporizadores.
- `Menu` vuelve a `play.html`.
- El perfil enseña la tarjeta `Your games`: rival, color, resultado, cómo acabó y fecha. Al pulsar una partida se abre su tablero final, y se puede repetir jugada a jugada. El invitado no tiene historial, porque no tiene perfil.
- Al coronar, una ventana pregunta la pieza. Si se cierra sin elegir, el peón no se mueve.
- Las reglas siguen solo en Java. La página solo sabe cuándo preguntar: si un peón va a la fila 1 u 8.
- La partida sigue al recargar, porque su id queda en la dirección.
- NGINX reparte `/games`, `/local-games`, `/players`, `/users`, `/login` y `/matches`. De `/games` y de `/players/{id}` solo deja leer y de `/users/{id}` solo modificar y borrar; lo demás responde 403.
- Está probada a mano en el navegador: las piezas se mueven y capturan, y sale la ventana de coronación. El registro y el login con usuario están probados con MySQL. El perfil, la baja y el login con email están probados con un MySQL de prueba. También las salas, con dos personas a la vez: jaque mate, rendirse, recargar, cancelar y un código que no existe. Los casos de uso tienen 25 tests automáticos, con dobles de prueba.

## Decisiones tomadas

| Decisión | Motivo |
|---|---|
| El frontend también es hexagonal, en ligero | Lo pide el enunciado. Las páginas llaman a casos de uso, y solo `infrastructure/adapters/http` conoce las rutas |
| No hay un módulo `backend` | El backend que pide el enunciado son los cinco servicios juntos. El módulo estaba vacío |
| El login va en login-service, y no hay auth-service | Un servicio crea las cuentas y otro comprueba quién entra. auth-service sería lo mismo con otro nombre |
| login-service y register-service comparten la base de datos | Los dos usan los mismos usuarios. Solo register-service crea la tabla y escribe en ella |
| La carpeta de casos de uso se llama `operations` | Es el nombre que usa el profesor |
| `MoveException` es un `RuntimeException` | Se lanza al validar y se captura en `UpdateGameOperation`, que responde 400 |
| `Board`, `Position`, `State` y `Move` no cambian: cada movimiento crea objetos nuevos | Se puede probar un movimiento sin estropear la partida |
| Las reglas de cada pieza van separadas de las especiales | El enroque y la captura al paso necesitan la `Position` entera; las demás, solo el `Board` |
| A la sala se entra con un código de 6 cifras, no con un enlace | Se puede decir en voz alta y no depende de la dirección de la página. Lo pidió catthyy25 |
| Quien crea la sala elige color, y la otra persona recibe el que queda | Si eligieran las dos, podrían pedir el mismo |
| game-service no sabe quién juega | Solo conoce las reglas. Quién juega y con qué color lo sabe match-service |
| match-service usa la misma base de datos, con su propia tabla | Es la que ya está creada en Docker. Solo match-service lee y escribe en `matches` |
| Usuario y jugador son cosas distintas | Un invitado es jugador sin usuario. Quien se registra tiene los dos, también como espectador: lo pidió catthyy25, para que ambos tengan perfil |
| El perfil se guarda en una sola petición a register-service, que avisa a player-service | La página no tiene que coordinar dos servicios, y la contraseña se comprueba en un solo sitio |
| Al darse de baja, el jugador pasa a llamarse `Deleted player` | El enunciado pide conservarlo para el historial. Sin su nombre se protege su privacidad, y no se confunde con quien use después ese usuario |
| Para guardar el perfil hay que escribir la contraseña | Sin sesión segura, bastaría con saber el id de una cuenta para cambiarla |
| Todo se guarda en MySQL, sin ficheros | Una sola forma de guardar. Además, un contenedor pierde sus ficheros al crearse de nuevo |
| Un solo `Dockerfile` para los cinco servicios | Se construyen igual. Con uno por servicio, estaría repetido cinco veces |
| Solo NGINX, MySQL y Adminer abren puertos al ordenador | Los servicios hablan entre ellos por la red privada de Docker, y se entra solo por NGINX |
| La tabla de usuarios se define solo en `MySqlDialect` | Para no tenerla escrita en dos sitios |
| Adminer se abre en el puerto 8091 | El 8080 es de game-service, y el 8090 lo ocupa otro programa en el ordenador de desarrollo |
| NGINX será la única entrada de las peticiones HTTP, sin Consul | NGINX reparte cada ruta a su servicio. Con pocos servicios y puertos fijos, basta con escribir sus direcciones en la configuración |
| NGINX también sirve la página, en el puerto 8000 | El navegador habla con un solo origen, así que no hay que configurar CORS en cada servicio |
| Las partidas de dos personas en la misma pantalla no salen en el historial | La aplicación no sabe quién es la otra persona, así que no puede decir si se ganó o se perdió |
| Las partidas con un amigo van en `/games` y las de una sola pantalla en `/local-games`, cada una con su tabla | En las primeras hay que comprobar quién mueve, y eso lo hace match-service. Por eso desde el navegador `/games` solo se puede leer. Las operaciones son las mismas |
| Cada asiento tiene una llave secreta, en vez de una sesión con token | Protege las partidas sin tocar las cuentas. Va en su propia tabla para que no salga nunca al consultar la sala |
| Si el rival se desconecta, solo se avisa | Puede haber sido un corte de conexión. La partida queda abierta por si vuelve |
| El historial guarda el resultado, pero no los movimientos | Ya los guarda game-service. Repetirlos sería tener lo mismo en dos sitios |
| La página pregunta cada segundo si hay algo nuevo, sin WebSockets | Es lo más sencillo, y en ajedrez un segundo de espera no se nota |
| Registrarse entra directamente al juego | Acaba de escribir sus datos, y pedirle el login sería repetirlos |
| La portada, el registro, el login y el juego son páginas separadas | Lo pidió catthyy25, en vez de ventanas sobre el tablero |
| Un commit por cada cosa terminada y probada | Se puede volver atrás si algo se rompe |

## Historial

| Fecha | Qué se hizo |
|---|---|
| 31 oct | Primeras clases, interfaces y tests de game-service |
| 17 nov | Paso a arquitectura hexagonal, lectura de FEN y de movimientos |
| 2 y 3 dic | Reglas de todas las piezas, `MoveValidator` y cambio de turno |
| 4 dic | Enroque y pérdida de los derechos de enroque |
| 6 dic | Escritura de FEN, rutas de partidas, coronación, captura al paso, jaque, mate y ahogado. player-service completo |
| 7 dic | Patrón Observer con `GameSaver` |
| 9 dic | register-service con MySQL y Docker. Se elimina auth-service |
| 10 dic | Contraseñas con hash y `UserValidator` |
| 24 dic | Se crea esta documentación y se detectan los dos fallos del enroque |
| 24 dic | Se añade `videos-clase.md` con lo que enseñan las 6 katas |
| 24 dic | Se decide usar NGINX sin Consul |
| 24 dic | Se corrige el enroque: ni con el rey en jaque ni pasando por una casilla atacada |
| 24 dic | Los mensajes de error y las descripciones de los tests pasan a inglés |
| 24 dic | Adminer pasa al puerto 8091 para no chocar con game-service |
| 24 dic | Se añade `EnPassantTest`, con 4 tests de la captura al paso |
| 24 dic | El registro recibe los datos en el cuerpo de la petición, no en la URL |
| 24 dic | register-service deja de devolver el hash de la contraseña y tiene sus primeros 11 tests |
| 24 dic | No se pueden registrar dos usuarios con el mismo email |
| 24 dic | Login con `POST /login` en login-service, con el usuario o el email |
| 24 dic | Página del tablero en `frontend`, servida por NGINX en el puerto 8000, con lista de movimientos y ventana para coronar |
| 25 dic | Portada, páginas de registro y login, y entrada como invitado |
| 25 dic | Foco sobre el rey en jaque y en jaque mate |
| 25 dic | Movimientos posibles marcados en el tablero, con `GET /games/{id}/moves`, y ventana con el ganador |
| 27 dic | Tablas por falta de piezas, con `InsufficientMaterialDetector` |
| 27 dic | Botón para rendirse, con `ResignGameOperation` y `StatusDetector` |
| 27 dic | Jugador al registrarse y página de perfil, con `UpdateUserOperation` y `PlayerGateway` |
| 27 dic | Darse de baja con `DeleteUserOperation`, tests de `UserValidator` y `SqlRunner`. Se quita `sqlite-jdbc` |
| 28 dic | match-service: crear la sala y unirse con un código, con `CreateMatchOperation` y `JoinMatchOperation` |
| 28 dic | match-service: mover y rendirse cada persona con su color, con `PlayMatchOperation` y `MatchAction` |
| 28 dic | Páginas para jugar con un amigo: `play.html`, `room.html`, `waiting.html` y `join.html`. Cancelar la sala con `CancelMatchOperation` |
| 28 dic | match-service: guardar el resultado con `ResultRecorder` y enseñar el historial en el perfil, con `RetrieveHistoryOperation` |
| 29 dic | game-service y player-service guardan en MySQL, con `SqlGameStore` y `SqlPlayerStore`. Se quitan los stores de ficheros. Un contenedor por servicio |
| 29 dic | Modo espectador: `watch.html` para mirar una partida con su código |
| 29 dic | JavaScript en hexagonal ligera, con puertos, casos de uso y 20 tests |
| 29 dic | `.env.example` para arrancar el proyecto en otro ordenador |
| 29 dic | `Game` deja de usar `@NotNull` de JetBrains: el núcleo ya no importa librerías externas. `CLAUDE.md` busca Maven sin ruta fija |
| 29 dic | El botón `Play on this computer` pasa a llamarse `Two players, one screen`, para no confundirlo con jugar contra la máquina |
| 29 dic | Desde el navegador ya no se puede mover en una partida con un amigo sin pasar por match-service. Las de una sola pantalla pasan a `/local-games`. Las antiguas siguen en la tabla `games`, pero su dirección ya no se abre |
| 29 dic | match-service: una llave secreta por asiento, con `SeatKeys` y `KeyStore`. Las partidas con un amigo que estaban a medias ya no se pueden continuar |
| 29 dic | Repetir jugada a jugada una partida terminada, con `replay.js` |
| 29 dic | Avisos cuando el rival se desconecta, con `CheckPresenceOperation` y `PresenceMonitor`, y cuando falla el servidor |
| 29 dic | Los avisos de desconexión salen de `game.js` a `watchers.js`, con 3 tests |
| 29 dic | La colocación inicial de las piezas sale de `Board` a `InitialBoard` |
