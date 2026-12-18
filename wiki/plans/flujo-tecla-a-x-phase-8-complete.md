## Phase 8 Complete: El par guardado de una vez se parte en sus dos bytes

Un par de 16 bits guardado con una sola instrucción, si no hubo acarreo entre sus bytes, se anota como dos escrituras de un byte con su propio origen. En Sir Fred X e Y dejan de mezclarse, pero 8496 no queda limpia como esperaba el plan.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+12/-1, neto +11)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+31)

**Functions created/changed:**
- KeyFlow.loadPair (rama sin acarreo → setMem por byte), KeyFlow.carried (nueva)

**Tests created/changed:**
- aPairStoredAtOnceWithNoCarryBetweenItsBytesIsTwoCells (rojo antes)
- aPairStoredAtOnceWithACarryBetweenItsBytesStaysOneCell (guardia)
- aPairStoredAtOnceWhereOnlyTheHighByteMovesIsOneCellOfOneByte (rojo antes)
- KeysOfTheGamesTest corrido en la revisión: verde (2 tests, 428 s)

**Sonda previa:** Sir Fred, 1417 guardados del par 8496/8497 en 8000 cuadros, 0 con acarreo.

**Medición (alcance-p8 vs p9e):** «dos teclas» 20 → 20; limpias estrictas 14 → 13. Cambia solo Sir Fred y Finders Keepers AA70/AA71 (sin cambio de clase). Sir Fred 8496: X +91/−8, Z +4/−85, M +20/−3, K +3/−0 (sigue mezclada por ruido de etiquetas en 8A4A/8B74/94F1, no por F8). 8497 (Y): de 113 alcanzadas «limpia» a 878 con M +116/−37, K +7/−42: antes sus escrituras estaban escondidas en 8496; el arco del salto (M sube y baja Y) es real. Los totales suben en otros juegos porque un par son dos escrituras.

**Límite conocido:** `carried` compara valores; es exacto para |delta del byte bajo| ≤ 127. Con ≥ 128 puede partir un par que sí tuvo acarreo (raro, no visto).

**Review Status:** APPROVED with minor recommendations (falta prueba de préstamo y de delta ≥ 128)

**Git Commit Message:**
feature: el par guardado de una vez se parte en sus dos bytes

- Sin acarreo entre los bytes, LD (nn),rr anota dos escrituras de un byte, cada una con su origen
- Con acarreo queda la escritura de 16 bits, como antes
- Sir Fred: X (8496) e Y (8497) dejan de mezclarse en una sola celda
