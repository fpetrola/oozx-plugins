## Phase 1 Complete: Diagnóstico del ruido de MovedByKeys (solo lectura)

Los 2.411 hechos que aparecen al sacar `fewest` se clasificaron por causa: (a) ROM 67, (b) control 39, (c) escritura única 1.099, (d) contador (mismo signo con toda tecla que llega, ≥2 teclas) 812, (e) otra 394 (16,3 %). KeyFlow ya emite escrituras sin tecla apretada: el control no pide cambiar KeyFlow.

**Files created/changed:** (fuera del repo)
- investigacion/reports/Diagnóstico F1 tramo 2 - de qué causa es el ruido de MovedByKeys.md
- sondas-flujo/src-trace/SondaRuidoF1Test.java, ruido-f1.sh, ruido-banco.py, ruido-clasificar.py, ruido-si.py
- analisis-salida/ruido-f1/ (clasificado.tsv)

**Hallazgos:**
- (e) queda bajo 20 % solo con la (d) amplia; con la (d) literal (todas las teclas del juego) (e) sube al 49 %.
- (b) simple saca de SI a Kokotoni 792A (gravedad sin tecla) y Dan Dare C013; la forma `ge-none` (el control cuenta solo si ocurre al menos tantas veces como la tecla) conserva las 12 SI y Monty.
- Monty FF02/FF03 son (e): quedan SI sin fewest con (a)+(c)+(d).
- Hipótesis: JtN II no es (b) (es c+d); Monty no es (a); Wally sí es (c); Switchblade no es (c).
- Recomendación: (a)+(c)+(d) amplia (82 % del ruido, conserva las 12 SI), (b) solo como `ge-none`, no filtrar (e).

**Review Status:** Solo lectura; repo sin cambios.

**Git Commit Message:** —
