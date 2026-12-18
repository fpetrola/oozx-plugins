# Estado: teclas por el búfer (Draconus)
- **Current Phase**: T1 en revisión
- **Plan Phases**: 1 de 6 (T0 hecha; T1 en revisión)
- **Last Action**: T1 implementada y medida (`tb1`), sin commit.
- **Next Action**: revisión de T1 (y decidir el empate ED7E/ED80 de Draconus); después T2.

## Cómo retomar
`claude --agent dodo` y pedir: "ejecutá el plan wiki/plans/teclas-por-el-bufer-plan.md desde wiki/plans/teclas-por-el-bufer-status.md".

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| T0 | Base `tb0` en los 14 y sonda de lecturas del puerto en los 34 | ✅ Hecha (2026-12-18) |
| T1 | Pieza 3 (C): las teclas valen solo en los cuadros en que el juego las leyó | ✅ Aprobada y commiteada |
| T2 | Pieza 1 (A): la copia que no conserva la forma lleva los lugares como squares sin eje | ⬜ Pendiente |
| T3 | Pieza 2, primera mitad: anotar dónde cae (`Landed`) y elegir la cuenta del eje | ⬜ Pendiente |
| T4 | Pieza 2, segunda mitad: eje medido donde cae en `MovedByKeys` y `PlayerByKeys` | ⬜ Pendiente |
| T5 | Cierre: los 14 completos, `KeysOfTheGamesTest`, en vivo y notas | ⬜ Pendiente |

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
