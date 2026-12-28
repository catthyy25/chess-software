# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md).

## Por dónde seguir mañana

**Siguiente tarea: parte 4 de match-service**, guardar el resultado y enseñar el historial.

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

Se hace en cuatro partes, con un commit cada una:

- [x] Parte 1: crear la sala y unirse con un código, con los colores asignados.
- [x] Parte 2: mover cada persona con su color y en su turno, y rendirse con su color, no con el del turno.
- [x] Parte 3: páginas. Pantalla `Play` después de entrar, configuración de la sala, código, espera (también cancelar la sala) y tablero girado para las negras. La página pregunta cada segundo si hay algo nuevo. Cada persona elige los colores de su tablero: violeta, verde o madera. Hace falta la ruta `/matches` en NGINX.
- [ ] Parte 4: guardar el resultado y enseñar el historial de un jugador. Falta decidir si se guardan también la duración y los movimientos.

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
