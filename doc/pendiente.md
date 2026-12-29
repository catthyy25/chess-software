# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md).

## Por dónde seguir

**Siguiente tarea: el README del proyecto.** El juego está terminado. Queda la entrega.

**Lo que falta, en orden:**

1. [ ] README en la raíz (15 % de la nota). El enunciado pide estos apartados:
   - objetivo, dependencias y versión de Java;
   - cómo ejecutarlo, con los puertos, la base de datos y el `.env.example`;
   - arquitectura de sistemas, con un diagrama simple: frontend, servicios, MySQL y rutas;
   - arquitectura hexagonal de los servicios y del frontend, con carpetas y clases concretas;
   - rutas y modelo de datos: usuarios, salas, partidas y movimientos;
   - cómo se conectan dos personas: la sala con código;
   - idea propia y por qué encaja: modo espectador, y si se quiere el foco sobre el rey;
   - capturas del tablero, de una sala y del historial;
   - verificación: los tests, una petición inválida con su respuesta y un adaptador cambiado por un doble;
   - límites conocidos. Están repartidos en [estado.md](estado.md).
2. [ ] Pasar `develop` a `master`, que es la rama principal y solo tiene el primer commit.
3. [ ] Comprobar en GitHub que el repositorio es público.
4. [ ] Última prueba clonando el repositorio ya publicado.
5. [ ] Repaso para defenderlo en clase, con [temario.md](temario.md).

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

- [x] Un contenedor de Docker por servicio.
- [x] Frontend hexagonal ligera, con tests.
- [x] `.env.example`, sin contraseñas de verdad. Probado en una copia limpia: arranca, y las partidas siguen después de apagar y encender.
- [ ] README, rama principal y repositorio público, como dice arriba.

Opcional, porque el enunciado no lo pide:

- Diagrama de clases UML en PDF. Preguntar al profesor si lo quiere.
- Jugar desde dos ordenadores. Ahora NGINX solo acepta el propio ordenador, y el botón de copiar el código necesita `localhost` o HTTPS. El enunciado acepta simular dos usuarios.

## Ideas si sobra tiempo

- Sesión con token. Se decidió no hacerla: las partidas ya se protegen con una llave por asiento, y el perfil con la contraseña.
- Temporizador por jugador. El tiempo tendría que llevarlo el servidor, y haría falta perder por tiempo.
- Chat o emojis entre jugadores.
- Jugar contra la máquina.
- Recuperar la contraseña olvidada. Necesita enviar correos y enlaces que caduquen.
- Subir una foto como avatar.
- Tablas por repetición o por 50 movimientos.
