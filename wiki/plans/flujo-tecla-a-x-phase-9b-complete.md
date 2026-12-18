## Phase 9b Complete: Aritmética de 16 bits con acarreo del byte bajo al alto

La cadena de acarreo de 9a ahora cubre ADD/ADC/SBC HL,rr (IX/IY) e INC/DEC rr: el byte bajo alimenta al alto, ADC/SBC de 16 leen solo C de F, ADD HL toca solo H/C/N/3/5, INC/DEC rr no tocan flags. union() ya no maneja los 16 bits.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+52/-18, neto +34; 882 líneas)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+69)

**Functions created/changed:**
- KeyFlow.arithmetic (8 y 16 bits), wide, widen, nothing(int bits), pairOf(slots, except), isArithmetic (excluye pares sin resolver: SP)
- KeyFlow.union: sin adds/keepsOrigin

**Tests created/changed:**
- Alto no llega a bajo (ADD/INC/DEC), bajo llega a alto por el acarreo, acarreo de entrada de ADC HL, ADC/SBC HL leen solo C, flags de ADD HL y SBC HL, INC HL no toca F, pasos de SP, guardia de paso de división (12 tests, 7 rojos antes)

**Medición (alcance-p9b vs p9a):** 20 variables de dos teclas; tabla.md cambia solo Abu Simbel 976E (1467/1066 → 1458/1062, mismas teclas). Uwol 11.013 → 2.213 escrituras, pierde SPACE@52038/52041/8148: CB46/CB49 son contadores por cuadro sin dependencia de teclas (SondaCaminoTest) → fuga de ADD HL leyendo F (C10F/CCC9 no desensamblado). Abu Simbel pierde 12 hechos FIRE en STKEND y zona de la calculadora (no son variables). Three Weeks Z@23611 gana ±8.

**Review Status:** APPROVED (con compactación aplicada; KeyFlow sigue 74 líneas sobre la meta ≤808 de los grupos 7–9)

**Git Commit Message:**
feature: aritmética de 16 bits con acarreo del byte bajo al alto

- ADD/ADC/SBC HL,rr e INC/DEC rr usan la misma cadena de acarreo que los 8 bits
- ADD HL,rr toca solo H, C, N y 3/5; ADC/SBC de 16 leen solo C de F
- INC/DEC rr no tocan flags; INC/DEC SP siguen por la regla general
- union() deja de ocuparse de los 16 bits: un solo dueño
