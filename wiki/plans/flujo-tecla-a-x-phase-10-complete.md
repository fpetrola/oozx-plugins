## Phase 10 Complete: «Gana la más cercana» en MovedByKeys — diagnóstico, sin cambio de código

F10a midió qué regla de MovedByKeys descarta cada hecho: de las 11 variables limpias estrictas, 9 ya dan SI y las dos que faltan (Monty FF02/FF03) las descarta `fewest`, porque las celdas del barrido de teclado de la ROM (5C01–5C06) llegan con 0 guardados. Se probaron dos reemplazos; los dos arreglan Monty pero traen mucho ruido, y Fernando decidió cerrar sin cambio.

**Files created/changed:**
- (ninguno en el repo)
- investigacion/reports/Diagnóstico F10a - qué regla de MovedByKeys descarta cada hecho.md
- sondas-flujo/diagnostico-f10a.sh, src-trace/SondaDiagnosticoF10Test.java
- sondas-flujo/variantes/f10b-sin-fewest.diff, f10b-opcion-c.diff
- analisis-salida/hechos-f10b/{antes,despues,c}.tsv

**Variantes medidas (24 juegos):**
| | Sin `fewest` | Opción C (portadoras no suman salto) |
|---|---|---|
| Monty FF02/FF03 | → SI | → SI |
| Variables que dejan SI | 0 | 0 |
| JtN II hechos moved | 23 → 830 | 23 → 798 |
| Variables de sistema 5C00–5CFF | sí (Three Weeks, Zorro, Abu Simbel, Saboteur 5C78, Finders) | sí (Three Weeks 51, …) |
| Líneas | MovedByKeys −3 | KeyFlow +12; rompe `stores` de aKeyKeptInMemoryBeforeItIsUsedMovesThroughOneStore |

A y B no arreglaban ninguna de las dos (no son familias de copias).

**Tests created/changed:** aCellBehindAnIntermediateByteOfTheKeyIsStillReported, guardada en las dos variantes (no en el repo).

**Pendiente:** un filtro de ruido determinista (± k que se repite con la misma tecla; variables de sistema) antes de volver a sacar `fewest`. Switchblade 5E1D (una sola escritura desplaza a tres celdas) es el mismo tema.

**Review Status:** Decisión de Fernando: cerrar sin cambio.
