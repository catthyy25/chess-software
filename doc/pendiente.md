# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md).

## Por dónde seguir mañana

**Siguiente tarea: las pantallas de registro y login en la página.** Antes de escribir código, enseñar la propuesta y esperar el visto bueno.

- [ ] Añadir a `frontend/nginx.conf` las rutas `/users` (8082) y `/login` (8083). Hay un ejemplo en la [kata 5](videos-clase.md#kata-5-nginx-consul-y-docker).
- [ ] Pantalla de registro, con `POST /users`.
- [ ] Pantalla de login, con `POST /login`.
- [ ] Después, recordar quién ha entrado. Ahora login-service devuelve el usuario, pero no guarda la sesión.

**Para encenderlo todo:**

1. Abrir Docker Desktop y ejecutar `docker compose up -d` en la raíz del proyecto. Enciende MySQL, Adminer y NGINX.
2. En IntelliJ, arrancar el `Main` de game-service. Con eso ya se puede jugar.
3. Para registro y login, arrancar también el `Main` de register-service y luego el de login-service. Los dos necesitan `MYSQL_USER` y `MYSQL_PASSWORD` en su configuración de ejecución.
4. Abrir `http://localhost:8000`. Si la página sale antigua, recargar con `Ctrl+F5`.

**Preguntas para el profesor:**

- ¿login-service y auth-service son lo mismo? Aquí se ha decidido que sí, y solo existe login-service.
- ¿Hay que conservar `LdapSessionHandler`? Es suyo y no se usa.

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
- [ ] frontend: entrar como invitado, con `POST /players/guest`. Registro y login están arriba, en la siguiente tarea.
- [ ] El espectador solo puede ver partidas, sin botones para crear ni jugar.

## 5. Entrega

- [ ] Añadir a `frontend/nginx.conf` las rutas que falten, como `/players`.
- [ ] Un contenedor de Docker por servicio.
- [ ] Diagrama de clases UML en PDF, enlazado desde el README del proyecto, que tampoco existe todavía.

## Ideas si sobra tiempo

- Marcar en el tablero los movimientos posibles de una pieza. Haría falta una ruta nueva en game-service, como `GET /games/{id}/valid-squares?from=e2`.
- Que cada usuario elija los colores del tablero.
- Chat o emojis entre jugadores.
- Jugar contra la máquina.
- Tablas por repetición, por 50 movimientos o por material insuficiente.
