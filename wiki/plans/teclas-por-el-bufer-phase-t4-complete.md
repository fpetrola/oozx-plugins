## Phase T4 Complete: El eje medido donde cae

La línea valor→caída (`LandedLine`) da el eje a las celdas que llegan a pantalla sin eje y confirma el eje de las que ya lo tienen por la dirección; la X se elige entre las confirmadas. Se arregló en `KeyFlow.reach` la columna espuria que un búfer de otra forma pasaba al copiarse. Draconus elige X=ED80; King's Valley X=F275, Y=F273.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java
- libs/zx-map-techniques/src/main/java/com/fpetrola/z80/method/techniques/{MovedByKeys,PlayerByKeys,LandedLine,ScreenAxis}.java
- libs/zx-map-techniques/src/test/java/com/fpetrola/z80/method/techniques/LandedLineTest.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/{AnAxisMeasuredWhereItLandsTest,PlayerByKeysTest,ScreenReachTest}.java

**Functions created/changed:**
- KeyFlow.reach (`ofTheBuffer`)
- MovedByKeys.positions (eje medido, `confirmed`)
- PlayerByKeys (squares en su eje para todas; filtro de X confirmadas; línea `told`)

**Tests created/changed:**
- AnAxisMeasuredWhereItLandsTest (9), PlayerByKeysTest (2 nuevas), ScreenReachTest (2 nuevas), LandedLineTest (2 nuevas)

**Review Status:** APPROVED (seguimiento). Condiciones para T5: medir Saboteur, Exolon, Abu Simbel, Dynamite Dan, Terramex, Uwol; decisión de Fernando sobre resguardo del filtro de confirmadas; prueba inversa de `confirmed`; `MOSTLY` columna vs squares pendiente. Y de Draconus (63BC vs ED81) aparte: causa en `KeyFlow.keeps`.

**Git Commit Message:**
feat: el eje medido donde cae elige la posición
