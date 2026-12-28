# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md).

## Por dónde seguir mañana

**Siguiente tarea: MySQL en game-service y player-service** (apartado 2). Ahora guardan en ficheros y los otros tres servicios ya usan MySQL. Conviene empezar por game-service, donde `MySqlGameStore` ya existe pero está vacío.

**Lo que queda, en orden:**

1. MySQL en game-service y luego en player-service.
2. Espectador: que pueda ver partidas, sin crear ni jugar.
3. backend: decidir qué hace, ahora que NGINX ya reparte las peticiones.
4. Entrega: un contenedor por servicio, UML en PDF y README del proyecto.

**Para encenderlo todo:**

1. Abrir Docker Desktop y ejecutar `docker compose up -d` en la raíz del proyecto. Enciende MySQL, Adminer y NGINX.
2. En IntelliJ, arrancar el `Main` de game-service. Es el que mueve las piezas.
3. Arrancar el `Main` de player-service. Hace falta para el invitado, el registro y el perfil.
4. Para registro y login, arrancar el `Main` de register-service y luego el de login-service. Los dos necesitan `MYSQL_USER` y `MYSQL_PASSWORD` en su configuración de ejecución.
5. Para jugar con un amigo, arrancar el `Main` de match-service. También necesita `MYSQL_USER` y `MYSQL_PASSWORD`.
6. Abrir `http://localhost:8000`. Si la página sale antigua, pulsar `F12`, hacer clic derecho en recargar y elegir vaciar caché y volver a cargar.

**Preguntas para el profesor:**

- ¿login-service y auth-service son lo mismo? Aquí se ha decidido que sí, y solo existe login-service.
- ¿Hay que conservar `LdapSessionHandler`? Es suyo y no se usa.

## 1. register-service

Terminado.

Mejora opcional: SHA-256 sin sal es débil para contraseñas. Lo habitual es BCrypt, y habría que cambiar el hash a la vez en register-service y en login-service. Con BCrypt, además, login-service tendría que comprobar la contraseña en Java y no en la consulta SQL.

## 2. MySQL en los demás servicios

Se hace como en la [kata 6](videos-clase.md#kata-6-bases-de-datos).

- [ ] game-service: `MySqlGameStore` existe, pero está vacío.
- [ ] player-service: crear su store de MySQL.
- [ ] Cambiar el store en cada `Main`.

## 3. match-service

Terminado: salas con código, partida con un amigo, páginas, resultado e historial.

Mejora opcional: si dos personas se unen a la misma sala en el mismo instante, la segunda podría quitarle el sitio a la primera.

## 4. backend y frontend

- [ ] backend: unir los servicios por HTTP, con `HttpClient` como en la [kata 3](videos-clase.md#kata-3-http-json-y-dto).
- [ ] El espectador solo puede ver partidas, sin botones para crear ni jugar.

## 5. Entrega

- [ ] Jugar desde dos ordenadores. Ahora NGINX solo acepta el propio ordenador, y el botón de copiar el código necesita `localhost` o HTTPS.
- [ ] Añadir a `frontend/nginx.conf` las rutas que falten.
- [ ] Un contenedor de Docker por servicio.
- [ ] Diagrama de clases UML en PDF, enlazado desde el README del proyecto, que tampoco existe todavía.

## Ideas si sobra tiempo

- Sesión con token. Sin ella, quien sepa programar y tenga el código de una sala podría mover por otra persona. Se decidió no hacerla: el juego funciona igual.
- Chat o emojis entre jugadores.
- Jugar contra la máquina.
- Recuperar la contraseña olvidada. Necesita enviar correos y enlaces que caduquen.
- Subir una foto como avatar.
- Tablas por repetición o por 50 movimientos.
