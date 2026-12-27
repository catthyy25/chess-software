# Reglas del juego

Cada regla con la clase de game-service que la implementa.

## Movimiento de las piezas

| Pieza | Cómo mueve | Clase | Estado |
|---|---|---|---|
| Peón | Una casilla adelante si está libre, o dos desde su fila inicial. Captura en diagonal | `PawnRule` | Hecho |
| Caballo | En L (dos y una). Es la única pieza que salta | `KnightRule` | Hecho |
| Alfil | En diagonal, sin saltar piezas | `BishopRule` | Hecho |
| Torre | En línea recta, sin saltar piezas | `RookRule` | Hecho |
| Dama | Como la torre y el alfil juntos | `QueenRule` | Hecho |
| Rey | Una casilla en cualquier dirección | `KingRule` | Hecho |

## Condiciones de todo movimiento

`MoveValidator` las comprueba en este orden y lanza `MoveException` en la primera que falla:

1. Hay una pieza en la casilla de origen.
2. Es el turno de esa pieza.
3. No se captura una pieza propia.
4. Lo permite la regla de la pieza, el enroque o la captura al paso.
5. El rey propio no queda en jaque.

## Movimientos especiales

### Enroque

El rey avanza dos casillas hacia una torre y la torre salta al otro lado.

| Condición | Dónde | Estado |
|---|---|---|
| Ni el rey ni esa torre se han movido | `State`, con `CastlingRight` | Hecho |
| No hay piezas entre el rey y la torre | `CastlingRule` | Hecho |
| El rey no acaba en jaque | `MoveValidator` | Hecho |
| El rey no está en jaque al enrocar | `CastlingRule`, con `CheckDetector` | Hecho |
| El rey no pasa por una casilla atacada | `CastlingRule`, con `CheckDetector` | Hecho |

`CastlingRule` coloca al rey en su casilla y en la de paso (f1 o d1), y pregunta a `CheckDetector` si ahí estaría en jaque. Los casos están en `CastlingRuleTest`.

En el enroque largo, b1 puede estar atacada, porque el rey no pasa por ella. Solo tiene que estar vacía.

### Captura al paso

Si un peón rival avanza dos casillas y queda al lado del tuyo, puedes capturarlo como si hubiera avanzado una, solo en el movimiento siguiente. `State` guarda la casilla saltada, `EnPassantRule` permite la captura y `Position` quita el peón. **Hecho.**

### Coronación

Un peón que llega a la última fila se convierte en dama, torre, alfil o caballo. Se elige con una letra al final: `e7e8n`. Sin letra, dama. En la página, una ventana pregunta la pieza. Está en `Position` y `Piece.promoted`. **Hecho.**

## Estado y final de la partida

`GET /games/{id}/status` responde uno de estos textos:

| Respuesta | Significado | Clase |
|---|---|---|
| `playing` | La partida sigue | |
| `check` | El rey del turno está atacado | `CheckDetector` |
| `checkmate` | Está en jaque y no tiene movimientos legales: pierde | `CheckmateDetector` |
| `stalemate` | No está en jaque y no tiene movimientos legales: tablas | `StalemateDetector` |
| `insufficient material` | Solo quedan los reyes, o los reyes y un alfil o un caballo: tablas | `InsufficientMaterialDetector` |
| `resignation` | El color que tiene el turno se ha rendido: pierde | `ResignGameOperation` |

El estado lo elige `StatusDetector`. Con la partida terminada, mover responde 400 y rendirse 409, los dos con `Game is over`. Los casos están en `ResignationTest`.

`GET /games/{id}/moves` devuelve los movimientos legales, y está vacío en jaque mate y en ahogado. En jaque solo salen los que salvan al rey: moverlo, tapar o comer la pieza que ataca. Los casos están en `LegalMovesTest`.

## Reglas que no están

Son reglas oficiales que el enunciado no pide. Son opcionales.

| Regla | Qué haría falta |
|---|---|
| Rey y alfil contra rey y alfil, con los dos alfiles en casillas del mismo color | Mirar el color de la casilla de cada alfil en `InsufficientMaterialDetector` |
| Tablas por triple repetición | Comparar las posiciones que ya guarda `Game` |
| Tablas por 50 movimientos | Contar los movimientos sin captura ni peón. Ahora el FEN escribe siempre `0 1` |
| Tablas de mutuo acuerdo | Una ruta nueva, seguramente en match-service |
| Tiempo por jugador | Iría en match-service |
