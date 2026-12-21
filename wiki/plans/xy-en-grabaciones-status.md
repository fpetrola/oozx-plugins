# Estado: X/Y del jugador en grabaciones nuevas
- **Current Phase**: Implementation (G4 y G5)
- **Plan Phases**: 5 de 9
- **Last Action**: G3 commiteada (56a5c10): Saboteur 2 por teclas 96D3/96D4, los 34 sin cambios. G0 cerrada con notas.
- **Next Action**: G4 (regla del redibujado; arreglar su test en Redraws.around y terminar el volcado) y G5 (listar relojes por juego).

## Cómo retomar
`claude --agent dodo` y pedir: "ejecutá el plan wiki/plans/xy-en-grabaciones-plan.md desde wiki/plans/xy-en-grabaciones-status.md".

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| G0 | Base y herramientas: sondas a un lugar que dure, medir 34 + 3 con HEAD | ✅ Hecha: herramientas en `investigacion/tools/mapas/sala/grabaciones/`, base `g0-teclas` |
| G1 | Abrir la grabación con la instantánea afuera (Saboteur 2, 8 de 9) | ✅ Commit 8237bda |
| G2 | La regrabación de `RzxRecorder` repite exacto (fetch por cuadro) | ✅ Commits 15691e9 y 580c6a8; medida completa (34 + 3) igual a G0 |
| G3 | `MovedByKeys.rowWidth` lee con signo (Saboteur 2 por las teclas) | ✅ Aprobada: Saboteur 2 bien (96D3/96D4); 34 de 34 iguales a G0 |
| G4 | Desempate de `OnScreenPairs.Pair.wins` (Saboteur 2, la Y no pasa a 664E) | ✅ Aprobada: Saboteur 2 Y 96D4 hasta el final, Avalon EB00/EAFF; 34 sin pérdidas (Wally cambia de un par equivocado a otro) |
| G5 | El reloj es el paso del juego, no la lectura de cada cuadro (Game Over) | 🔄 Test y arreglo listos (Game Over: reloj A5EC); listando relojes 7 de 37, frenado por memoria |
| G6 | Avalon: por qué da PROVEN falso al principio y tarda 10000 tics | ⬜ Pendiente |
| G7 | Tiempo y memoria del mapa en vivo (`leapAgain`, `KeysFollowed`, `KeyTrace`) | ⬜ Pendiente |
| G8 | Cierre: medir todo contra G0 y prueba de Fernando en el emulador | ⬜ Pendiente |

## Notas
- G0 (base, HEAD 52f3fea compilado desde un worktree aparte, `clases-g0`): sondas en `~/detodo/spectrum/investigacion/tools/mapas/sala/grabaciones/` (no es git: sin commit); `xy-nuevos.tsv` con los 3; `base-g0.sh`; tabla en `grabaciones/base.md`. Los scripts aceptan `LISTA=grabaciones/xy-nuevos.tsv`; `preparar.sh` acepta `W=<árbol>`. Arreglado `vivo.sh`: el `timeout 900` iba antes de `flock` y cortaba juegos esperando el candado (6 rellenados).
  - 34 (35 filas): sala 24 probadas / 6 sin probar / 5 nada; teclas X 33, Y 33, ambas 32; pantalla X 14, Y 19, ambas 13, 20 con sala.
  - Game Over (los 2): sala sin traducir X/Y; teclas B762/B764 bien; pantalla nada. Saboteur 2 (sabot2_8): sala 6562 AMBIGUOUS; teclas 91CE/96D6 mal; pantalla X 96D3 bien, Y 664E mal. Avalon: sala nada; teclas EB04/EABF mal; pantalla EB00/EAFF bien (466 s).
  - Tiempo de CPU: sala 34 ~7 min, teclas 34 ~2,3 h, vivo 34 ~22 min, los 3 ~50 min. Con el candado compartido con otras sesiones, la corrida completa tardó ~12 h de reloj (teclas 34: 4 h; vivo 34: 6 h).
- Plan y reglas: `xy-en-grabaciones-plan.md`. Es la fase S5 de `sala-con-xy-conocidas-plan.md`.
- En este archivo, una sola tabla: el monitor toma como fila toda línea que empiece con una barra vertical.
- Respuesta anotada antes: Game Over B762/B764 (sala BEB4/BEB2), Saboteur 2 96D3/96D4 con signo (96D5/96D6 = 32·Y + X, AB37 copia de X, 664E señuelo), Avalon EB00/EAFF. Fernando delegó las decisiones (seguí sola).
- Paralelo: se pueden escribir a la vez G1, G3 y G5, y después G2 y G4; cada una entra al árbol y se mide sola (el candado pone las mediciones en fila). Orden de entrada: G1, G2, G3, G4, G5, G6, G7.
- Medición: `ciclo.sh <etiqueta> [antes]` (sala, sin envolver en flock), `teclas.sh`, `vivo.sh` en `~/detodo/spectrum/investigacion/tools/mapas/sala/`.
- Otra sesión trabaja en este árbol en gfx-por-juego: no tocar `devices/spec256`, `devices/all`, `tools/games` ni sus planes; commits solo con los archivos de la fase.
- Preguntas abiertas: las 6 del plan (X/Y verdaderas; seguir el RZX original o regrabar; reloj o ventana; velocidad 20000; vecinas de la grabación en el game browser; demora aceptable en Avalon).
