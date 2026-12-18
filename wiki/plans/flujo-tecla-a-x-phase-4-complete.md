## Phase 4 Complete: F4 — EX DE,HL / EX AF,AF' y la suma dada vuelta

`EX DE,HL` y `EX AF,AF'` intercambian etiquetas, orígenes y máscaras con el mismo intercambio que `EXX`, y una suma con la constante primero (`X = 2 + X`) cuenta como «ella misma ± k». Gana King's Valley y en Abu Simbel se reconoce el paso de caminar. Al intercambiar ahora también se mueve la máscara de bits, que `EXX` ya perdía antes.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+43/-8)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+90)
- (fuera del repo) sondas-flujo/resumen-etapas.py etiqueta `p4`

**Functions created/changed:**
- KeyFlow.ex, KeyFlow.exchange (nuevas; exx pasa por exchange)
- KeyFlow.swap: también intercambia regMask
- KeyFlow.union: `adds` y keepsOrigin derivado; originOfTheOther toma el origen del otro sumando

**Tests created/changed:**
- aCellAddedToAConstantThroughAnExchangeOfRegistersIsStillItself, aCellAddedToAConstantWrittenFirstIsStillItself, aCellKeptInTheAlternateAccumulatorIsStillItself (rojo → verde; cada regla tiene una prueba que falla sin ella)
- theBitsAConditionTestedStayWithTheCellAfterTheFlagsAreExchanged (rojo: expected <[1]> but was <[2]>; verde)
- aCellAddedToAnotherCellIsNotItself (guarda)
- Batería: zx-map-techniques 35/0, zx-trace 45/0 (1 saltada que ya venía de antes)
- 24 juegos, alcance-p4 (base nueva, el estudio no midió este estado): variables con dos teclas 19 → 20; King's Valley F275 P 92/0, O 0/114; Abu Simbel 976E 202 → 1066 alcanzadas (DERECHA 559/96, IZQUIERDA 13/274); ningún juego pierde una variable. STKEND 5C65 de Abu Simbel queda ± 5 parejo (la calculadora de la ROM): no la mueven las teclas. FRAMES 5C78 sin cambios. El arreglo de la máscara no mueve nada en los 24 juegos.

**Review Status:** APPROVED (después de una revisión: máscara en swap, prueba negativa de la suma, union más corto)

**Git Commit Message:**
feature: EX y suma con la constante primero

- EX DE,HL y EX AF,AF' intercambian etiquetas y orígenes como EXX
- El intercambio de registros también mueve la máscara de bits probada
- Una suma con la constante primero conserva el origen del otro sumando
