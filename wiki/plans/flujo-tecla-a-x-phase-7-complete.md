## Phase 7 Complete: SET y RES tocan solo su bit

SET n / RES n (registro y memoria) dejan el bit n con solo las etiquetas de los tramos abiertos y no tocan los otros siete; el origen se borra. Se va el contagio de teclas por bytes de estado; limpias estrictas 13 → 12 por una limpia que dependía de ese contagio.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+16/-5, neto +11; meta ≤ +10)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+85/-1)

**Functions created/changed:**
- KeyFlow.setBit (nueva), campo touched (restaurado en finally), setReg/label (etiqueta de tramo solo en el bit tocado)

**Tests created/changed:**
- aSetBitTakesOnlyTheLabelOfTheKeyThatDecidedIt, aResetBitLeavesTheOtherBitsOfTheRegisterAsTheyWere y las dos de memoria (rojas antes)
- aSetBitOfACellThatWasASelfStepStopsBeingASelfStep, aSetBitOfAnInPlaceCellInMemoryStopsBeingASelfStep (guardias)
- aSetBitLabelsOnlyItsBitAndTheNextInstructionUnderTheStretchLabelsAllOfItsBits
- KeysOfTheGamesTest verde en la revisión

**Medición (alcance-p7 vs p8):** dos teclas 20 → 20; limpias estrictas 13 → 12. Cambian 9 filas en 7 juegos, todos con SET/RES con teclas.
- Jack the Nipper 8801: se van las teclas 7 y 6 que venían del contagio; 0/9/8 iguales, deja de ser limpia estricta.
- JSW 85D0: byte de flags, sus −2 eran RES 1; la posición 85D3 no cambia.
- Zorro CD06 → «sin tecla clara»: los −2 de E802 (ADD HL,BC con BC = −2 constante) solo tenían RIGHT por un tramo de BIT 3 de CD08, y el bit 3 tenía RIGHT solo por el contagio de SET 0/SET 7/RES 7. CD08 (+11/−10) eran cambios de bit.
- Three Weeks 427.093 → 85.035 y Crimbo 190.730 → 120.207 alcanzadas (misma clasificación).

**Review Status:** APPROVED with minor recommendations

**Git Commit Message:**
feature: SET y RES tocan solo su bit

- El bit tocado pierde las etiquetas de los datos y toma solo las del tramo abierto
- Los otros siete bits conservan las suyas; SET/RES no es un paso ± k
- Se va el contagio de una tecla a todo el byte de estado (Zorro CD08, JSW 85D0)
