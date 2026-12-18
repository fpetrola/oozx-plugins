## Phase 9e Complete: DJNZ baja B por la cadena de DEC

DJNZ usa el DEC de 8 bits sin flags de la cadena de acarreo: B conserva su origen («self ± k») y las teclas siguen el préstamo hacia arriba. RET cc, JP (HL), RST y RETN se revisaron y no necesitan cambios.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+6/-5, neto +1; 883 líneas)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+47)

**Functions created/changed:**
- KeyFlow.isArithmetic, KeyFlow.arithmetic (DJNZ en step/flagless; operando por register(R_B) porque Z80OpcodeInfo marca la lectura de B con rol 'C')

**Tests created/changed:**
- aCellCountedDownByDjnzInBAndWrittenBackIsStillItself (rojo antes)
- aKeyInAHighBitOfBDoesNotReachTheLowBitsOfBThroughDjnz (rojo antes)
- aKeyInTheLowBitOfBReachesTheHighBitsOfBThroughDjnz, djnzLeavesTheFlagsAsTheyWere, aKeyInBGovernsWhatTheLoopDoes (guardias)

**Medición (alcance-p9e vs p9b):** tabla.md y totales idénticos en los 24; 20 variables de dos teclas. Finders Keepers: 5B7B (contador de DJNZ, 304 pasos −) entra a la lista «± k».

**Hallazgos sin cambio:** JP (HL) no abre tramo (decisión de diseño); RET cc cierra sus tramos cuando sp > s.sp; RETI se decodifica como RetN.

**Review Status:** APPROVED

**Git Commit Message:**
feature: DJNZ baja B por la cadena de DEC

- B conserva su origen: un contador de DJNZ que vuelve a su celda sigue siendo él mismo
- Un bit alto de B no llega a los bajos; DJNZ no toca flags
- La decisión del bucle sigue leyendo todas las teclas de B
