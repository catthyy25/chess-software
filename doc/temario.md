# El temario aplicado al proyecto

Qué pide cada PDF de clase y dónde se ve en el código. Útil para justificar el diseño.

Lo que se explica en los vídeos de las katas (MySQL, NGINX, Consul, Javalin, DTO) está en [videos-clase.md](videos-clase.md).

## Principios

| Concepto | En pocas palabras | En el proyecto |
|---|---|---|
| Responsabilidad única (SRP) | Una clase, una sola razón para cambiar | `UserValidator` valida y `RegisterUserOperation` registra. `SqlRunner` ejecuta SQL y `SqlUserStore` sabe qué guardar de un usuario. `PlayMatchOperation` juega y `ResultRecorder` guarda el resultado. Entre servicios, register-service crea las cuentas y login-service comprueba quién entra |
| Abierto/cerrado (OCP) | Ampliar sin modificar lo que ya funciona | Una operación nueva es una clase nueva y una línea en `Main`. Lo mismo con una `MatchAction` |
| Sustitución de Liskov (LSP) | Cualquier subtipo vale donde se espera el tipo | `CreateGameOperation` funciona con cualquier `GameStore`; `RegisterUserOperation` usa dos `UserSerializer` distintos, uno para guardar y otro para responder |
| Segregación de interfaces (ISP) | Interfaces pequeñas | `BoardSerializer` y `BoardDeserializer` van por separado; en login-service, `UserDialog` enseña el usuario y `ErrorDialog` los errores |
| Inversión de dependencias (DIP) | Depender de interfaces, no de detalles | Las operaciones reciben `GameStore`, no `SqlGameStore`. Por eso las mismas sirven para `/games` y `/local-games`, cada una con su tabla. En register-service, `UserFactory` y `ProfileEditor` reciben `PlayerGateway`, no `HttpPlayerGateway`, y por eso sus tests no necesitan encender player-service. Lo mismo hace `JoinMatchOperation` con `GameGateway`. En el frontend, `createRoomOperation` recibe el puerto `MatchService` y no conoce `fetch` |
| Composición sobre herencia | Tener un objeto en vez de heredar | `QueenRule` contiene una regla de torre y otra de alfil |
| Ley de Demeter | "No aceptes caramelos de extraños" | A vigilar en cadenas como `position.state().castlingRights()` |
| DRY | No repetir código | `LegalMoveDetector` lo comparten el mate, el ahogado y los movimientos posibles, y `StatusDetector` lo comparten el estado, mover y rendirse. En la página, `entrance.js` lo comparten registro, login, invitado y perfil |
| YAGNI | No añadir lo que aún no hace falta | Por eso las reglas opcionales no están |

**Inyección e inversión no son lo mismo.** Inyección es recibir el objeto por el constructor en vez de crearlo dentro. Inversión es que lo que recibes sea una interfaz. `UpdateGameOperation` hace las dos cosas con `GameStore`; con `MoveValidator` solo la primera, porque es una clase concreta.

## Patrones

| Patrón | Qué resuelve | En el proyecto |
|---|---|---|
| Factory Method | Crear objetos con un método estático | `Square.of("e4")`, `Board.initial()`, `Position.initial()`, `Match.createdBy(...)` |
| Iterator | Recorrer sin enseñar cómo se guarda | `Game implements Iterable<Position>` |
| Command | Cada acción es un objeto | Cada operación implementa `UseCase` y se lanza con `execute` |
| Observer | Avisar de un cambio sin conocer a quién | `Game.Observer` y `GameSaver` |
| Adapter | Aislar una librería detrás de una interfaz propia | `JavalinContextInput`, `JsonUserSerializer`, `SqlUserStore`, `WebLoginDialog`, `HttpPlayerGateway`, `HttpGameGateway` |
| Singleton | Una única instancia de una clase | No se usa |
| Decorator | Añadir comportamiento envolviendo un objeto | No se usa |

En los apuntes, Factory Method lleva el constructor privado. `Square`, `Board`, `Position` y `Match` son `record`, y un `record` público no puede tener el constructor canónico privado, así que también se pueden crear con `new`.

## Otros temas

| Tema | En el proyecto |
|---|---|
| Fundamentos de la OO | `Rule` es la abstracción "regla de movimiento"; cada pieza la concreta |
| Polimorfismo | `PieceRule` devuelve una `Rule` y quien la usa no sabe de qué pieza es. `PlayMatchOperation` ejecuta una `MatchAction` sin saber si es mover o rendirse, y le pregunta a ella si la partida ha acabado. En la página, `main.js` usa una mesa de `tables.js` sin saber si es de un solo ordenador o de dos personas |
| Diseño por contrato | Los `ports` dicen qué se hace y los `adapters` cómo |
| Definición de clases (`static`) | `Square.of` es de la clase; `square.name()` es de cada objeto |
| Clases internas | `Game.Observer`, `UseCase.Input`, `SqlUserStore.SqlDialect` y `UserValidator.Rule` |
| Streams | `LegalMoveDetector` usa `filter`, `flatMap` y `findAny`; `FenGameSerializer` usa `map` y `collect`. En `SqlRunner` se deja un `for`, porque `setString` lanza `SQLException` y con un stream haría falta otro `try/catch` |
| Memoria | Los valores de un `enum` se crean una sola vez, al cargar la clase. Por eso `Color` se compara con `==` |

## Normas de código

- Clases de unas 30 líneas y 40 como mucho, salvo excepciones justificadas de hasta 100. Los `import` no cuentan.
- Nombres claros: sustantivos para las clases. Si cuesta nombrar una clase, seguramente hace más de una cosa.
- Sin comentarios ni código muerto: el código se explica solo.
- Mejor streams que bucles, y sin `if` anidados.
- `implements` en lugar de `extends`.
- Sin referencias circulares.
- Validar bien lo que escribe el usuario, y no ser paranoico con el resto.

Clases por encima de 40 líneas, sin `import` ni líneas en blanco:

| Clase | Líneas | Comentario |
|---|---|---|
| `Board` | 74 | 32 son la colocación inicial de las piezas |
| `Game` | 45 | Guarda las posiciones, los observadores y la rendición |
| `SqlUserStore` | 41 | En el límite; 8 son la interfaz `SqlDialect` |
| `Piece` | 41 | En el límite |
