## Phase 4a Complete: Censo (solo lectura)

Las 12 SI son candidatas (celda self con tecla), pero 16/24 juegos pasan de 19 candidatas que llegan a pantalla; reciclar no alcanza. Fernando eligió criba + tandas.

**Files created/changed (fuera del repo):**
- sondas-flujo/censo/src/com/fpetrola/z80/analysis/CensoF4a.java, censo-banco.py, censo-resumir.py, verdad-ejes-armar.py
- sondas-flujo/verdad-ejes.tsv (80 filas, 7 en conflicto)
- analisis-salida/censo-f4a/<juego>.txt, tabla-censo.tsv

**Hallazgos:** atributos en los 24 juegos; LDIR a pantalla en 21; PUSH a pantalla en 3; búfer (solo contenido) en JSW, Wally, Horace, Rex, JSW II — JSW 85D3 depende de F4c; grupos (pc, alcance) 14–4042; memoria con taint ≤ 1028 MB. Bits 11–12 no verificables con taint por registro.

**Review Status:** sin revisión (solo lectura)

**Git Commit Message:** sin commit
