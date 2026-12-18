## Phase FK2 Complete: Código automodificado

El operando inmediato lleva las teclas del byte en memoria (`immediate`, `LD rr,nn` incluido); un `JP nn` cuyo destino reescribió el código decide (CodeMap: varios destinos).

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/CodeMap.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/CodeMapTest.java

**Medición:** fk2b: X 19/26, Y 20/25 (Switchblade X/Y). Saboteur: la tecla llega a 9C40/9C41 pero dibuja en búfer fuera de pantalla (lado de la pantalla). Sin pérdidas. KeysOfTheGamesTest PASS.

**Review Status:** APPROVED (Fable, segunda revisión; LD rr,nn corregido)

**Git Commit Message:**
feature: la tecla guardada en el código sigue viajando (1d8870a)
