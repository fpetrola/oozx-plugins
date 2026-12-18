## Phase 2 Complete: F2 — el origen sobrevive a las copias

Las escrituras comunes llevan el origen del valor por la misma cadena memOrigin/regOrigin que ya usaba la pila: una copia de trabajo que vuelve a su celda (Crimbo 7604↔8385) cuenta como «ella misma ± k». La medición de los 24 juegos no pierde ningún dato de alcance-e3.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+19/-5)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+34)
- (fuera del repo) sondas-flujo/resumen-etapas.py etiqueta `p2`

**Functions created/changed:**
- KeyFlow.keeps(address, origin), KeyFlow.descends(origin, address) (nuevas)
- KeyFlow.setMem recibe el origen en lugar de `self`; afterExecution, writeTarget, el par de la pila y copyToMemory pasan por keeps/descends

**Tests created/changed:**
- aCellMovedOnACopyToWorkOnAndWrittenBackIsStillItself (rojo en HEAD: expected <[1]> but was <[]>; verde; además ninguna escritura en 9000 que no sea ella misma)
- aWorkCellHoldingSomethingUnrelatedWrittenToTheCellIsNotItself (guarda contra marcar de más)
- Batería: zx-map-techniques 35/0, zx-trace 38/0 (1 saltada que ya venía de antes: falta una grabación)
- 24 juegos, alcance-p2: 0 líneas SONDA de e3 faltan; 18 variables con dos teclas, como e3

**Review Status:** APPROVED with minor recommendations. La prueba negativa se agregó. No se aplicó que keeps reescriba siempre el origen: rompe la copia de trabajo, porque `INC (HL)` sobre la copia borraba su linaje.

**Git Commit Message:**
feature: el origen de la X sobrevive a las copias

- Las escrituras comunes llevan su origen por la misma cadena que la pila
- Una copia de trabajo que vuelve a su celda cuenta como la celda misma
- Pruebas de la copia que vuelve y del valor ajeno que no es la celda
