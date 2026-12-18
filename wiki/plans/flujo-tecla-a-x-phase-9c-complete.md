## Phase 9c Complete: POP y EX (SP),HL

POP pasa por setReg (vence teclas viejas, actualiza regWritten, toma los tramos abiertos como LD r,(nn)), y EX (SP),HL intercambia teclas, origen y saltos entre HL y la pila. INC/DEC (HL) ya estaban bien. RLD/RRD y CPI/CPIR quedaron afuera por tamaño (ver notas).

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+12/-6, neto +6)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+10)

**Functions created/changed:**
- KeyFlow.copyFromMemory (vía setReg), KeyFlow.swapWithMemory (nueva), rama Ex en stack()

**Tests created/changed:**
- aKeyThatComesBackToARegisterThroughPopSurvivesItsFirstRead (rojo antes)
- exchangingWithTheTopOfTheStackSwapsTheKeysOfHAndTheStackByte (rojo antes)
- KeysOfTheGamesTest verde en la revisión

**Medición (alcance-p9c vs p7):** clasificaciones iguales, 20 dos teclas, ninguna limpia perdida. Zorro CD06 77 → 4 (teclas vencidas ENTER+L+K+J+H sin apretar), Bruce Lee CCAB 386 → 394, JtN 8800 ±1% y una fila nueva de la tecla 2 (+8/−8) por los tramos que POP ahora toma (sin sonda).

**Pendiente:** RLD/RRD (~14 líneas); CPI/CPIR/CPD/CPDR necesita decidir de dónde sale la decisión de salida del bucle (Cpir es RepeatingInstruction, decide() no lo ve).

**Review Status:** APPROVED with minor recommendations

**Git Commit Message:**
fix: la tecla vuelve por POP y EX (SP),HL la cambia

- POP escribe el registro como cualquier otra escritura: vence teclas viejas y no pierde la tecla en la primera lectura
- EX (SP),HL intercambia las teclas y el origen de HL con los bytes de la pila
- Zorro CD06 deja de recibir teclas vencidas de una fila del teclado
