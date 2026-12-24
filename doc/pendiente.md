# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md).

## 1. Terminar register-service

- [ ] Acortar `SqlUserStore` juntando los `try/catch` repetidos.
- [ ] Asociar un jugador a quien se registre como `Player`. Ahora `playerId` es opcional y no se comprueba.
- [ ] Darse de baja. El enunciado pide borrar el usuario pero conservar su jugador, para el histórico.
- [ ] Tests de `UserValidator`. Los del registro ya están.
- [ ] Quitar `sqlite-jdbc` del `pom.xml`, que no se usa.

Mejora opcional: SHA-256 sin sal es débil para contraseñas. Lo habitual es BCrypt, y habría que cambiar el hash a la vez en register-service y en login-service. Con BCrypt, además, login-service tendría que comprobar la contraseña en Java y no en la consulta SQL.

## 2. MySQL en los demás servicios

Se hace como en la [kata 6](videos-clase.md#kata-6-bases-de-datos).

- [ ] game-service: `MySqlGameStore` existe, pero está vacío.
- [ ] player-service: crear su store de MySQL.
- [ ] Cambiar el store en cada `Main`.

## 3. match-service

- [ ] Decidir qué guarda: jugadores, resultado, duración y movimientos.
- [ ] Crear una partida entre dos jugadores y asignar colores.
- [ ] Histórico de partidas de un jugador.
- [ ] Avisar del final de la partida.

## 4. backend y frontend

- [ ] backend: unir los servicios por HTTP, con `HttpClient` como en la [kata 3](videos-clase.md#kata-3-http-json-y-dto).
- [ ] frontend: pantallas de registro, login e invitado. El tablero ya está.
- [ ] El espectador solo puede ver partidas, sin botones para crear ni jugar.

## 5. Entrega

- [ ] Añadir a `frontend/nginx.conf` las rutas de los demás servicios, como en la [kata 5](videos-clase.md#kata-5-nginx-consul-y-docker). Ahora solo reparte `/games`.
- [ ] Un contenedor de Docker por servicio.
- [ ] Diagrama de clases UML en PDF, enlazado desde el README del proyecto, que tampoco existe todavía.

## Ideas si sobra tiempo

- Casillas válidas de una pieza: `GET /games/{id}/valid-squares?from=e2`.
- Elegir los colores del tablero.
- Chat o emojis entre jugadores.
- Jugar contra la máquina.
- Tablas por repetición, por 50 movimientos o por material insuficiente.
