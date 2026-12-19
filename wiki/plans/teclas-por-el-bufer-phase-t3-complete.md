## Phase T3 Complete: Dónde cae cada celda y su línea en pantalla

`KeyFlow` anota la caja de pantalla donde cae lo que trae cada celda en las copias desenrolladas, contando solo lo escrito en el mismo cuadro. `LandedLine` ajusta una línea valor→caída con la cuenta de `ScreenAxis` (banda entera, mediana como tamaño típico, por cambio de valor, umbral 0,9). Salen la X de Draconus (ED80, columna v, 276/276) y la X e Y de King's Valley (F275 v/8, F273 v+1); la Y de Draconus no: con ED81 fijo el sprite baja 21 filas en el búfer (en investigación).

**Files created/changed:**
- libs/zx-method/src/main/java/com/fpetrola/z80/method/Trace.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyTrace.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyedTrace.java
- libs/zx-map-techniques/src/main/java/com/fpetrola/z80/method/techniques/LandedLine.java
- libs/zx-map-techniques/src/main/java/com/fpetrola/z80/method/techniques/ScreenAxis.java

**Functions created/changed:**
- Trace.Landed, Trace.landed
- KeyFlow.land, reachedIn (regla fresh)
- KeyTrace.followed, Reached.landed
- LandedLine.of

**Tests created/changed:**
- WhereItLandsTest (8)
- LandedLineTest (9)

**Review Status:** APPROVED with minor recommendations (dos tests de ramas sin fijar, borrar ScreenAxis.name, para T4)

**Git Commit Message:**
feat: la línea entre el valor y donde cae en pantalla
