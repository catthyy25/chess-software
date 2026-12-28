# Los vídeos de las katas aplicados al ajedrez

Resumen de las 6 katas de Ingeniería del Software II del canal [@cathaysamoreno25](https://www.youtube.com/@cathaysamoreno25), con lo que sirve para este proyecto. Los minutos enlazan al momento del vídeo.

## Qué kata mirar según la tarea

| Si vas a... | Kata |
|---|---|
| Guardar partidas o jugadores en MySQL | [6](#kata-6-bases-de-datos) |
| Poner NGINX o réplicas en Docker | [5](#kata-5-nginx-consul-y-docker) |
| Crear una ruta o una operación nueva | [4](#kata-4-servidor-con-javalin) |
| Llamar de un servicio a otro, o decidir qué JSON se devuelve | [3](#kata-3-http-json-y-dto) |
| Leer o escribir ficheros | [2](#kata-2-ficheros-y-codificación) |
| Usar ramas, `record` o constantes | [1](#kata-1-maven-git-y-refactorización) |

## Kata 6: bases de datos

[Vídeo](https://www.youtube.com/watch?v=4TsOA7whoWc)

| Idea | Minuto | En el ajedrez |
|---|---|---|
| La aplicación usa `java.sql` y no depende de un motor concreto | [0:00](https://www.youtube.com/watch?v=4TsOA7whoWc&t=0s) | Hecho en register-service |
| `PreparedStatement` con `?` evita la inyección SQL | [1:20](https://www.youtube.com/watch?v=4TsOA7whoWc&t=80s) | Hecho en `SqlRunner` |
| El puerto dice qué se necesita (`PersonStore`) y no cómo se hace | [2:14](https://www.youtube.com/watch?v=4TsOA7whoWc&t=134s) | `GameStore`, `PlayerStore` y `UserStore` |
| El adaptador recibe la conexión y un `SqlDialect`, que tiene las sentencias de cada motor | [2:33](https://www.youtube.com/watch?v=4TsOA7whoWc&t=153s) | `SqlRunner` recibe la conexión y `SqlUserStore` el `MySqlDialect` |
| `ResultSet` no sale del adaptador | [3:05](https://www.youtube.com/watch?v=4TsOA7whoWc&t=185s) | Se cumple |
| Con `setAutoCommit(false)`, nada se guarda hasta hacer `commit()` | [3:21](https://www.youtube.com/watch?v=4TsOA7whoWc&t=201s) | No se usa: `SqlRunner` deja el guardado automático |
| MySQL y Adminer se arrancan con Docker Compose | [4:32](https://www.youtube.com/watch?v=4TsOA7whoWc&t=272s) | Hecho en `docker-compose.yaml` |
| Migrar es leer de un store y escribir en otro | [5:49](https://www.youtube.com/watch?v=4TsOA7whoWc&t=349s) | Serviría para pasar a MySQL las partidas que están en ficheros |

**Receta para game-service y player-service:** crear `SqlGameStore` con su `SqlDialect` dentro, crear `MySqlDialect` y cambiar el store en `Main`. Las operaciones no se tocan.

**Diferencias con la kata:** su puerto guarda objetos (`store(Person)`), y los nuestros guardan texto (`save(id, String)`). Además, el suyo es `Closeable` y cierra la conexión; el nuestro la deja abierta mientras el servicio funciona.

## Kata 5: NGINX, Consul y Docker

[Vídeo](https://www.youtube.com/watch?v=uTXxrna7Lgk)

NGINX es la única entrada y reparte las peticiones entre las réplicas. Consul sabe qué réplicas están vivas.

| Idea | Minuto | En el ajedrez |
|---|---|---|
| NGINX reparte las peticiones por turnos | [0:13](https://www.youtube.com/watch?v=uTXxrna7Lgk&t=13s) | NGINX ya se usa, con una sola copia de game-service |
| Cada servicio se registra en Consul al arrancar | [0:29](https://www.youtube.com/watch?v=uTXxrna7Lgk&t=29s) | No se usa |
| Consul pregunta cada cierto tiempo si el servicio sigue vivo | [0:36](https://www.youtube.com/watch?v=uTXxrna7Lgk&t=36s) | No se usa |
| Un `upstream` por servicio y un `location` por ruta; lo demás, 404 | [1:14](https://www.youtube.com/watch?v=uTXxrna7Lgk&t=74s) | Hecho para `/games`, `/players/guest`, `/users` y `/login` en `frontend/nginx.conf`. Lo demás es la página |
| La cabecera `X-Node` dice qué réplica ha contestado | [2:03](https://www.youtube.com/watch?v=uTXxrna7Lgk&t=123s) | Solo hace falta si hay réplicas |
| Desde Docker, tu ordenador es `host.docker.internal` y no `localhost` | [2:12](https://www.youtube.com/watch?v=uTXxrna7Lgk&t=132s) | Se usa en `frontend/nginx.conf` |
| `CompletableFuture` hace peticiones sin bloquear el programa | [3:31](https://www.youtube.com/watch?v=uTXxrna7Lgk&t=211s) | Opcional en backend |

**Decisión:** aquí se usa NGINX, pero no Consul. En vez de preguntar a Consul, NGINX lleva escrita la dirección de cada servicio.

La configuración de la kata, adaptada a los cuatro servicios. La que se usa de verdad es `frontend/nginx.conf`: en `location /` entrega la página en vez de un 404, y usa `location =` para dejar pasar solo `/players/guest`, `/users` y `/login` exactos.

```nginx
upstream game {
    server host.docker.internal:8080;
}

upstream player {
    server host.docker.internal:8081;
}

upstream register {
    server host.docker.internal:8082;
}

upstream login {
    server host.docker.internal:8083;
}

server {
    listen 80;

    location /games {
        proxy_pass http://game;
    }

    location /players {
        proxy_pass http://player;
    }

    location /users {
        proxy_pass http://register;
    }

    location /login {
        proxy_pass http://login;
    }

    location / {
        return 404;
    }
}
```

`proxy_pass` no lleva barra final, así que la ruta llega entera al servicio: `/games/123` sigue siendo `/games/123`. En la kata sí la lleva, porque allí se quita el prefijo `/api/v1/fibonacci/`.

**Para añadir otro servicio:** un `upstream` con su puerto y un `location` con su ruta.

**Para añadir una réplica:** otra línea `server` en su `upstream`. Es lo que haría Consul automáticamente; sin él, se escribe a mano.

A tener en cuenta:

- NGINX usa el puerto 8000. El 8080 de la kata ya lo usa game-service, y el 8091, Adminer.
- `host.docker.internal` vale mientras los servicios se arranquen desde IntelliJ. Cuando cada uno tenga su contenedor, se cambia por el nombre del contenedor en Docker Compose.
- Para tener dos réplicas hay que poder cambiar el puerto, que está fijo en cada `Main`. Además, conviene pasar antes a MySQL: con los datos en ficheros, dos réplicas en contenedores distintos no verían las mismas partidas.

## Kata 4: servidor con Javalin

[Vídeo](https://www.youtube.com/watch?v=HaR-HHDu0BY)

| Idea | Minuto | En el ajedrez |
|---|---|---|
| A una librería la llamas tú; un framework te llama a ti | [0:12](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=12s) | Gson es librería y Javalin es framework |
| NGINX está en la red pública y los servicios en una red privada | [0:36](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=36s) | Falta; va con la kata 5 |
| Parámetros en la ruta (`/hola/{name}`) y en la consulta (`?n=10`) | [1:58](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=118s) | `JavalinContextInput` lee los dos en player-service. En register-service lee la ruta y el cuerpo. En login-service, `WebLoginDialog` lee el cuerpo |
| Lo que depende de algo externo es "sucio" y va en `infrastructure` | [3:37](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=217s) | Se cumple, salvo `@NotNull` en `Game` |
| Un caso de uso recibe un `Input` y devuelve un `Output` | [4:02](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=242s) | `UseCase`, `JavalinContextInput` y `Response` |
| El caso de uso recibe el serializador por el constructor y no conoce Gson | [5:40](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=340s) | `CreatePlayerOperation` recibe `PlayerSerializer` |

**Receta para una ruta nueva:** crear la operación, definir en `ports` lo que necesite de fuera, implementarlo en `adapters` y añadir una línea en `Main`.

## Kata 3: HTTP, JSON y DTO

[Vídeo](https://www.youtube.com/watch?v=lgV18mw8RtE)

| Idea | Minuto | En el ajedrez |
|---|---|---|
| Los datos pequeños van en la cabecera y los grandes en el cuerpo | [0:35](https://www.youtube.com/watch?v=lgV18mw8RtE&t=35s) | Hecho en register-service: el registro va en el cuerpo |
| Los códigos 4xx son errores del cliente y los 5xx del servidor | [0:44](https://www.youtube.com/watch?v=lgV18mw8RtE&t=44s) | Se usan 400, 401, 404 y 409 |
| `HttpClient`, del propio Java, hace peticiones a otro servicio | [1:37](https://www.youtube.com/watch?v=lgV18mw8RtE&t=97s) | Hecho: `HttpPlayerGateway` en register-service. También lo necesitarán backend y match-service |
| Un DTO copia el formato del JSON y se queda en `adapters` | [3:20](https://www.youtube.com/watch?v=lgV18mw8RtE&t=200s) | Hecho: `UserResponse` en register-service |
| El modelo propio solo tiene lo que la aplicación necesita | [4:18](https://www.youtube.com/watch?v=lgV18mw8RtE&t=258s) | `Player` y `User` |

**Dónde ayuda el DTO:** `User` tiene el hash de la contraseña y se guarda entero. Para responder se convierte antes en `UserResponse`, que no tiene ese campo.

## Kata 2: ficheros y codificación

[Vídeo](https://www.youtube.com/watch?v=hBOb1vX-ogk)

| Idea | Minuto | En el ajedrez |
|---|---|---|
| Hay que leer un texto con la misma codificación con la que se guardó | [1:11](https://www.youtube.com/watch?v=hBOb1vX-ogk&t=71s) | Java usa UTF-8 si no se indica otra |
| `Stream` para bytes y `Reader` para caracteres | [2:12](https://www.youtube.com/watch?v=hBOb1vX-ogk&t=132s) | `Files.readAllBytes` en los stores de ficheros |
| `try` con recursos los cierra solos | [3:05](https://www.youtube.com/watch?v=hBOb1vX-ogk&t=185s) | `SqlRunner`, con el `PreparedStatement` |
| Programar con interfaces y métodos muy cortos | [6:39](https://www.youtube.com/watch?v=hBOb1vX-ogk&t=399s) | Normas de [temario.md](temario.md) |

## Kata 1: Maven, Git y refactorización

[Vídeo](https://www.youtube.com/watch?v=PQPhtOAE2AQ)

| Idea | Minuto | En el ajedrez |
|---|---|---|
| Se trabaja en `develop` y se fusiona en `master` al terminar | [0:58](https://www.youtube.com/watch?v=PQPhtOAE2AQ&t=58s) | Se trabaja en `develop` |
| Un commit por cada paso | [1:27](https://www.youtube.com/watch?v=PQPhtOAE2AQ&t=87s) | Decisión de [estado.md](estado.md) |
| Los números mágicos se convierten en constantes | [3:12](https://www.youtube.com/watch?v=PQPhtOAE2AQ&t=192s) | Mejorable: el 9 y el 3 de `toFile` en los stores de ficheros |
| Una clase que solo tiene datos se convierte en `record` | [4:12](https://www.youtube.com/watch?v=PQPhtOAE2AQ&t=252s) | `Player`, `User`, `Move`... |

## De dónde sale

Se han leído las transcripciones completas, que YouTube genera automáticamente, y se ha mirado en pantalla parte del código de las katas 5 y 6. En las katas 1 a 4 no se ha comprobado el código que aparece en pantalla.

Otros vídeos del canal no son de la asignatura y no se han usado: "StudyHub", de Programación Web y Móvil, "Network Security" y un Short de 2022.
