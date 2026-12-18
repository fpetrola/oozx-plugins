## Phase 5r Complete: Rendimiento

`KeyTrace.writes()` guarda su resultado (sin pasada repetida) y las tandas hasta la pantalla corren de a 3 (`-Dkeytrace.threads`). Salida idéntica a q5b en Sir Fred y Zorro, ~40 % menos tiempo. Parte B (seis ediciones de KeyFlow) sin hacer: el script se perdió.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyTrace.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/ScreenReachTest.java

**Git Commit Message:**
perf: las tandas hasta la pantalla corren a la vez (ab0fa10)
