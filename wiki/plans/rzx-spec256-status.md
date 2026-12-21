# Estado: una grabación RZX con sus colores de Spec256
- **Current Phase**: Complete
- **Plan Phases**: 3 de 3
- **Last Action**: F3 aprobada en segunda revisión y commiteada; plan cerrado.
- **Next Action**: prueba manual de la ventana de RZX (Fernando).

## Cómo retomar
`claude --agent dodo` y pedir: "ejecutá el plan wiki/plans/rzx-spec256-plan.md desde wiki/plans/rzx-spec256-status.md".

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| F1 | La interrupción bajo RZX la toman los nueve procesadores (`LockstepZ80`) | ✅ Aprobada y commiteada |
| F2 | La grabación encuentra sus colores: al lado del `.rzx` (A) o elegidos a mano (B), también tras `rewind()` | ✅ Aprobada y commiteada |
| F3 | Spec256 en 128K: planos por banco, `.GF0`–`.GF7`, pantalla mostrada; Three Weeks coloreado desde la grabación | ✅ Aprobada y commiteada |

## Notas
- En este archivo, una sola tabla: el monitor toma como fila toda línea que empiece con una barra vertical.
- Todo el cambio va en P (`oozx-plugins-analisis`); no se toca el núcleo ni se hace `mvn install`.
- JVM pesada y `mvn` solo bajo `flock /tmp/claude-1000/jvm-pesado.lock nice -n 19`, heap chico, con ≥ 2 GB libres; nunca `jvm-pesado.lock.1`.
- Colores: `/home/fernando/detodo/spectrum/Spec256-Games/TreeWeeks128k/`. Grabación: `/home/fernando/detodo/spectrum/rzx-top/5239/threeweeks.rzx`. El nombre base no coincide (pregunta 1 del plan).
- `.gfx` = bancos 5, 2 y el paginado en el SNA (0); `.GFn` = banco n y gana sobre el `.gfx` (zxpoly). `.GF0` y el tercio del `.gfx` difieren en C440–D01F (1854 direcciones).
- Sondas de la investigación (se pueden borrar): `/tmp/claude-1000/s/582235829854/scratchpad/an.py`, `/tmp/claude-1000/s/582235829854/scratchpad/an2.py`, `/tmp/claude-1000/s/582235829854/scratchpad/an3.py`.
