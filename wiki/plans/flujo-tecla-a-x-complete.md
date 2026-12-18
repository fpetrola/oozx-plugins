## Plan Complete: Seguir el flujo de la tecla a la X (KeyFlow)

Se llevaron al repositorio las reglas del estudio que no dependen de separar la base del paso, más la aritmética, `DJNZ`, el par de 16 bits, `SET`/`RES` y `POP`. `KeyFlow` pasó de 751 a 911 líneas y `MovedByKeysTest` de 10 a 64 pruebas. Con el criterio estricto sobre los 24 juegos quedan 11 variables limpias, 13 con sus dos teclas y 9 juegos con alguna. La omisión y la pulsación que sigue quedaron afuera, igual que `fewest` en `MovedByKeys`, por el ruido que traen.

**Phases Completed:** 12 of 12
1. ✅ Phase 0: Preparar el árbol (respaldo de la pila vieja)
2. ✅ Phase 1: Arreglo del HALT con interrupciones en TinyZ80 (8e93a04)
3. ✅ Phase 2: El origen sobrevive a las copias (fa3809a)
4. ✅ Phase 3: Una pila de tramos por interrupción (116af6b)
5. ✅ Phase 4: EX y suma con la constante primero (a68e8bc)
6. ✅ Phase 5: El origen pasa por la copia en bloque (9f01db1)
7. ✅ Phase 6: Inventario de reglas por instrucción (solo lectura)
8. ✅ Phase 7: SET y RES tocan solo su bit (6063e8f)
9. ✅ Phase 8: El par guardado de una vez se parte en sus dos bytes (759f7e5)
10. ✅ Phase 9: Aritmética de 8 bits (9008c83), de 16 bits (778c7ec), DJNZ (06c12a0), POP y EX (SP),HL (2c42fdf); RLD/RRD y CPI/CPIR pendientes
11. ✅ Phase 10: «Gana la más cercana» en MovedByKeys: diagnóstico, cerrada sin cambio de código
12. ✅ Phase 11: Cierre (medición final, tabla del estudio, líneas netas)

**All Files Created/Modified:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+236/−76, neto +160)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+596/−5)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/TinyZ80.java (+23/−1)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/SondaAlcanceDeTeclasTest.java (+119)
- wiki/plans/flujo-tecla-a-x-*.md (plan, estado, fases)
- Fuera del repo: investigacion/reports (Estudio sección 7 y 8 rehechas, Flujo de la tecla a la X - resultado de la implementación, Inventario, Diagnóstico F10a); investigacion/tools/mapas/sondas-flujo (variantes/*.diff, LEEME.md, resumen-etapas.py, sondas); versions/analisis-salida/alcance-p1…p9c

**Key Functions/Classes Added:**
- KeyFlow.keeps, KeyFlow.descends (origen por copias)
- KeyFlow.ex, KeyFlow.exchange, KeyFlow.swapWithMemory
- KeyFlow.arithmetic, wide, widen, flagsFrom, isArithmetic (cadena de acarreo 8 y 16 bits, DJNZ)
- KeyFlow.setBit (SET/RES), KeyFlow.carried (par de 16 bits)
- TinyZ80.interruptsAt, TinyZ80.interrupt

**Test Coverage:**
- Total tests written: 54 nuevas en MovedByKeysTest (10 → 64), más helpers en TinyZ80
- All tests passing: ✅ (MovedByKeysTest 64 + CodeMapTest 4 = 68, JDK 21, sobre el código de HEAD; KeysOfTheGamesTest verde en las revisiones)

**Recommendations for Next Steps:**
- Separar la base del paso; con eso entran la omisión (3.2) y la pulsación que sigue (3.3)
- Un filtro de ruido determinista (± k que se repite con la misma tecla, sin variables de sistema) y después volver a probar sacar `fewest` (variantes f10b-*.diff)
- RLD/RRD y CPI/CPIR/CPD/CPDR; CPL/SCF/CCF exactos si se resuelve Antiriad F8D2 y Uwol
- Achicar KeyFlow (911 líneas contra la meta de 808) y pruebas de préstamo y de delta ≥ 128 en `carried`
- Paginado de 128K en la repetición (Terramex, Three Weeks) y Saboteur
