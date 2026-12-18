## Phase 9a Complete: Aritmética de 8 bits con cadena de acarreo

ADD/ADC/SUB/SBC/CP/INC/DEC/NEG ya no mezclan todas las teclas en los 8 bits: cada bit depende de los de abajo más el acarreo, y cada flag tiene su dependencia exacta. CPL/SCF/CCF/DAA exactos quedaron fuera (rompían Antiriad F8D2 y hacían explotar Uwol); la variante está guardada para Fernando.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+48/-3, neto +45)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+90/-2)

**Functions created/changed:**
- KeyFlow.arithmetic, flagsFrom, isArithmetic (nuevas; tabla SUM/STEP/NO/KEEP/OWN)
- KeyFlow.union: adds/keepsOrigin ahora solo para 16 bits

**Tests created/changed:**
- Acarreo solo hacia arriba (suma y resta), acarreo de entrada de ADC, NEG, INC conserva C, CP no toca A, CP toma 3/5 del operando, flags exactos de ADD/NEG/INC
- sbcOfAWithItselfDependsOnTheCarryAlone (rojo en HEAD)
- aDecisionToLeaveTheRoutineGovernsNothingOfWhatTheCallerDoesAfterwards (guardia del RET condicional)

**Medición (alcance-p9a vs p5):** tabla.md idéntica, 20 variables de dos teclas. Uwol 11.078 → 11.013 escrituras (fuga de SPACE por SBC A,A en CD59, hecho SPACE@52039 era espurio). Switchblade 4 → 1 hechos: una celda nueva (5E1D, 1 escritura) baja el mínimo de saltos y «gana la más cercana» descarta las otras cuatro, cuyo alcance no cambia → para F10. Sin confirmar: por qué 5E1D aparece ahora.

**Pendiente para Fernando:** CPL/SCF/CCF exactos — sondas-flujo/variantes/p9a-acumulador-completo.diff, nota en el Inventario («CPL/SCF/CCF exactos (pendiente)»).

**Review Status:** APPROVED (segunda revisión)

**Git Commit Message:**
feature: aritmética de 8 bits con cadena de acarreo

- ADD/ADC/SUB/SBC/CP/INC/DEC/NEG: cada bit del resultado depende solo de los bits de abajo y del acarreo
- Cada flag con su dependencia exacta; INC/DEC no tocan C; CP toma 3/5 del operando
- SBC A,A depende solo del acarreo: se va la fuga de SPACE a CB47 en Uwol
- CPL/SCF/CCF/DAA siguen por la regla general
