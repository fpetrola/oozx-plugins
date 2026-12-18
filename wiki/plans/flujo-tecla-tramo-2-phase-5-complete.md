## Phase 5 Complete: El cruce, el eje y la raíz; sacar `fewest`

Una celda movida por la tecla que además decide dónde se dibuja es posición; el eje sale de qué bits de la dirección decide (columna X, filas Y). Se sacó `fewest`. Regla de la compañera (otra tecla mueve la celda que solo alcanza las filas) y marca de raíz ambigua.

**Files created/changed:**
- libs/zx-map-techniques/src/main/java/com/fpetrola/z80/method/techniques/MovedByKeys.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyTrace.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/ScreenReachTest.java

**Medición:** q5b contra la verdad corregida (oráculo 2026-12-10): X 17/26, Y 16/24, cambiado 0, xy 25. Las 241 sobrantes clasificadas desde el desensamblado (`sobrantes-q5b-clasificados.tsv`): ninguna es X/Y del jugador. Jack the Nipper II: dibuja en búfer, razón escrita.

**Review Status:** APPROVED (Fable, con las dos correcciones de la revisión 1)

**Git Commit Message:**
feature: la posición sale del cruce entre tecla y pantalla (f392368)
