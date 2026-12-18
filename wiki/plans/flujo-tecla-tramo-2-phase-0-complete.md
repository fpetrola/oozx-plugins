## Phase 0 Complete: Herramientas — que la medición no mienta

Se arreglaron las sondas de medición, fuera del repo. Wally BC6C ya da SI, que antes ocultaba el corte a 260 caracteres. La base q0 sobre HEAD 2c42fdf da los mismos números estrictos que p9c: 11 / 13 / 9.

**Files created/changed:** (todos en ~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/, fuera del repo)
- alcance.sh (sin `cut -c1-260`)
- etapas.sh (la última línea imprime el criterio estricto de resumen-etapas.py)
- resumen-etapas.py (etiquetas q0…q8)
- hechos-banco.py (nuevo, 21 líneas: corre hechos.sh en los 24 juegos → analisis-salida/hechos-<etiqueta>/<juego>.tsv)
- hechos.py (--cambios A B)

**Functions created/changed:** —

**Tests created/changed:** — (68 pruebas del seguidor en verde dentro de etapas.sh =q0)

**Medición:** alcance-q0 = p9c en el criterio estricto (11 limpias / 13 dos teclas / 9 juegos). `hechos.py --cambios p9c q0`: solo Wally BC6C (un lado → SI) y BC70 (SI, con más teclas). Base de hechos: analisis-salida/hechos-q0/, 1837 hechos.

**Review Status:** Sin revisión formal: no hay código del repo; la aceptación del plan está medida.

**Git Commit Message:** — (no hay cambios en el repo)
