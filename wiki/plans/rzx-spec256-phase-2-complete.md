## Phase 2 Complete: La grabación encuentra sus colores

Una grabación RZX ahora carga sus colores de Spec256 al lado del `.rzx` o elegidos con "Associate Colours...", también tras rebobinar; cambiar de procesador en medio de la grabación ya no la desincroniza.

**Files created/changed:**
- libs/zx-rzx/src/main/java/com/fpetrola/z80/minizx/RzxPlayback.java
- libs/zx-rzx/src/test/java/com/fpetrola/z80/minizx/RzxPlaybackTest.java
- libs/rzx/src/main/java/com/fpetrola/oozx/rzx/RzxSession.java
- tools/rzx/src/main/java/com/fpetrola/oozx/speccy/tools/rzx/RzxFrame.java
- devices/spec256/src/main/java/com/fpetrola/oozx/speccy/devices/spec256/Spec256Peripheral.java
- devices/spec256/src/test/java/model/tests/devices/TheSessionOfAGameTest.java
- devices/all/src/test/java/model/tests/devices/ARecordingFindsItsColoursTest.java
- devices/all/src/test/resources/rzx/rick1.rzx

**Functions created/changed:**
- RzxPlayback.movesTo(OOZ80)
- RzxSession.loadTheStart(), besideOf(String), rewind(), playFrame()
- RzxFrame.chooseColours(), cola de cambios en el hilo rzx-machine
- Spec256Peripheral.takeTheRomFrom (archivo vacío)

**Tests created/changed:**
- coloursBesideTheRecordingPutItOnTheNine
- coloursChosenElsewhereAreKeptAndTheRecordingStillPlaysTrue
- aSnapshotChosenElsewhereBringsTheColoursBesideIt
- aPlaceWithNoColoursSaysSo
- aChangeOfProcessorMidRecordingDoesNotGoBackInTheRecording
- aChangeOfProcessorMidRecordingInterruptsTheProcessorRunningNow
- movedToAnotherProcessorTheFramesInterruptGoesToThatOne
- anEmptyRomColoursFileIsSkippedWithoutAWord

**Review Status:** APPROVED (segunda revisión). Pendientes menores: FINISHED pisando STOPPED en el último cuadro; vaciar la cola al cerrar la sesión; prueba manual de la interfaz; releer colores en cada rewind.

**Git Commit Message:**
feat: la grabación RZX encuentra sus colores
