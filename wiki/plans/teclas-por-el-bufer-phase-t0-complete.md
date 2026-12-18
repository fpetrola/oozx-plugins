## Phase T0 Complete: Base y lecturas del puerto

Base `tb0` medida sobre HEAD 4f4edb6 en un worktree aparte (14 juegos) y sonda nueva `Lecturas` sobre los 35. Con lecturas reales del puerto, ED80 pasa de 0,0925 a 0,419 y B586 baja de 0,306 a 0,112; ED7E queda casi empatada (0,4187). T1 no necesita rediseño: Draconus lee desde su bucle principal, no en la interrupción.

**Files created/changed:**
- ~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/draconus-teclas/ (sondas, Lecturas.java, lecturas.sh, preparar-tb0.sh)
- ~/detodo/spectrum/investigacion/tools/mapas/sala/resultados/tb0/
- wiki/plans/teclas-por-el-bufer-status.md

**Functions created/changed:**
- Sonda `Lecturas` (fuera del repo)

**Tests created/changed:**
- Ninguno (fase de medición)

**Review Status:** sin revisión de código (solo medición)

**Git Commit Message:**
chore: base de las teclas y lecturas reales del puerto

- Estado del plan con la base de 14 juegos y las lecturas del puerto
