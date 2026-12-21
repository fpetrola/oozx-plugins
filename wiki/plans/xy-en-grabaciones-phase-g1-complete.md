## Phase G1 Complete: El snapshot al lado de la grabación

Las grabaciones RZX que nombran su snapshot en vez de llevarlo (8 de 9 de Saboteur 2) lo cargan del archivo con ese nombre al lado del `.rzx`, sin importar mayúsculas y sin abrir nunca la ruta grabada; si falta, el error dice cuál.

**Files created/changed:**
- libs/rzx/src/main/java/com/fpetrola/oozx/rzx/SnapshotBeside.java
- libs/rzx/src/main/java/com/fpetrola/oozx/rzx/RzxSession.java
- libs/rzx/src/main/java/com/fpetrola/oozx/rzx/RecordingStart.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyTrace.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/Z80Replay.java
- tools/games/src/main/java/com/fpetrola/oozx/speccy/tools/games/TheGamesKnown.java
- tools/rzx/src/main/java/com/fpetrola/oozx/speccy/tools/rzx/RzxFrame.java

**Functions created/changed:**
- SnapshotBeside.nameIn, SnapshotBeside.of
- RzxSession.snapshotFileOf, RecordingStart.of(RzxFile, File)

**Tests created/changed:**
- ARecordingWithItsSnapshotBesideItTest (4: otro caso, falta el archivo, RecordingStart, saboteur2-1 real)

**Review Status:** APPROVED. Menores: `C:juego.z80` sin barra; solo busca en la carpeta de la grabación; RzxParser no salta el relleno del bloque.

**Git Commit Message:**
fix: la grabación toma su snapshot de al lado
