## Plan Complete: Juegos que se ven mal en Spec256

Los juegos reportados (Game Over, Dizzy, Phantis) se ven bien con sus propios colores; el defecto aparecía al poner colores de otro momento del juego (elegidos o de otra copia). Ahora esos colores se ajustan a lo que muestra la máquina. Además se arregló la lectura de .ezx de 48K con otro banco arriba (Gun Runner, Cybernoid II), se implementó la letra T de la alineación y los seguidores reciben el valor y las banderas de las lecturas de puerto. Hay una prueba de regresión que fija cómo se ve cada juego del grupo fijo.

**Phases Completed:** 8 of 8
1. ✅ F0: Pruebas de cómo se ve cada juego (12 huellas)
2. ✅ F1: Colores de otro momento toman lo que muestra la máquina
3. ✅ F2: .ezx de 48K con otro banco arriba
4. ✅ F3a: Letra T en la alineación
5. ✅ F3b: BkOverFF (sin cambios, ya coincide con ZX-Poly)
6. ✅ F3c: Claves del .cfg (sin cambios, sin referencia)
7. ✅ F3d: Los seguidores leen el puerto que leyó la máquina
8. ✅ F3e: Banderas tras IN r,(C) (inmediatos sin cambio)

**All Files Created/Modified:**
- devices/spec256: Planes, Spec256Peripheral, Alignment, Spec256Frame, LockstepZ80
- devices/spec256 tests: AGameAsItLooks, TheGamesAsTheyLookTest, fingerprints.txt, PlanesTest, AlignmentTest, NineInStepTest, TheChosenColoursTest, TheColoursOfTheSameGameTest
- devices/snapshots: EzxFormat, AnEzxFromEmuZWinIsReadTest

**Key Functions/Classes Added:**
- Planes.takeWhatTheMachineShows
- Spec256Peripheral.colourIn, Found.ofAnotherMoment
- Alignment: letra T (punteros de la máquina)
- LockstepZ80: lecturas de puerto y banderas a los seguidores
- AGameAsItLooks / TheGamesAsTheyLookTest

**Test Coverage:**
- devices/spec256: 153 pruebas; devices/snapshots: 108
- All tests passing: ✅

**Recommendations for Next Steps:**
- Probar en el emulador Game Over, Dizzy y Phantis con tus cintas y colores elegidos
- Decidir UpMixChgBright (comparar en EmuZWin), inmediatos (código Z80Gfx), byte del banco en .ezx 128K
- Probar Game Over con alineación 1PSsT
