# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md).

## Por dónde seguir

**Siguiente tarea: ordenar el frontend en hexagonal ligera.**

**Lo que pide el enunciado y aún falta, en orden:**

1. Frontend hexagonal ligera: interfaz, casos de uso, puerto de servicio y adaptador HTTP, con un doble de prueba. Cuenta en el 25 % de arquitectura.
2. README en la raíz: objetivo, ejecución, los dos niveles de arquitectura, rutas, modelo de datos, idea propia, límites, verificación y capturas del tablero, de una sala y del historial.
3. Un `.env.example` sin contraseñas, para que el profesor pueda arrancarlo.
4. Prueba final desde una copia limpia, y otra reiniciando los servicios para ver que las partidas siguen.
5. Repositorio público, con la versión final en la rama principal. Ahora `master` solo tiene el primer commit y todo está en `develop`.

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

- [x] El espectador solo puede ver partidas, sin botones para crear ni jugar.
- [x] El backend que pide el enunciado son los cinco servicios juntos. Se quita el módulo `backend`, que estaba vacío.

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
