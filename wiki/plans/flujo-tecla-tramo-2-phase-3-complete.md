## Phase 3 Complete: La omisión

Lo que un camino de una decisión se vio escribir recibe las teclas de la decisión donde los caminos se juntan. Crimbo 8385 queda limpia; estricto 11/13/9 → 12/14/10. Wally BC6C/BC70 salen de SI (aceptado como deuda).

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+36/−6, neto +30)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+36)

**Functions created/changed:**
- KeyFlow: `Stretch.could`, `couldWrite` (por pc de decisión), `wouldHaveWritten`, `closeStretches` (open/met), `setReg`, `label`

**Tests created/changed:**
- aKeyThatPressedJumpsOverTheInstructionThatWouldHaveMarkedItStillMoves (+ helpers kempston, stepsOf)
- theOtherWayNeverSeenInventsNoWrites: borrado (vacuo; no se logró una guarda que pudiera fallar)

**Medición:** q3 = q3b estricto 12/14/10; gana Crimbo 8385, Finders Keepers AA70, Antiriad F904, Monty FF03; hechos 1757 → 1740; escrituras alcanzadas ×1,5–×60, memoria pico ~1 GB (Antiriad).

**Deudas anotadas:** EX/EXX/PUSH no registran `could`; la reentrada de la decisión antes del join descarta sin omisión (Antiriad F8D2, p9a no reintentado); la unión de caminos tiñe celdas de caminos ajenos (probable causa de Wally).

**Review Status:** APPROVED with minor recommendations (aplicadas)

**Git Commit Message:** c40a37f
```
feature: la tecla que salta la escritura igual la mueve

- cada decisión anota qué bits se vio escribir en cualquiera de sus caminos
- al juntarse los caminos esas celdas reciben las teclas de la decisión
- vence por relectura y cuenta los saltos como la escritura real
- prueba de Kempston que salta el SET que la delataría
```
