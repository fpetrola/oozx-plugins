## Phase 3 Complete: Spec256 en 128K, planos por banco

Los planos de Spec256 ahora son ROM + 8 bancos y siguen el paginado; se leen `.gfx` y `.GF0`–`.GF7`, se pinta la pantalla mostrada, y Three Weeks in Paradise 128K se reproduce desde `threeweeks.rzx` con sus 256 colores (la RAM queda igual a la corrida sin colores).

**Files created/changed:**
- devices/spec256/src/main/java/com/fpetrola/oozx/speccy/devices/spec256/Planes.java
- devices/spec256/src/main/java/com/fpetrola/oozx/speccy/devices/spec256/LockstepZ80.java
- devices/spec256/src/main/java/com/fpetrola/oozx/speccy/devices/spec256/Spec256Core.java
- devices/spec256/src/main/java/com/fpetrola/oozx/speccy/devices/spec256/Spec256Peripheral.java
- devices/spec256/src/main/java/com/fpetrola/oozx/speccy/devices/spec256/Permutations.java
- devices/spec256/src/test/java/model/tests/devices/{PlanesTest,NineInStepTest,TheSessionOfAGameTest,TheScreenOfAGameTest,TablesThatMoveBitsTest}.java
- devices/all/src/test/java/model/tests/devices/AGameFor128KPlaysInItsColoursTest.java
- tools/rzx/src/main/java/com/fpetrola/oozx/speccy/tools/rzx/RzxFrame.java
- wiki/plans/rzx-spec256-plan.md (sección 8, notas)

**Functions created/changed:**
- Planes: take(file, top), takeTheBank, page, pagedBy, followThePaging, file(int top), colourIn, noColoursOfItsOwnIn
- Permutations.anotherBankAtTheTop()
- LockstepZ80.execute() (paginado al comienzo)
- Spec256Peripheral: beside (bancos, .GFn, +3 especial), paint, files

**Tests created/changed:**
- 18 nuevos en devices/spec256 (92 en total) y AGameFor128KPlaysInItsColoursTest (salta si faltan los archivos del juego)

**Review Status:** APPROVED (segunda revisión). Menores anotados en la sección 8 del plan.

**Git Commit Message:**
feat: Spec256 en 128K con colores por banco
