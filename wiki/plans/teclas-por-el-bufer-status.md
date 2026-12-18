# Estado: teclas por el búfer (Draconus)
- **Current Phase**: Planning (espera revisión de Fernando)
- **Plan Phases**: 0 de 6 (T0–T5)
- **Last Action**: plan escrito (2026-12-18) a partir del diagnóstico "Draconus por las teclas".
- **Next Action**: Fernando revisa el plan y las 5 preguntas; después T0 (base `tb0` y sonda de lecturas).

## Cómo retomar
`claude --agent dodo` y pedir: "ejecutá el plan wiki/plans/teclas-por-el-bufer-plan.md desde wiki/plans/teclas-por-el-bufer-status.md".

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| T0 | Base `tb0` en los 14 y sonda de lecturas del puerto en los 34 | ✅ Hecha (2026-12-18) |
| T1 | Pieza 3 (C): las teclas valen solo en los cuadros en que el juego las leyó | ⬜ Pendiente |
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
