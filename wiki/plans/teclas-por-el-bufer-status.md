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
| T0 | Base `tb0` en los 14 y sonda de lecturas del puerto en los 34 | ⬜ Pendiente |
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
