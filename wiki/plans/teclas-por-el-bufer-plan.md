# Plan: las teclas llegan al jugador a través de un búfer copiado a mano (Draconus)

Fecha: 2026-12-18. Rama `mapas-analisis`, worktree `~/detodo/spectrum/versions/oozx-plugins-analisis`.
Estado: `teclas-por-el-bufer-status.md`.

## 0. De qué se trata, con las palabras definidas

El camino por las teclas (`KeysFollowed.in` → `MovedByKeys` + `PlayerByKeys` sobre `KeyTrace`/`KeyFlow`) encuentra al jugador en dos pasos: primero qué celdas mueven las teclas y a qué eje de la pantalla llegan (el **taint**: la marca de "esto viene de tal celda" que viaja con cada byte), y después cuál de esas celdas "dice más" de las teclas apretadas.

En Draconus el taint funciona hasta la mitad: la marca sale de las teclas, llega a ED80/ED81 (posición lógica) y a 63BC/63BD (dibujo), y entra con el sprite al búfer de pantalla (6600 + 30·Y + X). Se pierde en tres lugares, y los tres son del algoritmo, no del juego:

- **A. La marca se tira al copiar el búfer a la pantalla.** `KeyFlow.reach()` solo deja pasar la marca por una copia si la instrucción repite la distancia destino−origen de su copia anterior (regla puesta por King's Valley D059, para no heredar ejes falsos). Draconus copia con 30 `LDI` sueltos por línea (D06E–D0AD): cada instrucción cambia de distancia en cada línea, nunca la repite, y todo lo que traía el byte se descarta. La regla tenía razón en no heredar el **eje**, pero tira también el **hecho** de que la celda llegó a la pantalla.
- **B. Aunque pase, el eje se lee mal.** El búfer tiene 30 bytes por fila; la X y la Y quedan mezcladas en los bits de la dirección. Leer "bits 0-4 = columna" sobre esa dirección da ED80 → xy y ED81 → x (medido con herencia forzada, `fin-v1.txt`).
- **C. La medida de "quién dice más de las teclas" cuenta cuadros en los que el juego no miró las teclas.** `KeyTrace.played` pone teclas = 0 en un cuadro sin lectura del puerto, y `PlayerByKeys.toldOfTheKeys` lo toma como "soltó todo". El bucle de Draconus dura unos 5 cuadros: 4 de cada 5 son "soltó" falsos, y gana B586, un contador que late con el bucle (0,306). Contando solo los latidos gana ED80 (0,377; 63BD 0,354; B586 −0,001) (`dicho2.txt`, con el latido aproximado por una celda).

**Por qué esto mejora el taint y no lo reemplaza.** Las tres piezas dejan las reglas que ya hay y les sacan una suposición de más:

1. La copia que no conserva la forma deja de borrar: lleva las celdas como **squares** (llegaron a la pantalla, sin decir eje), que es la misma noción que ya usa `held()` para un mapa que no tiene la forma de la pantalla (Saboteur, Uwol). La regla de King's Valley queda intacta: los ejes de la dirección del búfer siguen sin heredarse.
2. El eje de esas celdas se **mide donde caen** en vez de suponerlo de los bits de una dirección que no es de pantalla: la copia dice a qué columna y línea de pantalla va cada byte, y eso es un dato, no una suposición de 32 por fila.
3. "No leído" deja de confundirse con "soltado": un cuadro sin lectura del puerto no dice nada de las teclas y no entra en la cuenta. En un juego que lee todos los cuadros la cuenta es idéntica a la de hoy.

Ninguna menciona a Draconus ni a ninguna dirección. Lo que ya se probó y no alcanza: herencia forzada (variante 1 de la sonda: ejes mal, y con 63B2 ya en `drawn` la cuenta de `packed` no encontró ninguna suma); teclas arrastradas de un latido al siguiente (0,07, peor que filtrar).

### Palabras

- **Lugar**: la marca de una celda candidata dentro de `KeyFlow` (hasta `PLACES` por tanda).
- **Copia que conserva la forma**: la instrucción repite la distancia destino−origen (`copyGap`).
- **Squares**: celdas que llegan a lo dibujado sin eje (`ScreenReach.squares`).
- **Caída**: dónde cae en la pantalla, cuadro por cuadro, lo que trae un lugar por una copia que no conserva la forma: columna mínima (byte, 0-31) y línea mínima (píxel, 0-191).
- **Lectura**: un `IN` del teclado o del Kempston que `Keys.seen` reconoce.
- **Sobrantes**: hechos `position_*` que no son la X ni la Y verdaderas.

## 1. Qué se sabe y de dónde sale

- Diagnóstico: `sala-con-xy-conocidas-status.md`, nota "Draconus por las teclas" (2026-12-18).
- Antecedentes: `flujo-tecla-tramo-2-status.md`, "F6 — King's Valley D059" y "F6 — reglas implementadas" (regla de `copyGap`; límites anotados "copia desenrollada no hereda" y "búfer de filas más angostas hereda dentro de la fila"); "Ancho del mapa (f7a)" y "La cuenta (`packed`)" de la tarde del 2026-12-15; `fk3-control-indirecto.patch`.
- Sondas (no son código de producción, sirven de modelo): `/tmp/claude-1000/s/796390805288/scratchpad/draconus-teclas/` — `kf/KeyFlow.java` (con `VARIANT` y `DBG`), `src/.../Sonda.java`, `Fin.java`, `Dicho.java`, `run.sh`; salidas `s1.txt`, `fin-v0.txt`, `fin-v1.txt`, `dicho2.txt`, `dicho-8000.txt`; `mem64.bin`. El scratchpad se puede borrar: T0 las copia a `~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/draconus-teclas/`.
- Hechos de Draconus que condicionan el diseño (de `s1.txt`):
  - 63BD **no tiene escrituras propias** (`self=false`, `MOVEDBITS 63BD 00`): es copia y `MovedByKeys` no la toma como candidata. Las candidatas con pasos propios son ED80 (±1, 159 escrituras), ED81 (±8), 63BC (pocas), 63AE/63AF, 63B2/63B3. El resultado esperable por las teclas es **X = ED80, Y = ED81**, no 63BD/63BC.
  - ED80 se mueve de a 1 y cada paso mueve la columna (X en caracteres); ED81 de a 8 (una fila de caracteres).
  - 4738 candidatas, tope de 608 examinadas; ED80 está en el índice 21, ED81 en el 9: entran.
  - B580–B5E6 (registros de 16 bytes) reciben teclas y con herencia forzada salen como posiciones: son los bichos. Solo C los saca de la elección.

### Código que toca

| Archivo | Qué |
|---|---|
| `libs/zx-method/.../method/Trace.java` | `Played` (línea 469) con la lectura; record nuevo de caída y su lista por defecto vacía |
| `libs/zx-method/.../method/Keys.java` | decir si una lectura de puerto es de teclas (`seen`, línea 49) |
| `libs/zx-trace/.../analysis/KeyTrace.java` | `played` (192-227), `Reached` (137), `reached` (147), `screenReaches` (233) |
| `libs/zx-trace/.../analysis/KeyFlow.java` | `reach()` (1364-1400), su javadoc (1353-1363) |
| `libs/zx-trace/.../analysis/KeyedTrace.java` | pasar las caídas |
| `libs/zx-map-techniques/.../techniques/PlayerByKeys.java` | `toldOfTheKeys` (135-160); `across`/`down` (83-89) |
| `libs/zx-map-techniques/.../techniques/MovedByKeys.java` | `positions` (130-183); `packed` (197-200) solo si hace falta |
| Tests: `libs/zx-trace/src/test/.../ScreenReachTest.java`, `MovedByKeysTest.java`, `PlayerByKeysTest.java` | |

En `libs/zx-map-techniques` hay cambios sin commitear de otros trabajos (`WaysOut`, `RoomCell`, `OnScreenPairs`, `PlayerPosition`, `PlayerAndRoom`, `CoordinatesScenario`, sus tests, `ScreenAxis`) y en `tools/map` (`LiveMap`). **No se tocan ni entran en los commits de este plan.** `MovedByKeys.java` y `PlayerByKeys.java` no están entre ellos. Cada commit se arma con `git add <rutas>` explícitas, nunca `-A` ni `-u`.

## 2. Decisiones tomadas en el plan (Fernando las puede revertir)

1. **Orden C → A → B.** C es la de menor riesgo (una cuenta, idéntica en los juegos que leen todos los cuadros) y la de mayor información: dice sola si con el eje arreglado ganaría ED80, y saca a B586 antes de que A y B traigan más candidatas.
2. **Pieza 1: squares solo cuando la distancia se conoce y cambió.** La primera copia de una instrucción (`copyGap` todavía en −1) sigue sin traer nada, como hoy: no se sabe aún si conserva la forma, y así no cambian las pruebas de LDIR y de sombra (`aSpriteDrawnIntoABuffer...`, `aByteLoadedFromTheBuffer...`).
3. **Pieza 2: alternativa (a), eje medido donde cae**, con record nuevo y aditivo en `Trace`. El eje por la dirección, cuando existe, manda: la medición solo se usa para celdas que llegan nada más que como squares. Así ningún juego que hoy tiene eje lo cambia.
4. **La regla de eje es una cuenta 4 a 1 (`MOSTLY`), sin umbrales nuevos.** Cuál cuenta (ver T3/T4) se decide con la serie medida, entre dos escritas de antemano.
5. **Las alternativas (b) coeficientes afines y (c) sin eje** no se implementan salvo que T3 muestre que (a) no separa; el criterio está en T3.
6. **Medición acotada**: nunca los 34 completos por fase. Conjunto fijo de 14 (sección 3), y en cada fase solo los que la fase puede cambiar, dicho por una sonda barata.
7. **El resultado aceptado para Draconus es X = ED80, Y = ED81** (pregunta 1 de la sección 7).

## 3. Cómo se mide (vale para todas las fases)

- **Máquina**: toda JVM pesada bajo `flock /tmp/claude-1000/jvm-pesado.lock` y solo con ≥ 2 GB libres (`teclas.sh` y `run.sh` ya esperan memoria). Una a la vez. Las suites de `libs/zx-trace` también bajo el candado. `KeysOfTheGamesTest` (5-9 minutos) solo en T5.
- **Herramienta**: `~/detodo/spectrum/investigacion/tools/mapas/sala/teclas.sh <etiqueta> <clases> [patrón]` (8000 cuadros, líneas `TECLAS`/`ELIGE`/`LEIDAS`/`SALA`/`SEGUNDOS`, retomable). Las clases se compilan con la herramienta de siempre a `analisis-salida/clases-<etiqueta>/`. Etiquetas: `tb0` (base), `tb1`…`tb5`.
- **Conjunto de 14**:
  - el caso: Draconus (hay que agregarlo a `xy-dadas.tsv`; hoy está fuera de los 34);
  - los difíciles: Saboteur, Jack the Nipper II, Switchblade, King's Valley, Uwol, Terramex, Three Weeks;
  - testigos donde las teclas ya eligen bien, uno por regla de `PlayerByKeys`: Jet Set Willy (testigo del `Decl`), Exolon (copia), Camelot (cuadro de animación), Booty, Abu Simbel, Dynamite Dan.
- **Qué se compara por juego contra `tb0`**: X/Y elegidas (`ELIGE`), cantidad de candidatas (`TECLAS … candidatas`), `LEIDAS`, `SALA`, `SEGUNDOS`. Sala y leídas se informan; su aceptación es del plan de la sala.
- **Regla de pérdidas**: ningún juego del conjunto pasa de `bien` a `otra`. Una pérdida frena la fase y se anota; no se compensa con una ganancia en otro.
- **TDD**: en cada fase, primero las pruebas (fallan), después el código mínimo, después las suites, después la medición. Programas de prueba en `TinyZ80` como los que ya hay en `ScreenReachTest`/`MovedByKeysTest`; nada de fixtures de juegos en las pruebas unitarias.

## 4. Fases

### T0 — Base y sondas (sin código de producción)

**Objetivo**: tener contra qué comparar y saber qué juegos puede tocar cada pieza.

1. Copiar las sondas del scratchpad a `sondas-flujo/draconus-teclas/` (con sus salidas).
2. Agregar Draconus a `xy-dadas.tsv` con ED80/ED81 (pregunta 1) y comprobar que `teclas.sh` lo corre.
3. `tb0`: `teclas.sh` sobre los 14 con el árbol actual (si `resultados/teclas6` corresponde al commit actual y a las mismas clases, se reutiliza para los 13 y se corre solo Draconus).
4. Sonda **Lecturas** (nueva, modelo `Dicho.java`; un solo replay sin `KeyFlow`, segundos por juego): por juego, cuadros totales, cuadros con alguna lectura de teclas, y largo típico entre lecturas. Barata: se corre en los 34.
   - Confirma en Draconus con lecturas reales lo que `dicho2.txt` midió con un latido aproximado (se esperaba ~1 de cada 5).
   - Deja la lista **L** de juegos con cuadros sin lectura: son los únicos que T1 puede cambiar.
   - Dice si algún juego lee el teclado en la interrupción en todos los cuadros además de en su bucle (ahí T1 no hace nada; ver riesgos).

**Aceptación**: `tb0` completo en los 14; tabla de lecturas de los 34 en el estado; Draconus con su fila.
**Commit**: ninguno en el repo de código (herramientas en `investigacion`).

### T1 — Pieza 3 (C): las teclas valen solo en los cuadros en que el juego las leyó

**Objetivo**: que "no leído" no cuente como "soltado".

**Diseño**
- `Trace.Played` gana un tercer dato, `read` (hubo lectura en el cuadro anterior), con un constructor de dos datos que lo deja en `true`: nada de lo que ya construye `Played` cambia (`PlayerByKeysTest:69`, sondas).
- `Keys` dice si un puerto y un valor son una lectura de teclas con el mismo criterio de `seen`: teclado siempre; Kempston salvo `FF` (bus sin interfaz).
- `KeyTrace.played` marca `read` cuando en el cuadro hubo una. Las teclas siguen como hoy.
- `PlayerByKeys.toldOfTheKeys` se queda con los `Played` leídos y mide el sentido de la celda **entre una lectura y la siguiente**; `LATEST` pasa a contar lecturas. `CHANGES` cuenta sobre lo mismo. Si no queda ninguno (traza sin `read`), todo como hoy.

**Pruebas primero** (`PlayerByKeysTest`, `MovedByKeysTest` o una nueva `KeysAreToldOnlyWhenReadTest` en `libs/zx-trace`)
1. `aFrameInWhichTheKeysWereNotReadSaysNothingOfThem`: una celda que sigue a la tecla una vez por bucle de 5 cuadros contra un contador que late en cada bucle; hoy gana el contador, debe ganar la celda.
2. `aGameThatReadsTheKeysEveryFrameIsToldAsBefore`: con todos los cuadros leídos, `toldOfTheKeys` da exactamente el mismo número que antes (valor fijado antes del cambio).
3. `aKeyReadAndFoundReleasedStillCounts`: cuadro leído con teclas en 0 entra en la cuenta (es un "soltó" de verdad).
4. En `KeyTrace`: un programa con `IN` cada 3 cuadros marca `read` solo en esos; un `IN` de otro puerto no marca; Kempston `FF` no marca.
5. Las pruebas actuales de `PlayerByKeysTest` pasan sin tocarse.

**Medición `tb1`**: Draconus + los juegos de **L** que estén en los 14 + JSW y Exolon de control. Los que leen en todos los cuadros son idénticos por la prueba 2 y no se corren. Sonda `Dicho` rehecha con la lectura real sobre las 13 celdas de `dicho2.txt`.

**Aceptación**
- Draconus: con lecturas reales, ED80 por encima de B586 y de las B5x6 (se esperaba 0,377 contra −0,001). La X elegida todavía puede estar mal (faltan A y B): se anota cuál sale.
- Ningún juego de la medición pasa de `bien` a `otra`.
- Suites de `zx-trace` y `zx-map-techniques` verdes.

**Riesgos**
- Juego con rutina de interrupción que lee el teclado todos los cuadros y bucle de varios: `read` siempre cierto, sin ganancia y sin pérdida. Si T0 muestra que Draconus es así, T1 se rediseña antes de escribir código: contar solo las lecturas de las instrucciones `IN` cuyas teclas llegan a alguna candidata (los `KeyWrite` saben de qué lectura vienen); es el mismo algoritmo, con la lectura mejor definida.
- Bucle largo con pocas lecturas: menos muestras, `CHANGES` puede dejar celdas en −1. Se mira en **L**.
- Juego que lee dos veces por bucle en cuadros distintos (teclado en uno, Kempston en otro): cuadros leídos con media información; se mira en **L**.

**Commit**: `fix: un cuadro en que el juego no leyó las teclas no dice que se soltaron`.

### T2 — Pieza 1 (A): la copia que no conserva la forma lleva los lugares como squares

**Objetivo**: que lo que traía un byte del búfer llegue a la pantalla, sin eje.

**Diseño** (`KeyFlow.reach()`)
- Hoy: `!keepsTheLayout` → se descarta `memReach[origin]`.
- Nuevo: si el destino es pantalla (4000–5AFF), el origen está fuera de la pantalla, la instrucción ya había copiado (distancia conocida) y la distancia cambió, los lugares de `memReach[origin]` (columna y filas juntas, sin las teclas) se suman a `squares` del `ScreenReach`. No entran en `area` ni quedan en `memReach[address]`: el byte de pantalla sigue sin ejes heredados.
- El javadoc de `reach()` se reescribe: "una copia desenrollada no repite la distancia y trae lo suyo sin eje".
- Nada cambia para origen en pantalla, para la primera copia de una instrucción, ni para la copia que conserva la forma.

**Pruebas primero** (`ScreenReachTest`)
1. `aBufferWithAnotherLayoutCopiedToTheScreenDoesNotBringTheAxesOfItsOwnAddresses` (línea 396) se **afina**, no se borra: `horizontal` y `vertical` siguen vacíos (lo que el nombre dice y King's Valley necesita) y `squares` trae la celda. Hoy afirma `reaches == []`; ese es el comportamiento que cambia a propósito.
2. `aCopyUnrolledIntoOneInstructionForEachByteBringsItsCellsWithNoAxis`: sprite en un búfer de 30 por fila, copia con `LDI` sueltos repetida por dos líneas; `squares` trae la celda, sin eje.
3. `theFirstByteAnInstructionCopiesBringsNothing`: fija la decisión 2.
4. `aCopyThatKeepsTheLayoutStillBringsTheAxes`: las de LDIR y sombra pasan sin tocarse (`theOne` sigue encontrando un solo alcance).
5. `MovedByKeysTest:1582` (squares solos no dan posición) pasa sin tocarse.

**Medición `tb2`**
- Antes que `teclas.sh`, sonda de alcances (modelo `Fin.java`): por juego de los 14, cuántos `ScreenReach` nuevos con squares y cuántas celdas distintas entran por ahí. Los juegos con cero son idénticos y no se corren.
- `teclas.sh` en Draconus, King's Valley (su copia D042 es justo la del test 396), y los que la sonda marque; Saboteur, Uwol y Terramex siempre (viven de `squares` y `packed`).

**Aceptación**
- Draconus: ED80, ED81, 63BC y las demás del diagnóstico aparecen en `squares` de los alcances de D06E–D0AD.
- `ELIGE` sin cambio en todos los medidos (los squares solos no dan posición), salvo una suma nueva de `packed`; cada suma nueva se revisa a mano y se anota (Saboteur debe conservar 9C41/9C40/9C42 y A3B3/A3B2/A3AE).
- Candidatas de Uwol y Terramex: no más que en `tb1`.
- `SEGUNDOS` de cada juego ≤ 1,25 × `tb1`.

**Riesgos**
- **`packed` recibe sobrantes** (`MovedByKeys.java:199` agrega a `drawn` toda celda movida que esté en algún `squares`): más celdas dibujadas → más combinaciones (`parts²` por cada una) y más lugar para una suma casual. Se mide por tiempo y por sumas nuevas. Si pasa el criterio, respaldo en este orden: (i) `packed` toma como dibujadas solo las celdas de 16 bits o las que ya tomaba (las que eligen un square de un mapa), distinguidas por un dato nuevo y aditivo del `ScreenReach`; (ii) tope de celdas dibujadas por cantidad de escrituras. No se aplica ninguno sin el número que lo pida.
- Copia por filas con `LDIR` en un búfer más angosto: el primer byte de cada fila cambia de distancia y ahora trae squares (el resto de la fila sigue heredando ejes, límite ya anotado). Puede sumar squares en juegos que hoy no tienen: la sonda de alcances lo cuenta.
- King's Valley gana squares por su copia D042: no debe cambiar F275 (X) ni empeorar F273.

**Commit**: `fix: lo copiado a la pantalla desde un búfer con otra forma llega sin eje en vez de perderse`.

### T3 — Pieza 2, primera mitad: anotar dónde cae (record nuevo, sin consumidor)

**Objetivo**: tener, por celda y cuadro, dónde cayó en la pantalla lo que trajo por esa copia, y con esa serie elegir la cuenta del eje.

**Diseño**
- `Trace`: record nuevo `Landed(frame, cell, value, column, line)` y `default List<Landed> landed()` vacío. Aditivo: ningún `Trace` existente cambia.
- `KeyFlow`: en el mismo punto de T2, por cada lugar que entra a `squares` por la copia y solo en el mapa de bits (4000–57FF), guarda la columna mínima (`address & 31`) y la línea de píxel mínima del cuadro. Al cambiar de cuadro (y al pedir el resultado) cierra el cuadro: si (valor de la celda en memoria, columna, línea) difiere de lo último anotado para esa celda, agrega un `Landed`. Los cuadros sin copia no anotan.
- `KeyTrace.Reached` y `reached(...)` juntan las caídas de las tandas (con sobrecarga: las firmas que usan `ScreenReachTest:261,295` quedan). `KeyedTrace` las pasa (constructores viejos intactos; `KeyedTrace.of` las incluye, así `KeysFollowed.in` las recibe sin tocarlo).

**Pruebas primero** (`ScreenReachTest` o `WhereItLandsTest` nueva)
1. Sprite puesto en un búfer de 30 por fila en (X, Y) y copiado con `LDI` sueltos: `Landed` con la columna y la línea donde cayó.
2. Dos cuadros con X distinta e Y igual: cambia la columna y no la línea; al revés para Y.
3. Cuadro sin copia, o copia con los tres datos iguales: no agrega.
4. Copia que conserva la forma, y dibujo directo: no anotan.
5. Dos tandas: las caídas de las dos llegan a `Reached`.

**Medición (decide la regla de T4; sin `teclas.sh`)**: sonda que vuelca la serie `Landed` en Draconus (ED80, ED81, 63BC, 63AE, 63B2, B586, ED7E, 3000 y 8000 cuadros), King's Valley (F273, F275) y Saboteur. Para cada celda, las dos cuentas candidatas:
- **(M) se mueve con**: entre dos caídas seguidas en que el valor cambió, cuántas veces se movió solo la columna y cuántas solo la línea (las que mueven las dos no cuentan).
- **(D) determina**: pares distintos (valor, columna) y (valor, línea) por encima de la cantidad de valores: la X fija la columna (cero de más) y no la línea.

**Aceptación / puerta hacia T4**
- Si (M) da 4 a 1 al eje correcto en ED80 y ED81 y no da eje a B586 ni a ED7E: T4 usa (M) (recomendada: es `mostly()` con otros sumandos).
- Si (M) falla y (D) cumple lo mismo: T4 usa (D); se anota por qué (lo esperable: X en píxeles con columna en bytes, o saltos en diagonal).
- Si ninguna separa: no se inventa una tercera. Se evalúa (b), el ancho de fila del búfer aprendido de los pares origen→destino de la copia, que es un dato exacto, con su propia prueba; y si tampoco, queda (c), sin eje, y T4 se reduce a que `PlayerByKeys` acepte squares como candidatas, con decisión de Fernando.
- Costo: `Landed` por juego en el orden de miles; `SEGUNDOS` de Draconus ≤ 1,1 × `tb2`.

**Riesgos**
- La columna mínima se clava si un byte suelto arriba a la izquierda trae el mismo lugar (otra cosa dibujada a partir de la X): la serie no se mueve y no hay eje. Se ve en el volcado; respaldo: mínimo y máximo (la caja).
- Cambio de sala: la X da la vuelta y la caída salta; cuenta como un movimiento más, no rompe 4 a 1.
- El valor leído al cierre del cuadro puede ir un bucle adelantado respecto de lo dibujado: (M) lo tolera (cuenta cambios, no valores); (D) no tanto.

**Commit**: `feature: dónde cae en la pantalla, cuadro por cuadro, lo que una copia trae sin eje`.

### T4 — Pieza 2, segunda mitad: el eje medido donde cae

**Objetivo**: que `MovedByKeys` dé `position_x`/`position_y` a las celdas que llegan solo como squares, y que `PlayerByKeys` las pueda elegir.

**Diseño**
- `MovedByKeys.positions` recibe `t.landed()`. Para una celda con pasos propios, **sin eje por la dirección** y con caídas: la cuenta elegida en T3 con `MOSTLY`; x, y, o nada (sigue siendo square). Sus sitios de dibujo son las instrucciones de los alcances donde está en `squares`; la ambigüedad de raíz (`shared`) se calcula igual que para las demás. El hecho dice en su prueba que el eje fue medido donde cae.
- `PlayerByKeys`: para las posiciones con eje medido, las escrituras de los alcances donde la celda está en `squares` cuentan, por instrucción, como columna si es x y como fila si es y. Así "dibujan juntas" (`shared`, filtro `placed`, elección de la Y) funciona sin regla aparte. Para las demás posiciones nada cambia (en particular las de `packed`: Saboteur 9C42 no gana columna ni fila por sus squares).
- `Decl.says` de `MovedByKeys` suma la frase del eje medido.

**Pruebas primero** (`MovedByKeysTest`, `PlayerByKeysTest`)
1. `aCellThatOnlyArrivesThroughACopyIsTheXWhenWhatItBringsMovesAlongTheColumns` y la simétrica para la Y.
2. `aCellWhoseLandingMovesBothWaysAlikeIsLeftWithNoAxis` (un contador de animación montado en el sprite).
3. `aCellWithAnAxisOfItsOwnAddressKeepsItWhateverItsLandingSays`: fija la decisión 3.
4. `aCopyIsNoCandidateEvenIfItLands`: celda sin pasos propios con caídas no da posición.
5. `PlayerByKeysTest`: X e Y de eje medido que caen por las mismas instrucciones se eligen juntas; un bicho con eje medido que dice menos de las teclas no gana; una posición de `packed` no cuenta sus squares como columna.
6. De punta a punta en `TinyZ80`: teclas → celdas X/Y → sprite en búfer de 30 → copia con `LDI` sueltos, bucle de 5 cuadros con una lectura → `player_x`/`player_y` correctas. Debe fallar si se saca cualquiera de las tres piezas (tres variantes de la prueba, o tres pruebas).

**Medición `tb4`**: Draconus; King's Valley, Saboteur, Uwol, Terramex, Switchblade (todos con búfer o mapa); más los que T2 marcó con squares nuevos; JSW de control.

**Aceptación**
- Draconus: `ELIGE player_x ED80 bien`, `player_y ED81 bien` con 8000 cuadros; ED80 `position_x`, ED81 `position_y`.
- Ninguno de los medidos pasa de `bien` a `otra`; ninguna posición que ya tenía eje lo cambia (comparar los hechos `position_*` contra `tb2`, no solo `ELIGE`).
- Candidatas nuevas por juego contadas y anotadas; en Uwol y Terramex, no más sobrantes que en `tb2` salvo que sean del eje correcto.
- King's Valley: si F273/F275 cambian, se informa (puede ser ganancia); no es condición.

**Riesgos**
- Muchos bichos con eje medido (B5x6): más candidatas en `PlayerByKeys`; los separa T1. Si alguno queda cerca de ED80 (ED7E dio 0,316 contra 0,377), la X correcta depende de una diferencia chica: se anota el margen a 3000 y 8000 cuadros.
- `shared` puede dar ambigua la raíz entre ED80 y otra celda de X que cae por las mismas instrucciones: no impide que `PlayerByKeys` elija (ya trabaja con ambiguas), pero se anota.
- El plugin en vivo (`KeysFollowed`/`LiveMap`) recibe posiciones nuevas: comprobar con `vivo.sh` en Draconus que la mira no empeora; `LiveMap` no se toca.

**Commit**: `feature: el eje de lo que llega por un búfer copiado se mide donde cae en la pantalla`.

### T5 — Cierre: los 14 completos, la prueba lenta y las notas

1. `tb5`: `teclas.sh` sobre los 14 completos, de una vez (≈ 1 hora, un juego por vez bajo el candado). Tabla contra `tb0`.
2. `KeysOfTheGamesTest` una vez. Agregarle Draconus solo si Fernando lo aprueba (pregunta 4): alarga la prueba.
3. `vivo.sh` en Draconus y en Three Weeks (que no vuelvan los saltos de mira que arregló A'+C).
4. Notas: `teclas-por-el-bufer-status.md` con la tabla final; una línea en `sala-con-xy-conocidas-status.md` y en `flujo-tecla-tramo-2-status.md` (el límite "copia desenrollada no hereda" pasa a "llega sin eje y se mide donde cae"; el de "filas más angostas" sigue).
5. Revisión y commit de lo que quede.

**Aceptación del plan**
- Draconus: X = ED80, Y = ED81 por las teclas, de punta a punta.
- Los otros 13: ninguno de `bien` a `otra`; ganancias anotadas.
- Suites verdes; ningún archivo de los otros trabajos en los commits.

## 5. Dependencias

```
T0 ──> T1 (C) ──> T2 (A) ──> T3 (B: anotar) ──> T4 (B: regla) ──> T5
```
T1 no depende de T2 en el código; va antes por riesgo e información. T3 necesita el punto de T2. T4 necesita la puerta de T3. Cada fase es un commit que deja el árbol verde y se puede frenar ahí.

## 6. Qué NO entra

- Corregir el eje de la copia por filas con `LDIR` en un búfer más angosto (límite "hereda dentro de la fila"): el mismo `Landed` lo podría resolver, pero cambia juegos que hoy tienen eje. Plan aparte, después de ver T4.
- Medir donde cae para **todo** lo dibujado (reemplazar los bits de la dirección): no; la dirección manda cuando existe.
- Lugares que viajan por decisiones (Jack the Nipper II, mapa de celdas sucias); tope de 32 tandas; 128K.
- La sala de Draconus (`WaysOut`, `RoomCell`, `OnScreenPairs`, lectura `v & 31`): es del plan de la sala y tiene cambios sin commitear.
- Casos especiales por juego, por dirección o por nombre: ninguno.

## 7. Preguntas para Fernando

1. **¿Vale ED80/ED81 como "el jugador" de Draconus?** Las notas de la sala dan X 63BD, Y 63BC; 63BD es copia sin pasos propios y el camino de las teclas no elige copias por diseño. El plan acepta ED80/ED81; si la sala necesita 63BD/63BC, eso es seguir la copia desde el original (como A' en Three Weeks), fuera de este plan.
2. **Si la cuenta (M) falla y (D) sirve**, ¿alcanza con anotarlo o querés verlo antes de T4?
3. **Si `packed` se pone lento o inventa sumas con los squares nuevos**, el respaldo (i) agrega un dato al `ScreenReach` para distinguir "eligió un square de un mapa" de "vino por una copia". ¿De acuerdo, o preferís tope por escrituras?
4. **¿Draconus entra en `KeysOfTheGamesTest`?** Fija el resultado pero alarga una prueba que ya tarda 5-9 minutos.
5. **Lectura en la interrupción** (si T0 la encuentra en algún juego): ¿se resuelve ahí mismo con "solo las lecturas cuyas teclas llegan a una candidata", o se deja anotado?
