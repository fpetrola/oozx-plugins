## Plan Complete: una grabación RZX con sus colores de Spec256

Ahora se puede reproducir una grabación `.rzx` con los archivos de 256 colores de Spec256, al lado o elegidos con "Associate Colours...", y el plugin soporta juegos de 128K con colores por banco. Three Weeks in Paradise 128K se ve a color desde `threeweeks.rzx` sin desincronizarse.

**Phases Completed:** 3 of 3
1. ✅ Phase 1: La interrupción la toman los nueve
2. ✅ Phase 2: La grabación encuentra sus colores
3. ✅ Phase 3: Spec256 en 128K, planos por banco

**All Files Created/Modified:**
- devices/spec256: LockstepZ80, Spec256Core, Spec256Peripheral, Planes, Permutations y sus tests
- libs/zx-rzx: RzxPlayback, RzxPlaybackTest
- libs/rzx: RzxSession
- tools/rzx: RzxFrame
- devices/all: ARecordingFindsItsColoursTest, AGameFor128KPlaysInItsColoursTest, resources/rzx/rick1.rzx

**Key Functions/Classes Added:**
- RzxPlayback.movesTo, RzxSession.besideOf/loadTheStart, Permutations.anotherBankAtTheTop, Planes por banco

**Test Coverage:**
- Total tests written: ~32
- All tests passing: ✅ (devices/spec256 92, devices/all verde)

**Recommendations for Next Steps:**
- Probar a mano la ventana de RZX (Stop y Associate Colours mientras corre)
- Decidir si rick1.rzx queda en el repo
- Caché de los archivos de colores al rebobinar
- Colores propios para las letras del panel (55 celdas sin color en Three Weeks)
