# Estado: una grabación RZX con sus colores de Spec256
- **Current Phase**: Implementation — F1 aprobada
- **Plan Phases**: 1 de 3
- **Last Action**: F1 implementada y aprobada (73 tests verdes); falta el commit de Fernando.
- **Next Action**: commit de F1; después F2 (asociar colores al `.rzx`).

## Cómo retomar
`claude --agent dodo` y pedir: "ejecutá el plan wiki/plans/rzx-spec256-plan.md desde wiki/plans/rzx-spec256-status.md".

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| F1 | La interrupción bajo RZX la toman los nueve procesadores (`LockstepZ80`) | ✅ Aprobada, pendiente de commit |
| F2 | La grabación encuentra sus colores: al lado del `.rzx` (A) o elegidos a mano (B), también tras `rewind()` | ⬜ Pendiente |
| F3 | Spec256 en 128K: planos por banco, `.GF0`–`.GF7`, pantalla mostrada; Three Weeks coloreado desde la grabación | ⬜ Pendiente |

## Notas
- En este archivo, una sola tabla: el monitor toma como fila toda línea que empiece con una barra vertical.
- Todo el cambio va en P (`oozx-plugins-analisis`); no se toca el núcleo ni se hace `mvn install`.
- JVM pesada y `mvn` solo bajo `flock /tmp/claude-1000/jvm-pesado.lock nice -n 19`, heap chico, con ≥ 2 GB libres; nunca `jvm-pesado.lock.1`.
- Colores: `/home/fernando/detodo/spectrum/Spec256-Games/TreeWeeks128k/`. Grabación: `/home/fernando/detodo/spectrum/rzx-top/5239/threeweeks.rzx`. El nombre base no coincide (pregunta 1 del plan).
- `.gfx` = bancos 5, 2 y el paginado en el SNA (0); `.GFn` = banco n y gana sobre el `.gfx` (zxpoly). `.GF0` y el tercio del `.gfx` difieren en C440–D01F (1854 direcciones).
- Sondas de la investigación (se pueden borrar): `/tmp/claude-1000/s/582235829854/scratchpad/an.py`, `/tmp/claude-1000/s/582235829854/scratchpad/an2.py`, `/tmp/claude-1000/s/582235829854/scratchpad/an3.py`.
