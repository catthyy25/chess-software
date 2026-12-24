# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md).

## 1. Arreglos rápidos

- [ ] **Adminer:** cambiar su puerto a `"8090:8080"` en `docker-compose.yaml`, porque choca con game-service.
- [ ] **`EnPassantTest`:** se escribió, pero no está en el proyecto. Copiarlo a `game-service/src/test/java/tests`.

## 2. Terminar register-service

- [ ] Acortar `SqlUserStore` juntando los `try/catch` repetidos.
- [ ] Login con `POST /login`. El enunciado pide entrar con el usuario **o el correo**, más la contraseña.
- [ ] Impedir que se repita el email. Ahora solo se comprueba el nombre de usuario, y hace falta para entrar con el correo.
- [ ] No devolver la contraseña. `GET /users/{id}` y `POST /users` incluyen el hash en el JSON. Se arregla con un DTO de respuesta, como en la [kata 3](videos-clase.md#kata-3-http-json-y-dto).
- [ ] Recibir los datos del registro en el cuerpo de la petición. Ahora la contraseña va en la URL.
- [ ] Asociar un jugador a quien se registre como `Player`. Ahora `playerId` es opcional y no se comprueba.
- [ ] Darse de baja. El enunciado pide borrar el usuario pero conservar su jugador, para el histórico.
- [ ] Tests de `UserValidator`, del registro y del login.
- [ ] Quitar `sqlite-jdbc` del `pom.xml`, que no se usa.
- [ ] Borrar login-service, si se confirma que el login va aquí.

Mejora opcional: SHA-256 sin sal es débil para contraseñas. Lo habitual es BCrypt, y solo habría que cambiar el adaptador de `PasswordHasher`.

## 3. MySQL en los demás servicios

Se hace como en la [kata 6](videos-clase.md#kata-6-bases-de-datos).

- [ ] game-service: `MySqlGameStore` existe, pero está vacío.
- [ ] player-service: crear su store de MySQL.
- [ ] Cambiar el store en cada `Main`.

## 4. match-service

- [ ] Decidir qué guarda: jugadores, resultado, duración y movimientos.
- [ ] Crear una partida entre dos jugadores y asignar colores.
- [ ] Histórico de partidas de un jugador.
- [ ] Avisar del final de la partida.

## 5. backend y frontend

- [ ] backend: unir los servicios por HTTP, con `HttpClient` como en la [kata 3](videos-clase.md#kata-3-http-json-y-dto).
- [ ] frontend con HTML, CSS y JavaScript: tablero, registro, login e invitado.
- [ ] El espectador solo puede ver partidas, sin botones para crear ni jugar.

## 6. Entrega

- [ ] NGINX delante de los servicios, sin Consul, como en la [kata 5](videos-clase.md#kata-5-nginx-consul-y-docker). Hay que elegirle un puerto libre.
- [ ] Un contenedor de Docker por servicio.
- [ ] Diagrama de clases UML en PDF, enlazado desde el README del proyecto, que tampoco existe todavía.

## Preguntas para el profesor

- Su esquema incluía auth-service. ¿Vale que el login esté dentro de register-service?

## Ideas si sobra tiempo

- Casillas válidas de una pieza: `GET /games/{id}/valid-squares?from=e2`.
- Elegir los colores del tablero.
- Chat o emojis entre jugadores.
- Jugar contra la máquina.
- Tablas por repetición, por 50 movimientos o por material insuficiente.
