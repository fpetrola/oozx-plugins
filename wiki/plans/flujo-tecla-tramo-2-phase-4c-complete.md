## Phase 4c Complete: Tablas, copias y búfer doble con LDIR

Las lecturas indexadas marcan el lugar solo en los bits que varían cuando cambia la dirección. Cada byte arrastra su alcance de dirección al copiarse, así los búferes volcados a pantalla llegan con eje. El estricto se mantiene en 12/14/10.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/ScreenReachTest.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java

**Functions created/changed:**
- KeyFlow.reach (reemplaza reachScreen; memReach para toda dirección)
- KeyFlow.variation (lastRead/varied por pc)
- KeyFlow.fromMemory, label (con origin)

**Tests created/changed:**
- ScreenReachTest 17 → 29 (tabla de filas solo V, columnas solo H, IX, LDIR, atributos, LD A,(HL)/LD (DE),A sin doble conteo, contenido constante, misma dirección cambiante, lectura única)
- MovedByKeysTest: flow con datos

**Medición:** q4c2 = 12/14/10. Ganan alcance por dirección JSW 85D3, Wally BC6C/BC70, JtN 8800/8801, Horace, Rex. JtN 8801 y Horace FC18 quedan con eje V limpio. JtN II sigue sin alcance. Mezcla H+V (por aritmética 16 bits, conjetura) queda para F5/F6.

**Límites:** primera lectura de un pc no etiqueta; varied por pc es pegajoso entre llamadores; escrituras de interrupción fuera de memReach.

**Review Status:** APPROVED (segunda revisión)

**Git Commit Message:**
feature: el eje sobrevive a tablas y búferes (0a007a5)
