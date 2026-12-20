# Estado: teclas por el búfer (Draconus)
- **Current Phase**: T4 en revisión
- **Plan Phases**: 3 de 6 (T0-T2 hechas; T3 en revisión)
- **Last Action**: T3 implementada (`Landed` con caja, regla fresh, `LandedLine`) y medida (Draconus, King's Valley, Saboteur), sin commit.
- **Next Action**: revisión de T3; después T4 con la cuenta que eligió la puerta de T3.

## Cómo retomar
`claude --agent dodo` y pedir: "ejecutá el plan wiki/plans/teclas-por-el-bufer-plan.md desde wiki/plans/teclas-por-el-bufer-status.md".

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| T0 | Base `tb0` en los 14 y sonda de lecturas del puerto en los 34 | ✅ Hecha (2026-12-18) |
| T1 | Pieza 3 (C): las teclas valen solo en los cuadros en que el juego las leyó | ✅ Aprobada y commiteada |
| T2 | Pieza 1 (A): la copia que no conserva la forma lleva los lugares como squares sin eje | ✅ Aprobada y commiteada |
| T3 | Pieza 2, primera mitad: anotar dónde cae (`Landed`) y elegir la cuenta del eje | ✅ Aprobada y commiteada (Y de Draconus pendiente) |
| T4 | Pieza 2, segunda mitad: eje medido donde cae en `MovedByKeys` y `PlayerByKeys` | ✅ Aprobada y commiteada (52892c1) |
| T5 | Cierre: los 14 completos, `KeysOfTheGamesTest`, en vivo y notas | ✅ Hecha (961bdec); quedan decisión del resguardo y candidatas de pila en Abu Simbel |

## Notas
- En este archivo, una sola tabla: el monitor toma como fila toda línea que empiece con una barra vertical.
- Plan: `teclas-por-el-bufer-plan.md`. Diagnóstico: `sala-con-xy-conocidas-status.md` (2026-12-18).
- Sondas del diagnóstico en `/tmp/claude-1000/s/796390805288/scratchpad/draconus-teclas/` (se pueden borrar: T0 las copia a `investigacion/tools/mapas/sondas-flujo/draconus-teclas/`).
- No tocar ni commitear los cambios ajenos de `libs/zx-map-techniques` (`WaysOut`, `RoomCell`, `OnScreenPairs`, `ScreenAxis`, `PlayerPosition`, `PlayerAndRoom`, `CoordinatesScenario`, sus tests) ni `tools/map/LiveMap.java`. Commits con rutas explícitas.
- JVM pesada solo bajo `flock /tmp/claude-1000/jvm-pesado.lock` y con ≥ 2 GB libres.
- Resultado esperado en Draconus: X = ED80, Y = ED81 (63BD es copia sin pasos propios; pregunta 1 del plan).
- Sin medir todavía: el "0,377 contra 0,306" de la pieza C sale de un latido aproximado por una celda, no de lecturas reales del puerto; T0 lo confirma.

## Decisiones de Fernando (2026-12-18)
- Plan aprobado.
- El jugador de Draconus es ED80/ED81 (63BD/63BC es la copia que va al dibujo).
- T5 achicada: medir solo los juegos que cambien en T1–T4, no los 14 completos.
- Draconus no entra en `KeysOfTheGamesTest` por ahora (sin respuesta; se mantiene la prueba corta).

## T0 (2026-12-18)
- Base `tb0` = HEAD 4f4edb6 limpio: worktree temporal `git worktree add --detach` de HEAD en el scratchpad, compilado con una copia de `rapido/preparar.sh` con W apuntando ahí (`sondas-flujo/draconus-teclas/preparar-tb0.sh`) → `analisis-salida/clases-tb0/` (clases del árbol antes que los jar de ~/.m2). Worktree ya quitado.
- Sondas copiadas a `investigacion/tools/mapas/sondas-flujo/draconus-teclas/`; sonda nueva `Lecturas.java` + `lecturas.sh`, salidas en `lecturas/`.
- `xy-dadas.tsv` no se tocó: Draconus sigue con 63BD/63BC (lo usa la sala). **Jugador esperado por teclas: X = ED80, Y = ED81**; leer `ELIGE` de Draconus contra eso, no contra el "bien/otra" de la herramienta.
- `tb0` (resultados/tb0): Draconus elige solo player_x B586 (0,306), sin Y. King's Valley X F274 (otra), Uwol Y CB47 (otra); los otros 11, bien.
- Lecturas reales en Draconus: 32 % de los cuadros leídos (D03F/D04F, bucle principal, IFF1=1; ninguna en la interrupción), una cada ~3 cuadros. Solo en cuadros que siguen a una lectura: ED80 0,419, B586 0,112 (por cuadro 0,0925 / 0,306). Se confirma el sentido del 0,377, pero ED7E da 0,4187 y 63BD 0,4085: casi empate con ED80.
- Leen en la interrupción todos los cuadros (ROM 0296): Kokotoni Wilf, Sir Fred, Technician Ted, Booty (98 %); ahí T1 no cambia nada. T1 no se rediseña.

## T1 (2026-12-18)
- `Played` gana `read` (constructor de dos datos = `true`); `Keys.read(port, value)`; `KeyTrace.Frames` arma los cuadros y marca `read`; `PlayerByKeys.toldOfTheKeys` deja solo los cuadros leídos (si no hay ninguno, todos) y `LATEST` cuenta lecturas.
- Pruebas: `KeysAreToldOnlyWhenReadTest` (zx-map-techniques, 4) y `ThePlayedFramesTellTheReadsTest` (zx-trace, 3). Suites `zx-trace` y `zx-map-techniques` verdes (sin `KeysOfTheGamesTest`).
- `tb1` (clases `clases-tb1`, HEAD 922f8e7 + T1 en worktree aparte; `preparar-tb1.sh`): 11 juegos, ninguno cambia de elección; todos suben su número (JN2 0,291→0,831, Saboteur 0,330→0,617, Three Weeks 0,649→0,919, Terramex 0,646→0,846).
- Revisión (reina): aprobada con dos arreglos, hechos. (1) El primer cuadro de la traza salía `read=false` y se descartaba: un juego que lee en todos los cuadros **no** quedaba idéntico al bit (1,54840 contra 1,54857). Ahora `Frames` marca el primer cuadro como leído, y hay pruebas: todos los cuadros leídos dan todos `read=true` y el mismo número de antes, y varias lecturas en un cuadro (teclado + Kempston `FF`) cuentan como lectura. Los números de `tb1` se midieron antes de este arreglo (diferencias del orden de 1e-4, no se remidió). (2) Javadoc e informe de `PlayerByKeys` pasan de "a frame" a "a read".
- Pendientes conocidos (minors de la revisión): las celdas se muestrean al comienzo del cuadro siguiente a la lectura, no en el momento de leer; `Keys.read` toma cualquier puerto par como teclado; el retroceso a todos los cuadros es solo con cero lecturas (una traza con muy pocas no retrocede); el filtro de leídos se rehace por cada celda.
- Draconus elige **ED7E** (0,419), no ED80: con T0 ED80 0,419 y ED7E 0,4187 empatan al centésimo y desempata la columna dibujada, donde ED7E (puntero al guion de movimiento) decide más. Sin Y (esperado hasta T2–T4). Sin tocar: queda para decidir.

## T2 (2026-12-19)
- `KeyFlow.reach`: si la copia no conserva la forma, la instrucción ya había copiado (`copyGap[pc] >= 0`), el destino está en la pantalla y el origen no, los lugares de `memReach[origin]` (sin teclas) entran a `squares` del `ScreenReach`; no van a `area` ni a `memReach[address]`. Javadoc reescrito. Ayudante `onTheScreen`.
- Pruebas en `ScreenReachTest`: test 396 afinado (sin ejes, `squares` trae la celda), `aCopyUnrolledIntoOneInstructionForEachByteBringsItsCellsWithNoAxis`, `theFirstByteAnInstructionCopiesBringsNothing`, `aCopyThatKeepsTheLayoutStillBringsTheAxes`. Suite `zx-trace` verde (257, 1 salteada).
- Sonda `sondas-flujo/draconus-teclas/alcances.sh` + `src-alc/Alcances.java` (Draconus, 3000 cuadros): tb1 947 alcances con squares en D06E–D0AD, 13 celdas, sin ED80/ED81/63BC; tb2 4136, 38 celdas, con ED80, ED81, 63BC, 63B2, 63AF y B5x0/B5x1. Todos los squares nuevos vienen de D06E–D0AD.
- `tb2` (clases `clases-tb2`, `preparar-tb2.sh`): Draconus, King's Valley, Saboteur, Switchblade, Terramex, Uwol, JN2: ninguna elección cambia, números iguales, candidatas iguales. Draconus sigue con X = ED7E (0,419), sin Y (esperado: el eje es T3/T4).
- Tiempos 1,1–1,3 × tb1 en los cortos (máquina cargada por otras sesiones, hubo esperas de memoria); Draconus 439 s contra 1038. No concluyente; no se remidió.

### T2, segunda vuelta (revisión NEEDS_REVISION, 2026-12-19)
- Pruebas: `theFirstByteAnInstructionCopiesBringsNothing` ahora copia de 9801 (antes era vacía: `memReach[9800]` es null); falla si se quita `copyGap[pc] >= 0`. Nueva `aCopyFromTheScreenToTheScreenWithAnotherLayoutBringsNoSquares` (4000/4002… → 4800/4801…); falla si se quita `!onTheScreen(origin)`. `onTheScreen` también en el tamaño de los squares y en el `reaches.merge`. Suite `zx-trace` verde (258, 1 salteada).
- **Sin cubrir**: el recorte `squares &= ~told | noAxis` (que lo que llega sin eje no lo saque el `told` de un mapa). Armar el caso pide un byte con `carried` y `FOUND_BY` que además llegue por una copia desenrollada; queda para T3/T4 si hace falta.
- Sonda de alcances (`alcances.sh`, 3000 cuadros), squares tb1 → tb2 (alcances / celdas): JSW 0→0; Booty 0→0; Abu Simbel 11/1 = 11/1; Dynamite Dan 1/1 = 1/1; Camelot 0→0; Exolon 89/1 = 89/1; Terramex 3/8 = 3/8; Saboteur 13/3 = 13/3; Switchblade 0→0; **Three Weeks 0 → 11/7** (6CB6 6CB7 6CB9 8024 8025 8028 8029); **JN2 0 → 30/1** (BDF1); **Draconus 947/13 → 4136/38**. Sin sonda: Uwol y King's Valley (largos; `teclas.sh` igual en `tb2`).
- `teclas.sh` en los que ganan: Three Weeks tb2 igual a tb1 (6CB6/6CB7 bien, 0,919, 13 candidatas); JN2 y Draconus ya medidos, iguales.
- Saboteur (sonda `packed.sh`, 8000 cuadros): `drawn` 5 en tb1 y en tb2 (71C3 71CB 9C42 A2AD A3AE); hechos `position_*` idénticos, con 9C42 = 30·9C40 + 9C41 y A3AE = 30·A3B2 + A3B3.
- Draconus (3000 cuadros): `drawn` 12 → 36 (entran 63AF/B0/B2/B3/BC/C4, B5x0/B5x1, ED80, ED81, ED91, EDAB); `MovedByKeys` 1066 → 1416 ms.
- Tiempos remedidos con la máquina más libre (tb1r / tb2r, s): JSW 34 / 33; Saboteur 133 / 102; Terramex 77 / 107. Terramex no gana squares (mismo `drawn`), así que la diferencia es ruido de la máquina; no se ve costo propio de T2.
- **Para T3/T4**: una copia desenrollada de una sola fila con distancia fija repite la distancia en cada cuadro y hereda los ejes del búfer (como una copia que conserva la forma); y una misma instrucción puede alternar entre ejes (cuadros con la misma distancia) y squares (cuadros con otra), porque `copyGap` compara solo con la copia anterior.

## T3 (2026-12-19), en revisión: la puerta NO pasa
- `Trace.Landed(frame, cell, value, column, line, right, bottom)` (constructor de 5 = caja de un byte) y `Trace.landed()` vacío. `KeyFlow`: en el punto de T2 (`noAxis != 0`, destino 4000–57FF) junta por lugar la caja del cuadro (columna/línea mínima y máxima); la cierra al cambiar de cuadro (`beforeExecution`) o al pedir `landed()`, y anota si (valor en `mirror`, caja) difiere de lo último anotado. `KeyTrace.Reached` gana `landed` (constructor viejo de 2 queda); `KeyTrace.followed(cells, batch -> Reached)` junta reaches y caídas; `reached(...)` de siempre la usa. `KeyedTrace` con constructor nuevo (`landed`), `of` lo pasa, `landed()` override. La caja (máximo) se agregó como el respaldo que el plan nombra en los riesgos.
- Pruebas: `WhereItLandsTest` (7). Ojo: una tecla apretada en todos los cuadros no mueve nada (comportamiento ya existente), las pruebas alternan apretar/soltar. Suites `zx-trace` y `zx-map-techniques` verdes.
- Sonda `sondas-flujo/draconus-teclas/caidas.sh` + `src-caida/Caidas.java` (clases `clases-tb3`, `preparar-tb3.sh` compila este worktree). Draconus 3000 cuadros: 29 884 `Landed`, 37 celdas, 166 s (tb2 alcances ~150 s; sin `teclas.sh`). Serie en `caidas/tb3-draconus-3000.tsv`.
- Resultado: (M) y (D), con mínimo y con máximo, **no separan**: ED80 (M) mín col 12 / lín 78, máx 14 / 45; ED81 mín 2 / 29, máx 7 / 35; ED7E mín 22 / 205, máx 25 / 146; B586 mín 57 / 132. (D) da de más en los dos ejes en todas las celdas. (M) da "y" a casi todo.
- Por qué: (1) las celdas del jugador viajan juntas: ED80 y ED7E caen en la misma caja en 1050 de 1158 cuadros comunes, ED80 y 63BC 1049/1193, ED80 y ED81 860/1165: la copia trae todas a la vez y la caja no dice cuál la movió; (2) el área se copia por franjas que rotan cada cuadro (cajas de líneas 70–111, 110–183, 22–63, 54–127…), así que la línea cambia casi siempre y todo cambio de valor coincide con un cambio de línea; (3) la columna mínima se clava en 0/1 en muchos cuadros (otra cosa con los mismos lugares a la izquierda). Señal sí hay: con el mínimo, ED80 = v cae en la columna v (0F→14 63 veces, 1A→26 26, 0C→12 11), pero mezclada.
- Según la puerta: no se inventa una tercera cuenta en T3. Próximo paso a decidir con Fernando: (b) ancho de fila aprendido de los pares origen→destino de la copia, o (c) sin eje. King's Valley y Saboteur no se midieron (la puerta ya falla en Draconus; ~1 hora usada).

### Decisión de Fernando (2026-12-19) tras la puerta de T3
Opción (d): ajustar una línea entre el valor de la celda y dónde cae (columna/línea de `Landed`), con el mismo criterio de `ScreenAxis` (pendiente, offset, ≥90 % de aciertos), en vez de contar cambios (M)/(D). Primero medir en Draconus que separa ED80 (columna), ED81 (línea) y ED7E (ninguna); recién después tocar la elección (T4).

### T3, opción (d): una línea entre el valor y dónde cae (paso 1, sonda; 2026-12-19)
- Sonda sin JVM sobre la serie ya volcada: `sondas-flujo/draconus-teclas/src-caida/linea.py caidas/tb3-draconus-3000.tsv [todas]`. Usa la misma cuenta que `ScreenAxis`: las 14 pendientes más `v & 31` para columnas, offset, vuelta de byte (`going`), `best`. Sin fila empaquetada (pide la celda anterior). Se prueba con el mínimo y con el máximo de la caja, contando solo las caídas donde cambió el valor o todas.
- Solo las caídas donde cambió el valor: nada llega a 0,9. ED80: máx-col `v+2` 0,51, mín-col 0,23. ED81: ≤ 0,22. ED7E: ≤ 0,19. Solo 63C4/63C5 dan 0,98 (`v/8`, 91 caídas y 6 valores; son de la sala, no del jugador).
- Todas las caídas: **ED80 máx-col `v+2` 0,52** y **ED81 máx-fila `v+63` 0,51**: el eje correcto y lo mejor de cada una. ED7E ≤ 0,16, 63BC ≤ 0,27, B586 ≤ 0,28. El orden separa, pero el soporte queda lejos del 0,9 de `ScreenAxis`. Lo de la izquierda de la caja (el mínimo clavado en 0/1) y las franjas que van cambiando tapan la mitad de los cuadros.
- **No separa con el criterio de ScreenAxis** (≥ 90 %). Paso 2 no hecho: se trae el dato.

### Decisión de Fernando (2026-12-19) tras la opción (d)
Limpiar lo que se anota en `KeyFlow` (la caja de `Landed` cuenta solo los bytes que trae de verdad la celda, no toda la franja copiada) antes que bajar el umbral de 0,9. Remedir Draconus con la línea valor→caída.

### T3, limpiar lo que se anota (sondas; 2026-12-19)
- Interruptor TEMPORARIO en `KeyFlow.landsHere` (`-Dkeyflow.lands=all|changed|fresh|both`; por omisión `all` = T3). Agrega `reachedIn[]`, el cuadro en que cada byte tomó su `memReach`. Hay que sacarlo antes del commit.
- Draconus 3000 cuadros, `linea.py ... todas` (series en `caidas/tb3-{changed,fresh,both}.tsv`), soporte de la mejor línea:
  - `all`: ED80 col 0,52 · ED81 fila 0,51 · ED7E ≤ 0,16.
  - (1) `changed`, el byte de pantalla cambió: ED80 máx-col `v+2` 0,68 · ED81 máx-fila `v+63` 0,47 · ED7E ≤ 0,09.
  - (2) `fresh`, el origen tomó su alcance en este cuadro: **ED80 mín-col `v` 0,90 / máx-col `v+2` 0,91** (232 caídas) · ED81 máx-fila `v+63` 0,39 · ED7E ≤ 0,12 · 63BC ≤ 0,58 · B586 8 caídas.
  - (1)+(2) `both`: ED80 0,80 · ED81 0,36.
- La X llega con (2); la Y no. Lectura probable: la franja copiada en cada cuadro corta la caja arriba y abajo (la copia por franjas que van cambiando), así que la fila de la caja depende de qué franja tocó y no solo de ED81. La columna no sufre ese corte. (3), por instrucción de copia, no se probó: no ataca ese corte.
- Ningún candidato da las dos con ≥ 0,9: no se hizo el TDD en KeyFlow ni la función de ajuste. Se trae el dato.

### T3, caja recortada por la franja (2026-12-19): la lectura no se confirma
- Sonda `-Dkeyflow.lands=freshmark` (ya quitada): con `fresh`, marca las caídas cuya caja toca el borde de la caja de todo lo copiado desde fuera de la pantalla al mapa de bits en ese cuadro. Serie en `caidas/tb3-freshmark.tsv`; `src-caida/recorte.py` las separa.
- ED81 con `v+63`: recortadas 43, aciertan 5; enteras 171, aciertan 76 (0,44). ED80 con `v+2`: recortadas 44/41, enteras 188/171. Sin las recortadas: ED80 máx-col 0,91, **ED81 máx-fila 0,45**, ED7E ≤ 0,12. **Las que fallan no son las recortadas.**
- Lo que se ve en la serie: con ED81 = 48 fijo, la caja va de 71–78 a 98–110 de un cuadro a otro (arriba y abajo se mueven). Trae lugares de ED81 algo que sube y baja sin que ED81 cambie (animación del sprite, otra cosa dibujada con la misma dirección de búfer). No se investigó más.
- Paso 4: se sacó el interruptor. Queda como regla **fresh**: un byte copiado cuenta para la caída solo si su origen tomó su alcance en ese mismo cuadro (`reachedIn`); lo que el búfer guarda de un cuadro anterior no estira la caja. Prueba `whatABufferKeepsFromAnEarlierFrameDoesNotStretchTheBox` (fallaba sin la regla). Mejora la X de Draconus de 0,52 a 0,90/0,91. La función de ajuste de la línea no se hizo (la Y no llega).

### T3, por qué la Y no llega (diagnóstico; 2026-12-19; sin tocar el repo)
- `clases-tb3` regeneradas (regla fresh, sin interruptor). Sonda nueva `held.sh` + `src-held/Held.java` (`KeyTrace.held`: valores por cuadro) y cruce `src-held/cruce.py` contra `caidas/tb3-freshmark.tsv` (mismas caídas que fresh).
- (a) salto, **descartado** para lo que falla: en los cuadros 162–378, ED81 = 48, 63BC = 55–57 y 63B4 = 0 (sin salto) fijos, y aun así la caja va de 71–77 a 103–111. (b)/(c) no se separaron. El punto 1 (qué instrucción y qué origen estiran la caja) pide meterse en `KeyFlow` y no se hizo.
- Lo que sí se ve: **la caja de un cuadro es un pedazo del dibujo**. Los altos van de 4 a 42; arriba fijo con abajo creciendo, o abajo fijo con arriba creciendo. Cuántas cajas contienen la fila `v+43` de ED81, según el alto: ≥ 8 0,64; ≥ 16 0,83; ≥ 24 0,97; ≥ 32 0,98.
- Contando como `ScreenAxis.tally` (la caída suma en todas las filas o columnas de su caja, no en un borde): ED80 col `v+1` 1,00; ED81 fila 0,51. Contando, por eje, solo las cajas de al menos la mitad del alto (o ancho) mayor de la celda (`src-caida/enteras.py`, k = 0,5): **ED80 col `v` 1,00 (36 caídas, 17 valores); ED81 fila `v+43` 0,97 (95 caídas, 8 valores); ED7E col 0,36 y fila 0,66: ninguna**. Además 63BC fila 0,98 (copia sin pasos propios), ED7D fila 0,79, B586 ≤ 0,57. Con k = 0,6 o 0,75 quedan muy pocos valores (ED81 4 y 3).
- Propuesta mínima dentro del algoritmo (a decidir; no implementada): (1) la cuenta de `ScreenAxis` sobre la banda de la caja, como hace con las filas que cambian; (2) una caja más chica que la mitad del dibujo de esa celda no habla del eje, porque es un pedazo de la copia. Es filtrar datos con el tamaño del dibujo, que `ScreenAxis` ya mide (`size`). Falta comprobar que ED81 se mueve más que su alto (la regla "no sale de su tamaño" de `ScreenAxis.fit`) y medir King's Valley y Saboteur.

### T3, comprobaciones y `LandedLine` (2026-12-19) — T3 en revisión
- (a) `src-caida/control.py` (filtro de mitad del tamaño + soporte ≥ 0,9 + ≥ 20 caídas + ≥ 4 valores + que la línea se mueva más que el tamaño mayor de la caja), Draconus 3000: **ED80 col SÍ (1,00, se mueve 24 / ancho 8); ED81 fila SÍ (0,97, se mueve 248 / alto 42); ED7E no (0,36 / 0,66); B586 no; las constantes no** (caen solas por "valores < 4" y "no sale de su tamaño"). También pasan 63AF col 0,90 y 63BC fila 0,98 (copias del dibujo, a ver en T4 si tienen pasos propios).
- (b) Saboteur: **0 caídas** (no gana nada). King's Valley 3000 (175 s, 13 894 caídas, 20 celdas): **F275 col SÍ 0,98 (la X esperada)**; F273 fila 0,99 pero se mueve 64 con cajas de 167 de alto: no (la Y no sale); F274 no. Pasan además F2C1 col 1,00, F36C fila 1,00 y F36E col 0,98 (sin identificar; candidatas extra en T4).
- `libs/zx-map-techniques/.../techniques/LandedLine.java`: `LandedLine.of(cell, landed, rows)` → `Fact` `screen_column`/`screen_row`, o null. Hace la cuenta de `ScreenAxis` (pendientes, `v & 31` en columnas, vuelta de byte `going`, `best`, banda con `drawn.share`, perillas `changes.minimum`, `values.minimum`, `support.worth.pairing`) sobre toda la banda de cada caja. Descarta por eje las cajas menores que `A_PIECE = 0.5` del mayor tamaño de la celda y las celdas que no mueven la línea más que el tamaño del dibujo. `ScreenAxis`: `MIDDLE`, `going` y `best` pasan a ser de paquete, más `knob(name)` y `name()`. Sin cablear (T4).
- Prueba `LandedLineTest` (4): X por pedazos da columna; Y por pedazos da fila (offset 40); un puntero sin fórmula no da ninguna; una celda que no sale de su tamaño no da ninguna.

### T3, revisión de LandedLine (NEEDS_REVISION; 2026-12-19): con las correcciones ED81 no llega, se frenó
- El commit fe964dc tiene lo aprobado (Trace, KeyFlow, KeyTrace, KeyedTrace, WhereItLandsTest: 8 pruebas; zx-trace 266). `LandedLine` y su prueba no se tocaron en esta vuelta (siguen sin commit, con lo que la revisión marcó).
- Sondas `src-caida/control2.py` y variantes, sobre `caidas/tb3-freshmark.tsv` y `caidas/tb3-king-s-valley.tsv`. Cambios: tamaño típico = mediana; cajas entre la mitad y el doble de la mediana (o sin tope arriba); el movimiento se mide solo en las que aciertan; se cuenta por cambio de valor, por todas las caídas o por valor distinto.
- Draconus: **ED80 col 1,00 en todas las variantes** (72/72 por cambio, 27/27 por valor). **ED81 fila: 0,53 (8/15) por cambio, 0,58–0,66 con todas, 0,75–0,77 por valor**. ED7E fila 0,43–0,79 y col 0,15–0,42. El 0,97 anterior venía de que el máximo se quedaba con pocas cajas atípicas y de cuadros parados (58 con valor 0, anotados porque cambiaba solo la caja). El 248 del movimiento eran dos caídas que no acertaban (240 y 248); entre las que aciertan, ED81 se mueve 48 con alto 42.
- King's Valley: F275 col 0,93–1,00 y **F273 fila 0,94–1,00** en todas las variantes (con la mediana ya no lo tumba la caja de 167).
- Para después (minor de la revisión): con fresh se pierde lo que pasa por una copia intermedia; habría que heredar `reachedIn[origin]` en `KeyFlow`.

### T3, LandedLine corregida + 8000 cuadros + sonda por instrucción (2026-12-19)
- **A (sin commit)**: `LandedLine` reescrita según la revisión:
  - filtra por celda;
  - cuenta una caída por cambio de valor, como `ScreenAxis`;
  - tamaño típico = mediana; se cuentan las cajas entre `piece.share` (0,5) y su inverso de la mediana;
  - cuenta sobre toda la banda de la caja, con `going`;
  - el movimiento se mide solo donde la línea cae dentro de la caja, y tiene que superar max(banda, mediana);
  - `Decl` propio "where it lands" con la perilla `piece.share`; el `Fact` dice hits, samples, changes y usual.
  - `LandedLineTest`: 9 pruebas (banda frente a borde, caja de pantalla entera, `going`, `values.minimum` y `changes.minimum`, otras celdas no cuentan, y las 4 de antes). Atributos: `Landed` solo anota el mapa de bits (lo hace `KeyFlow`, ya commiteado), así que no hay prueba propia en `LandedLine`.
- **B (clase real, runner de la reina sin `Mut`)**:
  - Draconus 8000 cuadros (531 s, 6336 caídas; `caidas/tb3-draconus-8000.tsv`): ED80 `screen_column` v, 276/276 (278 cambios); 63AF col v 288/313; B580 col v 25/25. **ED81 nada**: 110 cambios en caja típica y fila 0,46 (sonda). Con más cuadros junta cambios, pero el soporte no sube.
  - Draconus 3000 fresh: ED80 col 72/72; 63AF col 72/78.
  - King's Valley 3000: **F275 col v/8 542/580, F273 fila v+1 165/165**; además F2C1 col v/8 1039/1041 y F36E col v/8 33/36.
- **C (sonda por instrucción, en el worktree temporal `scratchpad/wt-tb3i`; el repo no se tocó)**:
  - `KeyFlow.land` registra cuadro, pc, origen, destino y valor para ED81 (`-Dland.log -Dland.cell=ED81`; `preparar-tb3i.sh`, `caidas/log/`, `src-caida/porpc.py`). 228 cuadros, la fila `v+43` dentro en 123.
  - Todo llega por las mismas copias (D08D/D08F/D091, D089/D08B, D0A3–D0A7, D075–D07B: `LDI` desenrollados de D06E–D0AD).
  - **Con ED81 = 48 fijo, los orígenes en el búfer cambian de fila**: 6C81–6E07 en el cuadro 183 y 6EF7–7113 en el 288, una diferencia de 0x276 = 21 filas de 30. La pantalla se corre lo mismo (arriba 71 → 92). La copia es fiel. **Es el dibujo en el búfer el que pone los bytes de ED81 21 filas más abajo sin que ED81 cambie.**
  - En esos cuadros la Y en pantalla no es una línea sobre ED81 sola: la decide otra celda (salto, animación, o la posición dibujada 63BC/63BD con otra fuente).
  - Unir las cajas de un tramo de valor igual no lo arregla (ED81 0,53; 63BC 0,78).
- Para después: heredar `reachedIn[origin]` en las copias intermedias (minor 5 de la revisión).

### T3, fresh por pasada de copia en `KeyFlow` (2026-12-19; sin commit)
- Causa (oruga): el bucle de Draconus no va atado al cuadro; el cambio de cuadro corta a veces el dibujo del sprite y a veces la copia, y la regla fresh `reachedIn[origin] == frame` anotaba solo la intersección.
- `KeyFlow`:
  - **fresh** = el byte de origen tomó su alcance después de la última vez que fue copiado a la pantalla (`reachedAt[origin] > copiedAt[origin]`, contados en escrituras). Sigue excluyendo los restos del búfer que se recopian sin redibujar.
  - **pasada de copia**: copias de fuera de la pantalla al mapa de bits que no conservan la forma. Una pasada termina cuando una copia cae en una línea más arriba que la de la copia anterior (la copia vuelve a empezar desde arriba). Dentro de una línea, cualquier orden es una pasada; una copia que sube por la pantalla hace una pasada por línea. La caja se cierra por pasada (ya no al cambiar de cuadro); `Landed.frame` = cuadro en que empezó la pasada; `value` = el de la celda al caer (la pasada puede cerrarse después de que cambió).
- `WhereItLandsTest` (10): nuevas `aSpriteDrawnInTwoFramesAndCopiedAfterLandsWhole` y `aCopyThatCrossesTheChangeOfFrameLandsAsOneBox` (fallaban con el código anterior); las 8 de antes siguen. Suites `zx-method,zx-map-techniques,zx-trace` verdes (98 y 274, 1 skipped).
- Medición: clases `clases-tb3p` (`preparar-tb3.sh tb3p`, incluye el `LandedLine` en curso de T4), `caidas.sh` con `-Dtsv`, series `caidas/tb3p-*.tsv`, runner `LandedLine` real.
- Resultados (`LandedLine` real):

| Juego, cuadros | Celda | Eje | Línea | Aciertos |
|---|---|---|---|---|
| Draconus 3000 (14 729 caídas) | ED80 | columna | v | 168/168 = 1,00 |
| | **ED81** | **fila** | **v + 39** | **71/71 = 1,00** |
| | ED7E | — | — | ninguna |
| Draconus 8000 (1502 s) | ED80 | columna | v | 610/610 = 1,00 |
| | **ED81** | **fila** | **v + 39** | **415/427 = 0,97** |
| | ED7E | — | — | ninguna |
| King's Valley 3000 (1206 s) | F275 | columna | v/8 | 869/869 = 1,00 |
| | F273 | fila | v (antes v+1) | 203/203 = 1,00 |

- Extras que también pasan (para T4): Draconus 63AF col, 63B3 fila (`8v − 794`), 63BC fila `v+16`, y en 3000 B580–B5E1 (otros sprites); King's Valley F2C1 y F36E col v/8.
- Queda: algunas pasadas todavía se parten en dos (p. ej. ED81 cuadros 162/163: 72–78 y 79–111), seguramente porque dos rutinas de copia se intercalan por líneas; no tumba la línea. Los tiempos fueron altos (máquina cargada).

## T4 (2026-12-19), en revisión, sin commit
- `MovedByKeys.positions` recibe `t.landed()` y las celdas con `moved_by_key`. Una celda que alguna tecla movió en un sentido, **sin eje por la dirección**, que llega como square a alguna instrucción, toma `screen_column` → x y `screen_row` → y de `LandedLine.of`; sus sitios son las instrucciones de esos squares; el hecho dice "the axis measured where it lands" y lleva `landed` en la prueba. Lo que dice la dirección no se toca. `Decl.says` suma la frase.
- `PlayerByKeys`: para posiciones con `landed`, las escrituras de los alcances donde la celda está en `squares` cuentan por instrucción como columna (x) o fila (y). Las demás, igual que antes.
- Minors de `LandedLine`: pruebas `boxesFarLargerThanTheUsualOneDoNotHoldEveryLineForTheCell` (cota superior; falla si se saca `<= usual / piece`) y `landingsTheLineMissesDoNotTakeTheDrawingFurther` (240/248; falla si se cuenta el movimiento también donde la línea no acierta). `ScreenAxis.name()` borrado. `LandedLine.DECL` con `frozenIn("LandedLineTest")`.
- Pruebas nuevas `zx-trace/.../AnAxisMeasuredWhereItLandsTest` (6): X por columnas, Y por filas, sin línea no hay eje, una copia no es candidata, el eje de la dirección se queda, X e Y medidas se eligen juntas frente a una Y de señuelo. Suites (worktree HEAD + T4, sin el KeyFlow en curso): zx-map-techniques 98, zx-trace 270 (1 salteada), verdes.
- `tb4`: clases de un worktree temporal HEAD 8bc714d + los 4 archivos de T4 (`preparar-tb4.sh`), **sin** el arreglo de KeyFlow que se hace en paralelo. `Teclas.java` imprime además una línea `POS` por posición.
- Resultados en la tabla del informe de T4; resumen: Draconus X = ED80 (antes ED7E), Y nada (pendiente del arreglo de KeyFlow); King's Valley sin cambio (F274): todas sus candidatas, F275 incluida, ya tienen eje por la dirección, así que el eje medido no entra.
- Medición `tb4` (8000 cuadros; recortada a lo imprescindible por tiempo, ~1 h 40 con esperas del candado). En Draconus, "bien/otra" de la herramienta compara contra 63BD/63BC; el esperado es ED80/ED81.
  - Draconus: X **ED80** (0,419; antes ED7E), Y nada (**pendiente del arreglo de KeyFlow**); 18 candidatas (tb2 15: entran ED80, 63AF y B580 con eje medido); 632 s (tb2 439, máquina cargada).
  - King's Valley: X F274 (otra, igual), Y F273 bien; 35 candidatas (igual); 824 s (tb2 689).
  - Jack the Nipper II: 88E2/88E3 bien; 15; 424–443 s (tb2 306).
  - Three Weeks: 6CB6/6CB7 bien; 13; 555 s (tb2 485).
  - JSW: 85D3/85CF bien; 4; 44–49 s.
  - Sin medir (no pueden cambiar o por tiempo): Saboteur (0 caídas en T3), Switchblade (0 squares en T2), Terramex (sin squares nuevos en T2), Uwol (largo; sin sonda de alcances).
- Pendientes: (1) 63AF y B580 tienen `moved_by_key` propio (KEMPSTON RIGHT/LEFT), así que el filtro "con pasos propios" no las saca; no ganan, pero suman candidatas. (2) King's Valley: F275 ya es `position_x` por la dirección; para que gane haría falta que el eje medido también sirva para elegir entre candidatas que ya tienen eje (decisión de Fernando). (3) ED80 le gana a ED7E por el desempate (suma de escrituras de la columna, ahora con los squares), con las dos a 0,419: margen chico. (4) Sin prueba de punta a punta en `TinyZ80` (paso 6 del plan): toca `KeyFlow`, en arreglo por otro lado.

### T3, fresh por pasada: revisión (NEEDS_REVISION) y correcciones (2026-12-19; sin commit)
- **Pasada por dirección repetida** (major): la regla "la copia cae en una línea más arriba" dependía del sentido; una copia que sube mezclaba pasadas. Ahora `passOf[0x1800]` guarda la pasada de cada byte del mapa de bits, y una pasada termina cuando una copia cae en un byte ya copiado en ella; vale para copias que bajan, suben, van por direcciones o son de una línea. Cuentan **todas** las copias de fuera de la pantalla al mapa de bits, también las que conservan la forma y la primera de cada instrucción. Si no, la pasada arranca a mitad de la copia y queda corrida media pasada para siempre: las pruebas de dos filas daban cajas que mezclaban la columna de un cuadro con la del siguiente.
- **Seguir la pasada solo con copias que traen lugares** (minor 2): probado y descartado. Corre la pasada del mismo modo: el byte que trae la celda cambia de lugar de un cuadro a otro, así que no se repite, y cinco pruebas fallaron. Lo que sí quitó las pasadas partidas de ED81 (162/163) fue contar todas las copias: en `tb3q` no queda ninguna.
- `Landed.frame` = cuadro de la primera copia de la pasada; `value` = el de la celda en la última caída de la pasada. Javadoc de `Trace.Landed`, de `WhereItLandsTest` y de `KeyFlow` al día.
- `WhereItLandsTest` (12): nueva `aCopyThatGoesUpTheScreenLandsAsOneBox` (fallaba con la regla por línea) y `theLastPassIsNotedWhenTheLandingsAreAskedFor`. Las de dos cuadros piden ≥ 3 caídas, `column == right == value & 3` y paridad del cuadro. Suites `zx-method`, `zx-map-techniques` y `zx-trace` verdes (98 y 276, 1 skipped).
- Medición `clases-tb3q` con `LandedLine` real:

| Juego, cuadros | Celda | Eje | Línea | Aciertos (tb3p → tb3q) |
|---|---|---|---|---|
| Draconus 3000 | ED80 | columna | v | 168/168 → 168/168 |
| | ED81 | fila | v + 39 | 71/71 → 75/75 |
| | ED7E | — | — | ninguna |
| King's Valley 3000 | F275 | columna | v/8 | 869/869 → 937/937 |
| | F273 | fila | v | 203/203 → 233/233 |

- Draconus 8000 no se repitió.

### Cierre de la caja por pasada — commit 7d4fe02 (APPROVED en seguimiento)
- Pasada termina al recopiar un byte ya copiado en ella (`passOf`); se sellan todas las copias fuera→bitmap.
- Conocido: una escritura fuera→bitmap por cuadro (interrupción que imprime, o dibujo directo sobre zona del búfer) vuelve a partir por cuadro una pasada que cruza el cambio de cuadro. No empeora respecto de antes. Opción general si aparece: terminar la pasada solo cuando el byte repetido lo escribe una instrucción que alguna vez trajo lugares sin forma (marca por pc).
- Conocido: `copiedAt` también lo marcan copias con forma; un byte copiado con y sin forma en la misma vuelta deja de ser fresco en la segunda.
- King's Valley cambia la cantidad (F275 869→937, F273 203→233), no la relación.
- Pendiente: suite completa de zx-trace con el candado libre.

### T4, segunda vuelta (revisión NEEDS_REVISION, 2026-12-19), sin commit
- **Eje espurio por la dirección (sonda, sin tocar el repo)**: `sondas-flujo/draconus-teclas/eje.sh` + `src-eje/Ejes.java`, clases `clases-eje` (`preparar-eje.sh`, KeyFlow de HEAD instrumentado en un worktree temporal ya quitado). Draconus 3000 cuadros (~270 s; `eje/draconus-3000.txt`):
  - La columna de B586 (769), B596 (675), ED59 (396), ED7E (284), ED7D (89) y ED84 (71) sale **toda de `carried[2]`**; los bits 0-4 del registro de destino y el `told` de `FOUND_BY` no ponen nada. Los pcs son los LDI D06F–D0AD.
  - Causa: `KeyFlow.held` (KeyFlow.java:497-499 en la copia de trabajo) pasa a `own[0]` como columna el `memReach` del byte del búfer que lee el LDI. Solo descarta lo `mixed` (celdas que tocan a la vez la columna y las filas del búfer). Una celda que toca solo los 5 bits bajos de la dirección del búfer (de 30 por fila) llega como "columna" aunque el búfer no tenga la forma de la pantalla. En `reach` (KeyFlow.java:1480) esa columna se suma a `area[0]` al lado de los mismos lugares que T2 ya puso como `noAxis`/squares.
  - Propuesta (en KeyFlow, **no implementada**): en `reach`, `column = carried[2] & ~noAxis; rows = carried[3] & ~noAxis` (lo que el byte trae del `memReach` de su origen, en una copia con otra forma, va solo a squares). Medida en la sonda (`-Dsonda.fix`, `eje/draconus-3000-fix.txt`): ED7E, ED7D, ED84, ED80 y ED81 quedan en 0 columnas; B586 23, B596 17, ED59 1 (de otros pcs). Squares iguales.
  - MOSTLY generalizado (columna contra squares, sin implementar): la razón columna/squares es ≤ 0,0046 en todas (ED7E 0,0007, B586 0,0046). Con 4 a 1 perderían la columna ED7E, ED7D, ED84, ED59, B586, B596 (y ED81 en 8000 cuadros) y pasarían a la regla medida.
- `PlayerByKeys`: los squares de **toda** candidata cuentan en su eje (columna si x, fila si y), no solo los de las medidas. Javadoc y `says` lo dicen. Prueba `anXMeasuredWhereItLandsAndOneByItsAddressAreWeighedAlike` (falla si solo cuentan los de las medidas). El informe abre con `told <celda> <eje> <bits> column <n> row <n>` por candidata, y `Teclas.java` lo imprime como `TOLD`.
- `MovedByKeys`: javadoc de `positions` dice que una celda medida entra en `sites` y puede volver ambigua una posición por la dirección dibujada en los mismos pcs con la misma tecla. `frozenIn` de los dos suma `AnAxisMeasuredWhereItLandsTest`.
- Pruebas: `aCellTheKeysOnlyAffectIsNoCandidateEvenIfItLandsOnALine` (falla sin `movedOneWay`); comentario del señuelo corregido (empata en distancia y gana por dirección menor). Suites (worktree HEAD + T4): zx-map-techniques 98, zx-trace 272 (1 salteada), verdes.
- Sin remedir `teclas.sh`: con squares para todas, la X de Draconus puede volver a ED7E (ED7E 410 201 squares + 284 columna contra ED80 423 948 squares: ganaría ED80 por poco); a confirmar junto con el arreglo de KeyFlow.

### T4, tercera vuelta (2026-12-19), sobre HEAD 7d4fe02, sin commit
- **Arreglo en `KeyFlow.reach`**: `ofTheBuffer` = lugares del `memReach` del origen cuando la copia va de fuera de la pantalla a la pantalla sin conservar la forma (incluye el primer byte de cada instrucción, donde `noAxis` es 0); `column = carried[2] & ~ofTheBuffer`, `rows = carried[3] & ~ofTheBuffer`.
  - Sonda por vía (`eje/draconus-3000-via.txt`): la columna espuria de ED7E no viene de `held` ni de `found(regArea)` del LDI: viene de **`memArea[origin][2]`**, lo que el byte del búfer trajo de su dibujo (un gráfico leído en una dirección hecha con un valor que se leyó de un byte ubicado por la posición).
  - Pruebas en `ScreenReachTest`: `whatABufferWithAnotherLayoutCarriedFromItsDrawingIsNoColumnOfTheScreen` (fallaba: horizontal [CELL] en 5 alcances) y `aCopyThatKeepsTheLayoutFrameAfterFrameStillBringsTheAxes` (12 cuadros, LDIR: hereda el eje, sin squares). Suites: zx-map-techniques 98, zx-trace 278 (1 salteada), verdes.
- `tb4b` (clases de este árbol, `preparar-tb4b.sh`), **Draconus 8000 cuadros, 375 s: cambia la Y y se paró la medición** (sin Three Weeks, JN2, King's Valley ni JSW):
  - X **ED80** (0,419; ED7E 0,419 empata y queda segunda por columna 1 514 402 contra 1 545 508). ED7E baja de 30 a 9 sitios.
  - **ED81 ya es `position_y` medida** (0,196 bits, fila 1 433 319), pero la Y elegida es **63BC** ("draws the row in 0,98 of what ED80 draws the column of"; 0,363 bits, fila 1 520 468), también `position_y` medida y con `moved_by_key` propio (KEMPSTON RIGHT/LEFT).
  - 18 candidatas: entran con eje medido 63BC, B581, B590, B5A0/B5A1, B5B0, B5C0 (xy), B5D0; salen por el arreglo ED81-x, ED7D, ED84, B597, B5A7, B5B6, B5C6, ED8F, ED99.

### T4, cuarta vuelta (2026-12-19): el eje medido también elige entre las que ya tienen eje (decisión de Fernando), sin commit
- Regla (la más simple que hace ganar a F275; no toca cómo se pesa `told`):
  - `MovedByKeys`: una celda con eje por la dirección que además cae en pantalla y cuya línea (`LandedLine`) es de ese mismo eje lleva `confirmed` (`screen_column`/`screen_row`) en la prueba. Una línea de otro eje no confirma nada ni cambia el eje.
  - `PlayerByKeys`: si alguna candidata a columna tiene su columna confirmada por la pantalla (`landed` o `confirmed` con `screen_column`), la X se elige solo entre esas; después, `told` y el desempate como siempre. Solo la X; la Y no cambia de regla.
  - No es un desempate: en King's Valley F275 dice 0,636 bits y F274 0,834. F274 sale porque su caída no sigue ninguna línea de columna.
- Pruebas: `ofTwoXThatTellAsMuchTheOneWhoseLandingConfirmsTheColumnIsTheX` (PlayerByKeysTest), `aCellWhoseLandingFollowsTheAxisOfItsAddressHasItConfirmed` y `aLandingAlongAnotherAxisConfirmsNothing` (AnAxisMeasuredWhereItLandsTest); las dos primeras fallaban. `anXMeasuredWhereItLandsAndOneByItsAddressAreWeighedAlike` ahora da a la X por la dirección su columna confirmada (si no, la regla nueva la decide). Suites: zx-map-techniques 98, zx-trace 281 (1 salteada), verdes. `Teclas.java` marca `[confirmed …]` en las líneas `POS`.
- `tb4c` (clases de este árbol, 8000 cuadros):

| Juego | X | Y | Bits de la X | Candidatas | Segundos |
|---|---|---|---|---|---|
| King's Valley | **F275 bien** (antes F274) | F273 bien | 0,636 | 35 | 507 |
| Draconus | ED80 (esperada) | 63BC (esperada ED81; igual que tb4b) | 0,419 | 18 | 424 |
| Three Weeks | 6CB6 bien | 6CB7 bien | 0,919 | 13 | 415 |
| Jack the Nipper II | 88E2 bien | 88E3 bien | 0,831 | 15 | 306 |
| JSW | 85D3 bien | 85CF bien | 0,105 | 4 | 35 |

- King's Valley: confirmadas F275 (columna), F2D7 (columna), F36E (columna) y F273 (fila). Draconus: la regla deja fuera a ED7E (sin línea), así que ED80 ya no gana por el desempate sino por la confirmación. La Y de Draconus (63BC contra ED81) sigue en investigación; esta regla no la cambia.

## Tras T4 (52892c1): lo que se copió no es paso propio (2026-12-19), sin commit
- `KeyFlow.keeps` con `boolean[] given` (arreglo de la oruga, `keeps/kf4`): una escritura que parte del valor que una copia de otra celda acaba de darle no es paso propio y conserva las teclas de la fuente. Prueba `MovedByKeysTest.aCellCopiedFromAnotherEveryFrameAndShiftedIsNoCandidateAndKeepsTheKeysOfItsSource` (falla sin el arreglo; las de 192-230 siguen).
- De la revisión de T4: `aRowByTheAddressLandingOnAColumnLineIsNotConfirmed`, `aConfirmedXThatTellsClearlyLessIsStillTheX` (fija el caso King's Valley; cambiará si Fernando pide un resguardo) y `PlayerByKeys.names(...)` en lugar de `String.valueOf(...).contains`.
- Sondas de la oruga copiadas a `sondas-flujo/draconus-teclas/keeps/` (`src/Sonda*.java`, `kf4/`, `sonda-*.txt`).
- Suites: zx-map-techniques 98, zx-trace 284 (1 salteada), verdes.
- `tb4d` (clases de este árbol, `preparar-tb4b.sh tb4d`, 8000 cuadros, ~1 h 50): **ninguna elección empeora**.

| Juego | X | Y | Bits de la X | Candidatas (base) | Segundos |
|---|---|---|---|---|---|
| Draconus | ED80 | **ED81** (antes 63BC) | 0,419 | 15 (tb4c 18) | 400 |
| King's Valley | F275 bien | F273 bien | 0,636 | 35 (35) | 478 |
| Three Weeks | 6CB6 bien | 6CB7 bien | 0,919 | 13 (13) | ~510 |
| Jack the Nipper II | 88E2 bien | 88E3 bien | 0,831 | 14 (15) | 287 |
| JSW | 85D3 bien | 85CF bien | 0,105 | 4 (4) | 34 |
| Saboteur | 9C41 bien | 9C40 bien | 0,617 | 33 (tb2 33) | 93 |
| Exolon | 82F5 bien | 82F6 bien | 0,613 | 196 (tb1 200) | 490 |
| Abu Simbel | 976E bien | 9786 bien | 0,343 | 17 (tb0 13) | 94 |
| Dynamite Dan | C873 bien | C872 bien | 0,057 | 75 (tb1 76) | 154 |
| Terramex | 5B04 bien | 5B05 bien | 0,846 | 7 (tb2 7) | 76 |
| Uwol | CBF0 bien | **CBF2 bien** (tb2 CB47 otra) | 0,284 | 17 (tb2 31) | 176 |

- Draconus: salen 63AF, 63BC y ED7E de candidatas; ED81 fila 1 547 036 (antes 1 433 319). Ni ED91 ni B5x3 aparecen como candidatas.
- Pendiente: Abu Simbel gana 4 candidatas (13 → 17, contra tb0; sin líneas POS en la base, no se separó si es por keeps o por T4). Sin cambio de elección. Switchblade no se midió.

### Arreglo de keeps, revisión (2026-12-20), sin commit
- Pruebas nuevas en `MovedByKeysTest`: `aCellGivenAnotherValueOnceAndThenMovedByTheKeyIsItselfFromItsSecondStep` (disparo: dado una vez, propio desde el segundo paso; mata `given[address] |= …`) y `aCellSetToAConstantAndMovedByTheKeyIsItselfFromItsFirstStep` (mata `given[address] = !back`). Las dos mutaciones verificadas: cada una tumba su prueba y nada más. Ojo para pruebas así: hay que alternar apretar/soltar (una tecla apretada siempre no mueve nada).
- Javadoc de `keeps` completo: el valor dado deja de serlo al primer cambio en su lugar; una constante no cuenta como dada; ejemplo general (copia de trabajo de una coordenada) con Draconus como caso.
- Suites: zx-map-techniques 98, zx-trace 286 (1 salteada), verdes. `KeysOfTheGamesTest` (JSW y Dynamite Dan; no trae Draconus): 2/2 verdes, 288 s.
- **Límites conocidos de keeps**:
  - (a) Un segundo corrimiento en el mismo cuadro cuenta como paso propio vacío y corta las teclas de la fuente. Regla general posible: que deje de ser dado cuando conserva su valor de una lectura de teclas a la siguiente, no al primer cambio.
  - (b) Una celda que cada cuadro recibe un valor ajeno y después se mueve en su lugar pierde todos sus pasos propios.
- T5, mediciones:
  - Switchblade (`tb4e`, 8000): 5D01/5D00 bien, 35 candidatas (tb2 35), 127 s. Sin cambios.
  - Abu Simbel: con HEAD 52892c1 (`clases-t52`, sin keeps) 13 candidatas; con keeps (tb4d) 17. **Las 4 netas vienen del arreglo de keeps**: entran FEEF (x), FF02 (y), FF03 (x), FF16 (y), FF17 (x), todas en la zona de la pila y con `told` ≤ 0,038; sale 97DE (x, 0,022). La elección (976E/9786, 0,343) no cambia. Los bytes de la pila pasan por el camino de PUSH/POP (`memOrigin` en KeyFlow.java ~1220, que no toca `given`): a mirar si sobran.
