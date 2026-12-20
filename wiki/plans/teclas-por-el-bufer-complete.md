## Plan Complete: Las teclas siguen al jugador a través del búfer

El taint de las teclas ahora atraviesa la copia de un búfer a pantalla: cuenta solo cuando el juego lee el puerto, conserva sin eje lo que trae una copia desenrollada, mide el eje donde cae cada celda en pantalla y no toma como propia la corrida de una copia de trabajo. Draconus elige X=ED80, Y=ED81; King's Valley pasa a F275; Uwol corrige su Y; ningún otro juego medido empeora.

**Phases Completed:** 6 of 6
1. ✅ T0: Base y sonda de lecturas del puerto
2. ✅ T1: Las teclas cuentan solo cuando el juego las lee (d1d1a02)
3. ✅ T2: La copia desenrollada no pierde lo que trae (03392b8)
4. ✅ T3: Dónde cae cada celda y su línea (fe964dc, 8bc714d, 7d4fe02)
5. ✅ T4: El eje medido elige la posición (52892c1)
6. ✅ T5: Copia de trabajo corrida no es paso propio y medición final (961bdec)

**All Files Created/Modified:**
- libs/zx-method/.../Trace.java
- libs/zx-trace/.../KeyFlow.java, KeyTrace.java, KeyedTrace.java
- libs/zx-map-techniques/.../LandedLine.java, MovedByKeys.java, PlayerByKeys.java, ScreenAxis.java
- Pruebas: WhereItLandsTest, ScreenReachTest, AnAxisMeasuredWhereItLandsTest, MovedByKeysTest, PlayerByKeysTest, LandedLineTest, KeysAreToldOnlyWhenReadTest, ThePlayedFramesTellTheReadsTest

**Key Functions/Classes Added:**
- Trace.Landed, KeyFlow.landed / pasadas de copia (`passOf`), `ofTheBuffer`, `given` en `keeps`
- LandedLine (línea valor→caída)
- Eje medido y `confirmed` en MovedByKeys; filtro de X confirmadas en PlayerByKeys

**Test Coverage:**
- Suites: zx-map-techniques 98, zx-trace 286 (1 skipped); KeysOfTheGamesTest verde
- All tests passing: ✅

**Medición final (8000 cuadros):** Draconus ED80/ED81, King's Valley F275/F273, Uwol CBF0/CBF2, Three Weeks, JN2, JSW, Saboteur, Exolon, Abu Simbel, Dynamite Dan, Terramex, Switchblade sin cambio y bien.

**Recommendations for Next Steps:**
- Decisión de Fernando: resguardo del filtro de confirmadas (perilla de fracción de `told`).
- Abu Simbel: 4 candidatas de la pila (FEEF, FF02, FF03, FF16, FF17) entran por `keeps`; PUSH/POP no toca `given`.
- Límites conocidos de `keeps`: segundo corrimiento; valor ajeno dado cada cuadro. Impresión por cuadro parte la pasada.
- `MOSTLY` de columna frente a squares; `xy-dadas.tsv` de Draconus a ED80/ED81.
- Reinstalar el plugin y probar en vivo (V10).
