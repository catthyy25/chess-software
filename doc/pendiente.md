# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md).

## Por dónde seguir

**Siguiente tarea: el espectador** (apartado 4).

**Lo que queda, en orden:**

1. Espectador: que pueda ver partidas, sin crear ni jugar.
2. backend: decidir qué hace, ahora que NGINX ya reparte las peticiones.
3. Entrega: UML en PDF y README del proyecto.

**Para encenderlo todo:** está en [arquitectura.md](arquitectura.md#cómo-arrancar).

**Preguntas para el profesor:**

- ¿login-service y auth-service son lo mismo? Aquí se ha decidido que sí, y solo existe login-service.
- ¿Hay que conservar `LdapSessionHandler`? Es suyo y no se usa.

## 1. register-service

Terminado.

Mejora opcional: SHA-256 sin sal es débil para contraseñas. Lo habitual es BCrypt, y habría que cambiar el hash a la vez en register-service y en login-service. Con BCrypt, además, login-service tendría que comprobar la contraseña en Java y no en la consulta SQL.

## 2. MySQL en los demás servicios

Terminado: los cinco servicios guardan en MySQL.

## 3. match-service

Terminado: salas con código, partida con un amigo, páginas, resultado e historial.

Mejora opcional: si dos personas se unen a la misma sala en el mismo instante, la segunda podría quitarle el sitio a la primera.

## 4. backend y frontend

- [ ] backend: unir los servicios por HTTP, con `HttpClient` como en la [kata 3](videos-clase.md#kata-3-http-json-y-dto).
- [ ] El espectador solo puede ver partidas, sin botones para crear ni jugar.

## 5. Entrega

- [ ] Jugar desde dos ordenadores. Ahora NGINX solo acepta el propio ordenador, y el botón de copiar el código necesita `localhost` o HTTPS.
- [ ] Añadir a `frontend/nginx.conf` las rutas que falten.
- [x] Un contenedor de Docker por servicio.
- [ ] Diagrama de clases UML en PDF, enlazado desde el README del proyecto, que tampoco existe todavía.

## Ideas si sobra tiempo

- Sesión con token. Sin ella, quien sepa programar y tenga el código de una sala podría mover por otra persona. Se decidió no hacerla: el juego funciona igual.
- Chat o emojis entre jugadores.
- Jugar contra la máquina.
- Recuperar la contraseña olvidada. Necesita enviar correos y enlaces que caduquen.
- Subir una foto como avatar.
- Tablas por repetición o por 50 movimientos.
