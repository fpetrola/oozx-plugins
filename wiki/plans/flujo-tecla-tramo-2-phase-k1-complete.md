## Phase FK1 Complete: La tecla apretada sigue siendo dueña de lo que guardó

La memoria escrita este cuadro o el anterior conserva la tecla mientras siga apretada (una suelta no). Las candidatas sueltas se revisan antes que las escritas en bloque (búfer de mapa de Rex). `MovedByKeys` toma el sentido mayoritario (≥ 4 a 1) cuando no hay estado que dirija (inercia de Monty en AFDC).

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyTrace.java
- libs/zx-map-techniques/src/main/java/com/fpetrola/z80/method/techniques/MovedByKeys.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/ScreenReachTest.java

**Medición:** fk1f: X 18/26, Y 19/25, eje correcto 12, cambiado 0, sobrantes 414 (clasificados, ninguno X/Y). Gana Rex X, Crimbo Y, Horace Y. Sin pérdidas contra q5b. KeysOfTheGamesTest PASS. Intentos fk1–fk1e frenados y rehechos (ver estado).

**Review Status:** APPROVED (Fable, correcciones aplicadas)

**Git Commit Message:**
feature: la tecla apretada sigue siendo dueña de lo que guardó (db52493)
