## Phase T1 Complete: Las teclas cuentan solo en cuadros leídos

`Played` sabe si el juego leyó el puerto en el cuadro y `toldOfTheKeys` mide entre lecturas. Un juego que lee en todos los cuadros da el mismo número al bit. En Draconus la X pasa de B586 (bicho) a ED7E, empatada con ED80 al centésimo; sigue sin Y.

**Files created/changed:**
- libs/zx-method/src/main/java/com/fpetrola/z80/method/Trace.java
- libs/zx-method/src/main/java/com/fpetrola/z80/method/Keys.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyTrace.java
- libs/zx-map-techniques/src/main/java/com/fpetrola/z80/method/techniques/PlayerByKeys.java

**Functions created/changed:**
- Played(keys, held, read)
- Keys.read
- KeyTrace.Frames (begin, in, played)
- PlayerByKeys.toldOfTheKeys

**Tests created/changed:**
- KeysAreToldOnlyWhenReadTest (5)
- ThePlayedFramesTellTheReadsTest (5)

**Review Status:** APPROVED with minor recommendations (anotadas en el status)

**Git Commit Message:**
fix: las teclas cuentan solo cuando el juego las lee
